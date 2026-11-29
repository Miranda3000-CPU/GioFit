# AGENTS.md — Guia de Desenvolvimento

O GioFit é um aplicativo Android nativo em Kotlin + Jetpack Compose (Material 3), com funcionamento offline e persistência local.

## Arquitetura

- Package / Namespace: `com.example`; applicationId: `com.aistudio.giovannafit.krmxpv` (não alterar).
- SDK: compile/target 36, min 24.
- Toolchain: Gradle 9.3.1, Kotlin 2.4.21, AGP 9.1.1.
- Persistência: Room/SQLite no arquivo privado `giofit_local.db`. Não adicionar Firebase, autenticação remota, Firestore, APIs de sincronização ou dependências de nuvem.
- `MainActivity.kt`: inicialização direta do aplicativo, navegação e feedback do cronômetro.
- `data/WellnessDatabase.kt`: entidades, DAO e instância Room.
- `data/WellnessRepository.kt`: operações locais de perfil, treinos e diário de humor.
- `model/WellnessModels.kt`: modelos de domínio sem anotações de serviços externos.
- `data/WellnessCatalog.kt`: catálogo local de treinos, exercícios e artigos científicos.
- `ui/viewmodel/MainWellnessViewModel.kt`: estado reativo, cronômetro e relatórios mensais.
- `ui/screens/` e `ui/components/`: interface Compose.

## Persistência e privacidade

1. Todo dado criado pela usuária deve ser gravado no banco Room local.
2. Usar Flow nos métodos de observação do DAO para atualizar a interface automaticamente.
3. Não enviar dados de perfil, treino ou humor para serviços externos.
4. Não incluir credenciais, tokens, arquivos de configuração de nuvem ou segredos no repositório.
5. O banco é privado ao aplicativo. Desinstalar o aplicativo pode apagar os dados locais; alterações de schema exigem migração Room explícita.
6. Não implementar sincronização em nuvem sem autorização expressa.

## Build e CI

- O workflow `.github/workflows/build-apk.yml` compila e testa sem segredos de Firebase ou arquivos `google-services.json`.
- Build: `gradle :app:compileDebugKotlin :app:assembleDebug`.
- Testes JVM: `gradle :app:testDebugUnitTest --tests "com.example.ExampleUnitTest"`.
- Room compiler é processado pelo KSP.

## UI e acessibilidade

- Usar tokens de `MaterialTheme.colorScheme` e `MaterialTheme.typography`.
- Manter `testTag` em elementos interativos e descrições acessíveis.
- Preservar o tema Terracota Suave, Verde Sálvia e Creme Acolhedor e as fontes locais.
