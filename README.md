# Safeboda android UI

[![Android](https://github.com/edengilbertus/Safeboda-android-UI/actions/workflows/android.yml/badge.svg)](https://github.com/edengilbertus/Safeboda-android-UI/actions/workflows/android.yml)

An unofficial, offline study of the SafeBoda passenger experience in Kampala. Built with Kotlin, Jetpack Compose and Material 3. The installed app is called **Boda UI Demo**.

## Screenshots

Follow a simulated UGX 5,000 boda trip from Nakasero to Makerere, then see how a data purchase and a top-up change the wallet balance. Select any screenshot to open it at full size.

| Welcome | Home | Book a boda | On the way |
| :---: | :---: | :---: | :---: |
| [![Around Kampala onboarding screen with sample route](docs/screenshots/welcome.png)](docs/screenshots/welcome.png) | [![Passenger dashboard with demo wallet, six services and quick trips](docs/screenshots/home.png)](docs/screenshots/home.png) | [![Makerere selected as the drop-off, with fare and cash or wallet choices](docs/screenshots/booking.png)](docs/screenshots/booking.png) | [![Trip progress from Nakasero to Makerere on the schematic map](docs/screenshots/trip.png)](docs/screenshots/trip.png) |

| Trip receipt | Buy data | Wallet | Dark theme |
| :---: | :---: | :---: | :---: |
| [![Completed ride to Makerere and remaining sample balance](docs/screenshots/receipt.png)](docs/screenshots/receipt.png) | [![Sample mobile data bundles and wallet payment](docs/screenshots/data.png)](docs/screenshots/data.png) | [![Demo balance after a ride, a data purchase and a top-up](docs/screenshots/wallet.png)](docs/screenshots/wallet.png) | [![Passenger dashboard with dark theme enabled](docs/screenshots/dark.png)](docs/screenshots/dark.png) |

Captured on an Android 14 emulator using the offline demo and sample account.

## Try a trip

1. Open [Android builds](https://github.com/edengilbertus/Safeboda-android-UI/actions/workflows/android.yml) while signed in to GitHub. Choose a successful main run and download `Boda-demo-debug` from Artifacts. Extract the debug APK for Android 8 or later.
2. Use the sample account and the on-screen code. Choose Boda, Car or Parcel. Pick a stop on the schematic route and compare cash with the demo wallet.
3. Advance through matching, pickup and arrival. Check Activity for the receipt. Try buying airtime, data or electricity, then reset the session in Account.

All places, prices, balances and trip updates are examples. The map is schematic. The app accepts no credentials and requests no location or network access. It cannot book a ride, contact a driver or move money. Session state survives rotation and clears when the process ends.

## Source

`src/main/java/Demo.kt` holds the session and simulated ledger. `MainActivity.kt` renders the screens. The dashboard pairs a wallet balance with six services. The trip screen shows the selected route and fare. System typography scales with Android text settings.

GitHub Actions runs `testDebugUnitTest` and `assembleDebug` with JDK 17, Gradle 8.10.2 and Android SDK 35. No API keys or signing credentials are required.

Independent educational project. No affiliation with or endorsement by SafeBoda. The MIT license covers the original implementation. All trademarks belong to their owners. Please keep third-party APKs, extracted resources, personal data and credentials out of contributions.
