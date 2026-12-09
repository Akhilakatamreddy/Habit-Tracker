cat > Documentation/sprint-1-review.md <<'EOF'
# Sprint 1 Review: Project Foundation

**Module:** CIS4034-N Mobile App Development
**Dates:** START1 to END1
**Tag:** `sprint-1` (commit 96e558e)

## Sprint goal
Set up the project so that every later feature has a place to go: repository, board, navigation and local database.

## Cards
| Card | Description | Status |
|---|---|---|
| S1-01 | Git repository, README and Trello board | Done |
| S1-02 | Splash screen | Done |
| S1-03 | Bottom navigation with Home, Add, Stats and Settings | Done |
| S1-04 | Dependencies (Compose, Navigation, Lifecycle, Room, DataStore) | Done |
| S1-05 | Room database with Habit and HabitLog tables | Done |
| S1-06 | Repository, AppContainer and Application class | Done |
| S1-07 | Package structure and navigation clean-up | Done |

## What was built
- Android Studio project (Kotlin, Jetpack Compose, Material 3).
- MVVM structure: data (Room, repository), ui (screens), util.
- Room database `habit_tracker.db` with two tables: `habits` and `habit_logs` (foreign key with cascade delete).
- `AppContainer` provides the database and repository to ViewModels (manual dependency injection).
- Navigation Compose with a `Screen` sealed class and a bottom navigation bar.

## Problems and fixes
- Gradle and KSP errors with the new Android Gradle Plugin 9. Fixed by using a matching KSP version and a gradle.properties setting.
- Room files were created as the wrong file type, and some code was pasted into the wrong file. Fixed by recreating the files and moving them into the correct packages.
- Work was committed on `main` instead of a feature branch. Fixed, and from then on a branch is created before editing.

## Retrospective
**Went well:** Clear package structure. The Git history shows one branch per card.
**To improve:** Create the branch before coding. Read build errors from the first `e:` line.

## Evidence
![Trello board at the end of Sprint 1](screenshots/sprint1-trello.png)
![App running with bottom navigation](screenshots/sprint1-navigation.png)
Git history: `git log --oneline sprint-1`

## Tutor sign-off
Name: ____________  Date: ____________  Comments: ____________
EOF




cat > Documentation/sprint-2-review.md <<'EOF'
# Sprint 2 Review: Core Habit Features

**Module:** CIS4034-N Mobile App Development
**Dates:** START2 to END2
**Tag:** `sprint-2` (commit 72f298c)

## Sprint goal
The user can create habits, see today's habits, tick them off, edit them and delete them.

## Cards
| Card | Description | Status |
|---|---|---|
| S2-01 | Home screen shows today's habits | Done |
| S2-02 | Add habit form: name, colour and weekdays | Done |
| S2-03 | Tick a habit as done for today (saved in the database) | Done |
| S2-04 | Edit and delete habits, with a confirmation dialog | Done |

## What was built
- Home screen lists only the habits scheduled for today, filtered by a weekday bit mask (`DayMask`).
- Add form with a name field, six colours and weekday chips. It validates an empty name and no days selected.
- Ticking a habit stores a `HabitLog` row for today. Unticking removes it.
- Edit reuses the Add form, filled with the saved values (route `edit_habit/{habitId}`).
- Delete asks for confirmation and removes the habit and its logs.

## Problems and fixes
- `DayMask` could not be found after creating it in the wrong package. Fixed by moving it to `util`.
- A button was missing its content lambda. Fixed.
- Some commits went to `main` by mistake. Fixed with a branch at the commit and a reset.

## Retrospective
**Went well:** Features were built in small steps, each committed on its own branch.
**To improve:** Run the app after every step so mistakes are caught earlier.

## Evidence
![Trello board at the end of Sprint 2](screenshots/sprint2-trello.png)
![Home screen with today's habits](screenshots/sprint2-home.png)
![Add habit form](screenshots/sprint2-add.png)
Git history: `git log --oneline sprint-2`

## Tutor sign-off
Name: ____________  Date: ____________  Comments: ____________
EOF




cat > Documentation/sprint-3-review.md <<'EOF'
# Sprint 3 Review: Streaks, History and Reminders

**Module:** CIS4034-N Mobile App Development
**Dates:** START3 to END3
**Tag:** `sprint-3` (commit 32f6f07)

## Sprint goal
Keep the user motivated: show streaks, a 30-day history, and send daily reminders.

## Cards
| Card | Description | Status |
|---|---|---|
| S3-01 | Current and best streaks, with unit tests | Done |
| S3-02 | Stats screen with a 30-day history for each habit | Done |
| S3-03 | Reminder time on each habit, with a daily notification | Done |

## What was built
- `StreakCalculator`: counts consecutive scheduled days. Days that are not scheduled are skipped, and an unticked today does not break the streak. 7 unit tests.
- `HistoryCalculator`: gives each of the last 30 days a status (Done, Missed, Open or Not scheduled). Days before the habit was created are ignored. 7 unit tests.
- Stats screen with one card per habit, showing completion and a 30-day grid. Habits can be deleted there.
- Reminders: a time picker on the Add and Edit form, a notification channel, the Android 13 notification permission, and WorkManager scheduling the next reminder each day. A reminder is only shown if the habit is due today and not yet done.

## Problems and fixes
- Reminders did not pop up on screen. Fixed with a high-importance notification channel.
- Stats grid squares were invisible because they matched the card colour. Fixed with contrasting colours.
- New habits showed "0 of 25 days". Fixed by starting the history at the creation date.

## Retrospective
**Went well:** The calculators are plain Kotlin and easy to unit test.
**To improve:** Compose previews did not render in Android Studio. Parked, and testing was done on the emulator.

## Evidence
![Trello board at the end of Sprint 3](screenshots/sprint3-trello.png)
![Streaks on the Home screen](screenshots/sprint3-streaks.png)
![Stats screen with 30-day history](screenshots/sprint3-stats.png)
![Reminder notification](screenshots/sprint3-reminder.png)
![Unit tests passing](screenshots/sprint3-tests.png)
Git history: `git log --oneline sprint-3`

## Tutor sign-off
Name: ____________  Date: ____________  Comments: ____________
EOF





# Sprint 4 Review

Sprint goal: add user accounts and a settings screen.

## Completed
- S4-01 Firebase setup
- S4-02 Register, login and logout with Firebase Authentication
- S4-03 Light, dark or system theme switch, saved with DataStore

## Decision
Firestore sync was removed from scope. Firebase Authentication is the backend service and Room is the data storage.

## Problems and fixes
- Firebase version 35 did not match our Kotlin version. Fixed by using version 34.17.0.
- Sign-up gave CONFIGURATION_NOT_FOUND. Fixed by enabling Email/Password in the Firebase console.

## Tutor sign-off
Name: ____________  Date: ____________

