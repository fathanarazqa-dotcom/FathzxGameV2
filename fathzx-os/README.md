# FATHZX OS
Native Android prototype for Vivo Y03 / OriginOS 6 / Android 16.

## Prototype scope
- Draggable floating FPS Island.
- Shizuku user-service bridge for read-only SurfaceFlinger and ActivityManager commands.
- Best-effort foreground-app layer sampling from SurfaceFlinger presentation timestamps.
- Dark translucent glass control panel.
- Motion live wallpaper driven by the accelerometer.

## FPS accuracy
Android does not expose a universal unrestricted API for every third-party app's internal render FPS. This prototype samples SurfaceFlinger layer presentation timestamps when the ROM exposes them. Depending on the game, OriginOS build, and SurfaceFlinger implementation, the value may be unavailable or effectively limited by display presentation cadence. It is not a guaranteed uncapped engine/render FPS counter. The overlay displays "--" rather than inventing a number when no usable data is available.

## Build
GitHub Actions workflow `.github/workflows/fathzx-os-build.yml` builds a debug APK and uploads it as `FATHZX-OS-debug-apk`.
Local build: `gradle -p fathzx-os assembleDebug`.

## Device setup
1. Install and start Shizuku using its official setup instructions.
2. Open FATHZX OS and grant Shizuku permission.
3. Grant "Display over other apps".
4. Start FPS Island. Tap to expand/collapse; drag to reposition.
5. Choose a wallpaper image and open the live wallpaper preview to apply it.
6. If Shizuku was started with Wireless debugging, restart it after reboot.

## Wallpaper limitation
The first prototype moves the whole wallpaper image with the accelerometer. Per-region motion masks and editable foreground cut-outs are a later iteration; this version does not claim to isolate individual objects in a photo.
