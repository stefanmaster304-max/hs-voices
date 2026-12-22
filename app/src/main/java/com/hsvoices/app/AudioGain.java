package com.hsvoices.app;

/**
 * App volume gain, 0..200 percent, applied to synthesized PCM.
 * Up to 100% is plain linear scaling. Above 100% (boost, for voices
 * that sound quieter than others) a soft-knee limiter keeps peaks
 * below full scale instead of hard-clipping, so the voice gets
 * louder without distorting. Timbre/recipe are untouched.
 */
final class AudioGain {
    private AudioGain() {}

    /** Above this fraction of full scale the limiter knee begins. */
    private static final double KNEE = 0.85;

    static void apply(short[] samples, int volumePercent) {
        if (volumePercent == 100) return;
        double gain = Math.max(0, Math.min(200, volumePercent)) / 100.0;
        for (int i = 0; i < samples.length; i++) {
            double x = samples[i] / 32768.0 * gain;
            double ax = Math.abs(x);
            if (ax > KNEE) {
                double over = (ax - KNEE) / (1.0 - KNEE);
                ax = KNEE + (1.0 - KNEE) * Math.tanh(over);
                x = Math.copySign(ax, x);
            }
            int v = (int) Math.round(x * 32767.0);
            if (v > 32767) v = 32767;
            if (v < -32768) v = -32768;
            samples[i] = (short) v;
        }
    }
}
