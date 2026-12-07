# Daily Rosary for Android

An initial native Android starter app for the daily-rosary-app repository.

## Included in this starter

- Kotlin Android app with a simple screen to play the Rosary.
- Selectable English voices supplied by the device's Android text-to-speech engine. Some installed voices may require network access.
- Daily local-time scheduling, with playback launched from a foreground media-playback service and a persistent notification.
- The schedule is restored after the device reboots.
- An English starter script with the opening prayers, five decades, and closing prayer.

## Open and run

Open this repository in Android Studio (or import it as a Gradle project), install the Android SDK 35 platform, then run the `app` configuration on an Android device/emulator. The project currently omits the Gradle wrapper, so Android Studio can generate/use a compatible Gradle installation.

Android may defer scheduled playback when exact-alarm access is unavailable; battery restrictions and device settings can also affect background playback. Android 13+ may require notification permission for the playback notification. Voice availability depends on the device's installed TTS engine and voice packs.

## Next content/product milestones

Add the weekday-specific mysteries and meditations, validate the prayer text and any required permissions/content licensing, and test alarm and foreground playback behavior across supported Android versions and device manufacturers.
