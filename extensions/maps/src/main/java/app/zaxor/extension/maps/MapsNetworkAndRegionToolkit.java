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
import android.content.SharedPreferences;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.ProxySelector;
import java.net.SocketAddress;
import java.net.URI;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * 100% clean-room KazeXor Per-App HTTP/SOCKS5 Proxy Selector &amp; Map Region Override Toolkit.
 *
 * <p>Stores proxy settings in a dedicated {@code MODE_PRIVATE} file excluded from JSON/clipboard
 * exports to prevent LAN/proxy configuration leakage, validates host/port strictly, and cleanly
 * restores the original {@link ProxySelector} when disabled or Master Paused.
 */
public final class MapsNetworkAndRegionToolkit {
    public static final String PROXY_PREFS_NAME = "zaxor_maps_proxy_private";
    private static final String KEY_PROXY_ENABLED = "proxy_enabled";
    private static final String KEY_PROXY_TYPE = "proxy_type"; // "HTTP" or "SOCKS"
    private static final String KEY_PROXY_HOST = "proxy_host";
    private static final String KEY_PROXY_PORT = "proxy_port";

    private static ProxySelector originalSelector;
    private static boolean installed = false;

    private MapsNetworkAndRegionToolkit() {}

    public static boolean isValidProxyHost(String host) {
        if (host == null) return false;
        String h = host.trim();
        if (h.isEmpty() || h.length() > 253) return false;
        for (int i = 0; i < h.length(); i++) {
            char c = h.charAt(i);
            boolean ok = (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')
                    || (c >= '0' && c <= '9') || c == '.' || c == '-' || c == ':';
            if (!ok) return false;
        }
        return true;
    }

    public static boolean isValidProxyPort(int port) {
        return port >= 1 && port <= 65535;
    }

    public static String normalizeProxyType(String raw) {
        return "SOCKS".equalsIgnoreCase(raw != null ? raw.trim() : "") ? "SOCKS" : "HTTP";
    }

    public static boolean isValidIsoRegion(String code) {
        if (code == null || code.isEmpty()) return true;
        return code.length() == 2
                && code.charAt(0) >= 'A' && code.charAt(0) <= 'Z'
                && code.charAt(1) >= 'A' && code.charAt(1) <= 'Z';
    }

    public static String normalizeRegionCode(String raw) {
        if (raw == null) return "";
        String up = raw.trim().toUpperCase(Locale.ROOT);
        return isValidIsoRegion(up) ? up : "";
    }

    public static boolean saveProxyConfig(Context ctx, boolean enabled, String type, String host, int port) {
        if (ctx == null) return false;
        if (enabled && (!isValidProxyHost(host) || !isValidProxyPort(port))) return false;
        proxyPrefs(ctx).edit()
                .putBoolean(KEY_PROXY_ENABLED, enabled)
                .putString(KEY_PROXY_TYPE, normalizeProxyType(type))
                .putString(KEY_PROXY_HOST, host != null ? host.trim() : "")
                .putInt(KEY_PROXY_PORT, isValidProxyPort(port) ? port : 8080)
                .apply();
        applyProxySelector(ctx);
        return true;
    }

    public static boolean isProxyConfiguredAndEnabled(Context ctx) {
        if (ctx == null) return false;
        SharedPreferences sp = proxyPrefs(ctx);
        return sp.getBoolean(KEY_PROXY_ENABLED, false)
                && isValidProxyHost(sp.getString(KEY_PROXY_HOST, ""))
                && isValidProxyPort(sp.getInt(KEY_PROXY_PORT, 0));
    }

    public static String getProxySummary(Context ctx) {
        if (ctx == null || !isProxyConfiguredAndEnabled(ctx)) return "OFF";
        SharedPreferences sp = proxyPrefs(ctx);
        return normalizeProxyType(sp.getString(KEY_PROXY_TYPE, "HTTP")) + " (Active)";
    }

    /** Installs or restores the process-level Java ProxySelector based on active config. */
    public static synchronized void applyProxySelector(Context ctx) {
        if (ctx == null) return;
        boolean shouldEnable = ZaxorMapsPrefs.powerMediaProxyPatched()
                && !ZaxorMapsPrefs.isMasterPaused()
                && isProxyConfiguredAndEnabled(ctx);

        if (!shouldEnable) {
            if (installed && originalSelector != null) {
                try { ProxySelector.setDefault(originalSelector); } catch (Throwable ignored) {}
                installed = false;
            }
            return;
        }

        SharedPreferences sp = proxyPrefs(ctx);
        final String host = sp.getString(KEY_PROXY_HOST, "").trim();
        final int port = sp.getInt(KEY_PROXY_PORT, 8080);
        final Proxy.Type type = "SOCKS".equals(normalizeProxyType(sp.getString(KEY_PROXY_TYPE, "HTTP")))
                ? Proxy.Type.SOCKS
                : Proxy.Type.HTTP;
        if (!isValidProxyHost(host) || !isValidProxyPort(port)) return;

        if (!installed) {
            originalSelector = ProxySelector.getDefault();
        }
        final Proxy proxy = new Proxy(type, InetSocketAddress.createUnresolved(host, port));
        final ProxySelector fallback = originalSelector;
        try {
            ProxySelector.setDefault(new ProxySelector() {
                @Override
                public List<Proxy> select(URI uri) {
                    if (uri == null) return Collections.singletonList(Proxy.NO_PROXY);
                    String h = uri.getHost();
                    if ("127.0.0.1".equals(h) || "localhost".equalsIgnoreCase(h) || "::1".equals(h)) {
                        return Collections.singletonList(Proxy.NO_PROXY);
                    }
                    return Collections.singletonList(proxy);
                }

                @Override
                public void connectFailed(URI uri, SocketAddress sa, IOException ioe) {
                    if (fallback != null) {
                        try { fallback.connectFailed(uri, sa, ioe); } catch (Throwable ignored) {}
                    }
                }
            });
            installed = true;
            ZaxorMapsPrefs.recordHit("network.proxy_installed");
        } catch (Throwable ignored) {}
    }

    public static void showProxyAndRegionDialog(final Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) return;
        final boolean vi = "vi".equalsIgnoreCase(MapsI18n.t(activity, "vi", "en"));
        SharedPreferences sp = proxyPrefs(activity);

        LinearLayout box = new LinearLayout(activity);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = Math.round(16 * activity.getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad, pad, pad);

        TextView lblType = new TextView(activity);
        lblType.setText(vi ? "Loại Proxy (HTTP hoặc SOCKS)" : "Proxy Type (HTTP or SOCKS)");
        box.addView(lblType);
        final EditText etType = new EditText(activity);
        etType.setText(sp.getString(KEY_PROXY_TYPE, "HTTP"));
        box.addView(etType);

        TextView lblHost = new TextView(activity);
        lblHost.setText(vi ? "Địa chỉ Host Proxy (để trống để TẮT)" : "Proxy Host (leave empty to disable)");
        box.addView(lblHost);
        final EditText etHost = new EditText(activity);
        etHost.setHint("127.0.0.1");
        etHost.setText(sp.getString(KEY_PROXY_HOST, ""));
        box.addView(etHost);

        TextView lblPort = new TextView(activity);
        lblPort.setText(vi ? "Cổng Proxy (1–65535)" : "Proxy Port (1–65535)");
        box.addView(lblPort);
        final EditText etPort = new EditText(activity);
        etPort.setInputType(InputType.TYPE_CLASS_NUMBER);
        etPort.setText(String.valueOf(sp.getInt(KEY_PROXY_PORT, 8080)));
        box.addView(etPort);

        TextView lblReg = new TextView(activity);
        lblReg.setText(vi ? "Mã Vùng Bản Đồ ISO (VD: VN, US, JP — trống = mặc định)" : "Map Region ISO Code (e.g. VN, US, JP — empty = default)");
        box.addView(lblReg);
        final EditText etRegion = new EditText(activity);
        etRegion.setText(ZaxorMapsPrefs.MAP_REGION_CODE);
        box.addView(etRegion);

        new AlertDialog.Builder(activity)
                .setTitle(vi ? "Proxy Ứng Dụng & Vùng Bản Đồ" : "Per-App Proxy & Map Region")
                .setView(box)
                .setPositiveButton(vi ? "Lưu & Áp dụng" : "Save & Apply", (d, w) -> {
                    String host = etHost.getText().toString().trim();
                    int port = 8080;
                    try { port = Integer.parseInt(etPort.getText().toString().trim()); } catch (NumberFormatException ignored) {}
                    boolean enable = !host.isEmpty();
                    boolean ok = saveProxyConfig(activity, enable, etType.getText().toString(), host, port);
                    String reg = normalizeRegionCode(etRegion.getText().toString());
                    ZaxorMapsPrefs.setString(activity, ZaxorMapsPrefs.KEY_MAP_REGION_CODE, reg);
                    Toast.makeText(activity,
                            ok ? (vi ? "Đã lưu Proxy & Vùng bản đồ!" : "Proxy & Region saved!")
                                    : (vi ? "Host/Port Proxy không hợp lệ!" : "Invalid Proxy Host/Port!"),
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(vi ? "Hủy" : "Cancel", null)
                .show();
    }

    private static SharedPreferences proxyPrefs(Context ctx) {
        Context app = ctx.getApplicationContext();
        return (app != null ? app : ctx).getSharedPreferences(PROXY_PREFS_NAME, Context.MODE_PRIVATE);
    }
}
