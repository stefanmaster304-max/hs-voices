package com.hsvoices.app;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;

/** First-launch welcome screen; reopenable from Settings > Sobre. */
public class WelcomeActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("Bem-vindo ao HS Voices");
        LinearLayout content = Ui.column(this);
        content.addView(Ui.text(this, "Bem-vindo ao HS Voices", 26));
        content.addView(Ui.text(this,
                "Um aplicativo de síntese de voz desenvolvido com a tecnologia " +
                "de vozes HTS. A voz principal é a Larissa, em português " +
                "brasileiro, leve e rápida para acompanhar você o dia inteiro, " +
                "lendo mensagens, livros e tudo o que passar pela tela.\n\n" +
                "Nas configurações você escolhe a voz padrão, ajusta volume, " +
                "velocidade e tonalidade, ouve uma amostra, liga ou desliga " +
                "a leitura de emojis, importa dicionários de pronúncia e " +
                "verifica atualizações.\n\n" +
                "Desenvolvedores: Jardel e Pablo. Cérebro principal: Ana.\n" +
                "Motor de síntese: RHVoice (código aberto).\n\n" +
                "Créditos da voz Larissa: voz aberta, derivada da " +
                "Letícia-F123, de Olga Yakovleva e Fernando H. F. Botelho, " +
                "adaptada em direção à voz Luna (treinada do " +
                "LuaNovaDataset, licença MIT). A Larissa é distribuída " +
                "sob a licença Creative Commons Atribuição-"
                + "CompartilhaIgual 4.0 (CC BY-SA 4.0): " +
                "https://creativecommons.org/licenses/by-sa/4.0/", 18));

        if (!HsConfig.TELEGRAM_USERNAME.isEmpty()) {
            content.addView(Ui.button(this, "Falar com o desenvolvedor no Telegram",
                    v -> startActivity(new Intent(Intent.ACTION_VIEW,
                            Uri.parse("https://t.me/" + HsConfig.TELEGRAM_USERNAME)))));
        }
        content.addView(Ui.button(this, "Concluir", v -> {
            Prefs.setWelcomeSeen(this, true);
            startActivity(new Intent(this, MainActivity.class));
            finish();
        }));
        setContentView(Ui.scroll(this, content));
    }
}
