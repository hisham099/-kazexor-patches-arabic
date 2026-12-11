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
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import app.zaxor.aurora.AuroraComponents;
import app.zaxor.aurora.AuroraConfig;
import app.zaxor.aurora.AuroraCrashFlightRecorder;
import app.zaxor.aurora.AuroraGraphics;
import app.zaxor.aurora.AuroraHubChrome;
import app.zaxor.aurora.AuroraI18n;
import app.zaxor.aurora.AuroraLanguagePickerDialog;
import app.zaxor.aurora.AuroraMotion;
import app.zaxor.aurora.AuroraPresetProfiles;
import app.zaxor.aurora.AuroraProfileBackup;
import app.zaxor.aurora.AuroraSafeMode;
import app.zaxor.aurora.AuroraSupportCenterDialog;
import app.zaxor.aurora.AuroraThemeStudioDialog;
import app.zaxor.aurora.AuroraTokens;

/**
 * 100% clean-room KazeXor Aurora X0R v5.1 Spatial Glass Control Hub for Google Maps.
 *
 * <p>Every toggle, Quick Studio tile, and preset action is strictly gated by
 * {@link ZaxorMapsPrefs} {@code *Patched()} markers (Zero Dead Hub Controls invariant).
 */
public final class MapsX0RSettingsActivity extends Activity {
    private AuroraConfig auroraConfig;
    private AuroraTokens.AuroraPalette aurora;

    private String t(String vi, String en) {
        return MapsI18n.t(this, vi, en);
    }

    private boolean isViUi() {
        return "vi".equalsIgnoreCase(MapsI18n.t(this, "vi", "en"));
    }

    private AuroraTokens.BrandSpec mapsBrandSpec() {
        boolean vi = isViUi();
        String hostVer = AuroraHubChrome.resolveHostVersion(this);
        String[] changelog = vi
                ? new String[] {
                        "100% Clean-Room KazeXor Maps X0R (0% mã nguồn vay mượn, giáp Android 15–18 Beta)",
                        "Aurora X0R v5.1 Spatial Glass: 248 ngôn ngữ / 17 RTL, 1-Tap Presets & Rollback, .kxprof Backup",
                        "HUD GPS tốc độ + Độ cao & % Độ dốc đèo núi + Dự báo tầm chạy Xăng/EV + Chia phí BOT & Checklist",
                        "La bàn tìm xe, Ghi/Nhập GPX, Ghi chú offline, Khóa vân tay, GPS ảo & Cầu nối VIETMAP LIVE"
                }
                : new String[] {
                        "100% Clean-Room KazeXor Maps X0R (zero upstream code, Android 15–18 Beta compat guard)",
                        "Aurora X0R v5.1 Spatial Glass: 248 locales / 17 RTL, 1-Tap Presets & Rollback, .kxprof Backup",
                        "Live GPS HUD + Altitude & Road Grade % + Fuel/EV Range Guardian + Split-Fare & Checklist",
                        "Parked-Car Compass Radar, GPX Recorder/Importer, Offline Notes, Biometric Lock, Virtual GPS & VietMap Bridge"
                };
        return new AuroraTokens.BrandSpec(
                "Maps X0R",
                vi ? "Aurora X0R v5.1 • Dẫn đường Clean-Room • 100% Non-Root"
                        : "Aurora X0R v5.1 • Clean-Room Navigation • 100% Non-Root",
                BuildConfig.BUNDLE_VERSION,
                hostVer,
                0xFF14B8A6,
                0xFF38BDF8,
                0xFF0EA5E9,
                "MX",
                changelog);
    }

    private void registerAuroraAdapters(AuroraTokens.BrandSpec brand) {
        AuroraSafeMode.registerAppHandler(
                brand.appName,
                (ctx, safe) -> ZaxorMapsPrefs.setMasterPaused(ctx, safe));
        AuroraProfileBackup.registerAppAdapter(
                brand.appName,
                AuroraProfileBackup.sharedPrefsAdapter(ZaxorMapsPrefs.PREFS_NAME));
        AuroraPresetProfiles.registerAppHandler(brand.appName, (ctx, presetId) -> {
            int changed = 0;
            if (AuroraPresetProfiles.PRESET_STEALTH.equals(presetId)) {
                if (ZaxorMapsPrefs.cleanSharePatched()) {
                    ZaxorMapsPrefs.setBool(ctx, ZaxorMapsPrefs.KEY_CLEAN_SHARE, true);
                    changed++;
                }
                if (ZaxorMapsPrefs.privacyShieldPatched()) {
                    ZaxorMapsPrefs.setInt(ctx, ZaxorMapsPrefs.KEY_PRIVACY_SHIELD_MODE, MapsPrivacyShield.MODE_RECENTS_ONLY);
                    changed++;
                }
            } else if (AuroraPresetProfiles.PRESET_OLED_SMOOTH.equals(presetId)) {
                if (ZaxorMapsPrefs.highRefreshPatched()) {
                    ZaxorMapsPrefs.setBool(ctx, ZaxorMapsPrefs.KEY_HIGH_REFRESH, true);
                    changed++;
                }
                if (ZaxorMapsPrefs.nightDashboardDimmerPatched()) {
                    ZaxorMapsPrefs.setBool(ctx, ZaxorMapsPrefs.KEY_NIGHT_DASHBOARD_DIMMER, true);
                    changed++;
                }
                if (ZaxorMapsPrefs.highContrastTurnCardsPatched()) {
                    ZaxorMapsPrefs.setBool(ctx, ZaxorMapsPrefs.KEY_HIGH_CONTRAST_TURN_CARDS, true);
                    changed++;
                }
            } else if (AuroraPresetProfiles.PRESET_WORK_FOCUS.equals(presetId)) {
                if (ZaxorMapsPrefs.noLiveUpdatePatched()) {
                    ZaxorMapsPrefs.setBool(ctx, ZaxorMapsPrefs.KEY_NO_LIVE_UPDATE, true);
                    changed++;
                }
                if (ZaxorMapsPrefs.doubleBackExitPatched()) {
                    ZaxorMapsPrefs.setBool(ctx, ZaxorMapsPrefs.KEY_DOUBLE_BACK_EXIT, true);
                    changed++;
                }
            } else if (AuroraPresetProfiles.PRESET_BATTERY_SAVER.equals(presetId)) {
                if (ZaxorMapsPrefs.highRefreshPatched()) {
                    ZaxorMapsPrefs.setBool(ctx, ZaxorMapsPrefs.KEY_HIGH_REFRESH, false);
                    changed++;
                }
                if (ZaxorMapsPrefs.disableHapticsPatched()) {
                    ZaxorMapsPrefs.setBool(ctx, ZaxorMapsPrefs.KEY_DISABLE_HAPTICS, true);
                    changed++;
                }
                if (ZaxorMapsPrefs.thermalShieldPatched()) {
                    ZaxorMapsPrefs.setBool(ctx, ZaxorMapsPrefs.KEY_THERMAL_SHIELD_ENABLED, true);
                    changed++;
                }
            }
            return changed;
        });
        AuroraCrashFlightRecorder.registerIsolator(brand.appName, (ctx, featureId) -> {
            if (featureId == null || featureId.isEmpty()) return false;
            ZaxorMapsPrefs.setBool(ctx, featureId, false);
            return true;
        });
        AuroraSupportCenterDialog.registerDiagnosticsProvider(
                brand.appName,
                new AuroraSupportCenterDialog.SupportDiagnosticsProvider() {
                    @Override
                    public String getNonSensitiveFlagsSummary() {
                        int[] c = ZaxorMapsPrefs.countActiveAndPatched();
                        return "runtime=" + MapsAndroid18CompatGuard.androidRuntimeSummary()
                                + ", paused=" + ZaxorMapsPrefs.isMasterPaused()
                                + ", active=" + c[0] + "/" + c[1]
                                + ", lang=" + MapsI18n.getLanguageMode(MapsX0RSettingsActivity.this);
                    }

                    @Override
                    public String getLastErrorExcerpt() {
                        return ZaxorMapsPrefs.buildDiagnosticReport(MapsX0RSettingsActivity.this);
                    }
                });
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ZaxorMapsPrefs.refresh(this);
        String activeLang = AuroraConfig.hasLanguageModeStored(this)
                ? AuroraConfig.getLanguageMode(this)
                : MapsI18n.getLanguageMode(this);
        AuroraI18n.syncActiveLanguageMode(activeLang);

        boolean systemNight = (getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK)
                == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        auroraConfig = AuroraConfig.load(this);
        AuroraTokens.BrandSpec brand = mapsBrandSpec();
        registerAuroraAdapters(brand);
        aurora = AuroraTokens.resolve(this, systemNight, auroraConfig, brand);

        if (getActionBar() != null) getActionBar().hide();
        try {
            AuroraMotion.applyWindowChrome(getWindow(), aurora, auroraConfig);
        } catch (Throwable ignored) {}
        MapsAndroid18CompatGuard.applySafeEdgeToEdgeCutout(getWindow());
        getWindow().getDecorView().setBackgroundColor(aurora.bgMid);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(aurora.bgMid);
        AuroraI18n.applyLayoutDirection(root, activeLang);

        // Top Bar
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(14), dp(10), dp(14), dp(10));
        header.setBackgroundColor(AuroraTokens.withAlpha(aurora.dockBg, aurora.dark ? 220 : 238));

        TextView title = new TextView(this);
        title.setText(t("Trung tâm điều khiển Maps X0R", "Maps X0R Control Hub"));
        title.setTextColor(aurora.textPrimary);
        title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19f);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        header.addView(title, new LinearLayout.LayoutParams(0, -2, 1f));

        View themeBtn = AuroraComponents.makeIconButton(this, aurora, AuroraGraphics.Icon.PALETTE,
                aurora.accentInk, "Theme Studio",
                v -> AuroraThemeStudioDialog.show(this, brand, isViUi(), this::recreate));
        header.addView(themeBtn, new LinearLayout.LayoutParams(dp(42), dp(42)));

        View closeBtn = AuroraComponents.makeIconButton(this, aurora, AuroraGraphics.Icon.CLOSE,
                aurora.textSecondary, "Close", v -> finish());
        header.addView(closeBtn, new LinearLayout.LayoutParams(dp(42), dp(42)));
        root.addView(header);

        ScrollView scroll = new ScrollView(this);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(12), dp(10), dp(12), dp(28));

        int[] counts = ZaxorMapsPrefs.countActiveAndPatched();
        View hero = AuroraHubChrome.buildHeroDashboard(
                this, brand, auroraConfig, aurora,
                counts[0], counts[1], isViUi(), this::recreate, this::finish);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(-1, -2);
        hlp.bottomMargin = dp(10);
        body.addView(hero, hlp);

        final LinearLayout listContainer = new LinearLayout(this);
        listContainer.setOrientation(LinearLayout.VERTICAL);

        View searchBar = AuroraComponents.makeSearchBar(
                this, aurora,
                t("Tìm tính năng (hud, pin, dốc, khóa, gpx…)", "Search features (hud, fuel, slope, lock, gpx…)"),
                "",
                new TextWatcher() {
                    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                    @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                        String q = MapsI18n.normalizeSearch(s == null ? "" : s.toString());
                        for (int i = 0; i < listContainer.getChildCount(); i++) {
                            View c = listContainer.getChildAt(i);
                            if (q.isEmpty()) {
                                c.setVisibility(View.VISIBLE);
                            } else {
                                String hay = MapsI18n.normalizeSearch(collectTexts(c));
                                c.setVisibility(hay.contains(q) ? View.VISIBLE : View.GONE);
                            }
                        }
                    }
                    @Override public void afterTextChanged(Editable s) {}
                });
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(-1, -2);
        slp.bottomMargin = dp(10);
        body.addView(searchBar, slp);

        populateControls(listContainer, brand, activeLang);
        body.addView(listContainer);

        scroll.addView(body);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));
        setContentView(root);
    }

    private void populateControls(LinearLayout box, AuroraTokens.BrandSpec brand, String curLang) {
        // 1. Core & Aurora Hub
        addSectionTitle(box, t("Lõi hệ thống & Aurora X0R v5.1", "Core & Aurora X0R v5.1"));
        addBoolToggle(box, t("Tạm dừng toàn bộ (Master Pause)", "Master Pause"),
                t("Tạm ngắt toàn bộ tùy chỉnh runtime để so sánh với Maps gốc", "Temporarily pause all runtime overrides"),
                ZaxorMapsPrefs.isMasterPaused(),
                on -> ZaxorMapsPrefs.setMasterPaused(this, on));
        if (ZaxorMapsPrefs.floatingPillPatched()) {
            addBoolToggle(box, t("Nút nổi mở nhanh Maps X0R (Floating Pill)", "Floating Maps X0R Pill"),
                    t("Hiển thị nút kéo thả góc trên phải để mở Hub mọi lúc", "Draggable corner pill to open this Hub anytime"),
                    ZaxorMapsPrefs.FLOATING_PILL,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_FLOATING_PILL, on));
        }

        // 2. Live GPS HUD, Elevation/Slope & Fuel Range Studios
        addSectionTitle(box, t("Buồng lái GPS, Độ dốc & Hành trình", "Live GPS Cockpit, Slope & Road-Trip Studios"));
        if (ZaxorMapsPrefs.liveHudPatched()) {
            addBoolToggle(box, t("HUD tốc độ, la bàn & độ dốc trực tiếp", "Live GPS Speed, Compass & Slope HUD"),
                    t("Hiển thị tốc độ GPS, hướng đi, độ cao & % độ dốc trực tiếp trên bản đồ", "Real-time speed, bearing, elevation & grade % overlay"),
                    ZaxorMapsPrefs.LIVE_HUD,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_LIVE_HUD, on));
            addActionRow(box, t("Độ cao, Độ dốc đèo núi & Leo dốc GPS", "GPS Altitude, Road Grade % & Mountain Slope"),
                    MapsElevationAndSlopeHud.hasData()
                            ? MapsElevationAndSlopeHud.hudSegment(ZaxorMapsPrefs.HUD_IMPERIAL)
                            : t("Đo độ cao EMA, % độ dốc đường & cảnh báo dốc gắt >= 8%", "EMA altitude, road grade % & steep mountain pass alert"),
                    () -> MapsElevationAndSlopeHud.showDialog(this));
        }
        if (ZaxorMapsPrefs.tripComputerPatched()) {
            addActionRow(box, t("Dự báo tầm chạy Xăng / EV & Trạm dừng", "Fuel / EV Range Reserve & Pit-Stop Guardian"),
                    t("Tính tầm chạy còn lại (-15% dự phòng an toàn) & cảnh báo trạm xăng/sạc", "Remaining range with 15% buffer & GREEN/AMBER/RED pit-stop alert"),
                    () -> MapsFuelRangeGuardian.showDialog(this));
            addActionRow(box, t("Chia chi phí BOT & Checklist trước khi lái", "Trip Split-Fare & Pre-Drive Checklist"),
                    t("Tính xăng/EV + cầu đường BOT + chia 1–20 người & checklist an toàn ("
                                    + MapsTripSplitAndChecklist.countChecked(this) + "/"
                                    + MapsTripSplitAndChecklist.CHECKLIST_ITEM_COUNT + ")",
                            "Fuel/EV + toll split calculator & pre-drive checklist ("
                                    + MapsTripSplitAndChecklist.countChecked(this) + "/"
                                    + MapsTripSplitAndChecklist.CHECKLIST_ITEM_COUNT + ")"),
                    () -> MapsTripSplitAndChecklist.showDialog(this));
        }
        if (ZaxorMapsPrefs.compassRadarPatched()) {
            addActionRow(box, t("La bàn số & Radar tìm xe đỗ", "Digital Compass & Parked-Car Radar"),
                    t("Chỉ hướng đường chim bay & khoảng cách về vị trí đã lưu xe", "Straight-line bearing & distance back to your parked vehicle"),
                    () -> MapsCompassRadar.showDialog(this, 0.0, 0.0, false));
        }
        if (ZaxorMapsPrefs.emergencySosPatched()) {
            addActionRow(box, t("Thẻ cấp cứu SOS tọa độ GPS", "Emergency SOS Location Card"),
                    t("Sao chép / chia sẻ nhanh tọa độ GPS & link Maps khi khẩn cấp", "1-tap copy/share GPS coordinates & Maps link in emergencies"),
                    () -> MapsSosCard.show(this, null));
        }
        if (ZaxorMapsPrefs.gpxWaypointImporterPatched()) {
            addActionRow(box, t("Nhập lộ trình / tọa độ GPX Offline", "Offline GPX Waypoint Importer"),
                    t("Đọc tệp .gpx không cần mạng để xem và dẫn đường tới từng điểm", "Import offline .gpx waypoints and jump straight into navigation"),
                    () -> MapsGpxImporter.showImportDialog(this));
        }
        if (ZaxorMapsPrefs.quickNotesPatched()) {
            addActionRow(box, t("Kho ghi chú điểm dừng Offline", "Offline Quick Waypoint Notes Vault"),
                    t("Ghi chú bãi đỗ, quán ngon, cảnh báo cá nhân 100% trên máy", "100% on-device waypoint notes (" + MapsQuickNotes.count(this) + ")"),
                    () -> MapsQuickNotes.showVaultDialog(this, null, null));
        }
        if (ZaxorMapsPrefs.vietMapAlertsPatched()) {
            addActionRow(box, t("Cầu nối cảnh báo VIETMAP LIVE / WYN", "VIETMAP LIVE / WYN Companion Widget Bridge"),
                    MapsVietmapWidget.isWidgetBound(this)
                            ? t("Đã kết nối widget VIETMAP LIVE (Non-Root)", "VIETMAP LIVE widget connected (Non-Root)")
                            : t("Nhấn để gắn widget cảnh báo tốc độ không cần Root", "Tap to bind non-root VIETMAP LIVE alert widget"),
                    () -> MapsVietmapWidget.requestWidgetBind(this));
        }
        if (ZaxorMapsPrefs.localPlacesVaultPatched()) {
            addActionRow(box, t("Địa điểm đã lưu Offline, Nhà/Cơ quan & Tìm không dấu", "Offline Saved Places, Home/Work & Diacritic Search"),
                    t("Kho địa điểm cục bộ (" + MapsLocalPlacesVault.countPlaces(this) + "), mở nhanh 1 chạm & KML/GPX",
                            "On-device places (" + MapsLocalPlacesVault.countPlaces(this) + "), 1-tap Home/Work & KML/GPX"),
                    () -> MapsLocalPlacesVault.showVaultDialog(this, null));
            addBoolToggle(box, t("Nhật ký di chuyển cục bộ (Local Timeline)", "On-Device Visit Timeline"),
                    t("Ghi lại lịch sử di chuyển 100% trên máy (tắt mặc định, xuất GPX)", "Record visit breadcrumbs locally (off by default, GPX export)"),
                    ZaxorMapsPrefs.LOCAL_TIMELINE_ENABLED,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_LOCAL_TIMELINE_ENABLED, on));
        }
        if (ZaxorMapsPrefs.speedCameraRadarPatched()) {
            addBoolToggle(box, t("Radar Camera tốc độ & ALPR Offline (góc nón ±45°)", "Offline OSM Speed Camera & ALPR Radar (±45° Cone)"),
                    t("Cảnh báo camera bắn tốc độ/đèn đỏ từ kho OSM đã nạp (" + MapsSpeedCameraRadar.cameraCount(this) + ")",
                            "Alert for loaded offline OSM/ALPR cameras (" + MapsSpeedCameraRadar.cameraCount(this) + ")"),
                    ZaxorMapsPrefs.SPEED_CAM_RADAR_ENABLED,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_SPEED_CAM_RADAR_ENABLED, on));
            addBoolToggle(box, t("Chuông cảnh báo vượt tốc độ kiểu Waze", "Waze-Style Speeding Alert Chime"),
                    t("Phát chuông khi vượt giới hạn tốc độ từ VietMap / Camera / Cá nhân", "Play audible chime when exceeding posted speed limit"),
                    ZaxorMapsPrefs.SPEEDING_CHIME_ENABLED,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_SPEEDING_CHIME_ENABLED, on));
            addBoolToggle(box, t("Cầu nối cảnh báo giao thông bên ngoài (Broadcast)", "External Road-Alert Companion Receiver"),
                    t("Nhận cảnh báo từ ứng dụng vệ tinh qua broadcast app.zaxor.maps.ROAD_ALERT", "Accept validated companion alerts via app.zaxor.maps.ROAD_ALERT"),
                    ZaxorMapsPrefs.EXTERNAL_ALERT_BRIDGE,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_EXTERNAL_ALERT_BRIDGE, on));
            addActionRow(box, t("Nạp / Quản lý kho Camera OSM (JSON/CSV/GPX)", "Import / Manage Offline Camera Database"),
                    t("Hiện có " + MapsSpeedCameraRadar.cameraCount(this) + " điểm • Bán kính " + ZaxorMapsPrefs.SPEED_CAM_RADIUS_M + "m",
                            MapsSpeedCameraRadar.cameraCount(this) + " nodes loaded • Radius " + ZaxorMapsPrefs.SPEED_CAM_RADIUS_M + "m"),
                    () -> MapsSpeedCameraRadar.showRadarDialog(this));
        }
        if (ZaxorMapsPrefs.oledPowerSaverPatched()) {
            addActionRow(box, t("Màn hình lái xe siêu tiết kiệm pin OLED (#000000)", "OLED Minimal Driving Power-Saver Cockpit"),
                    t("Mở giao diện đen tuyền chỉ hiện tốc độ, la bàn & cảnh báo camera", "Launch pure-black speedometer & alert screen for highway battery savings"),
                    () -> MapsOledPowerSaverActivity.launch(this));
        }
        if (ZaxorMapsPrefs.floatingMediaStripPatched()) {
            addBoolToggle(box, t("Thanh nhạc đang phát trên HUD (Spotify/YTM/Zing/Poweramp)", "Compact Now-Playing Media Strip on HUD"),
                    t("Hiển thị tên bài đang phát từ mọi app nhạc không cần quyền đặc biệt", "Show live playing track from music apps on Live HUD"),
                    ZaxorMapsPrefs.FLOATING_MEDIA_STRIP,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_FLOATING_MEDIA_STRIP, on));
        }
        if (ZaxorMapsPrefs.regionProxyPatched()) {
            addActionRow(box, t("Vùng bản đồ (ISO-2) & Proxy HTTP/SOCKS5 riêng cho app", "Map Region (ISO-2) & Per-App HTTP/SOCKS5 Proxy"),
                    t("Vùng: " + (ZaxorMapsPrefs.MAP_REGION_CODE.isEmpty() ? "Tự động" : ZaxorMapsPrefs.MAP_REGION_CODE)
                                    + " • Proxy: " + ZaxorMapsPrefs.JAVA_PROXY_TYPE,
                            "Region: " + (ZaxorMapsPrefs.MAP_REGION_CODE.isEmpty() ? "Auto" : ZaxorMapsPrefs.MAP_REGION_CODE)
                                    + " • Proxy: " + ZaxorMapsPrefs.JAVA_PROXY_TYPE),
                    () -> MapsRegionAndProxy.showConfigDialog(this));
        }

        // 3. Display, Thermal, Navigation & Privacy Toggles (Strictly *Patched() Gated)
        addSectionTitle(box, t("Hiển thị, Pin, Điều hướng & Bảo mật", "Display, Thermal, Navigation & Privacy"));
        if (ZaxorMapsPrefs.highRefreshPatched()) {
            addBoolToggle(box, t("Mở khóa tần số quét tối đa 120Hz / 144Hz", "Unlock Max 120Hz / 144Hz Refresh Rate"),
                    t("Ép cửa sổ Maps chạy mượt ở tần số quét cao nhất màn hình hỗ trợ", "Request highest supported display mode for buttery map panning"),
                    ZaxorMapsPrefs.HIGH_REFRESH,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_HIGH_REFRESH, on));
        }
        if (ZaxorMapsPrefs.keepAwakePatched()) {
            addBoolToggle(box, t("Giữ màn hình luôn sáng khi mở bản đồ", "Keep Screen Awake"),
                    t("Chống tắt màn hình khi gắn xe máy / ô tô xem bản đồ", "Prevent screen timeout while viewing Maps on mount"),
                    ZaxorMapsPrefs.KEEP_AWAKE,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_KEEP_AWAKE, on));
        }
        if (ZaxorMapsPrefs.nightDashboardDimmerPatched()) {
            addBoolToggle(box, t("Lớp phủ OLED dịu mắt lái xe ban đêm", "Night Driving OLED HUD Comfort Veil"),
                    t("Giảm chói khoang lái ban đêm, xuyên chạm 100% không cản thao tác", "Touch-passthrough glare dimmer for night cockpit driving"),
                    ZaxorMapsPrefs.NIGHT_DASHBOARD_DIMMER,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_NIGHT_DASHBOARD_DIMMER, on));
        }
        if (ZaxorMapsPrefs.highContrastTurnCardsPatched()) {
            addBoolToggle(box, t("Thẻ chỉ đường tương phản cao (WCAG AAA)", "High-Contrast Turn Cards (WCAG AAA)"),
                    t("Tăng tương phản chữ chỉ đường dưới nắng gắt", "Boost turn card legibility under direct sunlight"),
                    ZaxorMapsPrefs.HIGH_CONTRAST_TURN_CARDS,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_HIGH_CONTRAST_TURN_CARDS, on));
        }
        if (ZaxorMapsPrefs.thermalShieldPatched()) {
            addBoolToggle(box, t("Khiên chống quá nhiệt pin khi dẫn đường", "Battery Thermal & Overheat Shield"),
                    t("Tự cảnh báo & hạ sáng nhẹ khi pin vượt ngưỡng " + ZaxorMapsPrefs.THERMAL_THRESHOLD_C + "°C", "Warn and gently dim when battery exceeds " + ZaxorMapsPrefs.THERMAL_THRESHOLD_C + "°C"),
                    ZaxorMapsPrefs.THERMAL_SHIELD_ENABLED,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_THERMAL_SHIELD_ENABLED, on));
        }
        if (ZaxorMapsPrefs.disableHapticsPatched()) {
            addBoolToggle(box, t("Tắt rung phản hồi (Haptics)", "Disable UI Haptics"),
                    t("Tắt rung khi chạm bản đồ và các nút điều hướng", "Mute map touch & navigation haptic feedback"),
                    ZaxorMapsPrefs.DISABLE_HAPTICS,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_DISABLE_HAPTICS, on));
        }
        if (ZaxorMapsPrefs.pipPatched()) {
            addBoolToggle(box, t("Cho phép Hình trong Hình (PiP)", "Allow Picture-in-Picture (PiP)"),
                    t("Tắt để không tự thu nhỏ cửa sổ Maps khi ấn Home", "Disable to stop Maps from entering PiP on Home press"),
                    ZaxorMapsPrefs.PIP_ENABLED,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_PIP_ENABLED, on));
        }
        if (ZaxorMapsPrefs.doubleBackExitPatched()) {
            addBoolToggle(box, t("Bấm Back 2 lần để thoát", "Double-Back to Exit"),
                    t("Tránh bấm nhầm thoát Maps khi đang dẫn đường", "Require pressing Back twice to exit Maps"),
                    ZaxorMapsPrefs.DOUBLE_BACK_EXIT,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_DOUBLE_BACK_EXIT, on));
        }
        if (ZaxorMapsPrefs.cleanSharePatched()) {
            addBoolToggle(box, t("Lọc sạch tham số theo dõi khi chia sẻ link", "Clean Shared Maps Links"),
                    t("Tự xóa g_st, g_ep, utm_*, fbclid khỏi link vị trí trước khi gửi", "Strip tracking parameters from shared Maps links"),
                    ZaxorMapsPrefs.CLEAN_SHARE,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_CLEAN_SHARE, on));
        }
        if (ZaxorMapsPrefs.ttsEnhancePatched()) {
            addBoolToggle(box, t("Ưu tiên bộ đọc giọng nói hệ thống (System TTS)", "Prefer System TTS Engine (Sherpa-ONNX / Samsung)"),
                    t("Dùng TTS mặc định của máy thay vì Google TTS khi khởi động ấm", "Warm up Android default TTS engine instead of Google TTS"),
                    ZaxorMapsPrefs.TTS_SYSTEM_ENGINE,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_TTS_SYSTEM_ENGINE, on));
        }
        if (ZaxorMapsPrefs.appLockPatched()) {
            addBoolToggle(box, t("Khóa ứng dụng bằng Vân tay / PIN", "Biometric / PIN App Lock"),
                    t("Bảo vệ Maps, lịch sử & địa điểm đã lưu bằng khóa thiết bị", "Protect Maps with device biometric or PIN lock"),
                    ZaxorMapsPrefs.APP_LOCK_ENABLED,
                    on -> ZaxorMapsPrefs.setBool(this, ZaxorMapsPrefs.KEY_APP_LOCK_ENABLED, on));
        }

        // 4. Language, Backup, Support & Diagnostics
        addSectionTitle(box, t("Ngôn ngữ, Sao lưu, Hỗ trợ & Chẩn đoán", "Language, Backup, Support & Diagnostics"));
        addActionRow(box, t("Ngôn ngữ giao diện (248 ngôn ngữ / 17 RTL)", "UI Language (248 Locales / 17 RTL)"),
                AuroraI18n.displayLabel(curLang),
                () -> AuroraLanguagePickerDialog.show(this, brand, curLang, chosen -> {
                    MapsI18n.setLanguageMode(this, chosen);
                    AuroraConfig.setLanguageMode(this, chosen);
                    recreate();
                }));
        int[] supCounts = ZaxorMapsPrefs.countActiveAndPatched();
        addActionRow(box, t("Trung tâm Hỗ trợ & Báo lỗi (Support Center)", "Support Center & Issue Reporting"),
                t("Kiểm tra bản cập nhật thủ công & xuất báo cáo ẩn danh PII", "Manual Update Radar & PII-redacted diagnostics export"),
                () -> AuroraSupportCenterDialog.show(this, brand, supCounts[0], supCounts[1], curLang));
        addActionRow(box, t("Sao lưu / Khôi phục cài đặt (SAF JSON)", "Export / Import Settings (SAF JSON)"),
                t("Xuất tệp cấu hình an toàn không cần quyền bộ nhớ", "Zero-permission Android document picker backup"),
                () -> ZaxorDiagnosticsDialog.launchSafExportSettings(this));
        addActionRow(box, t("Chẩn đoán Runtime & Giáp Android 18", "Diagnostics & Android 18 Guard Inspector"),
                MapsAndroid18CompatGuard.androidRuntimeSummary(),
                () -> ZaxorDiagnosticsDialog.showDiagnostics(this));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == MapsAppLock.REQUEST_CODE_KEYGUARD
                || requestCode == MapsAppLock.REQUEST_CODE_CONFIRM_CHANGE) {
            MapsAppLock.onActivityResult(this, requestCode, resultCode);
            return;
        }
        if (ZaxorDiagnosticsDialog.handleSafResult(this, requestCode, resultCode, data, this::recreate)) {
            return;
        }
        if (MapsVietmapWidget.handleBindResult(this, requestCode, resultCode, data)) {
            Toast.makeText(this,
                    MapsVietmapWidget.isWidgetBound(this)
                            ? t("Đã kết nối Widget VIETMAP LIVE!", "VIETMAP LIVE widget connected!")
                            : t("Đã hủy kết nối Widget", "Widget bind cancelled"),
                    Toast.LENGTH_SHORT).show();
            recreate();
            return;
        }
        super.onActivityResult(requestCode, resultCode, data);
    }

    private void addSectionTitle(LinearLayout parent, String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextColor(aurora.accentInk);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.topMargin = dp(12);
        lp.bottomMargin = dp(6);
        parent.addView(tv, lp);
    }

    private void addBoolToggle(
            LinearLayout parent, String title, String subtitle, boolean checked,
            java.util.function.Consumer<Boolean> onChange) {
        LinearLayout row = makeCardRow();
        LinearLayout textCol = makeTextCol(title, subtitle);
        Switch sw = new Switch(this);
        sw.setChecked(checked);
        sw.setOnCheckedChangeListener((b, isChecked) -> onChange.accept(isChecked));
        row.addView(textCol, new LinearLayout.LayoutParams(0, -2, 1f));
        row.addView(sw);
        row.setOnClickListener(v -> sw.toggle());
        parent.addView(row);
    }

    private void addActionRow(LinearLayout parent, String title, String subtitle, Runnable onClick) {
        LinearLayout row = makeCardRow();
        row.addView(makeTextCol(title, subtitle), new LinearLayout.LayoutParams(0, -2, 1f));
        TextView arrow = new TextView(this);
        arrow.setText("\u203A");
        arrow.setTextColor(aurora.accentInk);
        arrow.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
        row.addView(arrow);
        row.setOnClickListener(v -> onClick.run());
        parent.addView(row);
    }

    private LinearLayout makeCardRow() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(dp(14), dp(12), dp(14), dp(12));
        row.setBackground(AuroraGraphics.makeGlassCard(this, aurora, false, true, 0));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.bottomMargin = dp(8);
        row.setLayoutParams(lp);
        return row;
    }

    private LinearLayout makeTextCol(String title, String subtitle) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(0, 0, dp(10), 0);
        TextView t1 = new TextView(this);
        t1.setText(title);
        t1.setTextColor(aurora.textPrimary);
        t1.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        t1.setTypeface(Typeface.DEFAULT_BOLD);
        col.addView(t1);
        if (subtitle != null && !subtitle.isEmpty()) {
            TextView t2 = new TextView(this);
            t2.setText(subtitle);
            t2.setTextColor(aurora.textSecondary);
            t2.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            col.addView(t2);
        }
        return col;
    }

    private static String collectTexts(View v) {
        if (v instanceof TextView) {
            CharSequence cs = ((TextView) v).getText();
            return cs != null ? cs.toString() : "";
        }
        if (v instanceof android.view.ViewGroup) {
            StringBuilder sb = new StringBuilder();
            android.view.ViewGroup vg = (android.view.ViewGroup) v;
            for (int i = 0; i < vg.getChildCount(); i++) {
                sb.append(' ').append(collectTexts(vg.getChildAt(i)));
            }
            return sb.toString();
        }
        return "";
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
