/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.location.Location;
import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;
import android.os.SystemClock;
import android.util.TypedValue;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 100% clean-room KazeXor Offline Speed Camera Radar, Synthesized Acoustic Chime &amp;
 * Open Third-Party Road-Alert Receiver.
 *
 * <p>Uses a 0.05-degree spatial hash grid for O(1) average lookup, a +/- 45-degree directional
 * bearing cone to eliminate opposite-lane false positives, speed-adaptive warning distances
 * (300m / 600m / 900m), pure-Java PCM 16-bit sine wave chime synthesis (zero bundled audio
 * assets), and Android 13–18 compliant broadcast registration.
 */
public final class MapsSpeedCameraRadarEngine {
    public static final String PREFS_NAME = "zaxor_maps_speed_radar";
    private static final String KEY_CAMERAS_JSON = "cameras_v1";
    public static final String ACTION_ROAD_ALERT = "app.zaxor.maps.ACTION_ROAD_ALERT";

    public static final double GRID_STEP_DEG = 0.05;
    public static final double BEARING_CONE_HALF_DEG = 45.0;
    public static final int MAX_CAMERAS = 5000;
    private static final long CHIME_COOLDOWN_MS = 8000L;
    private static final long EXTERNAL_ALERT_TTL_MS = 25_000L;

    public static final class CameraNode {
        public final double lat;
        public final double lng;
        public final int limitKmh;
        public final String type;
        public final String label;

        public CameraNode(double lat, double lng, int limitKmh, String type, String label) {
            this.lat = lat;
            this.lng = lng;
            this.limitKmh = Math.max(0, Math.min(200, limitKmh));
            this.type = (type != null && !type.trim().isEmpty()) ? type.trim() : "SPEED";
            this.label = label != null ? label.trim() : "";
        }
    }

    public static final class RadarAlert {
        public final CameraNode camera;
        public final double distanceMeters;
        public final double bearingDiffDeg;

        public RadarAlert(CameraNode camera, double distanceMeters, double bearingDiffDeg) {
            this.camera = camera;
            this.distanceMeters = distanceMeters;
            this.bearingDiffDeg = bearingDiffDeg;
        }
    }

    private static final Map<Long, List<CameraNode>> SPATIAL_GRID = new HashMap<>();
    private static final List<CameraNode> ALL_CAMERAS = new ArrayList<>();
    private static boolean loadedFromPrefs = false;
    private static volatile RadarAlert latestAlert = null;
    private static volatile String externalAlertText = "";
    private static volatile long externalAlertAtMs = 0L;
    private static volatile long lastChimeElapsedMs = 0L;
    private static boolean receiverRegistered = false;

    private MapsSpeedCameraRadarEngine() {}

    /** Computes speed-adaptive warning horizon: 300m urban, 600m highway, 900m expressway. */
    public static double warningHorizonMeters(float speedKmh) {
        if (speedKmh >= 90f) return 900.0;
        if (speedKmh >= 55f) return 600.0;
        return 300.0;
    }

    /** Shortest angular difference in degrees [0..180]. */
    public static double angularDiffDeg(double a, double b) {
        double d = Math.abs((a - b) % 360.0);
        return d > 180.0 ? 360.0 - d : d;
    }

    private static long cellKey(double lat, double lng) {
        int r = (int) Math.floor((lat + 90.0) / GRID_STEP_DEG);
        int c = (int) Math.floor((lng + 180.0) / GRID_STEP_DEG);
        return (((long) r) << 32) | (c & 0xFFFFFFFFL);
    }

    public static synchronized void clearAll(Context ctx) {
        SPATIAL_GRID.clear();
        ALL_CAMERAS.clear();
        latestAlert = null;
        loadedFromPrefs = true;
        if (ctx != null) prefs(ctx).edit().remove(KEY_CAMERAS_JSON).apply();
    }

    public static synchronized int cameraCount(Context ctx) {
        ensureLoaded(ctx);
        return ALL_CAMERAS.size();
    }

    public static synchronized void addCamera(Context ctx, CameraNode cam) {
        if (cam == null || !MapsParkingSpot.isValidLatLng(cam.lat, cam.lng)) return;
        ensureLoaded(ctx);
        if (ALL_CAMERAS.size() >= MAX_CAMERAS) return;
        indexNode(cam);
        if (ctx != null) persist(ctx);
    }

    /**
     * Parses simple CSV lines (`lat,lng,limit_kmh[,type[,label]]`) into CameraNodes and indexes them.
     * Returns number of valid cameras imported.
     */
    public static synchronized int importCsv(Context ctx, String csvText) {
        if (csvText == null || csvText.trim().isEmpty()) return 0;
        ensureLoaded(ctx);
        int added = 0;
        String[] lines = csvText.split("\\r?\\n");
        for (String line : lines) {
            if (ALL_CAMERAS.size() >= MAX_CAMERAS) break;
            String t = line.trim();
            if (t.isEmpty() || t.startsWith("#") || t.toLowerCase(Locale.ROOT).startsWith("lat")) continue;
            String[] p = t.split(",");
            if (p.length < 2) continue;
            try {
                double lat = Double.parseDouble(p[0].trim());
                double lng = Double.parseDouble(p[1].trim());
                if (!MapsParkingSpot.isValidLatLng(lat, lng)) continue;
                int limit = (p.length >= 3 && !p[2].trim().isEmpty()) ? Integer.parseInt(p[2].trim()) : 50;
                String type = p.length >= 4 ? p[3].trim() : "SPEED";
                String label = p.length >= 5 ? p[4].trim() : "";
                indexNode(new CameraNode(lat, lng, limit, type, label));
                added++;
            } catch (NumberFormatException ignored) {}
        }
        if (added > 0 && ctx != null) persist(ctx);
        return added;
    }

    private static void indexNode(CameraNode cam) {
        ALL_CAMERAS.add(cam);
        long key = cellKey(cam.lat, cam.lng);
        List<CameraNode> bucket = SPATIAL_GRID.get(key);
        if (bucket == null) {
            bucket = new ArrayList<>();
            SPATIAL_GRID.put(key, bucket);
        }
        bucket.add(cam);
    }

    /** Evaluates nearest ahead speed camera within speed-adaptive horizon and +/- 45 deg cone. */
    public static synchronized RadarAlert evaluateNearestAhead(
            double lat, double lng, float bearingDeg, boolean hasBearing, float speedKmh) {
        if (!MapsParkingSpot.isValidLatLng(lat, lng) || ALL_CAMERAS.isEmpty()) {
            latestAlert = null;
            return null;
        }
        double horizon = warningHorizonMeters(speedKmh);
        int baseR = (int) Math.floor((lat + 90.0) / GRID_STEP_DEG);
        int baseC = (int) Math.floor((lng + 180.0) / GRID_STEP_DEG);

        RadarAlert best = null;
        for (int dr = -1; dr <= 1; dr++) {
            for (int dc = -1; dc <= 1; dc++) {
                long k = (((long) (baseR + dr)) << 32) | ((baseC + dc) & 0xFFFFFFFFL);
                List<CameraNode> bucket = SPATIAL_GRID.get(k);
                if (bucket == null) continue;
                for (CameraNode cam : bucket) {
                    double dist = MapsTripComputer.haversineMeters(lat, lng, cam.lat, cam.lng);
                    if (dist > horizon) continue;
                    double diff = 0.0;
                    if (hasBearing && speedKmh >= 5f) {
                        double brgToCam = MapsCompassRadar.bearingDegrees(lat, lng, cam.lat, cam.lng);
                        diff = angularDiffDeg(bearingDeg, brgToCam);
                        if (diff > BEARING_CONE_HALF_DEG) continue;
                    }
                    if (best == null || dist < best.distanceMeters) {
                        best = new RadarAlert(cam, dist, diff);
                    }
                }
            }
        }
        latestAlert = best;
        return best;
    }

    public static void onLocationFix(Context ctx, Location loc) {
        if (loc == null || !ZaxorMapsPrefs.speedRadarPatched() || !ZaxorMapsPrefs.SPEED_RADAR_ENABLED || ZaxorMapsPrefs.isMasterPaused()) {
            latestAlert = null;
            return;
        }
        ensureLoaded(ctx);
        float speedKmh = loc.hasSpeed() ? Math.max(0f, loc.getSpeed() * 3.6f) : 0f;
        RadarAlert alert = evaluateNearestAhead(
                loc.getLatitude(), loc.getLongitude(), loc.getBearing(), loc.hasBearing(), speedKmh);
        if (alert != null && ZaxorMapsPrefs.SPEED_RADAR_CHIME) {
            boolean overspeed = alert.camera.limitKmh > 0 && speedKmh > (alert.camera.limitKmh + 3f);
            if (overspeed || alert.distanceMeters <= 250.0) {
                playSynthesizedChimeIfReady(overspeed);
            }
        }
    }

    /** Generates a clean dual-tone PCM 16-bit sine wave alert (zero bundled audio files). */
    public static short[] generateDualTonePcm(int sampleRateHz, double freq1Hz, double freq2Hz, int durationMs) {
        int samples = Math.max(1, (sampleRateHz * durationMs) / 1000);
        short[] pcm = new short[samples];
        int half = samples / 2;
        for (int i = 0; i < samples; i++) {
            double f = (i < half) ? freq1Hz : freq2Hz;
            // Gentle Hanning-like envelope inside each half-tone to avoid audio clicks
            int localI = (i < half) ? i : (i - half);
            int localN = (i < half) ? half : (samples - half);
            double env = Math.sin(Math.PI * localI / Math.max(1, localN));
            double val = Math.sin(2.0 * Math.PI * f * i / sampleRateHz) * env * 12000.0;
            pcm[i] = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, Math.round(val)));
        }
        return pcm;
    }

    private static void playSynthesizedChimeIfReady(final boolean urgent) {
        long now = SystemClock.elapsedRealtime();
        if (now - lastChimeElapsedMs < CHIME_COOLDOWN_MS) return;
        lastChimeElapsedMs = now;
        new Thread(() -> {
            AudioTrack track = null;
            try {
                int sr = 22050;
                short[] pcm = generateDualTonePcm(sr, urgent ? 987.77 : 783.99, urgent ? 1318.51 : 1046.50, 260);
                track = new AudioTrack.Builder()
                        .setAudioAttributes(new AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build())
                        .setAudioFormat(new AudioFormat.Builder()
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setSampleRate(sr)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build())
                        .setBufferSizeInBytes(pcm.length * 2)
                        .setTransferMode(AudioTrack.MODE_STATIC)
                        .build();
                track.write(pcm, 0, pcm.length);
                track.play();
                Thread.sleep(300L);
            } catch (Throwable ignored) {
            } finally {
                if (track != null) {
                    try { track.release(); } catch (Throwable ignored) {}
                }
            }
        }, "zaxor-radar-chime").start();
    }

    /** Registers Android 13–18 compliant receiver for open third-party road alert broadcasts. */
    public static synchronized void registerAlertReceiver(Context ctx) {
        if (ctx == null || receiverRegistered || !ZaxorMapsPrefs.speedRadarPatched()) return;
        Context app = ctx.getApplicationContext();
        Context host = app != null ? app : ctx;
        IntentFilter filter = new IntentFilter(ACTION_ROAD_ALERT);
        BroadcastReceiver rx = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                if (intent == null || !ACTION_ROAD_ALERT.equals(intent.getAction())) return;
                String msg = intent.getStringExtra("alert_text");
                int limit = intent.getIntExtra("speed_limit_kmh", 0);
                if (msg != null && !msg.trim().isEmpty()) {
                    String safe = msg.trim();
                    if (safe.length() > 48) safe = safe.substring(0, 48);
                    externalAlertText = limit > 0 ? (safe + " " + limit) : safe;
                    externalAlertAtMs = SystemClock.elapsedRealtime();
                    ZaxorMapsPrefs.recordHit("radar.external_alert");
                }
            }
        };
        if (MapsAndroid18CompatGuard.safeRegisterReceiver(host, rx, filter, true)) {
            receiverRegistered = true;
        }
    }

    public static String hudBadge() {
        if (!ZaxorMapsPrefs.speedRadarPatched() || ZaxorMapsPrefs.isMasterPaused()) return "";
        RadarAlert a = latestAlert;
        if (a != null) {
            String lim = a.camera.limitKmh > 0 ? (" " + a.camera.limitKmh) : "";
            return "CAM" + lim + " " + Math.round(a.distanceMeters) + "m";
        }
        if (!externalAlertText.isEmpty() && (SystemClock.elapsedRealtime() - externalAlertAtMs) <= EXTERNAL_ALERT_TTL_MS) {
            return externalAlertText;
        }
        return "";
    }

    public static void showDialog(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final boolean vi = "vi".equalsIgnoreCase(MapsI18n.t(activity, "vi", "en"));
        int count = cameraCount(activity);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(16 * activity.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad, pad, pad);

        TextView info = new TextView(activity);
        info.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        info.setText(vi
                ? "Số điểm Camera đang lưu cục bộ: " + count + "\nDán danh sách CSV (lat,lng,limit_kmh,type,label) để nạp thêm ngoại tuyến:"
                : "Offline Speed Cameras indexed: " + count + "\nPaste CSV lines (lat,lng,limit_kmh,type,label) to import offline:");
        box.addView(info);

        final EditText etCsv = new EditText(activity);
        etCsv.setHint("21.0285, 105.8542, 60, SPEED, Cau Nhat Tan");
        etCsv.setMinLines(3);
        box.addView(etCsv);

        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Radar Camera Tốc Độ Ngoại Tuyến" : "Offline Speed Camera Radar")
                .setView(box)
                .setNeutralButton(vi ? "Xóa hết" : "Clear All", (d, w) -> {
                    clearAll(activity);
                    Toast.makeText(activity, vi ? "Đã xóa danh sách camera!" : "Cleared camera database!", Toast.LENGTH_SHORT).show();
                })
                .setPositiveButton(vi ? "Nạp CSV" : "Import CSV", (d, w) -> {
                    int n = importCsv(activity, etCsv.getText().toString());
                    Toast.makeText(activity,
                            vi ? ("Đã nạp " + n + " điểm camera!") : ("Imported " + n + " cameras!"),
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    private static synchronized void ensureLoaded(Context ctx) {
        if (loadedFromPrefs || ctx == null) return;
        loadedFromPrefs = true;
        String raw = prefs(ctx).getString(KEY_CAMERAS_JSON, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length() && ALL_CAMERAS.size() < MAX_CAMERAS; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                double lat = o.optDouble("lat", Double.NaN);
                double lng = o.optDouble("lng", Double.NaN);
                if (!MapsParkingSpot.isValidLatLng(lat, lng)) continue;
                indexNode(new CameraNode(lat, lng, o.optInt("lim", 50), o.optString("t", "SPEED"), o.optString("l", "")));
            }
        } catch (Throwable ignored) {}
    }

    private static void persist(Context ctx) {
        try {
            JSONArray arr = new JSONArray();
            for (CameraNode c : ALL_CAMERAS) {
                JSONObject o = new JSONObject();
                o.put("lat", c.lat);
                o.put("lng", c.lng);
                o.put("lim", c.limitKmh);
                o.put("t", c.type);
                o.put("l", c.label);
                arr.put(o);
            }
            prefs(ctx).edit().putString(KEY_CAMERAS_JSON, arr.toString()).apply();
        } catch (Throwable ignored) {}
    }

    private static SharedPreferences prefs(Context ctx) {
        Context app = ctx.getApplicationContext();
        return (app != null ? app : ctx).getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
}
