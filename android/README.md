# Android app

A small Android shell (one activity with a WebView) that shows the score card from files inside the APK,
so it works offline. No Android Studio or Gradle needed: `build.sh` lists what it uses.

    android/build.sh <version name> <version code> <folder holding the signing key> <output.apk>

- Raise the version code by 1 every time, or Android refuses the update.
- Always sign with the same key (`flip7-release.p12` and `password.txt`, kept outside this source folder).
  With another key the phone refuses the update, and uninstalling the old app deletes the saved game.
- Don't change the package name `app.flip7.scorecard` or `HOST` in `MainActivity.java`, for the same reason.
