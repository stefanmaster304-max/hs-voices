package com.hsvoices.app;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.media.AudioFormat;
import android.os.Build;
import android.os.Process;
import android.speech.tts.SynthesisCallback;
import android.speech.tts.SynthesisRequest;
import android.speech.tts.TextToSpeech;
import android.speech.tts.TextToSpeechService;
import android.speech.tts.Voice;
import android.text.TextUtils;
import android.util.Log;

import com.github.olga_yakovleva.rhvoice.SynthesisParameters;
import com.github.olga_yakovleva.rhvoice.TTSClient;
import com.github.olga_yakovleva.rhvoice.TTSEngine;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * System TTS service: makes Luna (and future embedded voices) available
 * to TalkBack and every other app. Settings from Prefs (volume/rate/pitch
 * independent of the screen reader) multiply the request's own values.
 */
public class HsVoiceService extends TextToSpeechService {
    private static final String TAG = "HSVoicesService";
    public static final String ACTION_REINIT = "com.hsvoices.app.REINIT";

    private TTSEngine engine;
    private volatile boolean speaking = false;
    /** Serializes warm-up synthesis with real utterances (native engine). */
    private final Object synthLock = new Object();
    private byte[] audioBytes = new byte[0];
    private BroadcastReceiver reinitReceiver;

    @Override
    public void onCreate() {
        super.onCreate();
        reinitReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                synchronized (synthLock) {
                    shutdownEngine();
                }
                preWarm();
            }
        };
        IntentFilter filter = new IntentFilter(ACTION_REINIT);
        if (Build.VERSION.SDK_INT >= 33) {
            registerReceiver(reinitReceiver, filter, Context.RECEIVER_NOT_EXPORTED);
        } else {
            registerReceiver(reinitReceiver, filter);
        }
        preWarm();
    }

    /**
     * Create the engine and run one discarded micro-synthesis as soon as
     * the system binds the service, so the first real utterance does not
     * pay extraction + engine init + language/voice model loading.
     */
    private void preWarm() {
        Thread t = new Thread(() -> {
            Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO);
            synchronized (synthLock) {
                TTSEngine eng = engine();
                if (eng == null) return;
                try {
                    SynthesisParameters params = new SynthesisParameters();
                    params.setVoiceProfile(Prefs.voice(this));
                    eng.speak("a", params, new TTSClient() {
                        @Override public boolean setSampleRate(int sampleRate) { return true; }
                        @Override public boolean playSpeech(short[] samples) { return true; }
                        @Override public boolean rangeStart(int start, int end) { return true; }
                    });
                } catch (Throwable e) {
                    Log.w(TAG, "Pre-warm synthesis failed", e);
                }
            }
        }, "hs-prewarm");
        t.setDaemon(true);
        t.start();
    }

    @Override
    public void onDestroy() {
        speaking = false;
        if (reinitReceiver != null) {
            try { unregisterReceiver(reinitReceiver); } catch (Throwable ignored) {}
        }
        shutdownEngine();
        super.onDestroy();
    }

    private synchronized TTSEngine engine() {
        if (engine == null) {
            try {
                EmbeddedData.ensureExtracted(this);
                engine = new TTSEngine("", EmbeddedData.configDir(this).getAbsolutePath(),
                        EmbeddedData.resourcePaths(this), "", HsLogger.INSTANCE);
            } catch (Throwable e) {
                // Includes UnsatisfiedLinkError: a native-load failure
                // must degrade to no-engine, not a crash loop.
                Log.e(TAG, "Engine init failed", e);
            }
        }
        return engine;
    }

    private synchronized void shutdownEngine() {
        if (engine != null) {
            engine.shutdown();
            engine = null;
        }
    }

    @Override
    protected String[] onGetLanguage() {
        return new String[]{"por", "BRA", ""};
    }

    @Override
    protected int onIsLanguageAvailable(String lang, String country, String variant) {
        if ("por".equals(lang)) {
            return TextUtils.isEmpty(country) || "BRA".equals(country)
                    ? TextToSpeech.LANG_COUNTRY_AVAILABLE
                    : TextToSpeech.LANG_AVAILABLE;
        }
        return TextToSpeech.LANG_NOT_SUPPORTED;
    }

    @Override
    protected int onLoadLanguage(String lang, String country, String variant) {
        return onIsLanguageAvailable(lang, country, variant);
    }

    @Override
    public List<Voice> onGetVoices() {
        List<Voice> voices = new ArrayList<>();
        Set<String> features = new HashSet<>();
        for (EmbeddedData.VoiceEntry v : EmbeddedData.voices(this)) {
            voices.add(new Voice(v.name, new Locale("por", "BRA"),
                    Voice.QUALITY_NORMAL, Voice.LATENCY_LOW, false, features));
        }
        if (voices.isEmpty()) {
            voices.add(new Voice(HsConfig.DEFAULT_VOICE, new Locale("por", "BRA"),
                    Voice.QUALITY_NORMAL, Voice.LATENCY_LOW, false, features));
        }
        return voices;
    }

    @Override
    public int onIsValidVoiceName(String voiceName) {
        for (EmbeddedData.VoiceEntry v : EmbeddedData.voices(this)) {
            if (v.name.equalsIgnoreCase(voiceName)) return TextToSpeech.SUCCESS;
        }
        return TextToSpeech.ERROR;
    }

    @Override
    public String onGetDefaultVoiceNameFor(String lang, String country, String variant) {
        return Prefs.voice(this);
    }

    @Override
    protected void onStop() {
        speaking = false;
    }

    @Override
    protected void onSynthesizeText(SynthesisRequest request, SynthesisCallback callback) {
        Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO);
        synchronized (synthLock) {
            synthesizeLocked(request, callback);
        }
    }

    private void synthesizeLocked(SynthesisRequest request, SynthesisCallback callback) {
        TTSEngine eng = engine();
        if (eng == null) {
            callback.error();
            return;
        }
        // The app Settings choice is the source of truth: the system
        // may keep sending the voice name cached when it bound the
        // engine, which made Luna<->Leticia switches lag until a
        // restart. Always synthesize with the currently selected
        // voice so a switch takes effect on the very next utterance
        // (Jardel, 2026-12-22).
        String voice = Prefs.voice(this);
        SynthesisParameters params = new SynthesisParameters();
        params.setVoiceProfile(voice);
        params.setRate((request.getSpeechRate() / 100.0) * (Prefs.rate(this) / 100.0));
        params.setPitch((request.getPitch() / 100.0) * (Prefs.pitch(this) / 100.0));
        // App volume (0..200%) is applied to the PCM with a soft
        // limiter (AudioGain); engine volume stays at 1.
        params.setVolume(1.0);
        params.setPauseFactor(Prefs.pauseFactor(this));
        final int volumePercent = Prefs.volume(this);
        String text = TextPrep.prepare(this, request.getText());
        speaking = true;
        final int[] frames = {0};
        try {
            eng.speak(text, params, new TTSClient() {
                @Override
                public boolean setSampleRate(int sampleRate) {
                    callback.start(sampleRate, AudioFormat.ENCODING_PCM_16BIT, 1);
                    return true;
                }

                @Override
                public boolean playSpeech(short[] samples) {
                    if (!speaking) return false;
                    AudioGain.apply(samples, volumePercent);
                    if (audioBytes.length < samples.length * 2) {
                        audioBytes = new byte[samples.length * 2];
                    }
                    ByteBuffer buffer = ByteBuffer.wrap(audioBytes);
                    buffer.order(ByteOrder.LITTLE_ENDIAN);
                    buffer.asShortBuffer().put(samples);
                    byte[] bytes = audioBytes;
                    int size = callback.getMaxBufferSize();
                    int offset = 0;
                    while (offset < samples.length * 2) {
                        if (!speaking) return false;
                        int count = Math.min(size, samples.length * 2 - offset);
                        if (callback.audioAvailable(bytes, offset, count)
                                != TextToSpeech.SUCCESS) return false;
                        offset += count;
                        frames[0] += count / 2;
                    }
                    return speaking;
                }

                @Override
                public boolean rangeStart(int start, int end) {
                    if (speaking && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        callback.rangeStart(frames[0], start, end);
                    }
                    return speaking;
                }
            });
            callback.done();
        } catch (Throwable e) {
            Log.e(TAG, "Synthesis failed", e);
            callback.error();
        } finally {
            speaking = false;
        }
    }
}
