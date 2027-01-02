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
                "de vozes HTS, em português brasileiro. A voz principal é a " +
                "Alice, voz nova de treinamento direto desenvolvida pela " +
                "nossa equipe, e a Letícia, a Sara, a Elisa, a Julie, a Anne, a Luna, a Helena, a Clara, a Marta, o Enzo e o Gabriel também estão " +
                "incluídas " +
                "como vozes adicionais selecionáveis nas configurações: leves e " +
                "rápidas para acompanhar você o dia inteiro, lendo " +
                "mensagens, livros e tudo o que passar pela tela.\n\n" +
                "Nas configurações você escolhe a voz padrão, ajusta volume, " +
                "velocidade e tonalidade, ouve uma amostra, liga ou desliga " +
                "a leitura de emojis, importa dicionários de pronúncia e " +
                "verifica atualizações.\n\n" +
                "Desenvolvedores: Jardel e Pablo. Cérebro principal: Ana.\n" +
                "Motor de síntese: RHVoice (código aberto).\n\n" +
                "Créditos da voz Letícia: Letícia-F123, de Olga " +
                "Yakovleva e Fernando H. F. Botelho, voz aberta " +
                "distribuída sob a licença Creative Commons " +
                "Atribuição-CompartilhaIgual 4.0 (CC BY-SA 4.0): " +
                "https://creativecommons.org/licenses/by-sa/4.0/\n\n" +
                "Créditos da voz Alice: voz nova desenvolvida pela " +
                "equipe HS Voices, de treinamento direto a partir de " +
                "corpus sintético gerado pela equipe, sem base " +
                "Letícia-F123.\n\n" +
                "Créditos da voz Sara: voz nova desenvolvida pela " +
                "equipe HS Voices, de treinamento direto a partir de " +
                "corpus sintético gerado pela equipe, sem base " +
                "Letícia-F123.\n\n" +
                "Créditos da voz Elisa: voz nova desenvolvida pela " +
                "equipe HS Voices, de treinamento direto a partir de " +
                "corpus sintético gerado pela equipe, sem base " +
                "Letícia-F123.\n\n" +
                "Créditos da voz Julie: voz de uma amiga da equipe, " +
                "que autorizou o uso, de treinamento direto a partir " +
                "do áudio original dela misturado com trechos do " +
                "clone gerado pela equipe, sem base Letícia-F123.\n\n" +
                "Créditos da voz Anne: voz nova desenvolvida pela " +
                "equipe HS Voices, de treinamento direto a partir de " +
                "corpus sintético gerado pela equipe, sem base " +
                "Letícia-F123.\n\n" +
                "Créditos da voz Luna: a primeira voz do HS Voices, de volta " +
                "com modelo novo de treinamento direto a partir do " +
                "LuaNovaDataset, de oProfM, sob a licença MIT, sem base " +
                "Letícia-F123.\n\n" +
                "Créditos da voz Helena: voz nova desenvolvida pela " +
                "equipe HS Voices, de treinamento direto a partir de " +
                "corpus sintético gerado pela equipe, sem base " +
                "Letícia-F123.\n\n" +
                "Créditos da voz Clara: voz nova desenvolvida pela " +
                "equipe HS Voices, de treinamento direto a partir de " +
                "corpus sintético gerado pela equipe, sem base " +
                "Letícia-F123.\n\n" +
                "Créditos da voz Marta: voz nova desenvolvida pela " +
                "equipe HS Voices, de treinamento direto a partir de " +
                "corpus sintético gerado pela equipe, sem base " +
                "Letícia-F123.\n\n" +
                "Créditos da voz Enzo: voz masculina nova desenvolvida " +
                "pela equipe HS Voices, de treinamento direto a partir " +
                "de corpus sintético gerado pela equipe, sem base " +
                "Letícia-F123.\n\n" +
                "Créditos da voz Gabriel: voz masculina nova " +
                "desenvolvida pela equipe HS Voices, de treinamento " +
                "direto a partir de corpus sintético gerado pela " +
                "equipe, sem base Letícia-F123.", 18));

        if (!HsConfig.TELEGRAM_USERNAME.isEmpty()) {
            content.addView(Ui.button(this, "Falar com o desenvolvedor",
                    v -> startActivity(new Intent(Intent.ACTION_VIEW,
                            Uri.parse("https://t.me/" + HsConfig.TELEGRAM_USERNAME)))));
        }
        content.addView(Ui.button(this, "Visitar nosso site",
                v -> startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse(HsConfig.SITE_URL)))));
        content.addView(Ui.button(this, "Concluir", v -> {
            Prefs.setWelcomeSeen(this, true);
            startActivity(new Intent(this, MainActivity.class));
            finish();
        }));
        setContentView(Ui.scroll(this, content));
    }
}
