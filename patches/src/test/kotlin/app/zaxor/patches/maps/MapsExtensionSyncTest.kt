/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/test/kotlin/app/zaxor/patches/maps/MapsExtensionSyncTest.kt
// Kotlin / kotlin.test + JUnit 5 (JVM 11) / 100% Clean-Room contract, bridge & zero-upstream guard for Maps X0R

package app.zaxor.patches.maps

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MapsExtensionSyncTest {

    @Test
    fun `Maps X0R is 100 percent clean-room, non-root, and free of upstream packages or hardcoded obfuscation`() {
        val repoRoot = checkNotNull(locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val extRoot = File(repoRoot, "extensions/maps/src/main/java")
        val patchesRoot = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/maps")

        val forbiddenTokens = listOf(
            "su -c",
            "/system/bin/su",
            "Runtime.getRuntime().exec",
            "ProcessBuilder(\"su\"",
            "libmagisk",
            "XposedBridge",
            "org.ungoogled",
            "nl.johninnl",
            "app.danielthemaniel",
            "app.waze.elevenlabs",
            "patches.maps.gearslip",
        )

        val javaFiles = extRoot.walkTopDown().filter { it.isFile && it.extension == "java" }.toList()
        val ktFiles = patchesRoot.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()
        assertTrue(javaFiles.size >= 40, "Expected >= 40 clean-room Maps Java files, found ${javaFiles.size}")
        assertTrue(ktFiles.size >= 5, "Expected >= 5 clean-room Maps Kotlin files, found ${ktFiles.size}")

        for (file in javaFiles + ktFiles) {
            val content = file.readText()
            for (token in forbiddenTokens) {
                assertFalse(
                    content.contains(token),
                    "Forbidden root/upstream token '$token' found in ${file.name}",
                )
            }
        }
        assertFalse(File(repoRoot, "extensions/maps-car").exists(), "Legacy upstream extensions/maps-car must remain deleted")
    }

    @Test
    fun `every clean-room bridge and markMapsPatched marker exists in Maps Java extension`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val extRoot = File(repoRoot, "extensions/maps/src/main/java/app/zaxor/extension/maps")

        val expectedBridges = mapOf(
            "MapsX0RRuntime.java" to listOf(
                "onApplicationCreate(Application",
                "applyDefault(Context",
                "interceptPerformHapticFeedback(View",
                "interceptPerformHapticFeedback2(View",
                "interceptEnterPip(Activity",
                "interceptEnterPipParams(Activity",
                "interceptIntentPutExtraString(Intent",
                "interceptLastKnownLocation(LocationManager",
                "interceptInstallerPackageName(PackageManager",
                "interceptInstallSourceInfo(PackageManager",
                "shouldConsumeBackPress(Activity",
            ),
            "MapsX0RSettingsActivity.java" to listOf(
                "AuroraHubChrome.buildHeroDashboard",
                "AuroraLanguagePickerDialog.show",
                "AuroraSupportCenterDialog.registerDiagnosticsProvider",
                "AuroraI18n.applyLayoutDirection",
            ),
            "MapsAndroid18CompatGuard.java" to listOf(
                "applySafeEdgeToEdgeCutout(",
                "safePendingIntentFlags(",
                "safeRegisterReceiver(",
                "androidRuntimeSummary()",
            ),
            "MapsElevationAndSlopeHud.java" to listOf(
                "onSample(",
                "isSteepGrade()",
                "hudSegment(",
                "showDialog(",
            ),
            "MapsFuelRangeGuardian.java" to listOf(
                "estimate(",
                "formatSummary(",
                "showDialog(",
            ),
            "MapsTripSplitAndChecklist.java" to listOf(
                "computeSplit(",
                "formatReceipt(",
                "showDialog(",
            ),
            "MapsAppLock.java" to listOf("AuroraBackGuard.registerPredictiveBack", "BiometricPrompt"),
            "MapsCompassRadar.java" to listOf("cardinalLabel(float", "bearingDegrees(double", "distanceMeters(double"),
            "MapsGpxImporter.java" to listOf("parseWaypoints(String", "showImportDialog("),
            "MapsLocalPlacesVault.java" to listOf("normalizeVietnamese(String", "searchPlaces(", "importAnyFormat(", "exportToKml("),
            "MapsSpeedCameraRadar.java" to listOf("parseCameraDataset(String", "evaluateCameras(", "evaluateSpeedingChime(", "computeBearingDegrees("),
            "MapsOledPowerSaverActivity.java" to listOf("launch(Context", "formatSpeedLine("),
            "MapsFloatingMediaStrip.java" to listOf("parseMediaIntent(", "hudSegment("),
            "MapsRegionAndProxy.java" to listOf("applyRegionOverride()", "syncJavaProxySelector()", "isValidProxyEndpoint("),
            "MapsWindshieldHudProjector.java" to listOf("smoothSpeedKmh(", "computeSpeedReadoutColor(", "syncOverlay(", "toggle("),
            "MapsCornerAndGForceTelemetryEngine.java" to listOf("computeTotalG(", "computeLeanAngleDeg(", "stepSprintTimer(", "isImpactSpike(", "showDialog("),
            "MapsRouteStopOptimizerAndCorridorEngine.java" to listOf("optimizeRoute(", "buildGoogleMapsMultiStopUrls(", "exportOptimizedGpx(", "showDialog("),
            "MapsGnssSatelliteAndTunnelDeadReckoningEngine.java" to listOf("projectPolar(", "evaluateIntegrity(", "projectDeadReckoning(", "showDialog("),
            "MapsGeoFenceAndDestinationWakeAlarmEngine.java" to listOf("evaluateAlarms(", "generateWakeSirenPcm(", "showDialog("),
        )
        for ((rel, sigs) in expectedBridges) {
            val f = File(extRoot, rel)
            assertTrue(f.isFile, "Missing clean-room Maps extension file: $rel")
            val text = f.readText()
            for (s in sigs) {
                assertTrue(text.contains(s), "Missing '$s' in $rel")
            }
        }

        // Verify every markMapsPatched("...") argument matches a declared *Patched() method in ZaxorMapsPrefs.java.
        val prefsText = File(extRoot, "ZaxorMapsPrefs.java").readText()
        val declaredMarkers = Regex("""public\s+static\s+boolean\s+([A-Za-z0-9_]+Patched)\s*\(\s*\)""")
            .findAll(prefsText)
            .map { it.groupValues[1] }
            .toSet()

        val patchesRoot = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/maps")
        val blockRe = Regex("""markMapsPatched\s*\(([^)]+)\)""", RegexOption.DOT_MATCHES_ALL)
        val strRe = Regex(""""([^"]+)"""")
        val missingMarkers = mutableListOf<String>()
        val usedMarkers = mutableSetOf<String>()
        var checkedMarkers = 0
        for (kt in patchesRoot.walkTopDown().filter { it.isFile && it.extension == "kt" }) {
            for (blk in blockRe.findAll(kt.readText())) {
                for (m in strRe.findAll(blk.groupValues[1])) {
                    val marker = m.groupValues[1]
                    checkedMarkers++
                    usedMarkers += marker
                    if (marker !in declaredMarkers) {
                        missingMarkers.add("${kt.name} -> $marker")
                    }
                }
            }
        }
        assertTrue(checkedMarkers >= 50, "Expected >= 50 markMapsPatched markers across Maps suites, found $checkedMarkers")
        assertTrue(missingMarkers.isEmpty(), "Undeclared ZaxorMapsPrefs markers: $missingMarkers")
        val deadMarkers = declaredMarkers - usedMarkers
        assertTrue(deadMarkers.isEmpty(), "Dead unreferenced *Patched() markers left in ZaxorMapsPrefs.java: $deadMarkers")
    }

    @Test
    fun `Maps X0R exports exactly 23 clean-room curated Flagship Suites`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val mapsDir = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/maps")
        val namedRe = Regex("""val\s+[a-zA-Z0-9_]+\s*=\s*patch\s*\(\s*name\s*=\s*"([^"]+)"""", RegexOption.DOT_MATCHES_ALL)
        val names = mapsDir.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .flatMap { namedRe.findAll(it.readText()).map { m -> m.groupValues[1].trim() } }
            .toList()
        assertEquals(23, names.size, "Expected 23 clean-room Google Maps Flagship Suites, found ${names.size}: $names")
    }

    private fun locateRepoRoot(): File? {
        var dir: File? = File(System.getProperty("user.dir")).absoluteFile
        while (dir != null) {
            if (File(dir, "settings.gradle.kts").isFile && File(dir, "extensions/maps").isDirectory) {
                return dir
            }
            dir = dir.parentFile
        }
        return null
    }
}
