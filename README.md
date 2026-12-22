# HS Voices

Aplicativo Android de síntese de voz HTS, desenvolvido por Jardel e Pablo
(Pablo Henrique Silva), com Ana como cérebro principal. Voz principal: **Larissa** (português brasileiro), voz aberta derivada
da Letícia-F123 por adaptação MAP forte em direção à voz Luna
(treinada a partir do LuaNovaDataset, MIT, voz sintética, nenhuma
pessoa real clonada), aprovada pelo ouvido de Jardel em 2026-12-22.
A Larissa substituiu a Luna como voz do aplicativo; o modelo e os
dados da Luna são mantidos fora do aplicativo.

Fork do núcleo Android do [RHVoice](https://github.com/RHVoice/RHVoice)
(commit 8a819d0), com o motor usado internamente, idioma pt-BR e a voz
Larissa embutidos em `app/src/main/assets/`, sem download de pacotes de
vozes e sem outras vozes. `applicationId`: `com.hsvoices.app`.

## O que o aplicativo faz

- Tela de boas-vindas na primeira abertura (reabrível em
  Configurações → Sobre o HS Voices), com créditos, botão de Telegram
  (quando o usuário for configurado) e botão Concluir.
- Interface principal com apenas duas opções: botão Configurações e
  botão "Ir às configurações de texto para fala do sistema". Todo o
  resto mora nas Configurações.
- Serviço de voz do sistema (TalkBack e outros aplicativos usam a Larissa).
- Configurações: voz padrão (lista preparada para futuras vozes em
  `assets/voices/<id>/`), volume, velocidade e tonalidade independentes
  do leitor de tela, reproduzir amostra de voz, leitura de emojis
  (ligado: lê todos os emojis do texto, nomes via `emoji.fst` do motor;
  desligado: ignora todos os emojis, removidos antes da síntese, tanto
  na amostra do aplicativo quanto no serviço de voz do sistema),
  dicionários de voz e verificar atualizações.
- Atualizações pelo GitHub Releases: compara a tag mais recente com a
  versão instalada, baixa o APK com barra de progresso e instala,
  pedindo permissão de fontes desconhecidas quando necessário.

## Dicionários de voz

Formato padrão e único de importação: `.hs`, UTF-8, uma entrada por
linha, `palavra=pronúncia`. Linhas com `;` ou `#` são comentários.
Arquivos `.txt`/`.cfg` não são aceitos. Internamente o `.hs` importado
é gravado como `.txt` em `config/dicts/Brazilian-Portuguese/` (extensão
que o motor procura no formato userdict do RHVoice) e o motor o carrega
sozinho; na tela ele aparece com o nome `.hs`.
Já vem um dicionário padrão (`assets/dicts/hs-padrao.hs`, 274 entradas)
cobrindo aplicativos e serviços comuns (WhatsApp, Facebook, Instagram,
Telegram, YouTube, Google, Android, iPhone, Muse, Meta, Spotify,
Netflix, TikTok etc.), termos de tecnologia (e-mail, site, link,
download, upload, online, Wi-Fi, Bluetooth, smartphone, notebook,
mouse etc.) e palavras frequentes do inglês.

## Compilar

Sem Android SDK nesta máquina: a compilação é no GitHub Actions
(`.github/workflows/build.yml`, JDK 17, SDK 35, NDK 25.1.8937393,
`./gradlew :app:assembleRelease`, APK como artifact; em tag `v*`,
anexa o APK à release para a atualização automática funcionar).

Assinatura: sem secrets, o APK de release usa a chave de debug (serve
para o primeiro teste). Para assinatura definitiva, configure os
secrets do repositório:

- `HS_KEYSTORE_BASE64` — keystore em base64
- `HS_KEYSTORE_PASSWORD`
- `HS_KEY_ALIAS`
- `HS_KEY_PASSWORD`

Guarde a keystore com cuidado: perder a chave impede atualizar o
aplicativo por cima da instalação existente.

## Instalar

Baixe o APK, permita instalar de fontes desconhecidas quando o celular
pedir, abra o HS Voices, conclua as boas-vindas e, para usar como voz
do sistema: botão "Ir às configurações de texto para fala do sistema"
na interface principal, escolhendo HS Voices como mecanismo preferido.

## Licenças

- Motor RHVoice: LGPL-2.1+ (com MAGE, GPL-3+ na combinação). Este fork
  é código aberto e gratuito, com o código-fonte completo publicado,
  avisos de licença mantidos e sem usar nome nem ícone do RHVoice.
  Ver `LICENSE.md` e `licenses/`.
- Dados do idioma português brasileiro: do projeto RHVoice (família GPL).
- Voz Larissa: obra derivada da **Letícia-F123** (© 2018–2020 Olga
  Yakovleva, Fernando H. F. Botelho), adaptada em 2026-12-22 por
  adaptação MAP forte (tau=25, com adaptação de duração) em direção
  aos dados acústicos da voz Luna. Como a Letícia-F123 é distribuída
  sob a licença **Creative Commons Attribution-ShareAlike 4.0
  (CC BY-SA 4.0)** — https://creativecommons.org/licenses/by-sa/4.0/ —
  a Larissa só pode ser distribuída sob a mesma licença, com
  atribuição, indicação das modificações e compartilhamento igual;
  ela não é uma voz própria fechada do HS Voices. Créditos completos
  em `app/src/main/assets/voices/larissa/CREDITOS-LICENCA.md`.
- Voz Luna (origem dos dados da adaptação): treinada do
  LuaNovaDataset (MIT); não faz mais parte do aplicativo.
- Boost (headers em `external/libs/boost/include`): Boost Software
  License 1.0.

## TODO antes da primeira release

1. `HsConfig.TELEGRAM_USERNAME` — nome de usuário do Jardel no Telegram
   (sem @). Enquanto vazio, o botão fica oculto.
2. `HsConfig.GITHUB_REPO` — repositório `dono/repo` das atualizações.
   Enquanto vazio, "Verificar atualizações" avisa que não está
   configurado.
3. Criar a keystore definitiva e os secrets acima.
4. Publicar o repositório (código aberto, exigência da licença).
5. Novas vozes entram como pasta em `app/src/main/assets/voices/<id>/`,
   com créditos/licença próprios, e sobe-se a versão.
