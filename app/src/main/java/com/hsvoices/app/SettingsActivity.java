package com.hsvoices.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Switch;

import java.util.List;

/**
 * Settings: default voice, volume/rate/pitch (independent of the screen
 * reader), voice sample, emoji reading, dictionaries, updates, about.
 */
public class SettingsActivity extends Activity {
    private Button voiceButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("Configurações");
        LinearLayout content = Ui.column(this);
        content.addView(Ui.text(this, "Configurações", 26));

        voiceButton = Ui.button(this, voiceLabel(), v -> chooseVoice());
        content.addView(voiceButton);

        Ui.slider(this, content, "Volume da fala", 0, 200, Prefs.volume(this), "%",
                v -> Prefs.setVolume(this, v));
        Ui.slider(this, content, "Velocidade da voz", 50, 200, Prefs.rate(this), "%",
                v -> Prefs.setRate(this, v));
        Ui.slider(this, content, "Tonalidade da voz", 50, 200, Prefs.pitch(this), "%",
                v -> Prefs.setPitch(this, v));

        content.addView(Ui.button(this, "Reproduzir amostra de voz",
                v -> Speaker.speak(this, HsConfig.SAMPLE_TEXT)));

        Switch emoji = new Switch(this);
        emoji.setText("Leitura de emojis");
        emoji.setContentDescription("Leitura de emojis");
        emoji.setTextSize(18);
        emoji.setMinHeight(Ui.dp(this, 56));
        emoji.setChecked(Prefs.readEmojis(this));
        emoji.setOnCheckedChangeListener((button, checked) -> {
            Prefs.setReadEmojis(this, checked);
            button.announceForAccessibility(
                    "Leitura de emojis " + (checked ? "ligada" : "desligada"));
        });
        content.addView(emoji);

        Switch pauses = new Switch(this);
        pauses.setText("Pausas curtas");
        pauses.setContentDescription("Pausas curtas entre as frases");
        pauses.setTextSize(18);
        pauses.setMinHeight(Ui.dp(this, 56));
        pauses.setChecked(Prefs.shortPauses(this));
        pauses.setOnCheckedChangeListener((button, checked) -> {
            Prefs.setShortPauses(this, checked);
            button.announceForAccessibility(
                    "Pausas curtas " + (checked ? "ligadas" : "desligadas"));
        });
        content.addView(pauses);

        content.addView(Ui.button(this, "Meu dicionário",
                v -> startActivity(new Intent(this, DictActivity.class))));
        content.addView(Ui.button(this, "Verificar atualizações",
                v -> UpdateManager.check(this)));
        content.addView(Ui.button(this, "Sobre o HS Voices",
                v -> startActivity(new Intent(this, WelcomeActivity.class))));
        content.addView(Ui.button(this, "Visitar nosso site",
                v -> startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse(HsConfig.SITE_URL)))));
        content.addView(Ui.button(this, "Falar com o desenvolvedor",
                v -> chooseContact()));

        setContentView(Ui.scroll(this, content));
    }

    // Jardel, 2026-12-31: "Falar com o desenvolvedor" opens a choice
    // screen with large accessible WhatsApp and Telegram options,
    // each a direct link to his contact.
    private void chooseContact() {
        LinearLayout options = Ui.column(this);
        int pad = Ui.dp(this, 20);
        options.setPadding(pad, pad, pad, pad);
        AlertDialog[] dialog = new AlertDialog[1];
        Button whatsapp = Ui.button(this, "WhatsApp", v -> {
            dialog[0].dismiss();
            openLink("https://wa.me/" + HsConfig.WHATSAPP_NUMBER);
        });
        whatsapp.setMinHeight(Ui.dp(this, 56));
        whatsapp.setTextSize(18);
        whatsapp.setContentDescription(
                "Falar com o desenvolvedor pelo WhatsApp");
        options.addView(whatsapp);
        Button telegram = Ui.button(this, "Telegram", v -> {
            dialog[0].dismiss();
            openLink("https://t.me/" + HsConfig.TELEGRAM_USERNAME);
        });
        telegram.setMinHeight(Ui.dp(this, 56));
        telegram.setTextSize(18);
        telegram.setContentDescription(
                "Falar com o desenvolvedor pelo Telegram");
        options.addView(telegram);
        dialog[0] = new AlertDialog.Builder(this)
                .setTitle("Escolha por onde deseja mandar mensagem")
                .setView(options)
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void openLink(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Throwable t) {
            // No browser/app to handle the link: never crash.
        }
    }

    private String voiceLabel() {
        return "Voz padrão: " + Prefs.voice(this);
    }

    private void chooseVoice() {
        List<EmbeddedData.VoiceEntry> voices = EmbeddedData.voices(this);
        String[] names = new String[voices.size()];
        int checked = 0;
        for (int i = 0; i < voices.size(); i++) {
            names[i] = voices.get(i).name;
            if (names[i].equalsIgnoreCase(Prefs.voice(this))) checked = i;
        }
        new AlertDialog.Builder(this)
                .setTitle("Selecione a voz padrão")
                .setSingleChoiceItems(names, checked, (dialog, which) -> {
                    Prefs.setVoice(this, names[which]);
                    // Instant switch (Jardel, 2026-12-22): drop the
                    // warm sample engine, force the system service to
                    // reload + pre-warm with the new voice, and speak
                    // the confirmation in the newly selected voice.
                    Speaker.invalidate();
                    sendBroadcast(new Intent(HsVoiceService.ACTION_REINIT)
                            .setPackage(getPackageName()));
                    Speaker.speak(this, "Voz selecionada: " + names[which]);
                    voiceButton.setText(voiceLabel());
                    voiceButton.setContentDescription(voiceLabel());
                    voiceButton.announceForAccessibility(
                            "Voz padrão selecionada: " + names[which]);
                    dialog.dismiss();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    protected void onPause() {
        super.onPause();
        Speaker.stop();
    }
}
