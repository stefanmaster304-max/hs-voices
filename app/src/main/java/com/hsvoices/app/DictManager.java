package com.hsvoices.app;

import android.content.Context;
import android.net.Uri;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Voice dictionaries. The only accepted import format is .hs:
 * one entry per line, UTF-8:
 *   palavra=pronúncia
 * Lines starting with ';' or '#' are comments. This is exactly the
 * RHVoice userdict format, so imported .hs files are stored internally
 * as .txt in config/dicts/Brazilian-Portuguese/ (the extension the
 * engine scans for) and the engine loads them itself.
 * The engine reads dictionaries at startup, so after importing the TTS
 * service must be reinitialised (we broadcast HsVoiceService.ACTION_REINIT).
 */
public final class DictManager {
    private DictManager() {}

    public static List<File> list(Context ctx) {
        EmbeddedData.ensureExtracted(ctx);
        List<File> result = new ArrayList<>();
        File[] files = EmbeddedData.dictsDir(ctx).listFiles();
        if (files != null) {
            for (File f : files) {
                if (f.isFile() && f.getName().endsWith(".txt")) result.add(f);
            }
        }
        result.sort((a, b) -> a.getName().compareToIgnoreCase(b.getName()));
        return result;
    }

    /** Import a .hs file picked by the user. Returns entry count. */
    public static int importDict(Context ctx, Uri uri, String displayName) throws IOException {
        if (displayName == null
                || !displayName.toLowerCase(java.util.Locale.ROOT).endsWith(".hs")) {
            throw new IOException("Formato não aceito: importe um arquivo .hs.");
        }
        EmbeddedData.ensureExtracted(ctx);
        String base = sanitize(displayName);
        File dest = new File(EmbeddedData.dictsDir(ctx), base + ".txt");
        int entries = 0;
        try (InputStream in = ctx.getContentResolver().openInputStream(uri);
             BufferedReader r = new BufferedReader(
                     new InputStreamReader(in, StandardCharsets.UTF_8));
             OutputStreamWriter w = new OutputStreamWriter(
                     new FileOutputStream(dest), StandardCharsets.UTF_8)) {
            String line;
            while ((line = r.readLine()) != null) {
                String t = line.trim();
                if (t.isEmpty() || t.startsWith(";") || t.startsWith("#")) continue;
                int eq = t.indexOf('=');
                if (eq <= 0 || eq == t.length() - 1) continue;
                String word = t.substring(0, eq).trim();
                String pron = t.substring(eq + 1).trim();
                if (word.isEmpty() || pron.isEmpty()) continue;
                w.write(word + "=" + pron + "\n");
                entries++;
            }
        }
        if (entries == 0) {
            //noinspection ResultOfMethodCallIgnored
            dest.delete();
            throw new IOException("Nenhuma entrada válida (formato palavra=pronúncia).");
        }
        return entries;
    }

    public static boolean delete(Context ctx, File dict) {
        return dict.delete();
    }

    private static String sanitize(String name) {
        if (name == null) name = "dicionario";
        int dot = name.lastIndexOf('.');
        if (dot > 0) name = name.substring(0, dot);
        name = name.replaceAll("[^A-Za-z0-9._-]", "_");
        if (name.isEmpty()) name = "dicionario";
        return name;
    }
}
