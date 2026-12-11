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
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.Typeface;
import android.location.Location;
import android.os.BatteryManager;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

/**
 * 100% clean-room KazeXor Minimal Monochrome OLED Power-Saver Cockpit Mode.
 *
 * <p>Covers the screen with a pure #000000 OLED blackout canvas displaying high-contrast
 * speed, compass heading, trip distance, radar/speed alerts, and battery level — cutting
 * OLED display power dramatically on any Android 10–18 device during long rides or low battery.
 */
public final class MapsPowerSaverCockpitMode {
    public static final String TAG_POWER_COCKPIT = "zaxor_maps_power_cockpit";
    public static final int DEFAULT_AUTO_BATTERY_PCT = 20;
    private static volatile boolean manuallyActive = false;

    private MapsPowerSaverCockpitMode() {}

    public static boolean isManuallyActive() {
        return manuallyActive;
    }

    public static void setManuallyActive(boolean active) {
        manuallyActive = active;
    }

    public static int clampAutoBatteryPct(int pct) {
        if (pct <= 0) return 0;
        if (pct < 5) return 5;
        if (pct > 50) return 50;
        return pct;
    }

    public static boolean shouldActivate(boolean featurePatched, boolean masterPaused, boolean manualOn, int autoThresholdPct, int currentBatteryPct) {
        if (!featurePatched || masterPaused) return false;
        if (manualOn) return true;
        return autoThresholdPct > 0 && currentBatteryPct > 0 && currentBatteryPct <= autoThresholdPct;
    }

    public static int readBatteryPercent(Context ctx) {
        if (ctx == null) return -1;
        try {
            Intent status = ctx.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
            if (status == null) return -1;
            int level = status.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = status.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
            if (level >= 0 && scale > 0) {
                return Math.round((level * 100f) / scale);
            }
        } catch (Throwable ignored) {}
        return -1;
    }

    public static void syncOverlay(final Activity activity, Location latestLoc) {
        if (activity == null || !MapsWindowSecurity.isMainMapsActivity(activity)) return;
        int batt = readBatteryPercent(activity);
        boolean active = shouldActivate(
                ZaxorMapsPrefs.powerMediaProxyPatched(),
                ZaxorMapsPrefs.isMasterPaused(),
                manuallyActive,
                ZaxorMapsPrefs.POWER_SAVER_AUTO_PCT,
                batt);
        try {
            Window w = activity.getWindow();
            if (w == null) return;
            View rawDecor = w.getDecorView();
            if (!(rawDecor instanceof ViewGroup)) return;
            ViewGroup decor = (ViewGroup) rawDecor;
            View existing = decor.findViewWithTag(TAG_POWER_COCKPIT);

            if (!active) {
                if (existing != null) decor.removeView(existing);
                return;
            }

            if (existing == null) {
                existing = buildCockpitOverlay(activity);
                decor.addView(existing, new FrameLayout.LayoutParams(-1, -1));
                WindowManager.LayoutParams lp = w.getAttributes();
                lp.screenBrightness = 0.18f;
                w.setAttributes(lp);
                ZaxorMapsPrefs.recordHit("power_saver.cockpit_shown");
            }
            updateCockpitTexts(existing, latestLoc, batt);
        } catch (Throwable ignored) {}
    }

    private static View buildCockpitOverlay(final Activity activity) {
        LinearLayout root = new LinearLayout(activity);
        root.setTag(TAG_POWER_COCKPIT);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(Color.BLACK);
        int pad = Math.round(28 * activity.getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);
        root.setClickable(true);

        TextView badge = new TextView(activity);
        badge.setText("OLED POWER-SAVER COCKPIT");
        badge.setTextColor(0xFF14B8A6);
        badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setGravity(Gravity.CENTER);
        root.addView(badge);

        TextView speedTv = new TextView(activity);
        speedTv.setTag("ps_speed");
        speedTv.setText("-- km/h");
        speedTv.setTextColor(Color.WHITE);
        speedTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 58f);
        speedTv.setTypeface(Typeface.DEFAULT_BOLD);
        speedTv.setGravity(Gravity.CENTER);
        root.addView(speedTv);

        TextView metaTv = new TextView(activity);
        metaTv.setTag("ps_meta");
        metaTv.setTextColor(0xFFB0BEC5);
        metaTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        metaTv.setGravity(Gravity.CENTER);
        root.addView(metaTv);

        TextView alertTv = new TextView(activity);
        alertTv.setTag("ps_alert");
        alertTv.setTextColor(0xFFFFB300);
        alertTv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        alertTv.setTypeface(Typeface.DEFAULT_BOLD);
        alertTv.setGravity(Gravity.CENTER);
        root.addView(alertTv);

        Button exitBtn = new Button(activity);
        exitBtn.setText(MapsI18n.t(activity, "Quay về bản đồ đầy đủ", "Return to Full Map"));
        exitBtn.setOnClickListener(v -> {
            manuallyActive = false;
            ZaxorMapsPrefs.setInt(activity, ZaxorMapsPrefs.KEY_POWER_SAVER_AUTO_PCT, 0);
            syncOverlay(activity, null);
        });
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(-2, -2);
        blp.topMargin = pad;
        root.addView(exitBtn, blp);
        return root;
    }

    private static void updateCockpitTexts(View root, Location loc, int batteryPct) {
        TextView speedTv = root.findViewWithTag("ps_speed");
        TextView metaTv = root.findViewWithTag("ps_meta");
        TextView alertTv = root.findViewWithTag("ps_alert");
        if (speedTv != null) {
            if (loc != null && loc.hasSpeed()) {
                float ms = Math.max(0f, loc.getSpeed());
                speedTv.setText(ZaxorMapsPrefs.HUD_IMPERIAL
                        ? (Math.round(ms * 2.2369363f) + " mph")
                        : (Math.round(ms * 3.6f) + " km/h"));
            } else {
                speedTv.setText(ZaxorMapsPrefs.HUD_IMPERIAL ? "-- mph" : "-- km/h");
            }
        }
        if (metaTv != null) {
            String heading = (loc != null && loc.hasBearing()) ? MapsLiveHud.formatBearing(loc.getBearing()) : "--";
            String elev = MapsElevationAndSlopeHud.hudSegment(ZaxorMapsPrefs.HUD_IMPERIAL);
            String trip = String.format(Locale.US, "%.1f km", MapsTripComputer.distanceKm());
            String bat = batteryPct >= 0 ? (batteryPct + "%") : "--%";
            metaTv.setText(heading + "  \u00B7  " + trip + (elev.isEmpty() ? "" : ("  \u00B7  " + elev)) + "  \u00B7  BAT " + bat);
        }
        if (alertTv != null) {
            String cam = MapsSpeedCameraRadarEngine.hudBadge();
            alertTv.setText(cam.isEmpty() ? "" : ("\u26A0 " + cam));
        }
    }
}
