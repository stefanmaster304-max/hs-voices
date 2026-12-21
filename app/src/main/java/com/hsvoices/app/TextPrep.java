package com.hsvoices.app;

import android.content.Context;

/**
 * Text preprocessing before synthesis.
 * Emoji semantics (Jardel's alignment): ON = every emoji found in the
 * text is read (the pt-BR language data has emoji.fst, so the engine
 * speaks emoji names; text passes through untouched). OFF = all emojis
 * are ignored (stripped here, before the engine sees them). Applied in
 * both paths: Speaker (in-app sample) and HsVoiceService (system TTS).
 */
public final class TextPrep {
    private TextPrep() {}

    public static String prepare(Context ctx, String text) {
        if (text == null) return "";
        if (Prefs.readEmojis(ctx)) return text;
        return stripEmojis(text);
    }

    static String stripEmojis(String text) {
        StringBuilder out = new StringBuilder(text.length());
        int i = 0;
        while (i < text.length()) {
            int cp = text.codePointAt(i);
            i += Character.charCount(cp);
            if (isEmoji(cp)) {
                out.append(' ');
            } else {
                out.appendCodePoint(cp);
            }
        }
        // Collapse runs of spaces without compiling a regex per utterance.
        StringBuilder clean = new StringBuilder(out.length());
        boolean lastSpace = true; // also trims leading spaces
        for (int j = 0; j < out.length(); j++) {
            char c = out.charAt(j);
            if (c == ' ') {
                if (!lastSpace) clean.append(c);
                lastSpace = true;
            } else {
                clean.append(c);
                lastSpace = false;
            }
        }
        int len = clean.length();
        if (len > 0 && clean.charAt(len - 1) == ' ') clean.setLength(len - 1);
        return clean.toString();
    }

    private static boolean isEmoji(int cp) {
        return (cp >= 0x1F000 && cp <= 0x1FAFF)   // pictographs, emoticons, flags, skin tones
                || (cp >= 0x2600 && cp <= 0x27BF) // misc symbols & dingbats
                || cp == 0xFE0F                    // variation selector
                || cp == 0x200D                    // zero-width joiner
                || cp == 0x20E3                    // combining keycap
                || cp == 0x203C || cp == 0x2049    // double exclamation / question
                || cp == 0x2122 || cp == 0x2139    // trade mark / information
                || (cp >= 0x2194 && cp <= 0x21AA)  // arrows
                || cp == 0x231A || cp == 0x231B || cp == 0x2328 || cp == 0x2388
                || cp == 0x23CF || (cp >= 0x23E9 && cp <= 0x23F3)
                || (cp >= 0x23F8 && cp <= 0x23FA) || cp == 0x24C2
                || (cp >= 0x25AA && cp <= 0x25AB) || cp == 0x25B6 || cp == 0x25C0
                || (cp >= 0x25FB && cp <= 0x25FE)
                || cp == 0x2934 || cp == 0x2935
                || (cp >= 0x2B05 && cp <= 0x2B07)
                || (cp >= 0x2B1B && cp <= 0x2B1C)
                || cp == 0x2B50 || cp == 0x2B55
                || cp == 0x3030 || cp == 0x303D
                || cp == 0x3297 || cp == 0x3299;
    }
}
