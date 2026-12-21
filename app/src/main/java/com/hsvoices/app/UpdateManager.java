package com.hsvoices.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.ProgressDialog;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Self-update from GitHub Releases of HsConfig.GITHUB_REPO ("dono/repo").
 * Latest release tag (e.g. v0.2.0) is compared with the installed
 * versionName; the first .apk asset is downloaded with a progress popup
 * and handed to the system installer (unknown-sources permission is
 * requested when Android requires it).
 */
public final class UpdateManager {
    private UpdateManager() {}

    public static void check(Activity activity) {
        if (HsConfig.GITHUB_REPO.isEmpty()) {
            Toast.makeText(activity,
                    "Atualizações ainda não configuradas.", Toast.LENGTH_LONG).show();
            return;
        }
        Toast.makeText(activity, "Verificando atualizações...", Toast.LENGTH_SHORT).show();
        new Thread(() -> {
            try {
                JSONObject release = fetchLatestRelease();
                String tag = release.optString("tag_name", "");
                String latest = tag.startsWith("v") ? tag.substring(1) : tag;
                String current = currentVersion(activity);
                String apkUrl = findApkUrl(release);
                activity.runOnUiThread(() -> {
                    if (apkUrl == null || !isNewer(latest, current)) {
                        Toast.makeText(activity,
                                "Você já tem a versão mais recente (" + current + ").",
                                Toast.LENGTH_LONG).show();
                    } else {
                        new AlertDialog.Builder(activity)
                                .setTitle("Atualização disponível")
                                .setMessage("Nova versão " + latest +
                                        " do HS Voices. Baixar agora?")
                                .setPositiveButton("Baixar agora",
                                        (d, w) -> download(activity, apkUrl))
                                .setNegativeButton("Cancelar", null)
                                .show();
                    }
                });
            } catch (Exception e) {
                activity.runOnUiThread(() -> Toast.makeText(activity,
                        "Não foi possível verificar atualizações. " +
                                "Confira sua conexão com a internet.",
                        Toast.LENGTH_LONG).show());
            }
        }, "hs-update-check").start();
    }

    private static JSONObject fetchLatestRelease() throws Exception {
        URL url = new URL("https://api.github.com/repos/" + HsConfig.GITHUB_REPO
                + "/releases/latest");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestProperty("Accept", "application/vnd.github+json");
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(15000);
        try (BufferedReader r = new BufferedReader(new InputStreamReader(
                conn.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = r.readLine()) != null) sb.append(line);
            return new JSONObject(sb.toString());
        } finally {
            conn.disconnect();
        }
    }

    private static String findApkUrl(JSONObject release) throws Exception {
        JSONArray assets = release.optJSONArray("assets");
        if (assets == null) return null;
        for (int i = 0; i < assets.length(); i++) {
            JSONObject asset = assets.getJSONObject(i);
            String name = asset.optString("name", "");
            if (name.toLowerCase().endsWith(".apk")) {
                return asset.optString("browser_download_url", null);
            }
        }
        return null;
    }

    private static String currentVersion(Activity activity) {
        try {
            PackageInfo info = activity.getPackageManager()
                    .getPackageInfo(activity.getPackageName(), 0);
            return info.versionName == null ? "0" : info.versionName;
        } catch (Exception e) {
            return "0";
        }
    }

    static boolean isNewer(String latest, String current) {
        String[] a = latest.split("\\.");
        String[] b = current.split("\\.");
        int len = Math.max(a.length, b.length);
        for (int i = 0; i < len; i++) {
            int av = i < a.length ? parse(a[i]) : 0;
            int bv = i < b.length ? parse(b[i]) : 0;
            if (av != bv) return av > bv;
        }
        return false;
    }

    private static int parse(String s) {
        try {
            return Integer.parseInt(s.replaceAll("[^0-9]", ""));
        } catch (Exception e) {
            return 0;
        }
    }

    private static void download(Activity activity, String apkUrl) {
        ProgressDialog progress = new ProgressDialog(activity);
        progress.setTitle("Baixando atualização");
        progress.setMessage("Baixando atualização, aguarde...");
        progress.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
        progress.setMax(100);
        progress.setCancelable(false);
        progress.show();
        new Thread(() -> {
            try {
                File dest = new File(activity.getCacheDir(), "hs-voices-update.apk");
                HttpURLConnection conn =
                        (HttpURLConnection) new URL(apkUrl).openConnection();
                conn.setConnectTimeout(15000);
                conn.setReadTimeout(30000);
                long total = conn.getContentLengthLong();
                try (InputStream in = conn.getInputStream();
                     FileOutputStream out = new FileOutputStream(dest)) {
                    byte[] buf = new byte[16384];
                    long done = 0;
                    int n;
                    while ((n = in.read(buf)) > 0) {
                        out.write(buf, 0, n);
                        done += n;
                        if (total > 0) {
                            int pct = (int) (done * 100 / total);
                            activity.runOnUiThread(() -> progress.setProgress(pct));
                        }
                    }
                } finally {
                    conn.disconnect();
                }
                activity.runOnUiThread(() -> {
                    progress.dismiss();
                    install(activity, dest);
                });
            } catch (Exception e) {
                activity.runOnUiThread(() -> {
                    progress.dismiss();
                    Toast.makeText(activity, "Falha ao baixar a atualização.",
                            Toast.LENGTH_LONG).show();
                });
            }
        }, "hs-update-download").start();
    }

    private static void install(Activity activity, File apk) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                && !activity.getPackageManager().canRequestPackageInstalls()) {
            Toast.makeText(activity,
                    "Permita instalar aplicativos do HS Voices e toque em " +
                            "Verificar atualizações de novo.",
                    Toast.LENGTH_LONG).show();
            Intent intent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                    Uri.parse("package:" + activity.getPackageName()));
            activity.startActivity(intent);
            return;
        }
        Uri uri = FileProvider.getUriForFile(activity,
                activity.getPackageName() + ".fileprovider", apk);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, "application/vnd.android.package-archive");
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                | Intent.FLAG_ACTIVITY_NEW_TASK);
        activity.startActivity(intent);
    }
}
