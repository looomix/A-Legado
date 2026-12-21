<div align="center">

<img src="app/src/main/res/drawable-nodpi/brand_logo.png" width="120" alt="A-Legado" />

# A-Legado

**Um leitor mais tranquilo**

Fontes de livros · Feeds · Leitura em voz alta · Leitura local · Sincronização e backup

[![License](https://img.shields.io/badge/license-GPL--3.0-4a6fa5?style=flat-square)](LICENSE)
[![Platform](https://img.shields.io/badge/platform-Android%205.0%2B-3c8d5a?style=flat-square)](#download)
[![Version](https://img.shields.io/badge/version-3.4.3-c08a3e?style=flat-square)](https://github.com/looomix/A-Legado)
[![Build](https://img.shields.io/badge/build-GitHub%20Actions-6e6e6e?style=flat-square)](../../actions)

<sub>[简体中文](README.md) | [English](README.en.md) | [繁體中文](README.zh-TW.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Español](README.es.md) | **Português** | [日本語](README.ja.md) | [한국어](README.ko.md) | [Русский](README.ru.md) | [हिन्दी](README.hi.md)</sub>

</div>

---

## Apresentação

A-Legado é um leitor Android com foco local, construído sobre uma arquitetura otimizada do projeto de código aberto [gedoor/legado](https://github.com/gedoor/legado). O aplicativo não fornece livros nem conteúdo audiovisual: oferece apenas análise de regras, composição e renderização, leitura em voz alta e gestão de dados. As fontes de livros e os feeds são importados pelo usuário, o conteúdo vem de sites de terceiros configurados pelo usuário e todos os dados ficam no aparelho.

A interface segue o sistema visual «papel quente + noite de tinta + dourado», inclui várias fontes de código aberto e usa a fonte do sistema por padrão.

## Recursos

**Fontes de livros e feeds**

- Fontes de livros e feeds personalizados, com grupos, ordenação, busca e gestão por seleção múltipla; importação/exportação com remoção automática de duplicados
- Depuração de fontes passo a passo, com cópia das respostas brutas e dos logs de depuração; o log traz o tempo de cada etapa
- Regras de sumário, substituição/limpeza e dicionário configuráveis, exportadas junto com os backups

**Validação em lote**

- Na gestão de fontes, entre no modo de seleção múltipla (inclui «selecionar tudo») e toque em «Validar seleção» para verificar em lote domínio / busca / descoberta / detalhes / sumário / conteúdo
- Tempo limite por fonte e «Ignorar se aparecer verificação na web» (ligado por padrão); a validação bloqueia áudio e vídeo da web, sem abrir vídeos
- Após validar com sucesso, a fonte é mantida e os erros antigos nos comentários são limpos; com «Perguntar como tratar fontes inválidas após a validação» ativado, ao final surge um relatório agrupado por motivo de falha
- A página «Relatório de validação» filtra por motivo, desativa ou exclui em lote e exporta o relatório; todas as ações podem ser desfeitas
- O filtro «Inválidas» compara apenas o grupo da fonte, então nome, URL ou comentário contendo a palavra não são marcados por engano

**Leitura e leitura em voz alta**

- Animações de virar página, fontes e tamanhos, entrelinha e espaçamento de parágrafo, planos de fundo e modo noturno; livros locais epub / txt / umd e cache offline
- TTS do sistema e TTS HTTP online; o TTS online suporta várias vozes (variável `speakVoice`, mapeamento de vozes por personagem) e quantidade de parágrafos pré-armazenados do próximo capítulo
- Teclas de mídia do fone / Bluetooth controlam reproduzir-pausar, parágrafo anterior / seguinte e capítulo anterior / seguinte

**Estatísticas, notas e temas**

- A página de histórico mostra a leitura de hoje, o progresso da meta diária, gráfico de barras dos últimos 7 dias, dias ativos e sequência atual, e o Top 5 de livros por tempo
- Notas de leitura: trechos e anotações, visualização por livro, compartilhar, editar/excluir, exportar em Markdown
- 10 temas predefinidos com cores e imagens de fundo personalizáveis; pacotes de temas podem ser exportados / importados

**Tipografia e fontes**

- A fonte da interface segue o sistema por padrão (trocar a fonte da ROM altera toda a interface); é possível mudar para a Inter integrada com pesos normal / seminegrito
- Títulos e números usam Newsreader / JetBrains Mono; a fonte chinesa de leitura integrada é a LXGW WenKai, descompactada automaticamente na primeira inicialização

**Idiomas**

- Troca de idioma a qualquer momento, com efeito imediato: seguir o sistema + inglês, chinês simplificado, chinês tradicional, francês, alemão, espanhol, português, japonês, coreano, russo e híndi — 11 idiomas no total
- Ao seguir o sistema, as variantes regionais são reconhecidas automaticamente (chinês simplificado / tradicional, português do Brasil / de Portugal); idiomas não suportados voltam ao inglês

**Dados e segurança**

- Sem servidor, sem telemetria, sem anúncios e sem SDK de análise
- Backup WebDAV e local; prévia da quantidade de registros antes de restaurar; gravações no banco em uma única transação com reversão
- Em tablets (sw600dp), estante e painel de ajustes em duas colunas; a estante suporta grade compacta

## Download

| Pacote | ABI | Dispositivos |
| --- | --- | --- |
| `A-Legado_app_3.4.3_universal.apk` | todas | Escolha se estiver em dúvida — maior tamanho |
| `A-Legado_app_3.4.3_arm64-v8a.apk` | arm64-v8a | Celulares atuais mais comuns |
| `A-Legado_app_3.4.3_armeabi-v7a.apk` | armeabi-v7a | Aparelhos de 32 bits antigos |
| `A-Legado_app_3.4.3_x86_64.apk` | x86_64 | Emuladores, alguns tablets |
| `A-Legado_app_3.4.3_x86.apk` | x86 | Emuladores antigos |

Os pacotes são publicados em Assets na página de versões do repositório no GitHub e exigem Android 5.0 ou superior. Cada versão também fornece `SHA256SUMS.txt` e o mapeamento de ofuscação `mapping-appRelease.zip`; as notas da versão trazem a impressão digital SHA-256 do certificado de assinatura para conferir a origem do download.

Na primeira inicialização a lista de fontes fica vazia: adicione fontes que você tem direito legal de usar em «Eu → Fontes de livros → Importar».

## Registro de alterações

| Versão | Resumo |
| --- | --- |
| **Não lançada** | Troca de idioma no aplicativo: seguir o sistema + inglês, chinês simplificado, chinês tradicional, francês, alemão, espanhol, português, japonês, coreano, russo, híndi (11 idiomas), traduções completadas; novas entradas de página oficial de versões e e-mail de contato em «Sobre» |
| **3.4.3** | Aviso legal bilíngue chinês–inglês completo; removidas as entradas integradas de assinatura e compartilhamento de terceiros; README reorganizado |
| **3.4.2** | Corrigidos falsos positivos do filtro «Inválidas» (somente por grupo); limpeza de notas de erro antigas após validação bem-sucedida; ícone de inicialização volta ao design clássico de «leitura» |
| **3.4.1** | Relatório de integridade das fontes como página própria: filtro por motivo, desativação / exclusão em lote, exportação e desfazer |
| **3.4** | Fonte da interface segue o sistema e pode alternar para a Inter integrada; validação ignora verificação na web e bloqueia áudio/vídeo web; estatísticas de leitura e metas diárias; notas de leitura; importação/exportação de pacotes de temas; leitura em voz alta com várias vozes e teclas de mídia; backup em transação única e prévia ao restaurar |
| **3.3** | Interface reconstruída «papel quente + noite de tinta + dourado»; fontes de código aberto integradas; validação de fontes em lote; lançamentos automáticos por CI |

## Compilação

Requisitos: JDK 17, Android SDK Platform 36, Gradle 8.14.4 (o wrapper está incluído).

```bash
# 1. Informar o caminho do SDK
echo "sdk.dir=/path/to/Android/Sdk" > local.properties

# 2. Configurar a assinatura (opcional; sem ela são gerados pacotes sem assinatura)
#    keystore.properties:
#      storeFile=../keystore/a-legado.jks
#      storePassword=******
#      keyAlias=alegado
#      keyPassword=******

# 3. Compilar (gera 5 pacotes: por ABI e universal)
./gradlew :app:assembleAppRelease
```

Se o download de dependências estiver lento na China continental, defina a variável `GRADLE_CN_MIRROR=1` antes de compilar para priorizar espelhos nacionais (o CI sempre usa as fontes oficiais). Compilação local em um passo com somas de verificação: `powershell -File scripts\build-release.ps1`.

A única fonte de versões é `version.properties` (`versionName` / `versionCode`), lida pelo Gradle e pelo CI.

## Integração contínua

| Fluxo de trabalho | Gatilho | Conteúdo |
| --- | --- | --- |
| `CI` | push, pull request | Compilar a variante release → testes unitários → varredura de vestígios da marca; verificações estáticas apenas informativas |
| `Release` | push de tags `v*` | Restaurar a assinatura → compilar 5 pacotes → reunir somas de verificação → criar um Release e enviar os arquivos |

`Release` precisa destes segredos do repositório: `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`.

## Estrutura do projeto

```text
app/                Módulo principal (Kotlin, pacote com.alegado.reader)
modules/book/       Análise de livros digitais (epub / umd)
modules/rhino/      Envoltório do mecanismo JS Rhino
modules/web/        Estante web (opcional)
scripts/            Scripts de publicação
```

Licenças e origens das fontes integradas estão em `app/src/main/assets/字体说明.md`; todas são SIL Open Font License 1.1.

## Conformidade e aviso legal

- Este projeto é uma **ferramenta de leitura local**: não fornece, armazena nem distribui livros ou conteúdo audiovisual, e não possui servidor de conteúdo; o autor não pode controlar nem revisar o conteúdo de sites de terceiros.
- Todas as fontes e regras de feeds são importadas ou escritas pelo usuário, que deve garantir sua legalidade e a legalidade de suas próprias ações, assumindo as consequências.
- Apoie as edições legais. É proibido usar este software para obter ou difundir conteúdo infringente, contornar medidas técnicas de proteção ou rastrear/atacar sites de terceiros.
- Titulares de direitos que considerem que o código, a documentação ou os recursos deste repositório infringem seus direitos podem enviar por Issue a prova de titularidade e a localização; o autor agirá conforme a lei.

Os termos completos (indenização do usuário, limitação de responsabilidade, licença de código aberto e requisitos de notificação) estão no **[Aviso legal (chinês–inglês)](app/src/main/assets/disclaimer.md)**, também disponível no aplicativo em «Eu → Sobre → Aviso legal». Este aviso não constitui orientação jurídica.

## Agradecimentos

Este projeto é otimizado a partir do projeto de código aberto [gedoor/legado](https://github.com/gedoor/legado). Obrigado ao autor original e aos colaboradores da comunidade, e aos autores de todas as fontes de código aberto integradas.

## Licença

Este projeto contém código derivado de um projeto de código aberto licenciado sob GPL-3.0 e é distribuído como um todo sob **GPL-3.0**. Os avisos originais de direitos autorais e licença são mantidos em `LICENSE` e `app/src/main/assets/LICENSE.md` e não devem ser removidos; a redistribuição deve cumprir as obrigações da GPL-3.0.