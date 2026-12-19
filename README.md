# Focus

A Pomodoro timer for Android. All "pro" style features are unlocked.

## Features
- Focus / short break / long break timer (all durations and the long-break interval are adjustable)
- Auto-start next session, +1 min, skip, reset (offers to save partial sessions)
- Unlimited colored labels (add, rename, recolor, delete)
- Statistics: today / 7 days / 30 days / all time, daily average, streak, 7-day chart, per-label breakdown, daily goal
- History with manual add, edit and delete of sessions
- Alerts: 4 built-in tones or your own audio file, volume, vibration, full-screen visual flash
- Screensaver mode (dark full-screen clock) and keep-screen-on
- Backup export and import (JSON), light/dark/system theme
- Works offline, data stays on the device

## Get the APK (no Android Studio needed)
1. Create a free account at github.com and make a new empty repository.
2. Upload everything in this folder to it (drag and drop in the browser works; keep the `.github` folder).
3. Open the repository's **Actions** tab, choose **Build APK**, click **Run workflow**.
4. After about 5 minutes, open the finished run and download the **Focus-apk** artifact (a zip containing `app-release.apk`).
5. Copy the APK to your phone, open it and allow "Install unknown apps" when asked.

## Build locally instead
Open the `android` folder in Android Studio and press Run, or run `gradle assembleRelease` there
(needs JDK 17 and the Android SDK).

## Use it without an APK
Host the `web` folder on any static host (GitHub Pages, Netlify) and open it in Chrome on your phone, then
"Add to Home screen". Note: the web version cannot ring while the phone is locked; the APK can.

## Layout
- `web/` the whole app (HTML/CSS/JS)
- `android/` thin Android shell: WebView, background alarm notification, file sharing for backups
- `.github/workflows/build-apk.yml` cloud build

## License
MIT, see `LICENSE`. Replace `[YOUR NAME]` in that file with your name before publishing.
