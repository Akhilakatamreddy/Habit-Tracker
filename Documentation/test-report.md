# Test Report: Habit Tracker

## 1. Unit tests (JUnit 4)
Run with `./gradlew testDebugUnitTest`.

| Test class | What it checks | Tests |
|---|---|---|
| StreakCalculatorTest | Current and best streaks, unscheduled days skipped, an unticked today does not break the streak | 7 |
| HistoryCalculatorTest | 30-day history statuses, days before creation ignored | 7 |
| DayMaskTest | Weekday bit mask: all days, first and last bit, weekdays only | 6 |
| **Total** | | **20 passed** |

![Unit test results](screenshots/unit-tests.png)

## 2. Manual tests (on the emulator)
| ID | Feature | Steps | Expected result | Result |
|---|---|---|---|---|
| M1 | Register | Create account with email and password | Lands on Home, user appears in Firebase console | Pass |
| M2 | Login | Log out, then log in with the same details | Lands on Home | Pass |
| M3 | Wrong password | Log in with a wrong password | Error message shown | Pass |
| M4 | Stay logged in | Close and reopen the app | Goes straight to Home | Pass |
| M5 | Add habit | Add a habit with name, colour and weekdays | Appears on Home on scheduled days | Pass |
| M6 | Validation | Save with an empty name | "Please enter a name" shown | Pass |
| M7 | Tick habit | Tap the circle on Home | Habit marked done, streak updates | Pass |
| M8 | Edit habit | Tap a habit, change its name, save | Change shown on Home | Pass |
| M9 | Delete habit | Tap delete, confirm | Habit and history removed | Pass |
| M10 | Stats | Open Stats | Summary tiles and 30-day grid shown | Pass |
| M11 | Reminder | Set a reminder a minute ahead, wait | Notification appears | Pass |
| M12 | Persistence | Add a habit, close the app, reopen | Habit is still there | Pass |
| M13 | Theme | Settings, choose Dark, restart the app | Dark theme still applied | Pass |
| M14 | Adaptive layout | Rotate the emulator | Side rail replaces the bottom bar | Pass |

Change any "Pass" to "Fail" if a test did not work, and add a note on how it was fixed. Only keep "Pass" for tests you really ran.

## 3. Known limitations
- Habits are stored per device, not per account.
- Compose previews did not render in the author's Android Studio, so screens were checked on the emulator.