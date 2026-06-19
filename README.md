# Word Puzzle Game — Android (Wordscapes-style)

A production-ready Android word puzzle game built with Kotlin and Jetpack Compose, featuring a Canvas-based letter wheel, crossword grid, and 20 hand-crafted levels.

---

## Architecture

### Clean Architecture (3 Layers)

```
app/
├── data/
│   ├── local/           # DataStore preferences
│   ├── model/           # JSON data models (Gson)
│   └── repository/      # Repository implementations
├── domain/
│   ├── model/           # Pure Kotlin domain models
│   ├── repository/      # Repository interfaces
│   └── usecase/         # Business logic use cases
├── presentation/
│   ├── gameplay/        # Game screen, ViewModel, CrosswordGrid, LetterWheel
│   ├── home/            # Home screen + ViewModel
│   ├── levelselect/     # Level select screen + ViewModel
│   ├── pause/           # Pause dialog
│   └── theme/           # Material 3 theme, colors, typography
├── navigation/          # NavHost + sealed Screen routes
└── di/                  # Hilt modules
```

### MVVM Pattern
- Each screen has a dedicated `ViewModel` injected via Hilt.
- ViewModels expose `StateFlow<UiState>` — never expose mutable state directly.
- UI observes state via `collectAsStateWithLifecycle()` for lifecycle-aware collection.

### SOLID Principles
- **S**: Each use case has exactly one responsibility (e.g., `ValidateWordUseCase`, `BuildCrosswordUseCase`).
- **O**: `GameRepository` interface allows swapping implementations without changing consumers.
- **L**: `WordResult` sealed class allows exhaustive handling without casting.
- **I**: Repository interface is split from its implementation.
- **D**: All dependencies injected via Hilt — no `new` keyword in production code.

---

## Gesture Handling

### Letter Wheel Swipe
The `LetterWheel` composable uses `detectDragGestures` from Compose's pointer input API:

1. **`onDragStart`**: Hit-test the touch point against all letter circle positions (Euclidean distance < 1.5× radius). If a letter is hit, add it to the selection list.
2. **`onDrag`**: On every drag event, re-run the hit test against the current pointer position. If a new letter (not already in the list) is under the pointer, append it — preventing duplicates naturally.
3. **`onDragEnd`**: Submit the accumulated word string for validation and clear the drag state.
4. **`onDragCancel`**: Clear all selection state silently.

Letter positions are calculated once per composition using trigonometry:
```
angle = (2π × index / letterCount) − π/2
x = centerX + radius × cos(angle)
y = centerY + radius × sin(angle)
```

A connecting line is drawn between consecutive selected letters, plus a "rubber-band" line from the last selected letter to the current drag offset. All drawing is done in a single `Canvas` composable for 60 FPS performance.

---

## State Management

### Game State Survival

| Scenario | Mechanism |
|---|---|
| Screen rotation | `SavedStateHandle` caches `foundWords`, `foundBonusWords`, `score` |
| App backgrounded | `DataStore` persists full `LevelProgress` on every word find |
| Process recreation | Both `SavedStateHandle` (fast) + `DataStore` (authoritative) |
| Configuration changes | `ViewModel` survives via `HiltViewModel` + `rememberNavController` |

### StateFlow Strategy
- `GameplayViewModel` uses a single `MutableStateFlow<GameUiState>` sealed class.
- `LevelSelectViewModel` combines two flows (`levels` + `progress`) using `combine {}` into a single derived `StateFlow`.
- No mutable global variables. All state lives in ViewModels.

```kotlin
sealed class GameUiState {
    object Loading : GameUiState()
    data class Playing(val gameState: GameState) : GameUiState()
    data class Error(val message: String) : GameUiState()
}
```

---

## JSON Level Structure

Levels are stored in `app/src/main/assets/levels.json`:

```json
{
  "levels": [
    {
      "id": 1,
      "difficulty": "EASY",
      "letters": ["C", "A", "T"],
      "words": ["CAT", "AT", "ACT"],
      "bonusWords": ["TAC"]
    }
  ]
}
```

| Field | Type | Description |
|---|---|---|
| `id` | Int | Unique level identifier (1–20) |
| `difficulty` | String | `EASY`, `MEDIUM`, `HARD`, or `EXPERT` |
| `letters` | String[] | Letters shown on the wheel (3–7) |
| `words` | String[] | Required words to complete the level |
| `bonusWords` | String[] | Optional extra words for bonus points |

### Difficulty Progression
| Levels | Difficulty | Letters | Words |
|---|---|---|---|
| 1–5 | EASY | 3 | 2–3 |
| 6–10 | MEDIUM | 4 | 4–7 |
| 11–15 | HARD | 5 | 8–16 |
| 16–20 | EXPERT | 6–7 | 12–26 |

---

## Scoring
- Each valid word earns `word.length × 10` points.
- Each bonus word earns `word.length × 15` points.
- Score is persisted to DataStore on every word discovery.

---

## Navigation

```
Home ──→ LevelSelect ──→ Gameplay
                              ↕ (Back = Pause Dialog)
                         PauseDialog
                              ├─ Resume → back to Gameplay
                              ├─ Restart → reload same level
                              └─ Exit → LevelSelect (clears back stack)
```

- `NavHost` with `AnimatedContentTransitionScope` slide transitions.
- `launchSingleTop = true` on all navigations to prevent duplicate screens.
- Back press inside `GameplayScreen` handled by `BackHandler` → triggers pause.

---

## Tech Stack

| Library | Version | Purpose |
|---|---|---|
| Kotlin | 2.0.20 | Language |
| Jetpack Compose BOM | 2024.09.03 | UI framework |
| Navigation Compose | 2.8.2 | Screen routing |
| Hilt | 2.52 | Dependency injection |
| DataStore Preferences | 1.1.1 | Progress persistence |
| Gson | 2.11.0 | JSON parsing |
| Coroutines | 1.9.0 | Async operations |
| Material 3 | via BOM | Design system |

---

## Building & Running

### Prerequisites
- Android Studio Ladybug (2024.2+)
- JDK 11+
- Android SDK 26+

### Steps
```bash
# Clone/open project in Android Studio
# Sync Gradle files
# Run on device or emulator (API 26+)
./gradlew assembleDebug
```

---

## Performance Notes
- `CrosswordGrid` uses `BoxWithConstraints` to calculate cell size once — no unnecessary recompositions.
- `LetterWheel` positions are computed in `remember(letters)` — stable across recompositions.
- `StateFlow` with `SharingStarted.WhileSubscribed(5000)` stops upstream work 5s after last collector.
- `collectAsStateWithLifecycle()` pauses collection when the app is backgrounded.
- Confetti uses a flat list of pre-generated particles animated via a single `Animatable` float — no per-particle coroutines.
