# Contributing to Wallpaper Studio

Thanks for taking the time to contribute.

## Getting started

1. Install Android Studio and JDK 17.
2. Fork the repository and clone your fork.
3. Open the project folder in Android Studio, or build from the command line with `./gradlew assembleDebug`.

## Before you open a pull request

- Keep changes focused. One feature or fix per pull request.
- Run the unit tests: `./gradlew testDebugUnitTest`. All tests must pass.
- Build the debug APK: `./gradlew assembleDebug`.
- Add or update unit tests when you change the rules in the `core` package.
- Keep the `core` package free of Android classes, so it can be tested on the JVM.
- Never commit a Pexels API key, a keystore or any other secret. Keys belong on the device, in Settings.
- Match the existing code style (Kotlin official style, as set in `gradle.properties`).

## Pull requests

1. Create a branch from `main` with a short descriptive name.
2. Commit with clear messages that say what changed and why.
3. Open a pull request and fill in the pull request template.

## Reporting bugs and requesting features

Use the issue templates in `.github/ISSUE_TEMPLATE`. For bugs, include the app version, the Android version and the steps to reproduce the problem.

## Security issues

Please do not open a public issue for security problems. See [SECURITY.md](SECURITY.md).

## Code of conduct

By taking part, you agree to follow the [Code of Conduct](CODE_OF_CONDUCT.md).
