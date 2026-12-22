package com.hsvoices.app;

/** Central constants. TODO items are filled in by Jardel before release. */
public final class HsConfig {
    private HsConfig() {}

    // TODO(Jardel): seu nome de usuário do Telegram, sem o @ (ex.: "jardel123").
    // Enquanto estiver vazio, o botão do Telegram fica oculto.
    public static final String TELEGRAM_USERNAME = "";

    // TODO(Jardel): repositório GitHub das atualizações, formato "dono/repo".
    // Enquanto estiver vazio, "Verificar atualizações" avisa que ainda não
    // está configurado.
    public static final String GITHUB_REPO = "stefanmaster304-max/hs-voices";

    public static final String LANGUAGE_DIR = "Brazilian-Portuguese";
    public static final String DEFAULT_VOICE = "Larissa";
    public static final String SAMPLE_TEXT =
            "Olá, eu sou a Larissa, a voz do HS Voices. " +
            "Que alegria falar com você! Vamos conversar?";
}
