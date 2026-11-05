# HUNTER AI — Android starter project

A starter Android Studio project for Vivo T3 5G and other Android phones.

## Included in version 1.0
- Dark futuristic HUNTER screen
- Tap-to-talk speech recognition (Telugu India locale)
- Text-to-speech replies using the device's installed voice
- Basic demo commands: hello, time, open settings, battery level

## Important limitations
- This is a starter project, not a finished Jarvis replacement.
- The app does **not** continuously listen for "Hey Hunter". It listens only after the user taps the button. Always-on wake-word listening requires a separate on-device wake-word engine and careful battery/privacy handling.
- Full conversational AI is not connected yet. Add a secure backend/API integration before calling this a full AI assistant. Do not put a private API key directly in an APK.
- Male voice availability depends on the voice engines installed on the phone. Android may use a different voice if the selected locale/voice is unavailable.

## Build the APK
1. Install Android Studio on a computer.
2. Open this folder as an existing project.
3. Let Gradle sync and install the Android SDK requested by Android Studio.
4. Connect the Vivo T3 5G with USB debugging enabled, or use an emulator.
5. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)**.
6. Install the generated APK on your phone and grant microphone permission.

## Next development steps
1. Add a secure backend for AI chat.
2. Add a settings page to choose voice and language.
3. Add explicit app-launch shortcuts with user confirmation.
4. Evaluate an offline wake-word engine for "Hey Hunter".
