# Cidade Atenta - MVP

Este é o aplicativo "Cidade Atenta" MVP, desenvolvido em Android Nativo com Kotlin e Jetpack Compose, focado em permitir que cidadãos registrem ocorrências urbanas de forma rápida, eficiente e acompanhem seus status.

## Arquitetura e Organização do Projeto

O projeto segue a **Clean Architecture** simplificada com **MVVM (Model-View-ViewModel)** e foi construído com os seguintes princípios:
- **Separação de Preocupações:** A camada de UI (Compose) não possui lógica de negócio ou dados.
- **Unidirectional Data Flow (UDF):** A UI escuta o `StateFlow` exposto pela `ViewModel`, que por sua vez solicita dados do `Repository`.
- **API Mockada:** Como não temos um backend real no momento, há um mock na camada de API (`MockCidadeAtentaApi`) que simula delay de rede e persistência em memória.

A estrutura de pastas principal (`app/src/main/java/com/cidadeatenta/app/`) está organizada em:
- **`data/`**: Modelos (`Category`, `Report`), Interface e impl da API (`MockCidadeAtentaApi`), e Repositórios (`ReportRepository`).
- **`ui/`**: 
  - **`theme/`**: Design system basilar (Tipografia, Cores padronizadas, Tema claro/escuro).
  - **`components/`**: Componentes Compose reutilizáveis (`CidaButton`, `CidaTextField`).
  - **`navigation/`**: Central do Navigation Compose (`AppNavigation.kt`).
  - **`screens/`**: Telas subdivididas por contexto (`splash`, `home`, `report.create`, `report.list`, `report.detail`, `map`, `settings`).

## Stack Utilizada

- **Linguagem**: Kotlin
- **UI Toolkit**: Jetpack Compose
- **Arquitetura**: MVVM com `StateFlow`
- **Navegação**: Navigation Compose
- **Rede / Dados**: Retrofit (interface preparada) com coroutines.
- **Imagens**: Coil (Pronto para URLs remotas)
- **Tema**: Material 3

## Como Executar

1. **Baixe ou clone o repositório** onde esta pasta (`cidade-atenta`) está localizada.
2. Abra o **Android Studio** (versão recomendada: Hedgehog ou Iguana).
3. Selecione **File > Open** e escolha a pasta raiz `cidade-atenta`.
4. Aguarde o **Gradle Sync** finalizar (o Gradle fará o download das dependências do Compose, Kotlin e Material 3).
5. Selecione um **Emulador Android** (API 24+) ou conecte um **Dispositivo Físico**.
6. Clique no botão verde de **Run (Shift + F10)**.

O aplicativo abrirá na Splash Screen, guiará pelo Onboarding e entrará na Home. Você poderá registrar problemas fictícios com fotos mocadas e ver as ocorrências refletirem tanto na lista "Minhas Ocorrências" quanto no mapa.

## Próximos Passos (Evolução para Produção)

Para que este MVP vire um aplicativo em produção oficial:

1. **Integração Real de Backend**:
   - Trocar o `MockCidadeAtentaApi` por uma implementação Retrofit apontando para as URLs reais (`https://api.cidadeatenta.mg.gov.br/v1`).
   - Adicionar autenticação (Token JWT/OAuth) caso haja login (hoje há apenas denúncia com opção anônima).

2. **Câmera e GPS Nativos**:
   - Substituir o mock da tela `CreateReportScreen` por bibliotecas nativas como `CameraX` (ou chamadas via `ActivityResultContracts.TakePicture`) e `FusedLocationProviderClient` do Google Play Services para buscar as coordenadas REAIS do usuário.

3. **Mapas de Verdade**:
   - Trocar a visão estática em `PublicMapScreen` pelo SDK do Google Maps Compose (`com.google.maps.android:maps-compose`).

4. **Persistência Local (Room)**:
   - Adicionar o `Room Database` para fazer cache dos relatórios, garantindo que o usuário consiga ver o app mesmo no modo avião (Offline-First).
   - Implementar `WorkManager` para sincronizar ocorrências (ex: O usuário manda sem internet, o app guarda e faz o upload depois).

5. **Injeção de Dependências**:
   - Migrar de Manual DI (`AppContainer`) para `Hilt` ou `Koin`.

6. **Testes**:
   - Escrever testes unitários para a `ViewModel` e testes de UI para o Compose (`ComposeTestRule`).
