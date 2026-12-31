package com.hsvoices.app;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.os.Process;
import android.util.Log;

import com.github.olga_yakovleva.rhvoice.SynthesisParameters;
import com.github.olga_yakovleva.rhvoice.TTSClient;
import com.github.olga_yakovleva.rhvoice.TTSEngine;

/**
 * Speaks through the embedded engine directly (used by the voice
 * sample). The engine is cached warm between samples; dictionary
 * changes call invalidate() so they take effect on the next sample.
 * Settings are read fresh per utterance, so they apply immediately.
 */
public final class Speaker {
    private static final String TAG = "HSVoicesSpeaker";
    private static volatile boolean speaking = false;
    private static Thread thread;
    private static TTSEngine cachedEngine;

    /** Drop the warm engine (e.g. after dictionary import/delete). */
    public static synchronized void invalidate() {
        if (cachedEngine != null) {
            try { cachedEngine.shutdown(); } catch (Throwable ignored) {}
            cachedEngine = null;
        }
    }

    private static synchronized TTSEngine engine(Context ctx) throws Exception {
        if (cachedEngine == null) {
            EmbeddedData.ensureExtracted(ctx);
            cachedEngine = new TTSEngine("", EmbeddedData.configDir(ctx).getAbsolutePath(),
                    EmbeddedData.resourcePaths(ctx), "", HsLogger.INSTANCE);
        }
        return cachedEngine;
    }

    private Speaker() {}

    public static synchronized void speak(Context ctx, String text) {
        stop();
        final Context app = ctx.getApplicationContext();
        final String prepared = TextPrep.prepare(app, text);
        speaking = true;
        thread = new Thread(() -> runSpeak(app, prepared), "hs-speaker");
        thread.start();
    }

    public static synchronized void stop() {
        speaking = false;
        if (thread != null) {
            thread.interrupt();
            thread = null;
        }
    }

    private static void runSpeak(Context ctx, String text) {
        Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO);
        TTSEngine engine = null;
        final AudioTrack[] trackHolder = new AudioTrack[1];
        try {
            engine = engine(ctx);
            SynthesisParameters params = new SynthesisParameters();
            params.setVoiceProfile(Prefs.voice(ctx));
            params.setRate(Prefs.rate(ctx) / 100.0);
            params.setPitch(Prefs.pitch(ctx) / 100.0);
            params.setVolume(1.0);
            params.setPauseFactor(Prefs.pauseFactor(ctx));
            final int volumePercent = Prefs.volume(ctx);
            engine.speak(text, params, new TTSClient() {
                @Override
                public boolean setSampleRate(int sampleRate) {
                    int min = AudioTrack.getMinBufferSize(sampleRate,
                            AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT);
                    trackHolder[0] = new AudioTrack.Builder()
                            .setAudioAttributes(new AudioAttributes.Builder()
                                    .setUsage(AudioAttributes.USAGE_MEDIA)
                                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                    .build())
                            .setAudioFormat(new AudioFormat.Builder()
                                    .setSampleRate(sampleRate)
                                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                    .build())
                            .setBufferSizeInBytes(Math.max(min, sampleRate / 4)) // ~125 ms, sooner first sound
                            .build();
                    trackHolder[0].play();
                    return true;
                }

                @Override
                public boolean playSpeech(short[] samples) {
                    if (!speaking || trackHolder[0] == null) return false;
                    AudioGain.apply(samples, volumePercent);
                    trackHolder[0].write(samples, 0, samples.length);
                    return speaking;
                }

                @Override
                public boolean rangeStart(int start, int end) {
                    return speaking;
                }
            });
            if (trackHolder[0] != null && speaking) {
                // Let the tail of the audio finish playing.
                Thread.sleep(400);
            }
        } catch (Throwable e) {
            Log.e(TAG, "Synthesis failed", e);
        } finally {
            speaking = false;
            if (trackHolder[0] != null) {
                try { trackHolder[0].stop(); } catch (Exception ignored) {}
                trackHolder[0].release();
            }
            // Engine stays warm in cachedEngine for the next sample.
        }
    }
}
