package com.hsvoices.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.io.File;
import java.util.List;

/**
 * Voice dictionaries submenu: list installed dictionaries, import
 * .hs files only (palavra=pronúncia per line), delete imported ones.
 */
public class DictActivity extends Activity {
    private static final int PICK_DICT = 1;
    private LinearLayout content;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("Dicionários de voz");
        content = Ui.column(this);
        setContentView(Ui.scroll(this, content));
        rebuild();
    }

    private void rebuild() {
        content.removeAllViews();
        content.addView(Ui.text(this, "Dicionários de voz", 26));
        content.addView(Ui.text(this,
                "Um dicionário corrige a pronúncia de palavras específicas. " +
                "Formato: uma entrada por linha, palavra igual pronúncia, " +
                "por exemplo WhatsApp igual uátisape. O único formato " +
                "aceito é o ponto hs.", 18));
        content.addView(Ui.button(this, "Importar dicionário", v -> pick()));
        List<File> dicts = DictManager.list(this);
        if (dicts.isEmpty()) {
            content.addView(Ui.text(this, "Nenhum dicionário instalado.", 18));
        }
        for (File dict : dicts) {
            String label = "Dicionário " + displayHsName(dict);
            content.addView(Ui.button(this, label, v -> confirmDelete(dict)));
        }
    }

    private void pick() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        startActivityForResult(intent, PICK_DICT);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != PICK_DICT || resultCode != RESULT_OK || data == null) return;
        Uri uri = data.getData();
        if (uri == null) return;
        String name = displayName(uri);
        new Thread(() -> {
            try {
                int entries = DictManager.importDict(this, uri, name);
                Speaker.invalidate();
                Speaker.invalidate();
                    sendBroadcast(new Intent(HsVoiceService.ACTION_REINIT)
                        .setPackage(getPackageName()));
                runOnUiThread(() -> {
                    Toast.makeText(this, "Dicionário importado com " + entries +
                            " entradas.", Toast.LENGTH_LONG).show();
                    rebuild();
                });
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(this,
                        "Não foi possível importar: " + e.getMessage(),
                        Toast.LENGTH_LONG).show());
            }
        }, "hs-dict-import").start();
    }

    private void confirmDelete(File dict) {
        new AlertDialog.Builder(this)
                .setTitle("Excluir dicionário")
                .setMessage("Excluir o dicionário " + displayHsName(dict) + "?")
                .setPositiveButton("Excluir", (d, w) -> {
                    DictManager.delete(this, dict);
                    sendBroadcast(new Intent(HsVoiceService.ACTION_REINIT)
                            .setPackage(getPackageName()));
                    rebuild();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    /** Internal storage is .txt (engine scan); users see the .hs name. */
    private static String displayHsName(File dict) {
        String name = dict.getName();
        return name.endsWith(".txt")
                ? name.substring(0, name.length() - 4) + ".hs" : name;
    }

    private String displayName(Uri uri) {
        try (Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (idx >= 0) return cursor.getString(idx);
            }
        } catch (Exception ignored) {
        }
        return "dicionario.hs";
    }
}
