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
                "de vozes HTS. A voz principal é a Beatriz, a nossa " +
                "segunda voz desenvolvida por nós, em português " +
                "brasileiro, e a Letícia, o Rafael, o Fábio, o John e a " +
                "Julie, a nossa mais nova voz desenvolvida por nós, " +
                "também " +
                "estão " +
                "incluídas como vozes adicionais selecionáveis nas " +
                "configurações, leves e rápidas " +
                "para acompanhar você o dia inteiro, " +
                "lendo mensagens, livros e tudo o que passar pela tela.\n\n" +
                "Nas configurações você escolhe a voz padrão, ajusta volume, " +
                "velocidade e tonalidade, ouve uma amostra, liga ou desliga " +
                "a leitura de emojis, importa dicionários de pronúncia e " +
                "verifica atualizações.\n\n" +
                "Desenvolvedores: Jardel e Pablo. Cérebro principal: Ana.\n" +
                "Motor de síntese: RHVoice (código aberto).\n\n" +
                "Aviso: a voz Luna foi temporariamente removida porque " +
                "estamos fazendo um retreinamento para melhorar a " +
                "estabilidade dela. Ela volta em uma próxima versão.\n\n" +
                "Créditos da voz Luna: treinada do LuaNovaDataset " +
                "(licença MIT), voz sintética em português brasileiro, " +
                "nenhuma pessoa real clonada.\n\n" +
                "Créditos da voz Letícia: Letícia-F123, de Olga " +
                "Yakovleva e Fernando H. F. Botelho, voz aberta " +
                "distribuída sob a licença Creative Commons " +
                "Atribuição-CompartilhaIgual 4.0 (CC BY-SA 4.0): " +
                "https://creativecommons.org/licenses/by-sa/4.0/\n\n" +
                "Créditos das vozes Alice, Ana e Sara: vozes novas " +
                "desenvolvidas pela equipe HS Voices, derivadas da " +
                "Letícia-F123, de Olga Yakovleva e Fernando H. F. " +
                "Botelho, distribuídas sob a licença Creative Commons " +
                "Atribuição-CompartilhaIgual 4.0 (CC BY-SA 4.0): " +
                "https://creativecommons.org/licenses/by-sa/4.0/\n\n" +
                "Créditos da voz Beatriz: treinada pela equipe HS " +
                "Voices a partir de corpus sintético gerado com a voz " +
                "Beatriz do Kokoro pt-BR (Canora), licença Apache 2.0: " +
                "https://www.apache.org/licenses/LICENSE-2.0\n\n" +
                "Créditos da voz Rafael: treinada pela equipe HS " +
                "Voices a partir de corpus sintético gerado com a voz " +
                "Rafael do Kokoro pt-BR (Canora), licença Apache 2.0: " +
                "https://www.apache.org/licenses/LICENSE-2.0\n\n" +
                "Créditos da voz John: a voz do próprio " +
                "desenvolvedor Jardel, adaptada pela equipe HS " +
                "Voices a partir da voz Rafael do Kokoro pt-BR " +
                "(Canora), licença Apache 2.0: " +
                "https://www.apache.org/licenses/LICENSE-2.0\n\n" +
                "Créditos da voz Julie: voz de uma amiga do Jardel, " +
                "treinada pela equipe HS Voices a partir da voz " +
                "dela, com autorização " +
                "dela; nenhuma gravação bruta dela é " +
                "distribuída.\n\n" +
                "Créditos da voz Fábio: treinada pela equipe HS " +
                "Voices a partir de corpus sintético gerado com a voz " +
                "Santa do Kokoro pt-BR (Canora), licença Apache 2.0: " +
                "https://www.apache.org/licenses/LICENSE-2.0", 18));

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
