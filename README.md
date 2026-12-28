# HS Voices

Aplicativo Android de síntese de voz HTS, desenvolvido por Jardel e Pablo
(Pablo Henrique Silva), com Ana como cérebro principal. Voz principal: **Beatriz**, a nossa segunda voz desenvolvida por nós
(português brasileiro), aprovada pelo ouvido de Jardel. A **Letícia** (Letícia-F123), o **Rafael**, o **Fábio**, o **John**
(a voz do próprio desenvolvedor Jardel) e a **Julie**, e as novas vozes **Alice**, **Ana** e **Sara**
desenvolvidas por nós, também estão
incluídas como vozes adicionais selecionáveis nas Configurações: o
projeto reúne vozes de código aberto em português compatíveis com HTS.

Fork do núcleo Android do [RHVoice](https://github.com/RHVoice/RHVoice)
(commit 8a819d0), com o motor usado internamente, idioma pt-BR e as vozes
Beatriz, Letícia, Rafael, Fábio, John, Julie, Alice, Ana e Sara embutidas em `app/src/main/assets/`, sem download de pacotes de
vozes e sem outras vozes. `applicationId`: `com.hsvoices.app`.

## O que o aplicativo faz

- Tela de boas-vindas na primeira abertura (reabrível em
  Configurações → Sobre o HS Voices), com créditos, botão de Telegram
  (quando o usuário for configurado) e botão Concluir.
- Interface principal com apenas duas opções: botão Configurações e
  botão "Ir às configurações de texto para fala do sistema". Todo o
  resto mora nas Configurações.
- Serviço de voz do sistema (TalkBack e outros aplicativos usam a voz escolhida, Beatriz por padrão).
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
- Voz Luna: temporariamente removida (2026-12-23) para retreinamento
  visando melhorar a estabilidade dela; volta em uma próxima versão.
  Treinada do LuaNovaDataset (licença MIT), voz sintética em
  português brasileiro, nenhuma pessoa real clonada.
- Voz Letícia: **Letícia-F123** (© Olga Yakovleva e Fernando H. F.
  Botelho), incluída sem modificações no modelo (parâmetros
  originais), distribuída sob a licença **Creative Commons
  Attribution-ShareAlike 4.0 (CC BY-SA 4.0)** —
  https://creativecommons.org/licenses/by-sa/4.0/ — com atribuição e
  compartilhamento igual. Créditos em
  `app/src/main/assets/voices/leticia/CREDITOS-LICENCA.md`.
- Vozes Alice, Ana e Sara: novas vozes desenvolvidas pela equipe
  HS Voices, derivadas da **Letícia-F123** (© Olga Yakovleva e
  Fernando H. F. Botelho), distribuídas sob a licença **Creative
  Commons Attribution-ShareAlike 4.0 (CC BY-SA 4.0)** —
  https://creativecommons.org/licenses/by-sa/4.0/ — com atribuição e
  compartilhamento igual. Créditos em
  `app/src/main/assets/voices/alice/CREDITOS-LICENCA.md`,
  `ana/CREDITOS-LICENCA.md` e `sara/CREDITOS-LICENCA.md`.
- Voz Beatriz: treinada pela equipe HS Voices a partir de corpus
  sintético gerado com a voz Beatriz do Kokoro pt-BR (Canora),
  licença **Apache License 2.0** —
  https://www.apache.org/licenses/LICENSE-2.0 — nenhuma pessoa real
  clonada. Créditos em
  `app/src/main/assets/voices/beatriz/CREDITOS-LICENCA.md`.
- Voz Rafael: treinada pela equipe HS Voices a partir de corpus
  sintético gerado com a voz Rafael do Kokoro pt-BR (Canora),
  licença **Apache License 2.0** —
  https://www.apache.org/licenses/LICENSE-2.0 — nenhuma pessoa real
  clonada. Créditos em
  `app/src/main/assets/voices/rafael/CREDITOS-LICENCA.md`.
- Voz John: a voz do próprio desenvolvedor Jardel, modelo HTS
  adaptado pela equipe HS Voices a partir da voz Rafael (corpus
  sintético Kokoro pt-BR Canora, **Apache License 2.0**) em direção a
  gravações de Jardel feitas e autorizadas por ele; nenhuma gravação
  bruta dele é distribuída. Créditos em
  `app/src/main/assets/voices/john/CREDITOS-LICENCA.md`.
- Voz Julie: voz de uma amiga do Jardel, modelo HTS treinado pela
  equipe HS Voices a partir de corpus sintético gerado com o
  VoxCPM2 (OpenBMB) a partir de gravações dela autorizadas por ela
  para este projeto; nenhuma gravação bruta dela é distribuída. Créditos em
  `app/src/main/assets/voices/julie/CREDITOS-LICENCA.md`.
- Voz Fábio: treinada pela equipe HS Voices a partir de corpus
  sintético gerado com a voz Santa do Kokoro pt-BR (Canora),
  licença **Apache License 2.0** —
  https://www.apache.org/licenses/LICENSE-2.0 — nenhuma pessoa real
  clonada. Créditos em
  `app/src/main/assets/voices/fabio/CREDITOS-LICENCA.md`.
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
