# Lapline

A dark-themed fitness tracker: log activities (type, duration, calories, steps), see today's
totals, a 7-day bar chart, week stats, and manage daily goals. Built with Kotlin, XML views,
and Firebase (anonymous auth + Firestore) so data syncs across app restarts with no login screen.

## What's in the project

```
app/src/main/java/com/arex/lapline/
  MainActivity.kt          <- NEW: wires everything together
  model/Entry.kt, DayTotals.kt, Goals.kt
  adapter/EntryAdapter.kt
  repository/FitnessRepository.kt
  viewmodel/FitnessViewModel.kt
  util/DateUtils.kt

app/src/main/res/layout/
  activity_main.xml         <- NEW: header, today card, week chart, stats, entry list, FAB
  item_entry.xml             (yours, namespaces cleaned up)
  item_bar.xml                (yours, namespaces cleaned up)
  row_stat.xml                (yours, namespaces cleaned up)
  dialog_add_entry.xml      <- NEW
  dialog_goals.xml          <- NEW

app/src/main/res/drawable/
  divider_bottom.xml         (yours)
  bg_input.xml, bg_card.xml, bg_bar_lime.xml, dot.xml   <- NEW

app/src/main/res/values/
  colors.xml, strings.xml, themes.xml   <- NEW
```

## Required setup before it will build & run

0. **Gradle wrapper jar.** This project ships `gradlew`, `gradlew.bat`, and
   `gradle/wrapper/gradle-wrapper.properties` (pinned to Gradle 8.7, matching AGP 8.5.2), but
   *not* the binary `gradle-wrapper.jar` itself — I don't have network access to fetch it.
   You don't need to do anything if you open the project in Android Studio: it detects the
   missing jar and offers to regenerate it (or does so automatically on first sync). For a
   command-line build, generate it once with a local Gradle install:
   ```
   gradle wrapper --gradle-version 8.7
   ```
   then commit the resulting `gradle/wrapper/gradle-wrapper.jar`.

1. **Open in Android Studio** (Koala/2024.1+ recommended) — "Open an existing project" and
   point it at the `Lapline/` folder.

2. **Replace the Firebase config.** `app/google-services.json` in this project is a
   **placeholder and will not work.** Steps:
   - Go to the [Firebase console](https://console.firebase.google.com), create a project.
   - Add an Android app with package name `com.arex.lapline`.
   - Download the real `google-services.json` and overwrite `app/google-services.json` with it.
   - In the Firebase console, enable **Authentication > Sign-in method > Anonymous**.
   - Enable **Firestore Database** (start in test mode while developing).

3. **Firestore security rules** — for real use, lock data to the signed-in user, e.g.:
   ```
   rules_version = '2';
   service cloud.firestore {
     match /databases/{database}/documents {
       match /users/{uid}/{document=**} {
         allow read, write: if request.auth != null && request.auth.uid == uid;
       }
     }
   }
   ```

4. **Sync Gradle** and run. First launch signs in anonymously and creates
   `users/{uid}/entries` and `users/{uid}/meta/goals` in Firestore automatically the first
   time you add an entry or save goals.

## Notes on what MainActivity does

- Observes `FitnessViewModel.todayEntries` → binds into the `RecyclerView` via your `EntryAdapter`.
- Observes `todayTotals` → fills the steps/calories/minutes numbers in the today card.
- Observes `weekSummary` → inflates 7 `item_bar` views into `weekChartContainer`, scaling each
  bar's height by that day's calories relative to the week's max, and labels each with
  `DateUtils.dayLabel`.
- Observes `goals` → re-renders a `row_stat` list (`statsContainer`) with week totals and goals.
- The **+** FAB opens `dialog_add_entry` (type spinner + duration/calories/steps) and calls
  `viewModel.addEntry(...)`.
- The gear icon opens `dialog_goals`, pre-filled with current goals, and calls
  `viewModel.saveGoals(...)`.

Gradle/AGP/Kotlin/Firebase BOM versions in the build files were current as of my last
knowledge update — if Gradle sync flags anything outdated, bump to whatever Android Studio
suggests.
