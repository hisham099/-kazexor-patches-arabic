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
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.location.Location;
import android.net.Uri;
import android.text.InputType;
import android.util.TypedValue;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * 100% on-device Local Saved Places Vault, Home/Work Quick Shortcuts &amp; Opt-In Private Timeline.
 *
 * <p>Operates completely offline without a Google account or cloud sync. Data never leaves
 * {@code MODE_PRIVATE} app storage unless the user explicitly exports GPX.
 */
public final class MapsLocalVaultAndTimelineEngine {
    public static final String PREFS_NAME = "zaxor_maps_local_vault";
    private static final String KEY_PLACES_JSON = "saved_places_v1";
    private static final String KEY_TIMELINE_JSON = "private_timeline_v1";
    private static final String KEY_HOME_LAT = "home_lat";
    private static final String KEY_HOME_LNG = "home_lng";
    private static final String KEY_HOME_LABEL = "home_label";
    private static final String KEY_WORK_LAT = "work_lat";
    private static final String KEY_WORK_LNG = "work_lng";
    private static final String KEY_WORK_LABEL = "work_label";

    public static final String[] LISTS = {"Favorites", "Want to Go", "Starred", "Travel", "Labels"};
    public static final int MAX_SAVED_PLACES = 500;
    public static final int MAX_TIMELINE_STOPS = 400;
    public static final double STAY_RADIUS_M = 80.0;
    public static final long STAY_MIN_MS = 5L * 60L * 1000L; // 5 minutes

    public static final class SavedPlace {
        public final String id;
        public final String name;
        public final String listName;
        public final double lat;
        public final double lng;
        public final String note;
        public final long createdAtMs;

        public SavedPlace(String id, String name, String listName, double lat, double lng, String note, long createdAtMs) {
            this.id = id != null ? id : String.valueOf(createdAtMs);
            this.name = name != null ? name.trim() : "";
            this.listName = normalizeList(listName);
            this.lat = lat;
            this.lng = lng;
            this.note = note != null ? note.trim() : "";
            this.createdAtMs = createdAtMs;
        }
    }

    public static final class TimelineStop {
        public final double lat;
        public final double lng;
        public final long arrivedAtMs;
        public final long departedAtMs;

        public TimelineStop(double lat, double lng, long arrivedAtMs, long departedAtMs) {
            this.lat = lat;
            this.lng = lng;
            this.arrivedAtMs = arrivedAtMs;
            this.departedAtMs = Math.max(arrivedAtMs, departedAtMs);
        }

        public long durationMinutes() {
            return Math.max(0L, (departedAtMs - arrivedAtMs) / 60_000L);
        }
    }

    // Active stay detector state (in-memory, opt-in)
    private static boolean anchorSet = false;
    private static double anchorLat = 0.0;
    private static double anchorLng = 0.0;
    private static long anchorStartMs = 0L;
    private static boolean stayCommitted = false;

    private MapsLocalVaultAndTimelineEngine() {}

    public static String normalizeList(String raw) {
        if (raw == null || raw.trim().isEmpty()) return LISTS[0];
        for (String l : LISTS) {
            if (l.equalsIgnoreCase(raw.trim())) return l;
        }
        return LISTS[0];
    }

    // ---- Home & Work 1-Tap Shortcuts ----

    public static boolean saveShortcut(Context ctx, boolean isWork, double lat, double lng, String label) {
        if (ctx == null || !MapsParkingSpot.isValidLatLng(lat, lng)) return false;
        String safeLabel = label != null ? label.trim() : "";
        if (safeLabel.length() > 80) safeLabel = safeLabel.substring(0, 80);
        prefs(ctx).edit()
                .putString(isWork ? KEY_WORK_LAT : KEY_HOME_LAT, String.valueOf(lat))
                .putString(isWork ? KEY_WORK_LNG : KEY_HOME_LNG, String.valueOf(lng))
                .putString(isWork ? KEY_WORK_LABEL : KEY_HOME_LABEL, safeLabel)
                .apply();
        return true;
    }

    public static double[] getShortcutCoords(Context ctx, boolean isWork) {
        if (ctx == null) return null;
        SharedPreferences sp = prefs(ctx);
        String sLat = sp.getString(isWork ? KEY_WORK_LAT : KEY_HOME_LAT, null);
        String sLng = sp.getString(isWork ? KEY_WORK_LNG : KEY_HOME_LNG, null);
        if (sLat == null || sLng == null) return null;
        try {
            double lat = Double.parseDouble(sLat);
            double lng = Double.parseDouble(sLng);
            return MapsParkingSpot.isValidLatLng(lat, lng) ? new double[] {lat, lng} : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    public static String getShortcutLabel(Context ctx, boolean isWork) {
        if (ctx == null) return "";
        return prefs(ctx).getString(isWork ? KEY_WORK_LABEL : KEY_HOME_LABEL, "");
    }

    public static boolean launchNavigationTo(Context ctx, double lat, double lng, String label) {
        if (ctx == null || !MapsParkingSpot.isValidLatLng(lat, lng)) return false;
        try {
            Uri uri = Uri.parse(String.format(Locale.US, "google.navigation:q=%.6f,%.6f", lat, lng));
            Intent nav = new Intent(Intent.ACTION_VIEW, uri);
            nav.setPackage(ctx.getPackageName());
            if (!(ctx instanceof Activity)) nav.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            ctx.startActivity(nav);
            return true;
        } catch (Throwable ignored) {
            try {
                String geo = MapsCoordToolkit.buildGeoUri(lat, lng);
                if (geo.isEmpty()) return false;
                Intent fallback = new Intent(Intent.ACTION_VIEW, Uri.parse(geo));
                if (!(ctx instanceof Activity)) fallback.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                ctx.startActivity(fallback);
                return true;
            } catch (Throwable ignored2) {
                return false;
            }
        }
    }

    // ---- Offline Saved Places Vault ----

    public static List<SavedPlace> loadPlaces(Context ctx) {
        List<SavedPlace> out = new ArrayList<>();
        if (ctx == null) return out;
        String raw = prefs(ctx).getString(KEY_PLACES_JSON, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length() && out.size() < MAX_SAVED_PLACES; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                double lat = o.optDouble("lat", Double.NaN);
                double lng = o.optDouble("lng", Double.NaN);
                if (!MapsParkingSpot.isValidLatLng(lat, lng)) continue;
                out.add(new SavedPlace(
                        o.optString("id", String.valueOf(i)),
                        o.optString("name", ""),
                        o.optString("list", LISTS[0]),
                        lat,
                        lng,
                        o.optString("note", ""),
                        o.optLong("ts", 0L)));
            }
        } catch (Throwable ignored) {}
        return out;
    }

    public static boolean addPlace(Context ctx, String name, String listName, double lat, double lng, String note) {
        if (ctx == null || name == null || name.trim().isEmpty() || !MapsParkingSpot.isValidLatLng(lat, lng)) {
            return false;
        }
        List<SavedPlace> all = loadPlaces(ctx);
        if (all.size() >= MAX_SAVED_PLACES) {
            all.remove(0);
        }
        long now = System.currentTimeMillis();
        all.add(new SavedPlace("p_" + now + "_" + all.size(), name.trim(), listName, lat, lng, note, now));
        return persistPlaces(ctx, all);
    }

    public static boolean deletePlace(Context ctx, String id) {
        if (ctx == null || id == null) return false;
        List<SavedPlace> all = loadPlaces(ctx);
        boolean removed = false;
        for (int i = all.size() - 1; i >= 0; i--) {
            if (id.equals(all.get(i).id)) {
                all.remove(i);
                removed = true;
            }
        }
        return removed && persistPlaces(ctx, all);
    }

    public static List<SavedPlace> searchPlaces(Context ctx, String query) {
        List<SavedPlace> all = loadPlaces(ctx);
        if (query == null || query.trim().isEmpty()) return all;
        String normQ = MapsI18n.normalizeSearch(query);
        List<SavedPlace> matches = new ArrayList<>();
        for (SavedPlace p : all) {
            String hay = MapsI18n.normalizeSearch(p.name + " " + p.listName + " " + p.note);
            if (hay.contains(normQ)) matches.add(p);
        }
        return matches;
    }

    private static boolean persistPlaces(Context ctx, List<SavedPlace> list) {
        try {
            JSONArray arr = new JSONArray();
            for (SavedPlace p : list) {
                JSONObject o = new JSONObject();
                o.put("id", p.id);
                o.put("name", p.name);
                o.put("list", p.listName);
                o.put("lat", p.lat);
                o.put("lng", p.lng);
                o.put("note", p.note);
                o.put("ts", p.createdAtMs);
                arr.put(o);
            }
            prefs(ctx).edit().putString(KEY_PLACES_JSON, arr.toString()).apply();
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    // ---- 100% On-Device Opt-In Private Timeline (Stay Detection) ----

    public static synchronized void resetStayDetectorForTest() {
        anchorSet = false;
        anchorLat = 0.0;
        anchorLng = 0.0;
        anchorStartMs = 0L;
        stayCommitted = false;
    }

    public static void onLocationFix(Context ctx, Location loc) {
        if (ctx == null || loc == null) return;
        if (!ZaxorMapsPrefs.localVaultPatched() || !ZaxorMapsPrefs.LOCAL_TIMELINE_ENABLED || ZaxorMapsPrefs.isMasterPaused()) {
            return;
        }
        recordTimelineSample(ctx, loc.getLatitude(), loc.getLongitude(), System.currentTimeMillis());
    }

    /** Deterministic stay detector: logs a local TimelineStop when remaining within 80m for >= 5 min. */
    public static synchronized boolean recordTimelineSample(Context ctx, double lat, double lng, long nowMs) {
        if (ctx == null || !MapsParkingSpot.isValidLatLng(lat, lng)) return false;
        if (!anchorSet) {
            anchorSet = true;
            anchorLat = lat;
            anchorLng = lng;
            anchorStartMs = nowMs;
            stayCommitted = false;
            return false;
        }
        double distM = MapsTripComputer.haversineMeters(anchorLat, anchorLng, lat, lng);
        if (distM <= STAY_RADIUS_M) {
            long dwell = nowMs - anchorStartMs;
            if (dwell >= STAY_MIN_MS && !stayCommitted) {
                stayCommitted = true;
                appendTimelineStop(ctx, new TimelineStop(anchorLat, anchorLng, anchorStartMs, nowMs));
                return true;
            }
            return false;
        } else {
            // Moved away -> update departure time of committed stop if applicable, then re-anchor
            if (stayCommitted) {
                updateLastStopDeparture(ctx, nowMs);
            }
            anchorLat = lat;
            anchorLng = lng;
            anchorStartMs = nowMs;
            stayCommitted = false;
            return false;
        }
    }

    public static List<TimelineStop> loadTimeline(Context ctx) {
        List<TimelineStop> out = new ArrayList<>();
        if (ctx == null) return out;
        String raw = prefs(ctx).getString(KEY_TIMELINE_JSON, "[]");
        try {
            JSONArray arr = new JSONArray(raw);
            for (int i = 0; i < arr.length() && out.size() < MAX_TIMELINE_STOPS; i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                double lat = o.optDouble("lat", Double.NaN);
                double lng = o.optDouble("lng", Double.NaN);
                if (!MapsParkingSpot.isValidLatLng(lat, lng)) continue;
                out.add(new TimelineStop(lat, lng, o.optLong("in", 0L), o.optLong("out", 0L)));
            }
        } catch (Throwable ignored) {}
        return out;
    }

    public static void clearTimeline(Context ctx) {
        if (ctx == null) return;
        prefs(ctx).edit().remove(KEY_TIMELINE_JSON).apply();
    }

    private static void appendTimelineStop(Context ctx, TimelineStop stop) {
        List<TimelineStop> all = loadTimeline(ctx);
        if (all.size() >= MAX_TIMELINE_STOPS) all.remove(0);
        all.add(stop);
        persistTimeline(ctx, all);
    }

    private static void updateLastStopDeparture(Context ctx, long departMs) {
        List<TimelineStop> all = loadTimeline(ctx);
        if (all.isEmpty()) return;
        TimelineStop last = all.get(all.size() - 1);
        all.set(all.size() - 1, new TimelineStop(last.lat, last.lng, last.arrivedAtMs, departMs));
        persistTimeline(ctx, all);
    }

    private static void persistTimeline(Context ctx, List<TimelineStop> list) {
        try {
            JSONArray arr = new JSONArray();
            for (TimelineStop s : list) {
                JSONObject o = new JSONObject();
                o.put("lat", s.lat);
                o.put("lng", s.lng);
                o.put("in", s.arrivedAtMs);
                o.put("out", s.departedAtMs);
                arr.put(o);
            }
            prefs(ctx).edit().putString(KEY_TIMELINE_JSON, arr.toString()).apply();
        } catch (Throwable ignored) {}
    }

    /** Exports saved places as a clean GPX 1.1 document string (zero network, zero permissions). */
    public static String exportPlacesToGpx(Context ctx) {
        List<SavedPlace> all = loadPlaces(ctx);
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<gpx version=\"1.1\" creator=\"KazeXor Maps X0R\">\n");
        for (SavedPlace p : all) {
            sb.append(String.format(Locale.US, "  <wpt lat=\"%.6f\" lon=\"%.6f\">\n", p.lat, p.lng));
            sb.append("    <name>").append(MapsGpxRecorder.escapeXml(p.name)).append("</name>\n");
            sb.append("    <type>").append(MapsGpxRecorder.escapeXml(p.listName)).append("</type>\n");
            if (!p.note.isEmpty()) {
                sb.append("    <desc>").append(MapsGpxRecorder.escapeXml(p.note)).append("</desc>\n");
            }
            sb.append("  </wpt>\n");
        }
        sb.append("</gpx>\n");
        return sb.toString();
    }

    public static void showVaultDialog(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final boolean vi = "vi".equalsIgnoreCase(MapsI18n.t(activity, "vi", "en"));
        List<SavedPlace> places = loadPlaces(activity);
        List<TimelineStop> stops = loadTimeline(activity);
        double[] home = getShortcutCoords(activity, false);
        double[] work = getShortcutCoords(activity, true);

        ScrollView sv = new ScrollView(activity);
        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(16 * activity.getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);

        StringBuilder summary = new StringBuilder();
        summary.append(vi ? "• Nhà (Home): " : "• Home: ")
                .append(home != null ? String.format(Locale.US, "%.5f, %.5f", home[0], home[1]) : (vi ? "Chưa đặt" : "Not set"))
                .append('\n');
        summary.append(vi ? "• Cơ quan (Work): " : "• Work: ")
                .append(work != null ? String.format(Locale.US, "%.5f, %.5f", work[0], work[1]) : (vi ? "Chưa đặt" : "Not set"))
                .append('\n');
        summary.append(vi ? "• Địa điểm đã lưu cục bộ: " : "• Local Saved Places: ").append(places.size()).append('\n');
        summary.append(vi ? "• Điểm dừng Dòng thời gian cục bộ: " : "• Private Timeline Stops: ").append(stops.size()).append("\n\n");

        SimpleDateFormat fmt = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);
        int showCount = Math.min(places.size(), 12);
        for (int i = places.size() - 1; i >= places.size() - showCount; i--) {
            SavedPlace p = places.get(i);
            summary.append("★ [").append(p.listName).append("] ").append(p.name)
                    .append(String.format(Locale.US, " (%.5f, %.5f)", p.lat, p.lng)).append('\n');
        }
        if (!stops.isEmpty()) {
            summary.append('\n').append(vi ? "--- Dòng thời gian gần nhất ---\n" : "--- Recent Private Timeline ---\n");
            int sShow = Math.min(stops.size(), 5);
            for (int i = stops.size() - 1; i >= stops.size() - sShow; i--) {
                TimelineStop s = stops.get(i);
                summary.append("• ").append(fmt.format(new Date(s.arrivedAtMs)))
                        .append(" (").append(s.durationMinutes()).append("m) ")
                        .append(String.format(Locale.US, "%.5f, %.5f", s.lat, s.lng)).append('\n');
            }
        }

        TextView tv = new TextView(activity);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        tv.setText(summary.toString());
        root.addView(tv);
        sv.addView(root);

        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Địa điểm Đã lưu & Dòng thời gian Cục bộ" : "Local Saved Places & Private Timeline")
                .setView(sv)
                .setNeutralButton(vi ? "+ Lưu địa điểm / Nhà / Cty" : "+ Add Place / Home / Work", (d, w) -> showAddPlaceDialog(activity))
                .setNegativeButton(vi ? "Dẫn đường về Nhà" : "Navigate Home", (d, w) -> {
                    if (home != null) {
                        launchNavigationTo(activity, home[0], home[1], "Home");
                    } else {
                        Toast.makeText(activity, vi ? "Hãy lưu tọa độ Nhà trước!" : "Save Home coordinates first!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setPositiveButton(vi ? "Đóng" : "Close", null)
                .show();
    }

    private static void showAddPlaceDialog(final Activity activity) {
        final boolean vi = "vi".equalsIgnoreCase(MapsI18n.t(activity, "vi", "en"));
        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(16 * activity.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad, pad, pad);

        final EditText etName = new EditText(activity);
        etName.setHint(vi ? "Tên (gõ 'Home' hoặc 'Work' để đặt phím tắt)" : "Name (type 'Home' or 'Work' for shortcut)");
        box.addView(etName);

        final EditText etCoords = new EditText(activity);
        etCoords.setHint("lat, lng (e.g. 21.0285, 105.8542)");
        etCoords.setInputType(InputType.TYPE_CLASS_TEXT);
        box.addView(etCoords);

        final EditText etNote = new EditText(activity);
        etNote.setHint(vi ? "Ghi chú (tùy chọn)" : "Note (optional)");
        box.addView(etNote);

        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Lưu địa điểm ngoại tuyến" : "Save Offline Place")
                .setView(box)
                .setPositiveButton(vi ? "Lưu" : "Save", (d, w) -> {
                    String name = etName.getText().toString().trim();
                    String[] parts = etCoords.getText().toString().trim().split(",");
                    if (parts.length != 2) {
                        Toast.makeText(activity, vi ? "Định dạng tọa độ: vĩ độ, kinh độ" : "Format: lat, lng", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    try {
                        double lat = Double.parseDouble(parts[0].trim());
                        double lng = Double.parseDouble(parts[1].trim());
                        if ("home".equalsIgnoreCase(name)) {
                            saveShortcut(activity, false, lat, lng, etNote.getText().toString());
                        } else if ("work".equalsIgnoreCase(name)) {
                            saveShortcut(activity, true, lat, lng, etNote.getText().toString());
                        } else {
                            addPlace(activity, name.isEmpty() ? "Saved Pin" : name, LISTS[0], lat, lng, etNote.getText().toString());
                        }
                        Toast.makeText(activity, vi ? "Đã lưu cục bộ!" : "Saved locally!", Toast.LENGTH_SHORT).show();
                    } catch (NumberFormatException e) {
                        Toast.makeText(activity, vi ? "Tọa độ không hợp lệ" : "Invalid coordinates", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(vi ? "Hủy" : "Cancel", null)
                .show();
    }

    private static SharedPreferences prefs(Context ctx) {
        Context app = ctx.getApplicationContext();
        return (app != null ? app : ctx).getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
}
