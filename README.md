# Carrom Aim Studio 2.1

Android floating-panel prototype for the Carrom Aim Studio project.

## Build with GitHub Actions

This repository includes `.github/workflows/android.yml`.

- Every push to `main` or `master` starts an Android debug build.
- Pull requests targeting those branches are also built.
- You can start a build manually from **GitHub → Actions → Android APK Build → Run workflow**.
- A successful run uploads `app-debug.apk` as the artifact **Carrom-Aim-Studio-debug-apk**. Open the completed workflow run and download it from **Artifacts**.

The workflow uses JDK 17 and Gradle 8.9. Android SDK packages are provided by the GitHub-hosted Ubuntu runner.

## Current prototype scope

Included:
- Dark floating-panel UI prototype
- Drawing and analysis tabs
- Visual style selectors and line-thickness controls
- Draggable panel and close button

Not yet included:
- Live screen capture or board/coin recognition
- Physics-based shot recommendation
- Automated gameplay or touch injection

Live detection is not connected yet. A future detection feature should use Android's user-consented MediaProjection screen-capture flow and on-device image processing. This prototype does not play matches or automate shots.
