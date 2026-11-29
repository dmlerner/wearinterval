# Wear OS Tile Debugging Explanation

## Problem: Tile Not Visible in Release Builds

The Wear OS tile for the WearInterval app was not visible when deployed as a release build, but it became visible when deployed as a debug build.

## Root Cause Analysis

This behavior strongly suggests that the issue lies within the **release build process**, specifically related to code shrinking, optimization, or obfuscation performed by **R8 (or ProGuard)**.

In Android projects, R8 is used to:
*   **Shrink code:** Remove unused classes, fields, methods, and attributes.
*   **Optimize code:** Analyze and rewrite code to reduce its size and improve performance.
*   **Obfuscate code:** Rename classes, fields, and methods using short, meaningless names to make the code harder to reverse-engineer.

When the tile was not visible in the release build, it indicates that R8 likely removed or altered some critical code that the Wear OS system relies on to discover, load, or render the tile. This often happens when:
*   **TileService is unintentionally removed:** R8 might consider the `TileService` class or its methods as unused if they are only accessed via reflection or through system calls that R8 doesn't recognize as direct dependencies.
*   **Required metadata or resources are stripped:** Essential `meta-data` tags in `AndroidManifest.xml` or associated resources (like the `tile_preview` drawable) might be optimized away if R8 doesn't see a direct code reference.
*   **Dependencies are removed:** Libraries or components that the tile relies on might be removed if R8 doesn't detect their usage.

The debug build works because R8's optimizations are typically disabled or less aggressive in debug builds, preserving the necessary code.

## Solution (Next Steps)

To fix the tile visibility in release builds, we need to add **ProGuard/R8 rules** to explicitly tell the build system to keep the necessary components of the `TileService` and its dependencies.

Common rules for Wear OS Tiles include:

```proguard
# Keep the TileService class and its methods
-keep class com.alexdoe.wearinterval.IntervalTimerTileServiceEnhanced { *; }
-keep class * extends androidx.wear.tiles.TileService { *; }

# Keep the data classes used for history (if they are being serialized/deserialized)
-keep class com.alexdoe.wearinterval.data.Setting { *; }

# Keep any other classes or methods that might be accessed via reflection or system calls
# (Add more rules here as needed based on further debugging if the above is not sufficient)
```

These rules should be added to the `proguard-rules.pro` file (or a similar ProGuard configuration file) in the `app` module.

## How to Deploy to Watch

### Prerequisites:
*   **ADB (Android Debug Bridge) installed and in your system's PATH.**
*   **Developer options enabled on your Wear OS watch:** Go to `Settings > System > About > Build number` and tap it 7 times.
*   **ADB debugging enabled on your watch:** Go to `Settings > Developer options > ADB debugging`.
*   **Connect your watch via ADB over Wi-Fi or Bluetooth.** Ensure `adb devices` lists your watch.

### Deployment Steps:

1.  **Build the App (Debug Version - Current Working Solution):**
    To build the debug version (which currently works for the tile):
    ```bash
    ./gradlew clean assembleDebug
    ```
    The APK will be located at `app/build/outputs/apk/debug/app-debug.apk`.

2.  **Deploy the Debug App to Your Watch:**
    Use the `deploy-to-watch.sh` script (configured for debug builds):
    ```bash
    # Ensure deploy-to-watch.sh is configured for debug builds:
    # WATCH_IP="192.168.0.11"
    # WATCH_PORT="34041"
    # ...
    # $ADB_PATH -s $WATCH_IP:$WATCH_PORT install -r app/build/outputs/apk/debug/app-debug.apk

    # Then run the script:
    ./deploy-to-watch.sh
    ```
    (Note: The `deploy-to-watch.sh` script automatically handles connecting, uninstalling old versions, and installing the new one.)

3.  **Build the App (Release Version - Requires ProGuard Fix):**
    To build the release version (which currently has the tile visibility issue):
    ```bash
    ./gradlew clean assembleRelease
    ```
    The APK will be located at `app/build/outputs/apk/release/app-release.apk`.
    *After adding ProGuard rules to fix the issue, you would use this command.*

4.  **Deploy the Release App to Your Watch:**
    Use the `deploy-to-watch.sh` script (configured for release builds):
    ```bash
    # Ensure deploy-to-watch.sh is configured for release builds:
    # WATCH_IP="192.168.0.11"
    # WATCH_PORT="34041"
    # ...
    # $ADB_PATH -s $WATCH_IP:$WATCH_PORT install -r app/build/outputs/apk/release/app-release.apk

    # Then run the script:
    ./deploy-to-watch.sh
    ```

---
