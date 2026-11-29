# AGENTS.md — Guia de Desenvolvimento para Agentes e Colaboradores

Este repositório contém o aplicativo Android **Giovanna Fit**, construído em **Kotlin + Jetpack Compose (Material 3)** com foco em saúde física e bem-estar emocional feminino (fichas de academia e casa, animações biomecânicas integradas com postura e respiração, cronômetro de descanso, diário de humor, referências científicas reais e relatórios mensais em gráficos).

---

## 1. Visão Geral da Arquitetura

- **Package / Namespace**: `com.example` (`applicationId`: `com.aistudio.giovannafit.krmxpv` — **não alterar** após provisionado).
- **SDKs & Toolchain**:
  - `compileSdk = 36` (`minorApiLevel = 1`), `targetSdk = 36`, `minSdk = 24`
  - Gradle `9.3.1` (sem `./gradlew` no repositório; utilize `gradle` diretamente ou `gradle/actions/setup-gradle` no CI)
  - Kotlin `2.4.21` + AGP `9.1.1` + Firebase BoM `35.1.0`
- **Estrutura de Código (`app/src/main/java/com/example/`)**:
  - `MainActivity.kt`: ponto de entrada com `enableEdgeToEdge()`, gating de autenticação (`AppContent`), shell adaptativo (`NavigationBar` em telas compactas / `NavigationRail` via `BoxWithConstraints` em telas `>= 600.dp`), `NavHost` e feedback tátil/sonoro do cronômetro.
  - `model/WellnessModels.kt`: modelos Firestore (`UserProfile`, `WorkoutLog`, `MoodEntry`), `UiState`, catálogo de exercícios (`WorkoutProgram`, `ExerciseTemplate`, `ExerciseAnimationType`) e `ScientificArticle`.
  - `data/WellnessCatalog.kt`: fichas femininas (Academia e Em Casa), dicas de postura/respiração e os 4 artigos científicos revisados por pares.
  - `data/WellnessRepository.kt` e `data/FirestoreErrorHandler.kt`: leitura em tempo real via `.snapshots()` (`ServerTimestampBehavior.ESTIMATE`) e mutações seguras retornando `Result<Unit>` com log JSON estruturado (`handleFirestoreError`).
  - `auth/GoogleAuthHelper.kt` e `auth/AuthScreen.kt`: autenticação exclusivamente via **Jetpack Credential Manager** (`GetSignInWithGoogleOption` interativo + `GetGoogleIdOption` silencioso) e `signOut` em `NonCancellable`.
  - `ui/viewmodel/MainWellnessViewModel.kt`: gerenciamento de estado reativo (`StateFlow`), cronômetro monotônico de descanso (`SystemClock.elapsedRealtime()`) e agregação de relatórios mensais (`Calendar`/`SimpleDateFormat` compatíveis com API 24+).
  - `ui/components/`: `WellnessAvatarRenderer.kt` (avatar feminino estilo 3D em camadas com cabelo ondulado curto e conjunto terracota/sálvia a 60fps), `ExerciseGifAnimation.kt`, `RestTimerComponents.kt`, `MonthlyCharts.kt`.
  - `ui/screens/`: `HomeScreen.kt`, `WorkoutsScreen.kt`, `MoodAndScienceScreen.kt`, `ReportsAndProfileScreen.kt`.
  - `ui/theme/`: paleta **Terracota Suave, Verde Sálvia e Creme Acolhedor** (`Color.kt`, `Theme.kt`) e fontes locais (`Fraunces`, `Plus Jakarta Sans`) em `res/font/`.

---

## 2. Regras Obrigatórias de Firebase & Segurança

1. **Banco de Dados Nomeado**: Sempre inicializar o Firestore com `FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))`. Nunca usar `FirebaseFirestore.getInstance()` ou `Firebase.firestore` sem parâmetro.
2. **Autenticação Exclusiva com Google**: Nunca usar `signInAnonymously()` ou e-mail/senha. Manter cada `GetCredentialRequest` com apenas uma opção de credencial (`GetSignInWithGoogleOption` para login interativo e `GetGoogleIdOption` para auto-login silencioso).
3. **Auth Gating & Isolamento**: Todo acesso ao Firestore fica isolado sob `/users/{userId}/...` e protegido em `AppContent()` com `key(user.uid)` + `viewModel(key = currentUserId)`.
4. **Paridade 1:1 Código ↔ Regras (`firestore.rules` & `firebase-blueprint.json`)**:
   - Todos os modelos Firestore devem ter valores padrão no construtor, `@Keep`, `@IgnoreExtraProperties` e `@DocumentId val id: String = ""` (nunca enviar `"id"` nos payloads `Map`).
   - Não criar propriedades `Boolean` iniciadas com `is` nos modelos Firestore.
   - Sempre gravar timestamps com `FieldValue.serverTimestamp()` (nunca `Timestamp.now()`), ler com `ServerTimestampBehavior.ESTIMATE` e validar nas regras com `is timestamp && ... <= request.time`.
   - Sempre filtrar campos opcionais `null` antes de gravar e preservar `createdAt` imutável em updates parciais.
5. **Validação de Regras no Emulador**: Sempre que alterar `firestore.rules`, atualizar `firebase-blueprint.json` e `firestore.test.js` e rodar:
   ```bash
   FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
   ```

---

## 3. Comandos de Build, Testes e CI/CD

### Preparação Local
- Garantir `debug.keystore` a partir de `debug.keystore.base64` (necessário para o `signingConfig` `debugConfig` em `app/build.gradle.kts`, que mantém o SHA-1/SHA-256 registrado no Firebase):
  ```bash
  [ -f debug.keystore ] || base64 -d debug.keystore.base64 > debug.keystore
  ```
- Compilar Kotlin e gerar APK Debug:
  ```bash
  gradle :app:compileDebugKotlin :app:assembleDebug
  ```
- Executar testes unitários JVM:
  ```bash
  gradle :app:testDebugUnitTest --tests "com.example.ExampleUnitTest"
  ```

### GitHub Actions (`.github/workflows/build-apk.yml`)
- O workflow é disparado em `push` (`main` / `master`), `pull_request` e manualmente via `workflow_dispatch`.
- Configura **JDK 21**, utiliza o Android SDK pré-instalado em `$ANDROID_HOME` com aceite automático de licenças (`sdkmanager --licenses`, sem `android-actions/setup-android@v3` para evitar a falha do pacote obsoleto `tools`) e **Gradle 9.3.1** (via `gradle/actions/setup-gradle@v4`).
- Restaura `debug.keystore` de `debug.keystore.base64`, garante `.env` a partir de `.env.example`, executa testes unitários JVM, compila o APK (`app/build/outputs/apk/debug/app-debug.apk`) e publica o artefato `giovanna-fit-debug-apk`.

---

## 4. Diretrizes de UI, Estilo e Segurança

- **Tema e Fontes**: Usar apenas tokens de `MaterialTheme.colorScheme` e `MaterialTheme.typography`. Fontes customizadas devem ser instaladas localmente em `app/src/main/res/font/` via `font-util` (nunca `ui-text-google-fonts`).
- **Acessibilidade e Qualidade**: Manter `testTag` em `snake_case` nos elementos interativos, `contentDescription` significativo em imagens/ícones, alvos táteis mínimos de `48.dp` e suporte a `enableEdgeToEdge()`.
- **Segredos e Arquivos Efêmeros**: Nunca commitar `.env`, `debug.keystore`, `local.properties` ou arquivos `*-debug.log`.
- **Metadados Sincronizados**: Manter `app_name` em `app/src/main/res/values/strings.xml`, `rootProject.name` em `settings.gradle.kts` e `name` em `metadata.json` sincronizados, preservando `MAJOR_CAPABILITY_SERVER_SIDE_GEMINI_API` em `metadata.json`.
