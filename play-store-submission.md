# Play Store Submission Guide

## Pre-flight Checklist
- [x] Signed release AAB ready: `app/build/outputs/bundle/release/app-release.aab`
- [x] Version 0.1.0 (versionCode 1)
- [x] Package name: com.alexdoe.wearinterval
- [ ] Play Console app created
- [ ] Screenshots uploaded
- [ ] Store listing completed

## Required Screenshots (Wear OS)

### Screenshot 1: Main Timer Screen
**Setup**: Show timer with 2:30 work, 0:30 rest, 5 laps
**Caption**: "Simple, focused interval timer for your wrist"

### Screenshot 2: Timer Running
**Setup**: Timer running, showing "Work 1:45" with progress
**Caption**: "Clear visual feedback during workouts"

### Screenshot 3: Rest Period
**Setup**: Rest period active, showing "Rest 0:25"
**Caption**: "Distinct rest periods keep you on track"

### Screenshot 4: Configuration Screen
**Setup**: Show time configuration with work/rest/laps
**Caption**: "Quick setup with rotating crown control"

### Screenshot 5: Complication on Watch Face
**Setup**: Watch face with WearInterval complication showing
**Caption**: "Monitor your timer from any watch face"

### Screenshot 6: Tile View
**Setup**: Tile showing timer controls
**Caption**: "Control your timer from the tile carousel"

### Screenshot 7: Completion Screen
**Setup**: "Timer Complete!" message
**Caption**: "Clear completion notification"

## Store Listing Content

### App Name
WearInterval

### Short Description (80 chars)
Simple interval timer for WearOS - perfect for workouts, cooking & productivity

### Full Description
See store-listing.md for complete text

### Category
Health & Fitness

### Content Rating
Everyone

### App Icon
512x512 PNG required (located at app/src/main/res/mipmap-xxxhdpi/ic_launcher.png - needs upscaling)

### Feature Graphic
1024x500 PNG (optional but recommended)

## Submission Steps

1. **Access Play Console**
   - Go to https://play.google.com/console
   - Select your app or create new app

2. **App Dashboard Setup**
   - App name: WearInterval
   - Default language: English (United States)
   - App or game: App
   - Free or paid: Free
   - Accept declarations

3. **Store Listing**
   - Copy content from store-listing.md
   - Upload screenshots (7 screenshots recommended)
   - Upload hi-res icon (512x512)
   - Optional: Upload feature graphic

4. **App Releases**
   - Go to Production > Create new release
   - Upload app-release.aab
   - Release name: 0.1.0
   - Release notes: "Initial release with interval timer, complication, and tile support"

5. **Content Rating**
   - Start questionnaire
   - Category: All
   - No violence, no inappropriate content
   - Submit for rating

6. **Pricing & Distribution**
   - Countries: Select all or specific regions
   - Free app
   - Contains ads: No
   - Content guidelines: Check all compliance boxes

7. **App Content**
   - Privacy policy: Required (create simple one if needed)
   - Target audience: 13+
   - News app: No
   - COVID-19 app: No

8. **Submit for Review**
   - Review all sections for completion
   - Fix any errors shown
   - Submit for review

## Taking Screenshots on Pixel Watch

### Method 1: Via ADB
```bash
# Connect to watch
adb connect 192.168.0.11:PORT

# Take screenshot
adb shell screencap -p /sdcard/screenshot.png
adb pull /sdcard/screenshot.png screenshot1.png
```

### Method 2: Via Watch Settings
1. Settings > Developer options > Enable "Bug report shortcut"
2. Hold both buttons to take screenshot
3. Screenshots saved to phone's notifications

### Method 3: Via Wear OS App
1. Open Wear OS app on phone
2. Advanced settings > Take wearable screenshot

## Privacy Policy Template

Create a simple privacy policy at: https://app.termly.io/dashboard or https://www.freeprivacypolicy.com/

Minimal policy should state:
- App doesn't collect personal data
- Timer data stored locally only
- No third-party services used
- Contact: you@example.com

## Common Issues

### "App Bundle Not Signed"
- Already signed, located at: app/build/outputs/bundle/release/app-release.aab

### "Missing Screenshots"
- Minimum 2 screenshots required
- Recommended 4-8 screenshots
- Format: 384x384 or 426x320 for Wear OS

### "Missing Privacy Policy"
- Host on GitHub Pages or Google Sites
- Link in Play Console under App Content

## Post-Submission

- Review typically takes 2-24 hours
- Check email for any issues
- Monitor Play Console for status updates
- Once approved, share link: https://play.google.com/store/apps/details?id=com.alexdoe.wearinterval