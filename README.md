# Trešeta (Tresette) Score Counter

A native Android scorekeeping app for **Trešeta** (Italian: *Tresette*), built with **Kotlin** and **Jetpack Compose**. Designed to replace pen-and-paper scoring with fast, error-proof round entry, automatic tie-breaking, and custom playing-card visuals inspired by classic Triestine decks.

## Screenshots

<p align="center">
  <img src="docs/screenshots/scorepad-navy.png" alt="Trešeta scorepad — Triestine Navy theme" width="250" />
  &nbsp;&nbsp;
  <img src="docs/screenshots/scorepad-emerald.png" alt="Trešeta scorepad — Emerald Felt theme" width="250" />
  &nbsp;&nbsp;
  <img src="docs/screenshots/victory.png" alt="Trešeta victory screen with automatic tie-breaker" width="250" />
</p>

## Features

- **11-Point Round Validation** — Game points (*punti*) for **MI** and **VI** are linked so their sum always equals 11, preventing accidental miscalculations before saving a round.
- **Akuža (Bonus Points) Tracking** — Quick `+3` and `+4` bonus buttons per team with clear inline breakdown badges and one-tap reset.
- **Selectable Target Score** — Switch between **31** and **41** point matches at any time via the segmented control.
- **Live Scoreboard & Round Editing** — Card-styled scorepad with running totals, progress bars toward the target score, and tap-to-edit or delete for any previously saved round.
- **Automatic Tie-Breaking** — Resolves equal final scores by checking total points in the final round, and then game points (*punti*) in the final round.
- **Persistent Theme Switcher** — Two refined table themes persisted locally via `SharedPreferences`:
  - **Triestine Navy** (classic deep navy table, ivory card stock, cobalt/crimson/gold accents)
  - **Emerald Felt** (traditional green card table with emerald, crimson, and gold accents)
- **Custom Vector UI** — Table diamond-weave felt texture, Modiano-inspired Danari rosette, baroque filigree ornaments, and double-bordered playing-card frames drawn directly with Jetpack Compose `Canvas`.

## Tech Stack

- **Language:** Kotlin
- **UI Framework:** Jetpack Compose + Material 3 (Edge-to-Edge)
- **Graphics:** Custom Jetpack Compose `Canvas` vector components
- **State & Persistence:** Compose `rememberSaveable` with custom `listSaver`, `SharedPreferences` for theme preference
- **Testing:** JUnit 4 unit tests for scoring, tie-breaking, and theme persistence keys
- **Build System:** Gradle (Kotlin DSL, Version Catalog)

## Project Structure

```text
app/src/main/java/com/markodabro/treseta/
├── MainActivity.kt                  # Compose screens, scorepad UI, dialogs & victory screen
├── TresetaLogic.kt                  # Domain models, winner/tie-break logic & state saver
└── ui/
    ├── components/
    │   └── TriestineMotifs.kt       # Custom Canvas emblems, ornaments & table background
    └── theme/
        ├── Color.kt                 # Triestine Navy & Emerald Felt color palettes
        ├── Theme.kt                 # CompositionLocal palette provider & SharedPreferences
        └── Type.kt                  # Typography hierarchy

app/src/test/java/com/markodabro/treseta/
└── TressetaLogicTest.kt             # Unit tests for scoring, tie-breaking & theme fallback
```

## Getting Started

1. Clone the repository:
   ```bash
   git clone https://github.com/MarkoDabro/treseta-score-counter.git
   ```
2. Open the folder in **Android Studio** (or build from the terminal with JDK & Android SDK configured).
3. Run unit tests:
   ```bash
   ./gradlew testDebugUnitTest
   ```
4. Build a debug APK:
   ```bash
   ./gradlew assembleDebug
   ```

## License

This project is licensed under the MIT License — see the [LICENSE](LICENSE) file for details.
