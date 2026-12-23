package com.hsvoices.app;

import android.content.Context;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Text preprocessing before synthesis.
 * Emoji semantics (Jardel's alignment): ON = every emoji found in the
 * text is read (the pt-BR language data has emoji.fst, so the engine
 * speaks emoji names; text passes through untouched). OFF = all emojis
 * are ignored (stripped here, before the engine sees them).
 * Symbols: common symbols are expanded to their spoken form so labels
 * like the WhatsApp audio-speed "1×" are read in full ("1 vezes")
 * instead of just the number. There is no forced default dictionary;
 * any symbol reading can be overridden by an entry in the user's own
 * dictionary (e.g. "×=vezes" or "%=por cento").
 * URLs: a link is spelled out in full ("https dois pontos barra
 * barra dominio ponto com barra caminho"), because the frontend
 * swallows "://" and dots and, on device, everything after the
 * scheme could go unspoken (Jardel, 2026-12-22). Symbol readings
 * inside a URL still honour the user's dictionary overrides.
 * Applied in both paths: Speaker (sample) and HsVoiceService (system).
 */
public final class TextPrep {
    private TextPrep() {}

    private static final Map<Character, String> SYMBOLS = new HashMap<>();
    static {
        SYMBOLS.put('×', "vezes");
        SYMBOLS.put('✕', "vezes");
        SYMBOLS.put('+', "mais");
        SYMBOLS.put('%', "por cento");
        SYMBOLS.put('@', "arroba");
        SYMBOLS.put('#', "hashtag");
        SYMBOLS.put('=', "igual");
        SYMBOLS.put('<', "menor que");
        SYMBOLS.put('>', "maior que");
        SYMBOLS.put('*', "asterisco");
        SYMBOLS.put('&', "e");
        SYMBOLS.put('$', "dólar");
        SYMBOLS.put('€', "euro");
        SYMBOLS.put('£', "libra");
        SYMBOLS.put('°', "graus");
        SYMBOLS.put('§', "parágrafo");
        SYMBOLS.put('©', "direitos autorais");
        SYMBOLS.put('®', "marca registrada");
        SYMBOLS.put('•', "ponto");
        SYMBOLS.put('→', "seta para a direita");
        SYMBOLS.put('←', "seta para a esquerda");
        SYMBOLS.put('↑', "seta para cima");
        SYMBOLS.put('↓', "seta para baixo");
        SYMBOLS.put('✓', "confirmado");
        SYMBOLS.put('✔', "confirmado");
        SYMBOLS.put('★', "estrela");
        SYMBOLS.put('♥', "coração");
        SYMBOLS.put('♪', "nota musical");
        SYMBOLS.put('~', "til");
        SYMBOLS.put('^', "circunflexo");
        SYMBOLS.put('|', "barra vertical");
        SYMBOLS.put('\\', "barra invertida");
    }

    // Foreign/tech words whose final letter the frontend nearly
    // swallows (Jardel: "feed" lost its final sound). Respelled so
    // the last syllable is heard; a user dictionary entry for the
    // same word always wins.
    private static final Map<String, String> PRONUNCIATIONS = new HashMap<>();
    static {
        PRONUNCIATIONS.put("feed", "fídi");
        PRONUNCIATIONS.put("headset", "rédseti");
        PRONUNCIATIONS.put("notebook", "noutibúqui");
        PRONUNCIATIONS.put("download", "dáuloudi");
        PRONUNCIATIONS.put("upload", "aploudi");
        PRONUNCIATIONS.put("bluetooth", "blutufi");
        PRONUNCIATIONS.put("smartphone", "esmartifouni");
        PRONUNCIATIONS.put("internet", "internéti");
        PRONUNCIATIONS.put("site", "saiti");
        PRONUNCIATIONS.put("link", "linqui");
        PRONUNCIATIONS.put("mouse", "máusi");
        PRONUNCIATIONS.put("touch", "tátchi");
        PRONUNCIATIONS.put("chat", "tchéti");
        PRONUNCIATIONS.put("check", "tchéqui");
        PRONUNCIATIONS.put("backup", "béquipi");
        PRONUNCIATIONS.put("setup", "sétapi");
        PRONUNCIATIONS.put("login", "lógui");
        PRONUNCIATIONS.put("podcast", "pódicasti");
        PRONUNCIATIONS.put("streaming", "estrímingui");
        PRONUNCIATIONS.put("software", "sóftuer");
        PRONUNCIATIONS.put("hardware", "rárduer");
        PRONUNCIATIONS.put("update", "apdeiti");
        PRONUNCIATIONS.put("feedback", "fidibéqui");
        PRONUNCIATIONS.put("wifi", "uaifai");
        PRONUNCIATIONS.put("wi-fi", "uaifai");
    }
    private static final Pattern PRON_WORD = Pattern.compile(
            "(?i)(?<![\\w\u00c0-\u00ff])(" + String.join("|", PRONUNCIATIONS.keySet())
            + ")(?![\\w\u00c0-\u00ff])");

    static String expandPronunciations(Context ctx, String text) {
        Matcher m = PRON_WORD.matcher(text);
        if (!m.find()) return text;
        Map<String, String> user = DictManager.entries(ctx);
        StringBuffer out = new StringBuffer();
        do {
            String word = m.group(1).toLowerCase(java.util.Locale.ROOT);
            String userPron = user.get(word);
            m.appendReplacement(out, Matcher.quoteReplacement(
                    userPron != null ? userPron : PRONUNCIATIONS.get(word)));
        } while (m.find());
        m.appendTail(out);
        return out.toString();
    }

    private static final Pattern URL = Pattern.compile(
            "(?i)\\b(?:https?|ftp)://[^\\s<>\"']+|\\bwww\\.[^\\s<>\"']+");

    public static String prepare(Context ctx, String text) {
        if (text == null) return "";
        String out = expandPronunciations(ctx, expandSymbols(ctx, expandUrls(ctx, text)));
        if (Prefs.readEmojis(ctx)) return out;
        return stripEmojis(out);
    }

    static String expandUrls(Context ctx, String text) {
        Matcher m = URL.matcher(text);
        if (!m.find()) return text;
        Map<String, String> user = DictManager.entries(ctx);
        StringBuilder out = new StringBuilder(text.length() + 32);
        int pos = 0;
        do {
            String url = m.group();
            // Sentence punctuation stuck to the end is not part of
            // the link; keep it outside the expansion.
            int end = url.length();
            while (end > 0 && ".,;:!?)]}\u201d\u2019".indexOf(url.charAt(end - 1)) >= 0) end--;
            String tail = url.substring(end);
            url = url.substring(0, end);
            out.append(text, pos, m.start());
            out.append(' ');
            for (int i = 0; i < url.length(); i++) {
                char c = url.charAt(i);
                if (Character.isLetterOrDigit(c)) {
                    out.append(c);
                } else {
                    String spoken = spokenChar(user, c);
                    if (spoken != null) out.append(' ').append(spoken).append(' ');
                    else out.append(' ');
                }
            }
            out.append(' ').append(tail);
            pos = m.end();
        } while (m.find());
        out.append(text, pos, text.length());
        return out.toString().replaceAll(" {2,}", " ").trim();
    }

    private static String spokenChar(Map<String, String> user, char c) {
        String override = user.get(String.valueOf(c));
        if (override != null) return override;
        switch (c) {
            case ':': return "dois pontos";
            case '/': return "barra";
            case '.': return "ponto";
            case '-': return "hífen";
            case '_': return "sublinhado";
            case '?': return "interrogação";
            case '#': return "hashtag";
            case '@': return "arroba";
            case '%': return "por cento";
            case '=': return "igual";
            case '&': return "e";
            case '+': return "mais";
            case '~': return "til";
            default: return SYMBOLS.get(c);
        }
    }

    static String expandSymbols(Context ctx, String text) {
        boolean any = false;
        for (int i = 0; i < text.length(); i++) {
            if (SYMBOLS.containsKey(text.charAt(i))) { any = true; break; }
        }
        if (!any) return text;
        Map<String, String> user = DictManager.entries(ctx);
        StringBuilder out = new StringBuilder(text.length() + 16);
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            String spoken = SYMBOLS.get(c);
            if (spoken == null) {
                out.append(c);
            } else {
                String override = user.get(String.valueOf(c));
                out.append(' ').append(override != null ? override : spoken).append(' ');
            }
        }
        return out.toString().replaceAll(" {2,}", " ").trim();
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
        StringBuilder clean = new StringBuilder(out.length());
        boolean lastSpace = true;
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
        return (cp >= 0x1F000 && cp <= 0x1FAFF)
                || (cp >= 0x2600 && cp <= 0x27BF)
                || cp == 0xFE0F
                || cp == 0x200D
                || cp == 0x20E3
                || cp == 0x203C || cp == 0x2049
                || cp == 0x2122 || cp == 0x2139
                || (cp >= 0x2194 && cp <= 0x21AA)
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
