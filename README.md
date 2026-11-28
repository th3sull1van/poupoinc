<div align="center">

<img src="docs/assets/poupOinc-icon.svg" width="120" alt="PoupOinc Icon" />

# PoupOinc — Meu Cofrinho

**Cofrinho pessoal nativo para Android em Kotlin, Jetpack Compose e Material 3 Expressive.**

[![GitHub Release](https://img.shields.io/github/v/release/th3sull1van/poupoinc?style=for-the-badge&color=D81B60)](https://github.com/th3sull1van/poupoinc/releases/latest)

[![Android CI](https://github.com/th3sull1van/poupoinc/actions/workflows/android-ci.yml/badge.svg)](https://github.com/th3sull1van/poupoinc/actions/workflows/android-ci.yml)
[![License: GPL v3](https://img.shields.io/github/license/th3sull1van/poupoinc?color=blue)](LICENSE)
![Android API](https://img.shields.io/badge/Android-API%2026%2B%20%7C%20Target%2036-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.3.21-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202026.11.01-4285F4?logo=jetpackcompose&logoColor=white)
![Material 3 Expressive](https://img.shields.io/badge/Material%203%20Expressive-1.5.0-D81B60)

</div>

---

## ⬇️ Baixar APK

Baixe a versão mais recente do **PoupOinc** pronta para instalar no seu dispositivo Android (**Android 8.0 / API 26 ou superior**):

👉 **[Baixar último APK no GitHub Releases](https://github.com/th3sull1van/poupoinc/releases/latest)**

> Cada release inclui o arquivo `PoupOinc-v*.apk` assinado e pronto para instalação, acompanhado do checksum `.sha256` para verificação de integridade.

---

## Capturas de Tela

<div align="center">
<table>
  <tr>
    <td align="center">
      <img src="docs/screenshots/home-light.png" width="220" alt="Cofrinho (Tema Claro)" /><br />
      <sub><b>Cofrinho — Tema Claro</b></sub>
    </td>
    <td align="center">
      <img src="docs/screenshots/home-dark.png" width="220" alt="Cofrinho (Tema Escuro)" /><br />
      <sub><b>Cofrinho — Tema Escuro</b></sub>
    </td>
    <td align="center">
      <img src="docs/screenshots/statement-chart.png" width="220" alt="Extrato e Evolução" /><br />
      <sub><b>Extrato & Evolução</b></sub>
    </td>
  </tr>
  <tr>
    <td align="center">
      <img src="docs/screenshots/calendar-month.png" width="220" alt="Calendário Mensal" /><br />
      <sub><b>Calendário Mensal</b></sub>
    </td>
    <td align="center">
      <img src="docs/screenshots/calendar-day-details.png" width="220" alt="Detalhes do Dia" /><br />
      <sub><b>Detalhes do Dia</b></sub>
    </td>
    <td align="center">
      <img src="docs/screenshots/settings-export.png" width="220" alt="Exportação e Configurações" /><br />
      <sub><b>Exportação & Configurações</b></sub>
    </td>
  </tr>
</table>
</div>

---

## Funcionalidades

- **Porquinho Animado com Física de Molas**: ilustração vetorial em `Canvas` dentro de forma orgânica (`MaterialShapes.Cookie9Sided`), com animação de quique (`Spring.DampingRatioMediumBouncy`), moeda dourada caindo ao depositar e reação ao toque com som de *"oinc"*.
- **Meta com Progresso Expressivo**: barra ondulada **`LinearWavyProgressIndicator`** do Material 3 Expressive, percentual alcançado em tempo real, edição rápida da meta com atalhos e celebração com confetes + fanfarra ao atingir 100%.
- **Precisão Monetária em Centavos (`Long`)**: todos os valores em Real Brasileiro (`pt-BR`) são armazenados e calculados em inteiros (`Long` centavos — sem ponto flutuante), com bloqueio automático de retiradas maiores que o saldo disponível.
- **Gráfico Interativo de Evolução**: curva de área em `Canvas` com filtros de período (`7D`, `30D`, `Tudo`), linha de referência da meta e tooltip interativo ao tocar ou arrastar sobre os pontos.
- **Extrato Completo com Desfazer**: busca por motivo, filtros por tipo (`Todos`, `Depósitos`, `Retiradas`), agrupamento por data com saldo após cada movimentação, edição de motivo e exclusão com recálculo atômico do histórico e ação **"Desfazer"** na Snackbar.
- **Calendário Mensal & Detalhes Diários**: navegação fluida por gesto (`HorizontalPager`) ou botões, KPIs mensais (*Guardado*, *Retirado* e *Balanço do mês*), indicadores diários com badges compactos e painel animado com as movimentações da data selecionada.
- **Efeitos Sonoros & Feedback Háptico**: `SoundPool` com 4 efeitos WAV embutidos (depósito, retirada, meta atingida e *oinc*), respeitando o modo silencioso do sistema e os controles independentes de som e vibração.
- **Exportação & Backup Local**: exportação de extrato em **CSV** (UTF-8 com BOM) e **PDF** (A4 paginado com `PdfDocument`), além de **Backup e Restauração em JSON** via *Storage Access Framework* (SAF).
- **Tema Personalizável**: alternância entre **Sistema**, **Claro** e **Escuro**, suporte a **Dynamic Color** (Material You no Android 12+) e interface *edge-to-edge* com *Predictive Back*.

---

## Arquitetura & Stack

O aplicativo segue uma arquitetura em camadas limpa (UI -> ViewModel -> Repository -> Room/DataStore) com injeção manual de dependências via `AppContainer`, 100% offline-first.

| Camada / Área | Tecnologia |
| :--- | :--- |
| **Linguagem & Build** | Kotlin `2.3.21`, Gradle `9.8.1`, AGP `9.5.3`, KSP `2.3.14` |
| **UI & Design System** | Jetpack Compose (`BOM 2026.11.01`), **Material 3 Expressive `1.5.0`** (`MaterialExpressiveTheme`, `MotionScheme.expressive()`, `NavigationSuiteScaffold`) |
| **Persistência** | Room `2.8.5` (SQLite com transações atômicas) e DataStore Preferences `1.3.0` |
| **Serialização & Assíncrono** | `kotlinx.serialization` `1.11.0`, Kotlin Coroutines & Flow `1.11.0` |
| **Áudio & Exportação** | `SoundPool` (`res/raw/*.wav`), `android.graphics.pdf.PdfDocument`, SAF (`CreateDocument` / `OpenDocument`) |
| **Testes** | JUnit 4 + `kotlinx-coroutines-test` + `room-testing` (18 testes unitários) |

### Estrutura de Pacotes (`app/src/main/java/com/poupoinc/app/`)

```text
com.poupoinc.app
├── MainActivity.kt                  # Edge-to-edge, tema reativo e toggle global de háptico
├── PoupOincApplication.kt           # Inicialização do AppContainer
├── di/
│   └── AppContainer.kt              # Grafo manual de dependências
├── domain/
│   ├── audio/                       # SoundEffectsManager (SoundPool)
│   ├── model/                       # PiggyBank, PiggyTransaction, MonthlySummary, UserPreferences...
│   └── util/                        # CurrencyFormatter (Long cents pt-BR) e CalendarAggregator
├── data/
│   ├── export/                      # ExportFormatter (CSV / JSON) e PdfReportGenerator
│   ├── local/                       # Room Database, DAOs e Entities
│   ├── preferences/                 # UserPreferencesRepository (DataStore)
│   └── repository/                  # PiggyBankRepository (operações atômicas e recálculo)
└── ui/
    ├── theme/                       # Paleta PoupOinc, cores semânticas, tipografia tnum e shapes
    ├── components/                  # AnimatedPiggyBank, GoalProgressSection, EvolutionAreaChart, ConfettiOverlay...
    ├── home/                        # Tela Cofrinho, sheets de movimentação/meta e diálogo de zerar
    ├── statement/                   # Tela Extrato & Evolução e TransactionDetailSheet
    ├── calendar/                    # Tela Calendário, MonthCalendarGrid e DayDetailsPanel
    ├── settings/                    # ExportAndSettingsSheet (CSV/PDF/JSON, tema, som e háptico)
    └── navigation/                  # AppDestination e PoupOincNavShell
```

---

## Como Compilar e Testar

### Pré-requisitos
- **JDK 17 a 25** (recomendado Temurin 21 ou 25)
- **Android SDK** com `platforms;android-37.2` e `build-tools;37.0.0` (a variável `ANDROID_HOME` ou o arquivo `local.properties` apontando para o SDK)

### Comandos

```bash
# Executar os testes unitários
./gradlew testDebugUnitTest

# Compilar o APK de depuração
./gradlew assembleDebug

# Executar o Android Lint
./gradlew lintDebug
```

No Windows (PowerShell):

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug lintDebug
```

O APK gerado estará disponível em `app/build/outputs/apk/debug/app-debug.apk`.

---

## 📄 Licença

Este projeto é software livre e está licenciado sob os termos da **GNU General Public License v3.0 (GPLv3)**. Consulte o arquivo [LICENSE](LICENSE) para mais detalhes.
