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
    /** The user's own dictionary, created and edited in the app. */
    public static final String USER_DICT_FILE = "meu-dicionario.txt";

    private DictManager() {}

    public static File userDict(Context ctx) {
        EmbeddedData.ensureExtracted(ctx);
        return new File(EmbeddedData.dictsDir(ctx), USER_DICT_FILE);
    }

    // Cache: entries() is called while preparing utterances, so the
    // file is only re-read when it actually changes on disk (battery).
    private static java.util.LinkedHashMap<String, String> cachedEntries;
    private static long cachedModified = -1;
    private static long cachedLength = -1;

    /** Entries of the user's dictionary: word -> how it should be read. */
    public static synchronized java.util.LinkedHashMap<String, String> entries(Context ctx) {
        File f = userDict(ctx);
        long modified = f.exists() ? f.lastModified() : -1;
        long length = f.exists() ? f.length() : -1;
        if (cachedEntries != null && modified == cachedModified && length == cachedLength) {
            return new java.util.LinkedHashMap<>(cachedEntries);
        }
        java.util.LinkedHashMap<String, String> map = new java.util.LinkedHashMap<>();
        if (!f.exists()) {
            cachedEntries = map; cachedModified = modified; cachedLength = length;
            return new java.util.LinkedHashMap<>(map);
        }
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
                new java.io.FileInputStream(f), StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) {
                String t = line.trim();
                int eq = t.indexOf('=');
                if (eq > 0 && eq < t.length() - 1) {
                    map.put(t.substring(0, eq).trim(), t.substring(eq + 1).trim());
                }
            }
        } catch (IOException ignored) {
        }
        cachedEntries = map; cachedModified = modified; cachedLength = length;
        return new java.util.LinkedHashMap<>(map);
    }

    private static void writeEntries(Context ctx,
            java.util.LinkedHashMap<String, String> map) throws IOException {
        File f = userDict(ctx);
        if (map.isEmpty()) {
            //noinspection ResultOfMethodCallIgnored
            f.delete();
            return;
        }
        try (OutputStreamWriter w = new OutputStreamWriter(
                new FileOutputStream(f), StandardCharsets.UTF_8)) {
            for (java.util.Map.Entry<String, String> e : map.entrySet()) {
                w.write(e.getKey() + "=" + e.getValue() + "\n");
            }
        }
    }

    /** Add or replace one entry in the user's dictionary. */
    public static void putEntry(Context ctx, String word, String pron) throws IOException {
        java.util.LinkedHashMap<String, String> map = entries(ctx);
        // Replace case-insensitively so duplicates never pile up.
        String existing = null;
        for (String k : map.keySet()) if (k.equalsIgnoreCase(word)) existing = k;
        if (existing != null && !existing.equals(word)) map.remove(existing);
        map.put(word, pron);
        writeEntries(ctx, map);
    }

    public static void removeEntry(Context ctx, String word) throws IOException {
        java.util.LinkedHashMap<String, String> map = entries(ctx);
        map.remove(word);
        writeEntries(ctx, map);
    }

    /** Export the user's dictionary as a ready .hs file. Returns count. */
    public static int exportDict(Context ctx, Uri uri) throws IOException {
        java.util.LinkedHashMap<String, String> map = entries(ctx);
        try (java.io.OutputStream out = ctx.getContentResolver().openOutputStream(uri);
             OutputStreamWriter w = new OutputStreamWriter(out, StandardCharsets.UTF_8)) {
            w.write("; Dicionário HS Voices\n");
            for (java.util.Map.Entry<String, String> e : map.entrySet()) {
                w.write(e.getKey() + "=" + e.getValue() + "\n");
            }
        }
        return map.size();
    }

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
