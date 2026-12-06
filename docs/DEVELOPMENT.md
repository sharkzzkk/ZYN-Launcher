# Desenvolvendo o ZYN Launcher

Este guia reúne a arquitetura, os requisitos e os comandos para trabalhar no código do ZYN. Para instalar o app, consulte o [README](../README.md). Para criar a chave de release e publicar uma versão, siga [Publicação e assinatura](RELEASING.md).

## Visão geral

O ZYN é um aplicativo Android nativo escrito em Kotlin, com interface em Jetpack Compose. O launcher, os serviços do sistema e a persistência ficam no mesmo módulo Android (`app`).

```text
┌───────────────────────────────────────────────────────────┐
│ MainActivity / SettingsActivity                            │
├───────────────────────────────────────────────────────────┤
│ Jetpack Compose                                             │
│ Home · Dock · Folders · Library · Widgets · Settings        │
├─────────────────────────┬─────────────────────────────────┤
│ LauncherViewModel       │ SettingsViewModel                │
├─────────────────────────┴─────────────────────────────────┤
│ data/                                                       │
│ Layout · AppLibrary · Widgets · Weather · Calendar          │
├───────────────────────────────────────────────────────────┤
│ Android platform                                            │
│ PackageManager · AppWidgets · MediaSession · Wallpaper      │
└───────────────────────────────────────────────────────────┘

 Serviços independentes:
   island/    → janela/cápsula e controles de sessões de mídia
   keyboard/  → método de entrada e sugestões de texto sob demanda
   GifWallpaperService → renderização de GIF como live wallpaper
```

### Camadas principais

| Diretório | Responsabilidade |
| --- | --- |
| `ui/home/` | Páginas, dock, grade, pastas, gestos, edição e transições. |
| `ui/library/` | Biblioteca de apps, categorias, busca e índice alfabético. |
| `ui/widgets/` | Host de widgets Android, widgets integrados e Smart Stacks. |
| `ui/glass/` | Material de vidro, blur, geometria, luz e shaders. |
| `ui/settings/` | Telas, componentes e navegação das configurações. |
| `data/` | Modelos, armazenamento, migrações, importação/exportação e repositórios. |
| `island/` | Janela da Island, acesso, mídia, timers e estado de execução. |
| `keyboard/` | IME, composição do teclado, aprendizado local e sugestões opcionais. |
| `settings/` | Preferências, idioma, ícones, comportamento da Home e configuração da Island. |

O manifesto Android (`app/src/main/AndroidManifest.xml`) declara as atividades e serviços que precisam ser conhecidos pelo sistema. Permissões especiais são solicitadas em contexto e concedidas pelo usuário nas telas do Android.

## Stack e versões

- Android `minSdk 31` (Android 12) e `compileSdk 37`.
- Kotlin com Jetpack Compose e Material 3.
- Android Gradle Plugin `9.4.1`.
- Kotlin Compose plugin `2.4.21`.
- Gradle Wrapper `9.8.1`.
- Java/JVM target 17.
- Testes unitários com JUnit 4.

As versões exatas do build ficam em `build.gradle.kts`, `app/build.gradle.kts` e `gradle/wrapper/gradle-wrapper.properties`. Atualize-as conscientemente e valide o build antes de publicar.

## Preparar o ambiente

Instale JDK 17 e Android SDK com a plataforma 37. No Android Studio, abra a pasta raiz do repositório e aguarde a sincronização do Gradle.

Confira o Java:

```bash
java -version
```

Confira o wrapper:

```bash
./gradlew --version
```

## Compilar e testar

Build de desenvolvimento:

```bash
./gradlew :app:assembleDebug
```

Testes unitários:

```bash
./gradlew :app:testDebugUnitTest
```

Lint Android:

```bash
./gradlew :app:lintDebug
```

Build completo usado pelo CI:

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug --stacktrace
```

O APK de debug aparece em `app/build/outputs/apk/debug/`. Em um dispositivo conectado e autorizado pelo ADB, também é possível instalar com:

```bash
./gradlew :app:installDebug
```

### Debug e release

| Variante | Objetivo | Assinatura |
| --- | --- | --- |
| `debug` | Desenvolvimento, depuração e iteração rápida. | Chave de debug do Android. |
| `release` | Distribuição, R8 e redução de recursos. | Chave persistente quando as variáveis `ZYN_*` estão definidas; a configuração local mantém o fallback de debug para testes. |

O workflow de Release recusa publicar quando os segredos da chave não estão configurados. Não distribua um APK de debug como se fosse uma atualização de produção.

## Persistência, privacidade e permissões

- Layout e preferências do launcher são persistidos no dispositivo.
- O clima consulta Open-Meteo quando o usuário abre ou atualiza a previsão.
- O calendário só é lido quando o usuário habilita conteúdo de eventos.
- A Island usa os acessos especiais do Android para janela e sessões de mídia compatíveis.
- A IA do teclado é opcional. Digitar não gera requisição; ao tocar na ação de sugestões, até 160 caracteres do campo atual podem ser enviados ao endpoint HTTPS configurado. O usuário precisa salvar a configuração e aceitar o aviso específico do host. Campos privados não disparam a chamada.
- A chave da API do teclado é criptografada com Android Keystore no dispositivo.

Não adicione analytics, publicidade, trackers ou envio de conteúdo de digitação em segundo plano. Mudanças que afetem privacidade precisam ser explicadas na interface e nesta documentação.

## Convenções para contribuições

- Mantenha nomes de classes, funções, variáveis e comentários em inglês.
- Coloque textos de interface em `app/src/main/res/values/strings.xml` e adicione/atualize os diretórios de idioma necessários.
- Preserve migrações de preferências: não reutilize chaves antigas com outro significado.
- Teste mudanças de persistência, gestos, permissões e estado da Island no mínimo em um dispositivo Android real quando possível.
- Não inclua `local.properties`, arquivos de assinatura, credenciais, APKs ou saídas de build no commit.

## CI

O workflow [CI](../.github/workflows/ci.yml) executa build de debug, testes unitários e lint em pushes e pull requests. O APK de debug e os relatórios são enviados como artefatos temporários do GitHub Actions.

O workflow [Release](../.github/workflows/release.yml) compila a variante de produção, usa a chave persistente armazenada nos GitHub Actions Secrets e anexa o APK a uma GitHub Release. O processo está descrito em [RELEASING.md](RELEASING.md).
