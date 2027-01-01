package com.hsvoices.app;

/** Central constants. TODO items are filled in by Jardel before release. */
public final class HsConfig {
    private HsConfig() {}

    // Telegram do desenvolvedor, sem o @.
    public static final String TELEGRAM_USERNAME = "Jardel_gamer";

    // WhatsApp do desenvolvedor, com código do país, só dígitos.
    public static final String WHATSAPP_NUMBER = "5577921701832";

    // Site Projetos HS.
    public static final String SITE_URL =
            "https://stefanmaster304-max.github.io/projetos-hs/";

    // TODO(Jardel): repositório GitHub das atualizações, formato "dono/repo".
    // Enquanto estiver vazio, "Verificar atualizações" avisa que ainda não
    // está configurado.
    public static final String GITHUB_REPO = "stefanmaster304-max/hs-voices";

    public static final String LANGUAGE_DIR = "Brazilian-Portuguese";
    public static final String DEFAULT_VOICE = "Alice";
    public static final String SAMPLE_TEXT =
            "Olá, eu sou a Alice, a voz principal do HS Voices. " +
            "Que alegria falar com você! Vamos conversar?";
}
