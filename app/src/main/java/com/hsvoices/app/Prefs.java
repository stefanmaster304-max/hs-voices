package com.hsvoices.app;

import android.content.Context;
import android.content.SharedPreferences;

/** User settings, independent from the screen reader's own settings. */
public final class Prefs {
    private static final String NAME = "hs_voices";

    private Prefs() {}

    private static volatile SharedPreferences cached;

    public static SharedPreferences get(Context ctx) {
        SharedPreferences p = cached;
        if (p == null) {
            p = ctx.getApplicationContext().getSharedPreferences(NAME, Context.MODE_PRIVATE);
            cached = p;
        }
        return p;
    }

    public static boolean welcomeSeen(Context ctx) {
        return get(ctx).getBoolean("welcome_seen", false);
    }

    public static void setWelcomeSeen(Context ctx, boolean v) {
        get(ctx).edit().putBoolean("welcome_seen", v).apply();
    }

    public static String voice(Context ctx) {
        String v = get(ctx).getString("voice", HsConfig.DEFAULT_VOICE);
        // 4.1 (2027-01-02): only Alice (default), Leticia, Sara, Elisa, Julie, Anne, Luna, Helena, Clara, Marta, Enzo and Gabriel ship.
        // A saved choice of any removed voice falls back to Alice;
        // a manual Alice/Leticia/Sara/Elisa/Julie/Anne/Luna/Helena/Clara/Marta/Enzo/Gabriel choice is preserved.
        if (!"Letícia".equalsIgnoreCase(v) && !"Leticia".equalsIgnoreCase(v)
                && !"Alice".equalsIgnoreCase(v)
                && !"Sara".equalsIgnoreCase(v)
                && !"Elisa".equalsIgnoreCase(v)
                && !"Julie".equalsIgnoreCase(v)
                && !"Anne".equalsIgnoreCase(v)
                && !"Luna".equalsIgnoreCase(v)
                && !"Helena".equalsIgnoreCase(v)
                && !"Clara".equalsIgnoreCase(v)
                && !"Marta".equalsIgnoreCase(v)
                && !"Enzo".equalsIgnoreCase(v)
                && !"Gabriel".equalsIgnoreCase(v)) {
            v = HsConfig.DEFAULT_VOICE;
            setVoice(ctx, v);
        }
        return v;
    }

    public static void setVoice(Context ctx, String v) {
        // commit: the system TTS service must see the new voice at once.
        get(ctx).edit().putString("voice", v).commit();
    }

    /** Percent, 0..200 (above 100 is boost), default 100. */
    public static int volume(Context ctx) {
        return Math.max(0, Math.min(200, get(ctx).getInt("volume", 100)));
    }

    public static void setVolume(Context ctx, int v) {
        get(ctx).edit().putInt("volume", Math.max(0, Math.min(200, v))).apply();
    }

    /** Percent, 50..200, default 100. */
    public static int rate(Context ctx) {
        return get(ctx).getInt("rate", 100);
    }

    public static void setRate(Context ctx, int v) {
        get(ctx).edit().putInt("rate", v).apply();
    }

    /** Percent, 50..200, default 100. */
    public static int pitch(Context ctx) {
        return get(ctx).getInt("pitch", 100);
    }

    public static void setPitch(Context ctx, int v) {
        get(ctx).edit().putInt("pitch", v).apply();
    }

    public static boolean readEmojis(Context ctx) {
        return get(ctx).getBoolean("read_emojis", true);
    }

    public static void setReadEmojis(Context ctx, boolean v) {
        get(ctx).edit().putBoolean("read_emojis", v).apply();
    }

    /** Short pauses between phrases; default on (Jardel, 2026-12-22). */
    public static boolean shortPauses(Context ctx) {
        return get(ctx).getBoolean("short_pauses", true);
    }

    public static void setShortPauses(Context ctx, boolean v) {
        get(ctx).edit().putBoolean("short_pauses", v).apply();
    }

    public static double pauseFactor(Context ctx) {
        // 3.5: pauses a further ~12% shorter than 0.40 (Jardel, 2026-12-31).
        return shortPauses(ctx) ? 0.35 : 1.0;
    }
}
