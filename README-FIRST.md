# About this copy

This is a public snapshot of the first version of a personal Wear OS interval timer; the history is
not included. The app was later rewritten from scratch: see https://github.com/dmlerner/wearinterval2
for the current version (tile, complication, ongoing notification, 470+ unit tests).

- `local.properties` is not included: Android Studio writes it, or add `sdk.dir=/path/to/Android/Sdk`.
- Release signing reads `keystore.properties`, which is not included; debug builds need nothing extra.
