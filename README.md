# LockClockX

Xposed / LSPosed module for customizing the Lockscreen and Always-On Display (AOD) clock on Android 11+ (`com.android.systemui`).

Created by **suspect2xx**.

## Preview

![Clock styles](screenshots/styles.png)

![AOD preview](screenshots/aod.png)

## Features

- Brand-organized clock folders:
  - **Google Pixel** — Dynamic Stacked, NumOverlap, Inflate, Sans Flex, Minimal
  - **OnePlus** — Tall Stretched, Never Settle, Editorial, Horizon Wide
  - **Nothing OS** — NDOT Matrix, Analog, Transit
  - **Xiaomi HyperOS** — Magazine, Rhombus, Classic Split
  - **iOS** — iOS Bold, iOS Serif, Glass Outline
- Live Lockscreen / AOD preview inside the app
- Color, alignment, scale, and vertical stretch controls
- Smooth AOD transition (`setDarkAmount`) with optional OLED burn-in drift
- Optional bundled smooth fonts to bypass custom system fonts
- One-tap `SystemUI` restart (requires root)

## Requirements

- Android 11+ (`minSdk 30`)
- Zygisk + LSPosed / Vector
- Scope: `com.android.systemui`

## Installation

1. Install the APK from [Releases](https://github.com/suspect2xx/LockClockX/releases).
2. Enable **LockClockX** in LSPosed / Vector and confirm `com.android.systemui` is checked.
3. Open **LockClockX**, pick a folder and clock style, then tap **Применить**.

## Build

```bash
gradle assembleRelease
```

Output APK: `app/build/outputs/apk/release/app-release.apk`.

## License

[MIT](LICENSE) — © 2026 suspect2xx
