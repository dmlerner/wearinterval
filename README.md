# Interval Timer for Wear OS

A simple, clean interval timer app designed specifically for Wear OS watches. Perfect for HIIT workouts, circuit training, or any interval-based exercise.

## Features

- ⏱️ Custom interval duration (10-300 seconds)
- 🔢 Configurable number of laps (1-99)
- 🎯 Visual progress rings for overall and lap progress
- 📳 Vibration and/or beep notifications
- 🏃 Runs in background - continues even when navigating away
- 👀 Large, easy-to-read display
- 👆 Simple swipe navigation
- 🆓 No ads, no in-app purchases, completely free

## Installation

### From Google Play Store
Coming soon! The app is being submitted to the Play Store.

### From Source
1. Clone this repository
2. Open project directory
3. Build with `./gradlew assembleDebug`
4. Connect your Wear OS device via ADB
5. Install with `adb install app/build/outputs/apk/debug/app-debug.apk`

## Usage

1. **Configure**: Swipe right to access settings
   - Set interval duration (10-300 seconds)
   - Set number of laps (1-99)
   - Toggle vibration/beep preferences

2. **Start**: Press the green play button to begin

3. **Control**: 
   - Yellow pause button to pause
   - Red stop button to reset

## Development

Built with:
- Kotlin
- Jetpack Compose for Wear OS
- Target SDK: 35 (Wear OS 5)
- Min SDK: 30 (Wear OS 3)

## Privacy

This app does not collect any personal data. All settings are stored locally on your device.

[Privacy Policy](PRIVACY_POLICY.md)

## Author

Alex Doe

## License

MIT License - see [LICENSE](LICENSE) file for details.