# HS Voices

Aplicativo Android de síntese de voz HTS, desenvolvido por Jardel e Pablo
(Pablo Henrique Silva), com Ana como cérebro principal. Voz principal e
padrão: **Alice**, voz nova de treinamento direto desenvolvida pela
equipe. A **Letícia** (Letícia-F123), a **Sara**, a **Elisa**, a **Julie**, a **Anne**, a **Luna**, a **Helena**, a **Clara**, a **Marta**, o **Enzo** e o **Gabriel** estão
incluídas como vozes adicionais selecionáveis nas Configurações.
Desde a versão 4.1 (2027-01-02) o aplicativo traz somente essas
doze vozes: as demais
foram retiradas na 2.9 e as novas vozes são de treinamento direto.

Fork do núcleo Android do [RHVoice](https://github.com/RHVoice/RHVoice)
(commit 8a819d0), com o motor usado internamente, idioma pt-BR e as vozes
Alice, Letícia, Sara, Elisa, Julie, Anne, Luna, Helena, Clara, Marta, Enzo e Gabriel embutidas em `app/src/main/assets/`, sem download de pacotes de
vozes e sem outras vozes. `applicationId`: `com.hsvoices.app`.

## O que o aplicativo faz

- Tela de boas-vindas na primeira abertura (reabrível em
  Configurações → Sobre o HS Voices), com créditos, botão de Telegram
  (quando o usuário for configurado) e botão Concluir.
- Interface principal com apenas duas opções: botão Configurações e
  botão "Ir às configurações de texto para fala do sistema". Todo o
  resto mora nas Configurações.
- Serviço de voz do sistema (TalkBack e outros aplicativos usam a voz escolhida, Alice por padrão).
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
Não há dicionário padrão forçado (removido na 1.0.12: entradas como
`no=nou` distorciam palavras comuns). Cada usuário cria o seu em
Configurações → Meu dicionário (adicionar, editar, remover e buscar
entradas), importa e exporta arquivos `.hs` prontos. Símbolos comuns
(×, +, %, @, #, etc.) são lidos por extenso (ex.: "1×" vira "1 vezes")
e a leitura de cada símbolo pode ser mudada com uma entrada no
dicionário do usuário.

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
- Voz Letícia: **Letícia-F123** (© Olga Yakovleva e Fernando H. F.
  Botelho), incluída sem modificações no modelo (parâmetros
  originais), distribuída sob a licença **Creative Commons
  Attribution-ShareAlike 4.0 (CC BY-SA 4.0)** —
  https://creativecommons.org/licenses/by-sa/4.0/ — com atribuição e
  compartilhamento igual. Créditos em
  `app/src/main/assets/voices/leticia/CREDITOS-LICENCA.md`.
- Voz Alice: nova voz desenvolvida pela equipe HS Voices, modelo
  HTS de **treinamento direto** a partir de corpus sintético em
  português brasileiro gerado pela equipe (55,2 minutos alinhados),
  sem base Letícia-F123 e sem adaptação sobre outra voz. Créditos em
  `app/src/main/assets/voices/alice/CREDITOS-LICENCA.md`.
- Voz Sara: nova voz desenvolvida pela equipe HS Voices, modelo
  HTS de **treinamento direto** a partir de corpus sintético em
  português brasileiro gerado pela equipe (51,5 minutos alinhados),
  sem base Letícia-F123 e sem adaptação sobre outra voz, incluída na
  versão 3.0 (2026-12-30). Créditos em
  `app/src/main/assets/voices/sara/CREDITOS-LICENCA.md`.
- Voz Elisa: nova voz desenvolvida pela equipe HS Voices, modelo
  HTS de **treinamento direto** a partir de corpus sintético em
  português brasileiro gerado pela equipe (53,9 minutos alinhados),
  sem base Letícia-F123 e sem adaptação sobre outra voz, com a
  respiração das pausas removida (não respira, só fala), incluída
  na versão 3.1 (2026-12-30). Créditos em
  `app/src/main/assets/voices/elisa/CREDITOS-LICENCA.md`.
- Voz Julie: voz de uma amiga da equipe, que autorizou o uso,
  modelo HTS de **treinamento direto** a partir de mistura do áudio
  original autorizado dela (principal) com trechos do clone gerado
  pela equipe (34,4 minutos efetivos alinhados), sem base
  Letícia-F123, sem respiração nas pausas e com proteção contra
  cortes no começo das palavras, incluída na versão 3.2
  (2026-12-30). Créditos em
  `app/src/main/assets/voices/julie/CREDITOS-LICENCA.md`.
- Voz Anne: nova voz desenvolvida pela equipe HS Voices, modelo
  HTS de **treinamento direto** a partir de corpus sintético em
  português brasileiro gerado pela equipe (52,7 minutos alinhados),
  sem base Letícia-F123 e sem adaptação sobre outra voz, com a
  respiração das pausas removida (não respira, só fala), incluída
  na versão 3.3 (2026-12-30). Créditos em
  `app/src/main/assets/voices/anne/CREDITOS-LICENCA.md`.
- Voz Luna: a primeira voz do HS Voices, de volta na versão 3.4
  (2026-12-31) com modelo novo de **treinamento direto** (piloto de
  728 trechos, 49,0 minutos alinhados) a partir do
  **LuaNovaDataset**, de oProfM, sob a licença **MIT**, sem base
  Letícia-F123 e sem adaptação sobre outra voz, com a respiração
  das pausas removida (não respira, só fala). Créditos em
  `app/src/main/assets/voices/luna/CREDITOS-LICENCA.md`.
- Voz Helena: voz nova de **treinamento direto** a partir de corpus
  sintético gerado pela equipe (453 trechos, 53,3 minutos alinhados),
  sem base Letícia-F123 e sem adaptação sobre outra voz, com a
  respiração das pausas removida (não respira, só fala), incluída
  na versão 3.5 (2026-12-31). Créditos em
  `app/src/main/assets/voices/helena/CREDITOS-LICENCA.md`.
- Voz Clara: voz nova de **treinamento direto** a partir de corpus
  sintético gerado pela equipe (531 trechos, 56,1 minutos alinhados),
  sem base Letícia-F123 e sem adaptação sobre outra voz, com a
  respiração das pausas removida (não respira, só fala), incluída
  na versão 3.8 (2027-01-01). Créditos em
  `app/src/main/assets/voices/clara/CREDITOS-LICENCA.md`.
- Voz Marta: voz nova de **treinamento direto** a partir de corpus
  sintético gerado pela equipe (436 trechos, 52,8 minutos alinhados),
  sem base Letícia-F123 e sem adaptação sobre outra voz, com a
  respiração das pausas removida (não respira, só fala), incluída
  na versão 3.9 (2027-01-01). Créditos em
  `app/src/main/assets/voices/marta/CREDITOS-LICENCA.md`.
- Voz Enzo: voz masculina nova de **treinamento direto** a partir de
  corpus sintético gerado pela equipe (531 trechos, 57,4 minutos
  alinhados), sem base Letícia-F123 e sem adaptação sobre outra voz,
  com a respiração das pausas removida (não respira, só fala) e
  conferência de pronúncia no corpus, incluída na versão 4.0
  (2027-01-01). Créditos em
  `app/src/main/assets/voices/enzo/CREDITOS-LICENCA.md`.
- Voz Gabriel: voz masculina nova de **treinamento direto** a partir
  de corpus sintético gerado pela equipe (554 trechos, 64,2 minutos
  alinhados), sem base Letícia-F123 e sem adaptação sobre outra voz,
  com a respiração das pausas removida (não respira, só fala) e
  conferência de pronúncia no corpus, incluída na versão 4.1
  (2027-01-02). Créditos em
  `app/src/main/assets/voices/gabriel/CREDITOS-LICENCA.md`.
- Atualizações: verificação automática em segundo plano a cada 12 horas
  (JobScheduler persistido, só com rede, sem acordar o aparelho à toa),
  com notificação uma única vez por versão nova; tocar na notificação
  abre o fluxo de download. Pausas curtas cerca de 12% mais curtas
  desde a 3.5 (fator 0,40 → 0,35).
- Vozes retiradas na 2.9 (Beatriz, Rafael, Fábio, John e Ana):
  não fazem parte desta versão; os créditos históricos delas ficam no
  histórico do repositório.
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
