package com.hsvoices.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.io.File;
import java.util.List;
import java.util.Map;

/**
 * The user's own dictionary: add, edit, remove and search entries
 * (palavra = como deve ser lida), import and export .hs files.
 * There is no shipped default dictionary (removed in 1.0.12).
 */
public class DictActivity extends Activity {
    private static final int PICK_DICT = 1;
    private static final int CREATE_DICT = 2;
    private LinearLayout content;
    private String filter = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("Meu dicionário");
        content = Ui.column(this);
        setContentView(Ui.scroll(this, content));
        rebuild();
    }

    private void rebuild() {
        content.removeAllViews();
        content.addView(Ui.text(this, "Meu dicionário", 26));
        content.addView(Ui.text(this,
                "Aqui você cria o seu dicionário: cada entrada diz como uma " +
                "palavra deve ser lida. Por exemplo, a palavra WhatsApp lida " +
                "como uátisape. Também dá para mudar a leitura de símbolos, " +
                "por exemplo o símbolo de multiplicação lido como vezes.", 18));

        EditText search = new EditText(this);
        search.setHint("Buscar no meu dicionário");
        search.setContentDescription("Buscar no meu dicionário");
        search.setMinHeight(Ui.dp(this, 56));
        search.setText(filter);
        search.setSelection(filter.length());
        content.addView(search);

        content.addView(Ui.button(this, "Adicionar palavra", v -> editEntry(null, null)));
        content.addView(Ui.button(this, "Importar dicionário ponto hs", v -> pick()));
        content.addView(Ui.button(this, "Exportar meu dicionário ponto hs", v -> exportPick()));

        Map<String, String> entries = DictManager.entries(this);
        if (entries.isEmpty()) {
            content.addView(Ui.text(this,
                    "Seu dicionário está vazio. Toque em Adicionar palavra " +
                    "para criar a primeira entrada.", 18));
        }
        String f = filter.trim().toLowerCase();
        for (Map.Entry<String, String> e : entries.entrySet()) {
            if (!f.isEmpty() && !e.getKey().toLowerCase().contains(f)
                    && !e.getValue().toLowerCase().contains(f)) continue;
            String label = e.getKey() + ", lido como " + e.getValue();
            content.addView(Ui.button(this, label,
                    v -> entryOptions(e.getKey(), e.getValue())));
        }

        content.addView(Ui.text(this, "Dicionários importados", 22));
        List<File> dicts = DictManager.list(this);
        boolean anyImported = false;
        for (File dict : dicts) {
            if (dict.getName().equals(DictManager.USER_DICT_FILE)) continue;
            anyImported = true;
            String label = "Dicionário " + displayHsName(dict);
            content.addView(Ui.button(this, label, v -> confirmDelete(dict)));
        }
        if (!anyImported) {
            content.addView(Ui.text(this, "Nenhum dicionário importado.", 18));
        }

        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {}
            @Override public void afterTextChanged(Editable s) {
                String now = s.toString();
                if (!now.equals(filter)) {
                    filter = now;
                    // Rebuild keeping focus in the search field.
                    rebuild();
                    content.getChildAt(2).requestFocus();
                }
            }
        });
    }

    private void entryOptions(String word, String pron) {
        new AlertDialog.Builder(this)
                .setTitle(word + ", lido como " + pron)
                .setItems(new CharSequence[]{"Editar", "Remover"}, (d, which) -> {
                    if (which == 0) editEntry(word, pron);
                    else confirmRemove(word);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void editEntry(String word, String pron) {
        LinearLayout box = Ui.column(this);
        EditText wordField = new EditText(this);
        wordField.setHint("Palavra ou símbolo");
        wordField.setContentDescription("Palavra ou símbolo");
        if (word != null) wordField.setText(word);
        EditText pronField = new EditText(this);
        pronField.setHint("Como deve ser lida");
        pronField.setContentDescription("Como deve ser lida");
        if (pron != null) pronField.setText(pron);
        box.addView(wordField);
        box.addView(pronField);
        new AlertDialog.Builder(this)
                .setTitle(word == null ? "Adicionar palavra" : "Editar palavra")
                .setView(box)
                .setPositiveButton("Salvar", (d, w) -> {
                    String newWord = wordField.getText().toString().trim();
                    String newPron = pronField.getText().toString().trim();
                    if (newWord.isEmpty() || newPron.isEmpty()) {
                        toast("Preencha a palavra e como ela deve ser lida.");
                        return;
                    }
                    new Thread(() -> {
                        try {
                            if (word != null && !word.equals(newWord)) {
                                DictManager.removeEntry(this, word);
                            }
                            DictManager.putEntry(this, newWord, newPron);
                            reinit();
                            runOnUiThread(() -> {
                                toast("Entrada salva: " + newWord +
                                        ", lido como " + newPron + ".");
                                rebuild();
                            });
                        } catch (Exception e) {
                            runOnUiThread(() -> toast("Não foi possível salvar."));
                        }
                    }, "hs-dict-save").start();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void confirmRemove(String word) {
        new AlertDialog.Builder(this)
                .setTitle("Remover entrada")
                .setMessage("Remover " + word + " do seu dicionário?")
                .setPositiveButton("Remover", (d, w) -> new Thread(() -> {
                    try {
                        DictManager.removeEntry(this, word);
                        reinit();
                        runOnUiThread(() -> {
                            toast("Entrada removida: " + word + ".");
                            rebuild();
                        });
                    } catch (Exception e) {
                        runOnUiThread(() -> toast("Não foi possível remover."));
                    }
                }, "hs-dict-remove").start())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void reinit() {
        Speaker.invalidate();
        sendBroadcast(new Intent(HsVoiceService.ACTION_REINIT)
                .setPackage(getPackageName()));
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
    }

    private void pick() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        startActivityForResult(intent, PICK_DICT);
    }

    private void exportPick() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TITLE, "meu-dicionario.hs");
        startActivityForResult(intent, CREATE_DICT);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null) return;
        Uri uri = data.getData();
        if (uri == null) return;
        if (requestCode == PICK_DICT) {
            String name = displayName(uri);
            new Thread(() -> {
                try {
                    int entries = DictManager.importDict(this, uri, name);
                    reinit();
                    runOnUiThread(() -> {
                        toast("Dicionário importado com " + entries + " entradas.");
                        rebuild();
                    });
                } catch (Exception e) {
                    runOnUiThread(() -> toast("Não foi possível importar: " +
                            e.getMessage()));
                }
            }, "hs-dict-import").start();
        } else if (requestCode == CREATE_DICT) {
            new Thread(() -> {
                try {
                    int entries = DictManager.exportDict(this, uri);
                    runOnUiThread(() -> toast("Dicionário exportado com " +
                            entries + " entradas."));
                } catch (Exception e) {
                    runOnUiThread(() -> toast("Não foi possível exportar."));
                }
            }, "hs-dict-export").start();
        }
    }

    private void confirmDelete(File dict) {
        new AlertDialog.Builder(this)
                .setTitle("Excluir dicionário")
                .setMessage("Excluir o dicionário " + displayHsName(dict) + "?")
                .setPositiveButton("Excluir", (d, w) -> {
                    DictManager.delete(this, dict);
                    reinit();
                    rebuild();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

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
