# Google Maps X0R — Clean-Room Architecture (`20` Curated Flagship Suites)

- **Target Package:** `com.google.android.apps.maps` (`26.49.00.1032234246`, `minSdk = 29`, Android 10–18 Beta ready)
- **Runtime Module:** `extensions/maps/` (`extensions/maps.mpe`, pure Java + `shared-ui/` Aurora X0R v5.1, `0` raw reflection calls, `0` root dependencies)
- **Patch Kernel:** `patches/src/main/kotlin/app/zaxor/patches/maps/` (`5` Kotlin files, `0` hardcoded obfuscated symbols)

## Curated 20-Suite Catalog (`16` Recommended ON / `4` Opt-In OFF)

| # | Suite Name | Default | Category | Highlights |
|---|---|---:|---|---|
| 1 | **Maps X0R Aurora v5.1 Hub & Android 18 Guard** | ON | Settings & Aurora Hub | `Application.onCreate` lifecycle hook, `MapsAndroid18CompatGuard` (API 30–38), `MapsX0RSettingsActivity` (248 locales / 17 RTL), Floating Pill, Safe Mode, `.kxprof`, Update Radar |
| 2 | **Live GPS Cockpit HUD, Altitude/Slope & Speed Limit Suite** | ON | Cockpit HUD & Road-Trip | Floating GPS Speed/Compass HUD, `MapsElevationAndSlopeHud` (EMA altitude, road grade `%`, `>= 8%` mountain slope warning), personal speed limit & driving fatigue guard |
| 3 | **Fuel/EV Range Guardian, Trip Computer & Split-Fare Studio** | ON | Cockpit HUD & Road-Trip | Offline Trip Computer, `MapsFuelRangeGuardian` (`-15%` reserve & GREEN/AMBER/RED pit-stop alert), `MapsTripSplitAndChecklist` (1–20 riders + 6-item pre-drive checklist) |
| 4 | **Parked-Car Saver, Compass Radar & Emergency SOS Suite** | ON | Cockpit HUD & Road-Trip | Offline parking spot & meter timer, straight-line compass radar, 1-tap Emergency SOS GPS card |
| 5 | **Offline GPX Recorder, Waypoint Importer & Notes Vault** | ON | Cockpit HUD & Road-Trip | Offline GPX trip recorder, coordinate toolkit, GPX waypoint importer, quick waypoint & route notes vault |
| 6 | **Cockpit Display, 120Hz Refresh, Night-Vision & Thermal Lab** | ON | Display, Thermal & Audio | 120Hz/144Hz mode booster, Keep Awake, Night OLED HUD dimmer, WCAG AAA turn cards, thermal shield & frame governor, haptics mute |
| 7 | **Navigation Window, PiP, Live-Update & Audio/TTS Pro** | ON | Display, Thermal & Audio | Live PiP guard, Live-Update suppressor, nav audio router, TTS enhancement, Double-Back exit on `MapsActivity` |
| 8 | **Privacy Vault: Biometric App Lock, Recents Shield & Clean Share** | ON | Privacy & Security | Fail-closed Biometric/PIN App Lock (`AuroraBackGuard` API 33–38), Recents shield, tracking-free shared link sanitizer, short-link expander |
| 9 | **Virtual GPS Mask & Location Privacy Jitter Shield** | ON | Privacy & Security | Clean-room `LocationManager.getLastKnownLocation` bridge & privacy jitter radius (`50m–5km`) |
| 10 | **VietMap Live & WYN Non-Root Alert Widget Companion** | ON | Cockpit HUD & Road-Trip | Non-root `AppWidgetHost` companion bridge for VIETMAP LIVE / WYN alerts (`<queries>` scoped) |
| 11 | **Update Prompt Guard, Play Installer Spoof & Telemetry Hygiene** | ON | Privacy & Security | Clean-room `PackageManager` installer spoof (API 29–38), update prompt guard, manifest `AD_ID` / AdServices permission cleanup |
| 12 | **Maps X0R Side-by-Side Clone Package** | ON | System & Coexistence | Clean-room manifest & DEX authority/permission/alias relocator (default ON so Pixel / Android 18 stock Maps installs beside `com.google.android.apps.maps.x0r`) |
| 13 | **Maps X0R GmsCore / MicroG-RE Compatibility Bridge** | OFF | System & Coexistence | Clean-room GMS string/authority/meta-data router for MicroG-RE / ReVanced GmsCore |
| 14 | **Maps X0R Custom App Name & Vector Adaptive Icon Studio** | OFF | System & Coexistence | Split-safe launcher label & 6 original KazeXor geometric Android `<vector>` adaptive icons |
| 15 | **Maps X0R Play Store Auto-Update Version Lock** | OFF | System & Coexistence | Manifest `versionCode` lock (`2147483647` / custom) |
| 16 | **Maps X0R HTTPS Proxy & User CA Certificate Trust** | OFF | System & Coexistence | Clean-room `network_security_config` user CA trust (`overridePins="true"`) |
| 17 | **Ad-Free Declutter, OLED True-Black & Compact Cards Engine** | ON | Display, Thermal & Audio | Clean-room multi-language Sponsored/Ad card remover, RGB luminance `#000000` OLED surface engine, dynamic Ask Maps / Live View / Watermark declutter & compact cards |
| 18 | **Local Saved Places, Home/Work Chips & Private Timeline** | ON | Cockpit HUD & Road-Trip | 100% on-device Saved Places vault (5 lists, 500 pins, GPX 1.1 export), 1-tap Home/Work launch & opt-in stay-detection private timeline |
| 19 | **Speed Camera Radar, Acoustic Chime & Road Alerts Hub** | ON | Cockpit HUD & Road-Trip | O(1) spatial-grid offline speed camera radar (CSV import), `±45°` directional cone, 300m/600m/900m horizon, pure-Java PCM sine chime & open road-alert receiver |
| 20 | **OLED Power-Saver Cockpit, Universal Media, TTS & Proxy Kit** | ON | Display, Thermal & Audio | Pure `#000000` monochrome OLED power-saver cockpit, closable universal `AudioManager` media bar, Android System TTS alerts, per-app HTTP/SOCKS5 ProxySelector & ISO region override |
