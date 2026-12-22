package com.hsvoices.app;

import android.content.Context;
import android.content.res.AssetManager;
import android.util.Log;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Language and voice data embedded in assets, extracted to filesDir on
 * first launch. Layout after extraction:
 *   filesDir/data/languages/Brazilian-Portuguese/...
 *   filesDir/data/voices/luna/voice.info, voice.params, 24000/...
 *   filesDir/config/dicts/Brazilian-Portuguese/*.txt   (user dictionaries, .hs format)
 * Future voices: add assets/voices/<id>/ and they appear in the voice list.
 */
public final class EmbeddedData {
    private static final String TAG = "HSVoicesData";
    private static final String MARKER = ".extracted-v10";
    private static volatile boolean extracted = false;
    private static volatile List<VoiceEntry> voicesCache;
    private static volatile List<String> resourcePathsCache;

    private EmbeddedData() {}

    public static File dataDir(Context ctx) {
        return new File(ctx.getFilesDir(), "data");
    }

    public static File configDir(Context ctx) {
        return new File(ctx.getFilesDir(), "config");
    }

    public static File dictsDir(Context ctx) {
        return new File(new File(configDir(ctx), "dicts"), HsConfig.LANGUAGE_DIR);
    }

    /** Extract assets if needed. Safe to call repeatedly; cheap after first. */
    public static synchronized void ensureExtracted(Context ctx) {
        if (extracted) return; // fast path: no file stats per utterance
        File root = dataDir(ctx);
        File marker = new File(root, MARKER);
        boolean markerFresh = !marker.exists();
        try {
            if (markerFresh) {
                // Larissa replaced by Luna again (2026-12-22): drop old
                // extractions so no ghost Larissa/Luana voice stays listed.
                deleteTree(new File(new File(root, "voices"), "luana"));
                deleteTree(new File(new File(root, "voices"), "larissa"));
                deleteTree(new File(new File(root, "voices"), "luna"));
                deleteTree(new File(new File(root, "voices"), "leticia"));
                extractTree(ctx.getAssets(), "languages", new File(root, "languages"));
                extractTree(ctx.getAssets(), "voices", new File(root, "voices"));
                if (!root.exists()) root.mkdirs();
                new FileOutputStream(marker).close();
            }
            // Default dictionary: install once; on update append only entries
            // whose word is missing, never overwrite user edits or user dicts.
            File dicts = dictsDir(ctx);
            if (!dicts.exists()) dicts.mkdirs();
            File def = new File(dicts, "hs-padrao.txt");
            if (!def.exists()) {
                try (InputStream in = ctx.getAssets().open("dicts/hs-padrao.hs");
                     OutputStream out = new FileOutputStream(def)) {
                    copy(in, out);
                }
            } else if (markerFresh) {
                // Update default entries to shipped values (fixes wrong
                // pronunciations, e.g. Muse), append new ones, and keep
                // any extra lines the user added to the default dictionary.
                java.util.Map<String, String> shipped = new java.util.LinkedHashMap<>();
                try (BufferedReader r = new BufferedReader(new InputStreamReader(
                        ctx.getAssets().open("dicts/hs-padrao.hs"), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = r.readLine()) != null) {
                        int eq = line.indexOf('=');
                        if (eq > 0) shipped.put(line.substring(0, eq).trim().toLowerCase(), line);
                    }
                }
                StringBuilder merged = new StringBuilder();
                java.util.Set<String> seen = new java.util.HashSet<>();
                try (BufferedReader r = new BufferedReader(new InputStreamReader(
                        new java.io.FileInputStream(def), StandardCharsets.UTF_8))) {
                    String line;
                    while ((line = r.readLine()) != null) {
                        int eq = line.indexOf('=');
                        String key = eq > 0 ? line.substring(0, eq).trim().toLowerCase() : null;
                        // Entries removed from the shipped dictionary in
                        // 1.0.8: drop the old shipped line on the device too
                        // (king=quínge sounded wrong; Larissa left the app),
                        // but keep a different line the user wrote.
                        if (("king".equals(key) && line.trim().equalsIgnoreCase("king=quínge"))
                                || ("larissa".equals(key) && line.trim().equalsIgnoreCase("Larissa=larissa"))) {
                            continue;
                        } else if (key != null && shipped.containsKey(key)) {
                            if (seen.add(key)) merged.append(shipped.get(key)).append('\n');
                        } else {
                            merged.append(line).append('\n');
                        }
                    }
                }
                for (java.util.Map.Entry<String, String> e : shipped.entrySet()) {
                    if (!seen.contains(e.getKey())) merged.append(e.getValue()).append('\n');
                }
                try (OutputStream out = new FileOutputStream(def)) {
                    out.write(merged.toString().getBytes(StandardCharsets.UTF_8));
                }
            }
            extracted = true;
        } catch (IOException e) {
            Log.e(TAG, "Failed to extract embedded data", e);
        }
    }

    /** Resource paths handed to TTSEngine: language dir + each voice dir. */
    public static List<String> resourcePaths(Context ctx) {
        List<String> cached = resourcePathsCache;
        if (cached != null) return cached;
        ensureExtracted(ctx);
        List<String> paths = new ArrayList<>();
        File lang = new File(new File(dataDir(ctx), "languages"), HsConfig.LANGUAGE_DIR);
        if (lang.isDirectory()) paths.add(lang.getAbsolutePath());
        for (VoiceEntry v : voices(ctx)) paths.add(v.dir.getAbsolutePath());
        resourcePathsCache = Collections.unmodifiableList(paths);
        return resourcePathsCache;
    }

    public static final class VoiceEntry {
        public final String id;    // folder name, e.g. "luna"
        public final String name;  // display/engine name from voice.info
        public final File dir;

        VoiceEntry(String id, String name, File dir) {
            this.id = id;
            this.name = name;
            this.dir = dir;
        }
    }

    /** Voices found in the embedded voices folder (future-proof list). */
    public static List<VoiceEntry> voices(Context ctx) {
        List<VoiceEntry> cached = voicesCache;
        if (cached != null) return cached;
        ensureExtracted(ctx);
        List<VoiceEntry> result = new ArrayList<>();
        File voicesDir = new File(dataDir(ctx), "voices");
        File[] children = voicesDir.listFiles();
        if (children != null) {
            for (File child : children) {
                if (!child.isDirectory()) continue;
                String name = readVoiceName(new File(child, "voice.info"));
                if (name == null) name = child.getName();
                result.add(new VoiceEntry(child.getName(), name, child));
            }
        }
        Collections.sort(result, (a, b) -> a.name.compareToIgnoreCase(b.name));
        voicesCache = Collections.unmodifiableList(result);
        return voicesCache;
    }

    private static String readVoiceName(File info) {
        if (!info.isFile()) return null;
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
                new java.io.FileInputStream(info), StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) {
                if (line.startsWith("name=")) return line.substring(5).trim();
            }
        } catch (IOException ignored) {
        }
        return null;
    }

    private static void extractTree(AssetManager assets, String assetPath, File dest)
            throws IOException {
        String[] children = assets.list(assetPath);
        if (children == null || children.length == 0) {
            // Leaf file.
            File parent = dest.getParentFile();
            if (parent != null && !parent.exists()) parent.mkdirs();
            try (InputStream in = assets.open(assetPath);
                 OutputStream out = new FileOutputStream(dest)) {
                copy(in, out);
            }
            return;
        }
        if (!dest.exists()) dest.mkdirs();
        for (String child : children) {
            extractTree(assets, assetPath + "/" + child, new File(dest, child));
        }
    }

    private static void deleteTree(File f) {
        if (f.isDirectory()) {
            File[] children = f.listFiles();
            if (children != null) for (File c : children) deleteTree(c);
        }
        f.delete();
    }

    private static void copy(InputStream in, OutputStream out) throws IOException {
        byte[] buf = new byte[16384];
        int n;
        while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
    }
}
