<div align="center">

<img src="web/icon-192.png" width="96" alt="Focus app icon">

# Focus

**A clean, private Pomodoro timer for Android, with labels, statistics, backups and custom alerts.**

[![Build APK](https://github.com/pranavachudha/Focus/actions/workflows/build-apk.yml/badge.svg)](https://github.com/pranavachudha/Focus/actions/workflows/build-apk.yml)
![Platform](https://img.shields.io/badge/platform-Android%208.0%2B-3ddc84)
![License](https://img.shields.io/badge/license-MIT-blue)

</div>

<p align="center">
  <img src="docs/screenshots/timer.png" width="22%" alt="Timer, light">
  <img src="docs/screenshots/stats.png" width="22%" alt="Statistics, light">
  <img src="docs/screenshots/goals.png" width="22%" alt="Goals, light">
  <img src="docs/screenshots/settings.png" width="22%" alt="Settings, light">
</p>

<p align="center">
  <img src="docs/screenshots/timer-dark.png" width="22%" alt="Timer, dark">
  <img src="docs/screenshots/stats-dark.png" width="22%" alt="Statistics, dark">
  <img src="docs/screenshots/goals-dark.png" width="22%" alt="Goals, dark">
  <img src="docs/screenshots/settings-dark.png" width="22%" alt="Settings, dark">
</p>

<p align="center">
  <img src="docs/screenshots/timer-dim.png" width="22%" alt="Timer, dim">
  <img src="docs/screenshots/stats-dim.png" width="22%" alt="Statistics, dim">
  <img src="docs/screenshots/goals-dim.png" width="22%" alt="Goals, dim">
  <img src="docs/screenshots/settings-dim.png" width="22%" alt="Settings, dim">
</p>

<p align="center">
  <img src="docs/screenshots/palettes.png" width="90%" alt="Color palettes: Sage, Ocean, Lavender and Blush">
</p>

<p align="center">
  <img src="docs/screenshots/recap.png" width="90%" alt="Monthly recap shown as tap-through story slides">
</p>

<p align="center">
  <img src="docs/screenshots/recap-year.png" width="90%" alt="Year in focus recap">
</p>

## Why Focus?

The Pomodoro technique is simple: work in short, focused sprints and rest between them. Focus keeps the app just as simple. There are no accounts, no ads, no subscriptions and no internet permission. Everything is stored on your phone, and every feature is available from the start.

## Features

**Timer**
- Focus, short break and long break phases with a progress ring that takes the color of your current label
- Adjustable lengths (focus up to 120 min, short break up to 30, long break up to 60) and 1 to 8 focus sessions before a long break; inputs are clamped so the layout never breaks
- Auto-start the next session, skip a phase, add a minute, or reset
- Stopping or skipping early saves the time you already focused
- Starts fresh every day: an unfinished cycle from yesterday resets to focus session 1 (any paused focus time is kept)
- Accurate even when the app is in the background, because the timer is based on timestamps rather than ticks

**Labels**
- Unlimited colored labels (Work, Study, Reading, or anything else)
- Optional daily goal per label (Settings, Labels, Goal). The timer screen shows a second progress bar in the label's color, and it turns gold when you hit it
- Pick a label on the timer screen by swiping an endless, fading carousel: whatever sits in the middle is the current label
- Rename, recolor (tap a label's dot) and delete labels at any time

**Statistics and history**
- Today, 7 days, 30 days and all-time views
- Simple cards for Today, 7 days and 30 days (focused time, sessions, daily average, best day). The All view adds longest streak, days you reached your goal, days focused and longest session
- 7-day bar chart and a per-label breakdown
- GitHub-style streak heatmap of the last 22 weeks: square shade shows how close each day got to your daily goal, with current and longest streak
- Daily goal progress bar on the timer screen, with a gold star when you reach it. The top bar shows a flame with your current streak and a star with how many days you have reached your goal
- Full history grouped by day, with manual add, edit and delete of sessions

**Recaps**
- A story-style recap, like a WhatsApp status, with a big bouncing emoji on every slide, floating emoji and confetti bursts when you hit a milestone. Tap to go forward, tap the left side to go back, hold to pause, swipe down to close
- A monthly recap with total focus time and the change from last month, days you showed up, longest streak, goals reached, your best day, where your time went and your peak hour. A "Month" button appears in the top bar for the first 3 days of each month
- A year-end recap with much more: hours and days of focus, month by month chart, streaks, goals, biggest day, top labels, favorite weekday, whether you are an early bird or night owl, and a typical focus day. A "Year" button, with a shimmering legendary look, appears in the top bar during the first week of January
- A weekly report, "Your week in focus": total time and change from the week before, days you showed up, goals reached, which label goals you met, best day, top labels and peak hour. A "Week" button appears in the top bar on Sundays and Mondays
- Recap messages match your effort: gentle and encouraging for a light period, "keep up the good work" for a steady one, and bigger praise for exceptional focus
- A year-end easter egg: if you focused most of the year with long streaks and goal stars, you get two extra slides, including a Top 1% page. (We do not collect data, so it is just for fun.)
- Recaps only appear in their window. If two overlap, the shorter period comes first (week, then month, then year), and the button gets fancier the bigger the period

**Home screen and quick settings**
- A 4x2 home-screen widget with the countdown, your current label, today's progress and a start/pause button
- A quick-settings tile that shows whether a session is running and the time left
- Both can be added from Settings. Tapping them opens Focus and starts or pauses the timer, because the timer itself runs inside the app

**Alerts**
- Four built-in tones, or pick your own audio file
- Volume control, vibration, and a full-screen visual alert
- A background notification rings at the right moment even when the screen is off or the phone is idle

**Comfort and control**
- Dark screensaver mode with a large clock, and keep-screen-on while a session runs
- Light, dark or system theme
- Six soft color palettes (Sage, Ocean, Lavender, Blush, Sand, Slate) plus a custom hue picker. The palette recolors the whole app (backgrounds, cards and text), and a switch keeps the neutral background if you prefer; the status bar follows the theme
- Swipe left and right to move between the Timer, Goals, Stats and Settings tabs
- Export and import your data and settings as a JSON backup. Sessions and labels merge without duplicates, and your timings, theme and palette are restored. Save it anywhere on your phone or to Drive
- Version number in Settings, with a link to the latest release, so you can tell whether you are up to date
- Works fully offline

## Install

### Download the app

1. Open the [latest release](https://github.com/pranavachudha/Focus/releases/latest) and download `Focus-vX.Y.Z.apk`.
2. Copy it to your phone and open it. Allow "Install unknown apps" for your browser or file manager when Android asks.
3. On first launch, allow notifications so the timer can alert you when the screen is off.

Releases are signed with a fixed key, so each new version installs over the old one and keeps your data. Every push also builds an APK as a downloadable artifact in the **Actions** tab.

### Build it yourself

You need JDK 17 and the Android SDK (or just open the `android` folder in Android Studio and press Run).

```bash
cd android
gradle assembleRelease
# APK: android/app/build/outputs/apk/release/app-release.apk
```

Or let GitHub do it: fork the repository, enable Actions, and run the **Build APK** workflow. Pushing a tag like `v1.2.0` publishes a release automatically.

### Try it in a browser

The whole interface is a web app in the `web` folder. Serve it with any static host and open it in Chrome; on Android you can use **Add to Home screen** to install it as a PWA. The web version cannot sound an alarm while the phone is locked, which is why the Android app exists.

```bash
cd web
python3 -m http.server 8000
# open http://localhost:8000
```

## How it works

Focus is a thin native Android shell around a self-contained web app.

| Part | What it does |
| --- | --- |
| `web/` | The entire UI and logic: timer engine, stats, history, settings, backup. Plain HTML, CSS and JavaScript with no dependencies. Data lives in `localStorage`. |
| `android/` | A Kotlin `WebView` host that loads the web app from bundled assets and exposes a small bridge: schedule or cancel an alarm, keep the screen on, and share a backup file. |
| `AlarmReceiver` | Uses `AlarmManager.setAlarmClock`, which fires on time even in Doze mode without any special permission, and posts the end-of-session notification. |
| `.github/workflows/` | Builds the APK and AAB in the cloud on every push and publishes a release for each `v*` tag. |

Because the timer stores an absolute end time, it stays correct if the app is paused, killed or the phone restarts, and it catches up the moment you return.

## Project structure

```
Focus/
├── web/                     the app (index.html, manifest, service worker, icons)
├── android/                 Android Studio / Gradle project
│   └── app/src/main/
│       ├── java/com/focusloop/app/   MainActivity.kt, AlarmReceiver.kt
│       └── res/                      icons, theme, file provider paths
├── docs/screenshots/        images used in this README
└── .github/workflows/       Build APK workflow
```

## Data and privacy

- No account, no analytics, no tracking, no network requests
- All sessions, labels and settings are stored locally on your device
- Backups are plain JSON files that you control

## Roadmap ideas

- Home-screen widget and quick-settings tile
- Per-label goals and weekly reports
- A Goals tab to set a daily goal for any label and follow your progress, with a smooth in-app sheet instead of system dialogs
- CSV export
- Choose a system ringtone for the background notification

Contributions and suggestions are welcome. Open an issue or a pull request.

## License

Released under the [MIT License](LICENSE).

Fonts are bundled with the app and licensed under the SIL Open Font License 1.1: [Newsreader](https://github.com/productiontype/Newsreader) and [Instrument Sans](https://github.com/Instrument/instrument-sans). Their license texts are in `web/fonts/`.
