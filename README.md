# Habit Tracker

An Android habit tracker built with Kotlin and Jetpack Compose for CIS4034-N Mobile App Development (Teesside University).
Track daily habits, build streaks, get reminders and see your progress over time.

## Author

Akhila Reddy Katemreddy (S3603252)

## Features

- Sign in and register with Firebase Authentication (email and password)
- Add, edit and delete habits with a name, colour, repeat days and optional reminder time
- Mark habits done for today and see daily progress
- Current and best streaks for every habit
- Statistics screen with a 30-day history grid per habit
- Daily reminders with WorkManager notifications
- Settings: light, dark or system theme, app lock (fingerprint or device PIN), notification settings and log out
- Adaptive layout: bottom navigation on phones, navigation rail on wide screens

## Technology

- Kotlin, Jetpack Compose, Material 3
- MVVM with StateFlow
- Room (SQLite) for habits and daily logs
- DataStore for theme and app lock settings
- WorkManager for reminders
- Firebase Authentication
- AndroidX Biometric
- JUnit unit tests (21 tests)

## Running the app

1. Open the project in Android Studio.
2. The file `app/google-services.json` is not stored in Git for security. Add your own:
   create a Firebase project, register an Android app with package `uk.ac.tees.mad.s3603252.habittracker`,
   enable Authentication with the Email/Password provider, download `google-services.json` and put it in the `app` folder.
   (The submitted ZIP already contains this file.)
3. Sync Gradle and run on an emulator or device (Android 8.0 or later).

Demo account for marking: `demo@habittracker.test` / `Habit@123`

## Tests

Run the unit tests with:

    ./gradlew testDebugUnitTest

They cover streak calculation, history calculation and weekday mask logic.

## Documentation

Sprint review documents and the test report are in the `Documentation` folder.

## Sprints

| Sprint | Focus | Tag |
|--------|-------|-----|
| 1 | Project setup, dependencies, Room database, navigation | sprint-1 |
| 2 | Today screen, add habit, edit and delete | sprint-2 |
| 3 | Streaks, history, reminders | sprint-3 |
| 4 | Firebase login, UI redesign | sprint-4 |
| 5 | Settings, theme, app lock, adaptive layout, tests, final polish | sprint-5 |

## Known limitation

Habits are stored on the device. Signing in with another account on the same phone shows the same local habits.
