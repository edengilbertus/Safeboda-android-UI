# Safeboda android UI

[![Android](https://github.com/edengilbertus/Safeboda-android-UI/actions/workflows/android.yml/badge.svg)](https://github.com/edengilbertus/Safeboda-android-UI/actions/workflows/android.yml)

An unofficial, offline study of the SafeBoda passenger experience in Kampala. Built with Kotlin, Jetpack Compose and Material 3. The installed app is called **Boda UI Demo**.

## Try a trip

1. Open [Android builds](https://github.com/edengilbertus/Safeboda-android-UI/actions/workflows/android.yml) while signed in to GitHub. Choose a successful main run and download `Boda-demo-debug` from Artifacts. Extract the debug APK for Android 8 or later.
2. Use the sample account and the on-screen code. Choose Boda, Car or Parcel. Pick a stop on the schematic route and compare cash with the demo wallet.
3. Advance through matching, pickup and arrival. Check Activity for the receipt. Try buying airtime, data or electricity, then reset the session in Account.

All places, prices, balances and trip updates are examples. The map is schematic. The app accepts no credentials and requests no location or network access. It cannot book a ride, contact a driver or move money. Session state survives rotation and clears when the process ends.

## Source

`src/main/java/Demo.kt` holds the session and simulated ledger. `MainActivity.kt` renders the screens. The orange header groups the wallet and services, while the dark route line connects each stop to the corresponding fare. System typography scales with Android text settings.

GitHub Actions runs `testDebugUnitTest` and `assembleDebug` with JDK 17, Gradle 8.10.2 and Android SDK 35. No API keys or signing credentials are required.

Independent educational project. No affiliation with or endorsement by SafeBoda. The MIT license covers the original implementation. All trademarks belong to their owners. Please keep third-party APKs, extracted resources, personal data and credentials out of contributions.
