package com.hsvoices.app;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.util.Log;

import com.github.olga_yakovleva.rhvoice.SynthesisParameters;
import com.github.olga_yakovleva.rhvoice.TTSClient;
import com.github.olga_yakovleva.rhvoice.TTSEngine;

/**
 * Speaks through the embedded engine directly (used by the main screen
 * and the voice sample). A fresh engine per utterance keeps dictionary
 * and setting changes effective immediately.
 */
public final class Speaker {
    private static final String TAG = "HSVoicesSpeaker";
    private static volatile boolean speaking = false;
    private static Thread thread;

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
        TTSEngine engine = null;
        final AudioTrack[] trackHolder = new AudioTrack[1];
        try {
            EmbeddedData.ensureExtracted(ctx);
            engine = new TTSEngine("", EmbeddedData.configDir(ctx).getAbsolutePath(),
                    EmbeddedData.resourcePaths(ctx), "", HsLogger.INSTANCE);
            SynthesisParameters params = new SynthesisParameters();
            params.setVoiceProfile(Prefs.voice(ctx));
            params.setRate(Prefs.rate(ctx) / 100.0);
            params.setPitch(Prefs.pitch(ctx) / 100.0);
            params.setVolume(Prefs.volume(ctx) / 100.0);
            engine.speak(text, params, new TTSClient() {
                @Override
                public boolean setSampleRate(int sampleRate) {
                    int min = AudioTrack.getMinBufferSize(sampleRate,
                            AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT);
                    trackHolder[0] = new AudioTrack.Builder()
                            .setAudioAttributes(new AudioAttributes.Builder()
                                    .setUsage(AudioAttributes.USAGE_ASSISTANCE_ACCESSIBILITY)
                                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                    .build())
                            .setAudioFormat(new AudioFormat.Builder()
                                    .setSampleRate(sampleRate)
                                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                    .build())
                            .setBufferSizeInBytes(Math.max(min, sampleRate))
                            .build();
                    trackHolder[0].play();
                    return true;
                }

                @Override
                public boolean playSpeech(short[] samples) {
                    if (!speaking || trackHolder[0] == null) return false;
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
        } catch (Exception e) {
            Log.e(TAG, "Synthesis failed", e);
        } finally {
            speaking = false;
            if (trackHolder[0] != null) {
                try { trackHolder[0].stop(); } catch (Exception ignored) {}
                trackHolder[0].release();
            }
            if (engine != null) engine.shutdown();
        }
    }
}
