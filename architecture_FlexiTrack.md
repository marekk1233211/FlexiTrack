# Architektura aplikacji FlexiTrack

> Customowy tracker celów dziennych (binarnych, liczbowych i czasowych) z motywacją w postaci streaków i heatmapy w stylu GitHuba. Pełna personalizacja ekranu głównego.

**Stack technologiczny (wykryty w projekcie):**
- Android (minSdk 26, targetSdk 36), Kotlin
- Jetpack Compose + Material 3
- `applicationId = com.example.flexitrack`
- Build: Gradle KTS + version catalog (`libs.versions.toml`)

**Wzorzec architektoniczny:** Clean Architecture + MVVM (warstwy: `data` / `domain` / `ui`), single-activity z nawigacją Compose.

**Legenda postępu:**
- `[ ]` — do wykonania
- `[x]` — zrobione
- Zadania ułożone w kolejności krok po kroku, w blokach modułowych — każdy moduł można domknąć przed pójściem dalej.

---

## 0. Setup projektu (fundament)

- [x] **0.1. Konfiguracja zależności** w `gradle/libs.versions.toml`
  - [x] Room (`androidx.room:room-runtime`, `room-ktx`, `room-compiler` przez `ksp`)
  - [x] KSP plugin (`com.google.devtools.ksp`)
  - [x] DataStore Preferences (`androidx.datastore:datastore-preferences`)
  - [x] Navigation Compose (`androidx.navigation:navigation-compose`)
  - [x] Lifecycle ViewModel Compose (`androidx.lifecycle:lifecycle-viewmodel-compose`)
  - [x] Hilt (opcjonalnie: `com.google.dagger:hilt-android`, `hilt-compiler`) lub ręczne DI
  - [x] Coroutines (`kotlinx-coroutines-android`)
  - [x] kotlinx-datetime (`org.jetbrains.kotlinx:kotlinx-datetime`) — do dat dziennych
- [x] **0.2. Struktura pakietów** w `app/src/main/java/com/example/flexitrack/`
  - [x] `core/` — utils, theme, design system
  - [x] `data/` — Room, DataStore, repozytoria (impl)
  - [x] `domain/` — modele, use case'y, interfejsy repozytoriów
  - [x] `ui/` — ekrany, ViewModele, komponenty Compose
  - [x] `di/` — moduły Hilt (jeśli wybrany)
- [x] **0.3. Theme & design tokens** (`core/theme/`)
  - [x] `Color.kt` — paleta + kolory heatmapy (5 odcieni intensywności + brak danych)
  - [x] `Type.kt`, `Theme.kt` — Material 3, wsparcie dynamic color i dark mode
- [x] **0.4. `FlexiTrackApplication.kt`** + rejestracja w `AndroidManifest.xml`
- [x] **0.5. Single Activity** (`MainActivity.kt`) — host dla Compose + `NavHost`

---

## 1. Warstwa `domain` (modele i kontrakty)

### 1.1. Modele domenowe (`domain/model/`)
- [x] **`GoalType`** (enum/sealed): `BINARY`, `NUMERIC`, `TIMER`
- [x] **`Goal`** — wspólne pola:
  - `id: Long`
  - `name: String`
  - `type: GoalType`
  - `unit: String?` (np. `ml`, `min`, `kroki`)
  - `targetValue: Double?` (dla NUMERIC i TIMER w sekundach; null dla BINARY)
  - `icon: String?`, `colorHex: String?`
  - `createdAt: LocalDate`
  - `archived: Boolean`
  - `sortOrder: Int`
- [x] **`GoalEntry`** — wykonanie celu w danym dniu:
  - `id: Long`, `goalId: Long`, `date: LocalDate`
  - `value: Double` (dla BINARY 0/1, dla NUMERIC ilość, dla TIMER sekundy)
  - `completed: Boolean` (czy osiągnięto target)
  - `updatedAt: Instant`
- [x] **`StreakInfo`**: `goalId: Long`, `currentStreak: Int`, `longestStreak: Int`, `lastCompletedDate: LocalDate?`
- [x] **`DayProgress`** (do heatmapy): `date: LocalDate`, `completionRatio: Float` (0.0–1.0), `goalsCompleted: Int`, `goalsTotal: Int`

### 1.2. Kontrakty repozytoriów (`domain/repository/`)
- [x] **`GoalRepository`**: `observeActiveGoals()`, `getGoal(id)`, `upsert(goal)`, `archive(id)`, `delete(id)`, `reorder(ids)`
- [x] **`GoalEntryRepository`**: `observeEntriesForDate(date)`, `observeEntriesForGoal(goalId, range)`, `upsertEntry(entry)`, `incrementValue(goalId, date, delta)`
- [x] **`StatsRepository`**: `observeStreak(goalId)`, `observeDailyProgress(range)`, `observeHeatmap(monthsBack)`
- [x] **`SettingsRepository`**: `observeHomeLayout()`, `setHomeLayout(layout)`, theme, week-start, reminder times

### 1.3. Use case'y (`domain/usecase/`)
- [x] `GetTodayGoalsUseCase` — zwraca cele + ich dzisiejsze wpisy
- [x] `LogBinaryGoalUseCase` — toggle yes/no
- [x] `LogNumericProgressUseCase` — dodaj ilość (np. +250 ml)
- [x] `LogTimerSessionUseCase` — dodaj sesję (np. +15 min) z auto-completion gdy `value >= target`
- [x] `CalculateStreakUseCase` — przelicza streak na bazie kolejnych dni z `completed = true`
- [x] `GetHeatmapDataUseCase` — agreguje `DayProgress` z ostatnich N tygodni
- [x] `GetGoalChartDataUseCase` — serie czasowe dla pojedynczego celu

---

## 2. Warstwa `data` (Room + DataStore)

### 2.1. Room database (`data/local/`)
- [x] **Entities:**
  - [x] `GoalEntity` (mapuje `Goal`, typ jako `String`)
  - [x] `GoalEntryEntity` (mapuje `GoalEntry`, unikalny indeks na `goalId + date`)
- [x] **Converters** (`LocalDateConverter`, `InstantConverter`)
- [x] **DAO:**
  - [x] `GoalDao` — `Flow<List<GoalEntity>>`, insert/update/delete/reorder
  - [x] `GoalEntryDao` — `Flow` po dacie / po `goalId` / zakres; upsert; agregacje SQL dla heatmapy (`SELECT date, AVG(completed) GROUP BY date`)
- [x] **`FlexiTrackDatabase`** (`@Database(entities=[...], version=1)`) + singleton
- [x] **Mappers** `entity <-> domain` w `data/mapper/`

### 2.2. DataStore (`data/preferences/`)
- [x] `SettingsDataStore` z polami:
  - [x] `homeScreenLayout: HomeLayout` (`TODAY_LIST`, `HEATMAP`, `MIXED`)
  - [x] `widgetOrder: List<HomeWidget>` (lista widoków do ułożenia)
  - [x] `themeMode`, `useDynamicColor`
  - [x] `weekStart: DayOfWeek`
  - [x] `reminderEnabled`, `reminderTime`

### 2.3. Implementacje repozytoriów (`data/repository/`)
- [x] `GoalRepositoryImpl`
- [x] `GoalEntryRepositoryImpl` (w środku oblicza `completed` na bazie `goal.targetValue`)
- [x] `StatsRepositoryImpl` (łączy DAO + obliczanie streaków w pamięci)
- [x] `SettingsRepositoryImpl`

### 2.4. DI (`di/`)
- [x] `DatabaseModule` — provide `FlexiTrackDatabase` + DAO
- [x] `RepositoryModule` — bind interfejsów do impl
- [x] `DataStoreModule`

---

## 3. Warstwa `ui` — nawigacja i design system

### 3.1. Nawigacja (`ui/navigation/`)
- [x] `FlexiDestinations` (sealed class): `Home`, `GoalDetails(goalId)`, `AddEditGoal(goalId?)`, `Stats`, `Settings`, `Customize`
- [x] `FlexiNavHost` z `NavController`
- [x] Bottom navigation: `Home` / `Stats` / `Settings` (opcjonalnie)

### 3.2. Design system (`ui/components/`)
- [x] `GoalProgressBar` (dla NUMERIC i TIMER)
- [x] `BinaryCheckTile`
- [x] `NumericIncrementTile` (przyciski `+`, `-`, custom step)
- [x] `TimerTile` (start/pause/stop + foreground service hook)
- [x] `StreakBadge` (płomień + liczba dni)
- [x] `HeatmapGrid` — siatka kwadratów 7 × N tygodni, kolor zależny od `completionRatio`
- [x] `LineChart` / `BarChart` — własne na Canvas Compose **lub** biblioteka (np. Vico)
- [x] `EmptyState`, `LoadingState`, `ErrorState`

---

## 4. Moduł: Cele (CRUD)

- [x] **4.1. Ekran `AddEditGoalScreen`**
  - [x] Pole `name`
  - [x] Wybór `GoalType` (segmented: Binarne / Liczbowe / Czasowe)
  - [x] Dynamiczne pola w zależności od typu:
    - BINARY — tylko nazwa
    - NUMERIC — `targetValue`, `unit` (ml, kroki, strony…)
    - TIMER — `targetValue` w minutach (zapis do sekund)
  - [x] Wybór koloru i ikony
- [x] **4.2. `GoalsViewModel`** — `StateFlow<GoalsUiState>`, akcje `onSave`, `onDelete`, `onArchive`
- [x] **4.3. Walidacja** (nazwa niepusta, target > 0 dla niebinarnych)
- [x] **4.4. Lista wszystkich celów** w Ustawieniach → możliwość archiwizacji i reorderingu (drag & drop)

---

## 5. Moduł: Logowanie postępu dziennego

- [x] **5.1. `TodayScreen`** — lista dzisiejszych celów (filtr: nie zarchiwizowane)
- [x] **5.2. `TodayViewModel`** — obserwuje `GetTodayGoalsUseCase`
- [x] **5.3. Interakcje wg typu:**
  - [x] BINARY → tap = toggle (`value = 1` / `0`)
  - [x] NUMERIC → przycisk `+step` / `-step` / pole szybkiego wpisania; pasek postępu do `target`
  - [x] TIMER → przycisk start/pause; po stopie dolicz sekundy do dziennego `value`
- [x] **5.4. Foreground Service dla TIMERA** (`core/timer/TimerService.kt`)
  - [x] Notyfikacja z aktualnym czasem
  - [x] Persist stanu w razie zabicia procesu
- [x] **5.5. Auto-completion**: gdy `value >= target` → `completed = true` + animacja confetti / haptic feedback

---

## 6. Moduł: Streaki i motywacja

- [x] **6.1. Algorytm `CalculateStreakUseCase`**
  - [x] Iteruj od dziś wstecz, dopóki dzień ma `completed = true`
  - [x] `currentStreak` = długość tej sekwencji
  - [x] `longestStreak` = max po historii
- [x] **6.2. `StreakBadge`** widoczny przy każdym celu na `TodayScreen`
- [x] **6.3. Globalny streak** (dzień, w którym wszystkie cele = completed) — opcjonalna metryka
- [x] **6.4. Powiadomienia motywacyjne**
  - [x] Codzienny reminder o niedokończonych celach (np. 20:00)
  - [x] `WorkManager` + `NotificationCompat`
  - [x] „You're on a 7-day streak!" co milestone (3, 7, 14, 30, 100)

---

## 7. Moduł: Statystyki i heatmapa

- [x] **7.1. `StatsScreen`** z zakładkami: `Overview`, `Per goal`
- [x] **7.2. Heatmapa (GitHub-like)** — `HeatmapGrid`
  - [x] 53 kolumny (tygodnie) × 7 wierszy (dni)
  - [x] Kolor: 0 / 1–25% / 26–50% / 51–75% / 76–100% celów dziennych
  - [x] Tap na komórkę → bottom sheet z listą celów z danego dnia
  - [x] Filtry: wszystkie cele / konkretny cel
- [x] **7.3. Wykresy per cel**
  - [x] Linia: wartość w czasie (NUMERIC, TIMER)
  - [x] Słupkowy: completion rate per tydzień / miesiąc
  - [x] Pie: % dni zaliczonych w okresie
- [x] **7.4. Karty podsumowań:** „This week", „This month", „All time" (średnia, najlepszy dzień, current streak)

---

## 8. Moduł: Customizacja ekranu głównego

> Kluczowy wymóg: user wybiera, co chce widzieć na home (lista zadań dziś vs heatmapa vs miks).

- [x] **8.1. `HomeLayout` (enum):** `TODAY_LIST`, `HEATMAP_FOCUSED`, `STATS_FOCUSED`, `CUSTOM`
- [x] **8.2. `HomeWidget` (sealed):** `TodayList`, `Heatmap`, `WeeklyChart`, `TopStreaks`, `QuickStats`
- [x] **8.3. `CustomizeScreen`**
  - [x] Lista dostępnych widgetów z toggle on/off
  - [x] Drag & drop do zmiany kolejności
  - [x] Wybór rozmiaru heatmapy (1/3/6/12 miesięcy)
  - [x] Preview na żywo na dole ekranu
- [x] **8.4. `HomeScreen` dynamiczny**
  - [x] `LazyColumn` renderujący `HomeWidget` po kolei z DataStore
  - [x] Każdy widget jako osobny Composable + ViewModel (lub jeden Home ViewModel z sub-stanami)
- [x] **8.5. Presets:** „Minimalist" (tylko TodayList), „Analyst" (Heatmap + Stats), „Streak hunter" (TopStreaks + TodayList)

---

## 9. Moduł: Ustawienia i preferencje

- [x] **9.1. `SettingsScreen`**
  - [x] Theme (System / Light / Dark) + Dynamic Color toggle
  - [x] Week start (Mon / Sun)
  - [x] Daily reminder (time picker + on/off)
  - [x] Zarządzanie celami (lista → edit/archive/delete)
  - [x] Eksport danych (JSON / CSV)
  - [x] Import danych
  - [x] Reset wszystkich danych (z dialogiem potwierdzenia)
- [x] **9.2. Backup/Restore** (lokalny plik via `SAF` — `ACTION_CREATE_DOCUMENT`)

---

## 10. Jakość, testy, polish

- [ ] **10.1. Testy jednostkowe** (`app/src/test/`)
  - [ ] `CalculateStreakUseCase`
  - [ ] Mappery `entity <-> domain`
  - [ ] Logika completion w `GoalEntryRepositoryImpl`
- [ ] **10.2. Testy instrumentalne** (`app/src/androidTest/`)
  - [ ] Migracje Room (gdy pojawi się v2)
  - [ ] Smoke test: dodanie celu → log → streak inkrementuje
- [ ] **10.3. UI testy Compose**
  - [ ] `TodayScreen` — toggle binarny aktualizuje stan
  - [ ] `HeatmapGrid` — renderuje poprawną liczbę komórek
- [ ] **10.4. Accessibility**
  - [ ] `contentDescription` na wszystkich ikonach
  - [ ] Min. touch target 48dp
  - [ ] TalkBack przejście po `TodayScreen`
- [ ] **10.5. Performance**
  - [ ] `remember` + `derivedStateOf` w heatmapie
  - [ ] Paging dla długich list wpisów (jeśli > 1k)
- [ ] **10.6. ProGuard / R8** — reguły dla Room i kotlinx-datetime
- [ ] **10.7. Ikona aplikacji + splash screen** (`androidx.core:core-splashscreen`)

---

## 11. Roadmapa wydań (milestones)

- [ ] **M1 — MVP "log & see":** sekcje 0–5 (cele + logowanie dzienne)
- [ ] **M2 — "motivation":** sekcje 6–7 (streaki + heatmapa + statystyki)
- [ ] **M3 — "make it yours":** sekcje 8–9 (customizacja + ustawienia)
- [ ] **M4 — "production-ready":** sekcja 10 (testy + a11y + polish) + Play Store release

---

## 12. Mapa zależności między modułami

```
0. Setup
   ↓
1. Domain models  ←──────────┐
   ↓                          │
2. Data (Room, DataStore)     │
   ↓                          │
3. Nawigacja + design system  │
   ↓                          │
4. CRUD celów ────────────────┤
   ↓                          │
5. Logowanie postępu ─────────┤
   ↓                          │
6. Streaki      7. Statystyki │
        ↓            ↓        │
        └──→ 8. Customizacja ─┘
                  ↓
              9. Ustawienia
                  ↓
              10. Polish
```

---

**Następny krok:** zacznij od sekcji **0 (Setup)** i przejdź modułowo. Po każdej zaznaczonej sekcji aplikacja powinna być w stanie działającym (buildable + runnable).
