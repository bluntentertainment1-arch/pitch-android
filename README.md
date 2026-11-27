# PitchSong — Android (by Blunt Entertainment)

Kotlin + Jetpack Compose port of the iOS Pitchsong app. An order app for the
Blunt Entertainment music promotion company: browse promotion packages and send
orders through WhatsApp. No backend, no accounts.

- **Package:** `com.kidblunt.pitchsong`
- **App name:** PitchSong
- **Min SDK:** 26 · **Target/Compile SDK:** 35
- **Stack:** Kotlin 2.0.21, Jetpack Compose (BOM 2024.10.01), Material 3,
  Firebase Analytics (BoM 33.5.1), Coil, Google Play In-App Review

## Open in Android Studio

1. Android Studio Ladybug (2024.2) or newer.
2. **File > Open** and select this `Pitchsong-android` folder.
3. Let Gradle sync (it downloads the wrapper on first run).
4. Run on a device or emulator.

## What is in the app

- Splash screen, then a 4-card onboarding on the first launch only.
- Home, Packages (all 29 from the website), Submit (order via WhatsApp), My Requests.
- **Menu** (round button, top right): Spotify promotions, TikTok promotions, Blog promotions,
  Settings, Contact us, About us, Privacy policy, Rate app, Share app.
- **Settings**: dark / light mode switch, Friday reminder switch, Share usage statistics
  (Firebase Analytics opt-out), About us, Privacy policy, Terms, Contact.
- Local notification every **Friday 10:00**: "New Hot Playlists are Available,
  Submit your song for pitching". Tapping it opens the Submit tab.
- In-app review request once, 3 days after install. "Rate app" opens the Play Store listing.

## Where to change things

| What | File |
|---|---|
| Packages and wording | `data/PromotionData.kt` |
| WhatsApp number, email, Instagram | `data/Contact.kt` |
| Play Store link, rating delay, share text | `data/AppConfig.kt` |
| Friday reminder time and text | `services/ReminderManager.kt` |
| Privacy Policy, Terms, About, Support text | `data/LegalContent.kt` |
| Colors and gradients | `ui/theme/Color.kt` / `ui/theme/Theme.kt` |

## Firebase

`app/google-services.json` is already in place for `com.kidblunt.pitchsong`
(project `pitchsong-9907e`). Analytics collection starts disabled in the
manifest and is enabled at launch only if the user keeps "Share usage
statistics" on in Settings.
