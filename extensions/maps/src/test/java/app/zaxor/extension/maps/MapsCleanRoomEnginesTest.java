/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.content.Context;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
public class MapsCleanRoomEnginesTest {
    private Context ctx;

    @Before
    public void setUp() {
        ctx = RuntimeEnvironment.getApplication();
        MapsLocalVaultAndTimelineEngine.clearTimeline(ctx);
        MapsLocalVaultAndTimelineEngine.resetStayDetectorForTest();
        MapsSpeedCameraRadarEngine.clearAll(ctx);
        MapsNetworkAndRegionToolkit.saveProxyConfig(ctx, false, "HTTP", "", 8080);
    }

    @Test
    public void declutterAndOledClassifierDetectsAdsAndDarkMaterialSurfaces() {
        assertTrue(MapsUiDeclutterAndOledEngine.isSponsoredLabel("Sponsored"));
        assertTrue(MapsUiDeclutterAndOledEngine.isSponsoredLabel("Được tài trợ ·"));
        assertTrue(MapsUiDeclutterAndOledEngine.isSponsoredLabel("Anzeige"));
        assertFalse(MapsUiDeclutterAndOledEngine.isSponsoredLabel("Coffee Shop"));

        // Material 3 dark gray surfaces -> pure OLED black candidates
        assertTrue(MapsUiDeclutterAndOledEngine.isDarkGrayOledCandidate(0xFF131314));
        assertTrue(MapsUiDeclutterAndOledEngine.isDarkGrayOledCandidate(0xFF1F1F1F));
        assertTrue(MapsUiDeclutterAndOledEngine.isDarkGrayOledCandidate(0xFF202124));
        // Already black, white, or saturated blue accents -> preserved untouched
        assertFalse(MapsUiDeclutterAndOledEngine.isDarkGrayOledCandidate(0xFF000000));
        assertFalse(MapsUiDeclutterAndOledEngine.isDarkGrayOledCandidate(0xFFFFFFFF));
        assertFalse(MapsUiDeclutterAndOledEngine.isDarkGrayOledCandidate(0xFF1A73E8));

        assertTrue(MapsUiDeclutterAndOledEngine.shouldHideByDynamicMetadata(
                "ask_maps_banner", null, true, false, false, false));
        assertFalse(MapsUiDeclutterAndOledEngine.shouldHideByDynamicMetadata(
                "ask_maps_banner", null, false, false, false, false));
        assertTrue(MapsUiDeclutterAndOledEngine.shouldHideByDynamicMetadata(
                "google_logo_watermark", null, false, false, true, false));
    }

    @Test
    public void localVaultStoresShortcutsPlacesAccentInsensitiveSearchAndStayTimeline() {
        assertTrue(MapsLocalVaultAndTimelineEngine.saveShortcut(ctx, false, 21.0285, 105.8542, "Nha Ha Noi"));
        double[] home = MapsLocalVaultAndTimelineEngine.getShortcutCoords(ctx, false);
        assertNotNull(home);
        assertEquals(21.0285, home[0], 1e-4);

        assertTrue(MapsLocalVaultAndTimelineEngine.addPlace(ctx, "Phở Thìn Lò Đúc", "Favorites", 21.0168, 105.8576, "Ngon"));
        List<MapsLocalVaultAndTimelineEngine.SavedPlace> hits = MapsLocalVaultAndTimelineEngine.searchPlaces(ctx, "pho thin");
        assertEquals(1, hits.size());
        assertEquals("Phở Thìn Lò Đúc", hits.get(0).name);

        String gpx = MapsLocalVaultAndTimelineEngine.exportPlacesToGpx(ctx);
        assertTrue(gpx.contains("<gpx version=\"1.1\""));
        assertTrue(gpx.contains("21.016800"));

        // Private stay detection (>= 5 min within 80m)
        long t0 = 1_700_000_000_000L;
        assertFalse(MapsLocalVaultAndTimelineEngine.recordTimelineSample(ctx, 10.7769, 106.7009, t0));
        assertFalse(MapsLocalVaultAndTimelineEngine.recordTimelineSample(ctx, 10.7770, 106.7009, t0 + 120_000L));
        assertTrue(MapsLocalVaultAndTimelineEngine.recordTimelineSample(ctx, 10.7770, 106.7009, t0 + 360_000L));
        List<MapsLocalVaultAndTimelineEngine.TimelineStop> stops = MapsLocalVaultAndTimelineEngine.loadTimeline(ctx);
        assertEquals(1, stops.size());
        assertEquals(6L, stops.get(0).durationMinutes());
    }

    @Test
    public void speedCameraRadarFiltersDirectionalConeAndSynthesizesPcm() {
        String csv = "lat,lng,limit_kmh,type,label\n"
                + "21.0305,105.8542,60,SPEED,Ahead North\n"
                + "21.0265,105.8542,50,SPEED,Behind South\n";
        int imported = MapsSpeedCameraRadarEngine.importCsv(ctx, csv);
        assertEquals(2, imported);
        assertEquals(2, MapsSpeedCameraRadarEngine.cameraCount(ctx));

        // Heading North (0 deg) at 60 km/h (horizon 600m) -> matches Ahead North (~222m), ignores Behind South
        MapsSpeedCameraRadarEngine.RadarAlert north = MapsSpeedCameraRadarEngine.evaluateNearestAhead(
                21.0285, 105.8542, 0f, true, 60f);
        assertNotNull(north);
        assertEquals("Ahead North", north.camera.label);
        assertTrue(north.distanceMeters > 150.0 && north.distanceMeters < 300.0);

        // Heading East (90 deg) -> neither camera lies within +/-45 deg cone
        MapsSpeedCameraRadarEngine.RadarAlert east = MapsSpeedCameraRadarEngine.evaluateNearestAhead(
                21.0285, 105.8542, 90f, true, 60f);
        assertNull(east);

        short[] pcm = MapsSpeedCameraRadarEngine.generateDualTonePcm(22050, 784.0, 1046.5, 200);
        assertEquals(4410, pcm.length);
    }

    @Test
    public void powerSaverAndNetworkRegionToolkitValidateBoundsSafely() {
        assertTrue(MapsPowerSaverCockpitMode.shouldActivate(true, false, true, 0, 80));
        assertTrue(MapsPowerSaverCockpitMode.shouldActivate(true, false, false, 20, 18));
        assertFalse(MapsPowerSaverCockpitMode.shouldActivate(true, false, false, 20, 65));
        assertFalse(MapsPowerSaverCockpitMode.shouldActivate(true, true, true, 20, 10));

        assertTrue(MapsNetworkAndRegionToolkit.isValidProxyHost("127.0.0.1"));
        assertFalse(MapsNetworkAndRegionToolkit.isValidProxyHost("evil host; rm -rf"));
        assertTrue(MapsNetworkAndRegionToolkit.isValidProxyPort(8080));
        assertFalse(MapsNetworkAndRegionToolkit.isValidProxyPort(70000));
        assertEquals("VN", MapsNetworkAndRegionToolkit.normalizeRegionCode("vn"));
        assertEquals("", MapsNetworkAndRegionToolkit.normalizeRegionCode("123"));

        assertTrue(MapsNetworkAndRegionToolkit.saveProxyConfig(ctx, true, "SOCKS", "127.0.0.1", 1080));
        assertTrue(MapsNetworkAndRegionToolkit.isProxyConfiguredAndEnabled(ctx));
        assertEquals("SOCKS (Active)", MapsNetworkAndRegionToolkit.getProxySummary(ctx));
    }
}
