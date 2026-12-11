/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/maps/cockpit/MapsCockpitAndPrivacyPatches.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / 10 Clean-Room KazeXor Flagship Suites for Google Maps Cockpit, Display, Navigation & Privacy

package app.zaxor.patches.maps.cockpit

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.zaxor.patches.maps.settings.mapsAuroraHubSuitePatch
import app.zaxor.patches.maps.shared.MapsConstants.CATEGORY_COCKPIT
import app.zaxor.patches.maps.shared.MapsConstants.CATEGORY_DISPLAY
import app.zaxor.patches.maps.shared.MapsConstants.CATEGORY_PRIVACY
import app.zaxor.patches.maps.shared.MapsConstants.COMPATIBILITY_MAPS
import app.zaxor.patches.maps.shared.MapsConstants.EXTENSION_FILE
import app.zaxor.patches.maps.shared.MapsConstants.RUNTIME_CLASS
import app.zaxor.patches.maps.shared.MapsPatchKernel
import app.zaxor.patches.maps.shared.MapsPatchKernel.VirtualCallRedirect
import app.zaxor.patches.maps.shared.MapsPatchKernel.ensureMapsLifecycleHooked
import app.zaxor.patches.maps.shared.MapsPatchKernel.hookMapsActivityOnBackPressed
import app.zaxor.patches.maps.shared.MapsPatchKernel.markMapsPatched
import app.zaxor.patches.maps.shared.mapsEl
import org.w3c.dom.Element

@Suppress("unused")
val mapsLiveCockpitHudSuitePatch = patch(
    name = "Live GPS Cockpit HUD, Altitude/Slope & Speed Limit Suite",
    description = "[4 Features] • Real-Time Floating GPS Speed & Compass HUD (km/h & mph) • EMA-Smoothed Altitude, Road Grade % & Steep Mountain Pass Warning (>= 8%) • Configurable Personal Speed Limit Alert • Driving Fatigue & Break Reminder Guard",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("liveHudPatched", "speedLimitAlertPatched", "drivingGuardPatched")
    }
}

@Suppress("unused")
val mapsFuelRangeTripStudioSuitePatch = patch(
    name = "Fuel/EV Range Guardian, Trip Computer & Split-Fare Studio",
    description = "[3 Features] • 100% Offline Trip Computer (Haversine Distance, Moving Time, Avg/Max Speed, Fuel/EV Cost in VND/USD/EUR) • Fuel Tank & EV Battery Range Reserve Guardian (-15% Safety Buffer & GREEN/AMBER/RED Pit-Stop Alert) • Toll & Split-Fare Receipt Calculator (1–20 Riders) + 6-Item Pre-Drive Safety Checklist",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("tripComputerPatched")
    }
}

@Suppress("unused")
val mapsParkedCarCompassSosSuitePatch = patch(
    name = "Parked-Car Saver, Compass Radar & Emergency SOS Suite",
    description = "[3 Features] • 100% Offline Parking Spot Saver & Parking Meter Countdown Timer • Live Sensor-Driven Digital Compass & Straight-Line Parked-Car Radar • 1-Tap Emergency SOS GPS Location & Shareable Card",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("parkingSpotPatched", "compassRadarPatched", "emergencySosPatched")
    }
}

@Suppress("unused")
val mapsOfflineGpxNotesVaultSuitePatch = patch(
    name = "Offline GPX Recorder, Waypoint Importer & Notes Vault",
    description = "[4 Features] • 100% Offline GPX Trip Recorder & Coordinate Conversion Toolkit • Offline GPX Waypoint Importer with Direct Route Launch • On-Device Quick Waypoint Notes Vault (Pin/Fuel/Parking/Hazard/Favorite) • Local Offline Route & Stop Notes Vault",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched(
            "gpxRecorderPatched",
            "gpxWaypointImporterPatched",
            "quickNotesPatched",
            "offlineTripNotesPatched",
        )
    }
}

@Suppress("unused")
val mapsCockpitDisplayThermalLabSuitePatch = patch(
    name = "Cockpit Display, 120Hz Refresh, Night-Vision & Thermal Lab",
    description = "[11 Features] • Unlock Max 120Hz/144Hz Display Mode • Keep Screen Awake • Brightness Boost & Scheduled Auto Night Dimmer • Cockpit Night-Vision Tint & Tunnel Auto-Dimmer • Touch-Passthrough Night OLED HUD Comfort Veil • WCAG AAA High-Contrast Turn Cards • Orientation Lock & Immersive Mode • Custom UI Font Scale & DPI • Battery Thermal Shield & Nav Frame Pacing Governor • Battery-Saver GPS Accuracy Pill • Mute Map UI Haptics",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        MapsPatchKernel.redirectVirtualCalls(
            listOf(
                VirtualCallRedirect(
                    ownerClass = "Landroid/view/View;",
                    methodName = "performHapticFeedback",
                    parameterTypes = listOf("I"),
                    returnType = "Z",
                    staticBridge = "$RUNTIME_CLASS->interceptPerformHapticFeedback(Landroid/view/View;I)Z",
                ),
                VirtualCallRedirect(
                    ownerClass = "Landroid/view/View;",
                    methodName = "performHapticFeedback",
                    parameterTypes = listOf("I", "I"),
                    returnType = "Z",
                    staticBridge = "$RUNTIME_CLASS->interceptPerformHapticFeedback2(Landroid/view/View;II)Z",
                ),
            ),
        )
        markMapsPatched(
            "highRefreshPatched",
            "keepAwakePatched",
            "screenComfortPatched",
            "autoNightDimmerPatched",
            "cockpitNightVisionPatched",
            "nightDashboardDimmerPatched",
            "highContrastTurnCardsPatched",
            "displayControlPatched",
            "fontScalePatched",
            "customDensityPatched",
            "thermalShieldPatched",
            "navThermalGovernorPatched",
            "batterySaverGpsNoticePatched",
            "disableHapticsPatched",
        )
    }
}

@Suppress("unused")
val mapsNavWindowPipAudioSuitePatch = patch(
    name = "Navigation Window, PiP, Live-Update & Audio/TTS Pro",
    description = "[5 Features] • Live Toggleable Picture-in-Picture (PiP) Guard • Suppress Live Update Ongoing Notification • Navigation Audio Channel Router • TTS Warmup & Synthesized Speech Enhancement • Double-Back to Exit Protection on MapsActivity",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        MapsPatchKernel.redirectVirtualCalls(
            listOf(
                VirtualCallRedirect(
                    ownerClass = "Landroid/app/Activity;",
                    methodName = "enterPictureInPictureMode",
                    parameterTypes = emptyList(),
                    returnType = "V",
                    staticBridge = "$RUNTIME_CLASS->interceptEnterPip(Landroid/app/Activity;)V",
                ),
                VirtualCallRedirect(
                    ownerClass = "Landroid/app/Activity;",
                    methodName = "enterPictureInPictureMode",
                    parameterTypes = listOf("Landroid/app/PictureInPictureParams;"),
                    returnType = "Z",
                    staticBridge = "$RUNTIME_CLASS->interceptEnterPipParams(Landroid/app/Activity;Landroid/app/PictureInPictureParams;)Z",
                ),
            ),
        )
        hookMapsActivityOnBackPressed()
        markMapsPatched(
            "pipPatched",
            "noLiveUpdatePatched",
            "navAudioRoutingPatched",
            "ttsEnhancePatched",
            "doubleBackExitPatched",
        )
    }
}

@Suppress("unused")
val mapsPrivacyVaultCleanShareSuitePatch = patch(
    name = "Privacy Vault: Biometric App Lock, Recents Shield & Clean Share",
    description = "[5 Features] • Fail-Closed Biometric & PIN App Lock (AuroraBackGuard API 33–38) • Recents Thumbnail & Screenshot Privacy Shield • Tracking-Free Shared Maps Link Sanitizer (strips g_st, g_ep, utm_*, fbclid) • Short Maps Link Expander • Open External Map Links Toolkit",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_PRIVACY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        MapsPatchKernel.redirectVirtualCalls(
            listOf(
                VirtualCallRedirect(
                    ownerClass = "Landroid/content/Intent;",
                    methodName = "putExtra",
                    parameterTypes = listOf("Ljava/lang/String;", "Ljava/lang/String;"),
                    returnType = "Landroid/content/Intent;",
                    staticBridge = "$RUNTIME_CLASS->interceptIntentPutExtraString(Landroid/content/Intent;Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;",
                ),
            ),
        )
        markMapsPatched(
            "appLockPatched",
            "privacyShieldPatched",
            "cleanSharePatched",
            "shortLinkExpandPatched",
            "externalLinksPatched",
        )
    }
}

@Suppress("unused")
val mapsVirtualGpsShieldSuitePatch = patch(
    name = "Virtual GPS Mask & Location Privacy Jitter Shield",
    description = "[2 Features] • Live Configurable Virtual GPS Coordinates & Privacy Jitter Radius (50m–5km) • Clean-Room LocationManager.getLastKnownLocation Hook & Live HUD Transform",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_PRIVACY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        MapsPatchKernel.redirectVirtualCalls(
            listOf(
                VirtualCallRedirect(
                    ownerClass = "Landroid/location/LocationManager;",
                    methodName = "getLastKnownLocation",
                    parameterTypes = listOf("Ljava/lang/String;"),
                    returnType = "Landroid/location/Location;",
                    staticBridge = "$RUNTIME_CLASS->interceptLastKnownLocation(Landroid/location/LocationManager;Ljava/lang/String;)Landroid/location/Location;",
                ),
            ),
        )
        markMapsPatched("virtualLocationPatched")
    }
}

@Suppress("unused")
val mapsVietmapCompanionSuitePatch = patch(
    name = "VietMap Live & WYN Non-Root Alert Widget Companion",
    description = "[2 Features] • 100% Non-Root AppWidgetHost Companion Bridge Reading VIETMAP LIVE / WYN Speed-Camera & Speed-Limit Alerts onto Live GPS HUD • Scoped <queries> Package Visibility (Zero QUERY_ALL_PACKAGES)",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val queriesNodes = root.getElementsByTagName("queries")
            val queries = if (queriesNodes.length > 0) {
                queriesNodes.item(0) as Element
            } else {
                manifest.createElement("queries").also { root.appendChild(it) }
            }
            val existing = (0 until queries.childNodes.length)
                .mapNotNull { queries.childNodes.item(it) as? Element }
                .filter { it.tagName == "package" }
                .map { it.getAttribute("android:name") }
                .toSet()
            for (pkg in listOf("vn.vietmap.live", "com.vietmap.live", "com.wyn.vietmap")) {
                if (pkg !in existing) {
                    queries.appendChild(manifest.mapsEl("package", "android:name" to pkg))
                }
            }
        }
        markMapsPatched("vietMapAlertsPatched")
    }
}

@Suppress("unused")
val mapsUpdateSpoofTelemetryHygieneSuitePatch = patch(
    name = "Update Prompt Guard, Play Installer Spoof & Telemetry Hygiene",
    description = "[3 Features] • Clean-Room Play Store Installer Source Spoof (API 29–38 getInstallerPackageName & getInstallSourceInfo) • In-App Update Prompt Guard • Strips AD_ID & Advertising Telemetry Permissions From Manifest",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_PRIVACY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        MapsPatchKernel.redirectVirtualCalls(
            listOf(
                VirtualCallRedirect(
                    ownerClass = "Landroid/content/pm/PackageManager;",
                    methodName = "getInstallerPackageName",
                    parameterTypes = listOf("Ljava/lang/String;"),
                    returnType = "Ljava/lang/String;",
                    staticBridge = "$RUNTIME_CLASS->interceptInstallerPackageName(Landroid/content/pm/PackageManager;Ljava/lang/String;)Ljava/lang/String;",
                ),
                VirtualCallRedirect(
                    ownerClass = "Landroid/content/pm/PackageManager;",
                    methodName = "getInstallSourceInfo",
                    parameterTypes = listOf("Ljava/lang/String;"),
                    returnType = "Landroid/content/pm/InstallSourceInfo;",
                    staticBridge = "$RUNTIME_CLASS->interceptInstallSourceInfo(Landroid/content/pm/PackageManager;Ljava/lang/String;)Landroid/content/pm/InstallSourceInfo;",
                ),
            ),
        )
        document("AndroidManifest.xml").use { manifest ->
            val stripPerms = setOf(
                "com.google.android.gms.permission.AD_ID",
                "android.permission.ACCESS_ADSERVICES_AD_ID",
                "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
                "android.permission.ACCESS_ADSERVICES_TOPICS",
            )
            val perms = manifest.getElementsByTagName("uses-permission")
            for (i in perms.length - 1 downTo 0) {
                val el = perms.item(i) as? Element ?: continue
                if (el.getAttribute("android:name") in stripPerms) {
                    el.parentNode?.removeChild(el)
                }
            }
        }
        markMapsPatched("installerSpoofPatched", "updateBypassPatched", "disableSurveysPatched")
    }
}

@Suppress("unused")
val mapsDeclutterOledEngineSuitePatch = patch(
    name = "Ad-Free Declutter, OLED True-Black & Compact Cards Engine",
    description = "[5 Features] • 100% Clean-Room Multi-Language Sponsored/Ad Card Declutter (Zero Obfuscated Anchors) • RGB Luminance Classifier Converting Dark Gray Material Surfaces to Pure OLED #000000 • Hide Ask Maps / Gemini, Live View AR, Watermark & Explore Tabs via Dynamic Entry Names • Compact Rectangle Cards • Instant Restore on Toggle OFF",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("declutterOledPatched", "hideAskMapsPatched", "hideLiveViewPatched", "hideWatermarkPatched")
    }
}

@Suppress("unused")
val mapsLocalVaultTimelineSuitePatch = patch(
    name = "Local Saved Places, Home/Work Chips & Private Timeline",
    description = "[4 Features] • 100% On-Device Offline Saved Places Vault (5 Lists, Up to 500 Pins, Zero Cloud / Zero Account) • 1-Tap Home & Work Navigation Shortcuts • Accent-Insensitive Local Label Search & GPX 1.1 Export • Opt-In Stay-Detection Private Timeline (>= 5 min within 80m, Never Leaves Device)",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("localVaultPatched")
    }
}

@Suppress("unused")
val mapsSpeedCameraRadarSuitePatch = patch(
    name = "Speed Camera Radar, Acoustic Chime & Road Alerts Hub",
    description = "[4 Features] • O(1) Spatial-Grid Offline Speed Camera Radar (CSV Import up to 5,000 Nodes) • +/-45° Directional Bearing Cone Eliminating Opposite-Lane False Positives • Speed-Adaptive 300m/600m/900m Warning Horizon • Pure-Java Synthesized PCM Dual-Tone Acoustic Chime & Open Road-Alert Broadcast Receiver",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_COCKPIT)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("speedRadarPatched")
    }
}

@Suppress("unused")
val mapsPowerMediaProxySuitePatch = patch(
    name = "OLED Power-Saver Cockpit, Universal Media, TTS & Proxy Kit",
    description = "[5 Features] • Minimal Monochrome Pure-#000000 OLED Power-Saver Navigation Cockpit (Manual or Low-Battery Auto Trigger) • Closable Universal Media Control Bar (Controls Spotify, Morphe YT Music, Zing MP3, Poweramp via Standard AudioManager) • Android System Voice TTS Alert Announcer • Per-App HTTP/SOCKS5 Proxy Selector (Excluded From Exports) • ISO Map Region Override",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MAPS)
    category(CATEGORY_DISPLAY)
    dependsOn(mapsAuroraHubSuitePatch)
    extendWith(EXTENSION_FILE)

    execute {
        ensureMapsLifecycleHooked()
        markMapsPatched("powerMediaProxyPatched")
    }
}
