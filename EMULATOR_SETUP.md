# WearOS Emulator Setup and Usage

This document explains how to run and use the WearOS emulator for testing the Interval Timer tile.

## Prerequisites

- Android SDK installed at `$HOME/Android/Sdk`
- WearOS emulator AVDs configured (we have: `WearOS5`, `wearos_emulator`)

## Running the Emulator

### 1. Set Environment Variables

```bash
export ANDROID_HOME=$HOME/Android/Sdk
export PATH=$PATH:$ANDROID_HOME/emulator:$ANDROID_HOME/tools:$ANDROID_HOME/platform-tools
```

### 2. List Available AVDs

```bash
emulator -list-avds
```

Should show:
- `WearOS5`
- `wearos_emulator`

### 3. Start WearOS Emulator

```bash
# Start WearOS5 emulator in the background
emulator -avd WearOS5 &

# Or start the other one
emulator -avd wearos_emulator &
```

### 4. Wait for Boot

The emulator takes 1-2 minutes to fully boot up. You can check if it's ready with:

```bash
adb devices
```

## Installing and Testing the App

### 1. Build and Install

```bash
./gradlew installDebug
```

This will install on all connected devices including the emulator.

### 2. Taking Screenshots

```bash
# Take screenshot from emulator
adb shell screencap -p /sdcard/screenshot.png
adb pull /sdcard/screenshot.png ./emulator_screenshot.png
```

### 3. View Logs

```bash
# View app logs
adb logcat | grep -i "IntervalTimer"

# View tile-specific logs
adb logcat | grep -i "IntervalTimerTile"
```

## Testing the Tile

1. Once the emulator is running and the app is installed
2. Swipe left from the watch face to access tiles
3. The Interval Timer tile should appear
4. Click on history items to test functionality
5. Verify the timer starts with the correct values

## Troubleshooting

- If emulator is slow, allocate more RAM in AVD Manager
- If apps don't install, check `adb devices` shows the emulator
- If tile appears black, check logcat for layout errors
- Physical watch connection: `adb connect 192.168.0.11:35771`

## Current Issues Being Fixed

1. Remove "Recent Sets" and "Tap to configure" text from tile
2. Fix timer starting with most recent value instead of clicked button value