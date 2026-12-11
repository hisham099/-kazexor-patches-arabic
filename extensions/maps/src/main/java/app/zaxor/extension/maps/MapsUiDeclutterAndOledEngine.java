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
import android.content.res.Resources;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.widget.TextView;

import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * 100% clean-room KazeXor View-Tree Declutter &amp; OLED True-Black Engine for Google Maps.
 *
 * <p>Operates strictly on public Android View/Drawable/Resources APIs (zero obfuscated class
 * anchors, zero hardcoded hex resource IDs, zero raw reflection) with a 250ms throttled
 * layout pass and bounded tree depth (&lt;= 14).
 */
public final class MapsUiDeclutterAndOledEngine {
    private static final long PASS_THROTTLE_MS = 250L;
    private static final int MAX_TREE_DEPTH = 14;
    private static final int MAX_NODES_PER_PASS = 450;
    private static final int TAG_DECLUTTERED = 0x5A01D001;

    private static final Set<String> SPONSORED_LABELS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "sponsored", "ad", "ads", "promoted",
            "được tài trợ", "quảng cáo",
            "anzeige", "gesponsert",
            "sponsorisé", "annonce",
            "patrocinado", "anuncio",
            "reklam", "sponsorlu",
            "広告", "スポンサー", "광고", "赞助"
    )));

    private static final Handler MAIN = new Handler(Looper.getMainLooper());
    private static final java.util.Map<Activity, HostHook> HOOKS =
            Collections.synchronizedMap(new WeakHashMap<>());

    private static final class HostHook {
        final ViewTreeObserver.OnGlobalLayoutListener listener;
        long lastRunMs;
        boolean scheduled;

        HostHook(ViewTreeObserver.OnGlobalLayoutListener l) {
            this.listener = l;
        }
    }

    private MapsUiDeclutterAndOledEngine() {}

    /** Returns true when a trimmed badge label matches a localized Sponsored/Ad marker. */
    public static boolean isSponsoredLabel(CharSequence raw) {
        if (raw == null) return false;
        String s = raw.toString().trim();
        if (s.isEmpty() || s.length() > 28) return false;
        String lower = s.toLowerCase(Locale.ROOT);
        if (SPONSORED_LABELS.contains(lower)) return true;
        // Strip leading/trailing bullet separators (e.g. "Sponsored ·")
        String cleaned = lower.replace("·", "").replace("•", "").trim();
        return SPONSORED_LABELS.contains(cleaned);
    }

    /**
     * Classifies whether an opaque ARGB background color is a Material-3 dark gray surface
     * (e.g. #131314, #1F1F1F, #202124, #28292A) eligible for pure OLED #000000 conversion.
     */
    public static boolean isDarkGrayOledCandidate(int argb) {
        int alpha = (argb >>> 24) & 0xFF;
        if (alpha < 230) return false;
        int r = (argb >>> 16) & 0xFF;
        int g = (argb >>> 8) & 0xFF;
        int b = argb & 0xFF;
        if (r == 0 && g == 0 && b == 0) return false; // already pure black
        int max = Math.max(r, Math.max(g, b));
        int min = Math.min(r, Math.min(g, b));
        if (max > 56) return false; // preserve bright cards & colored chips
        if ((max - min) > 14) return false; // preserve saturated accents (blue/teal/green)
        double lum = computeRelativeLuminance(r, g, b);
        return lum >= 0.002 && lum <= 0.045;
    }

    public static double computeRelativeLuminance(int r, int g, int b) {
        double sr = srgbChannel(r / 255.0);
        double sg = srgbChannel(g / 255.0);
        double sb = srgbChannel(b / 255.0);
        return 0.2126 * sr + 0.7152 * sg + 0.0722 * sb;
    }

    private static double srgbChannel(double c) {
        return (c <= 0.03928) ? (c / 12.92) : Math.pow((c + 0.055) / 1.055, 2.4);
    }

    /** Returns true if a resource entry name or contentDescription targets an optional declutter surface. */
    public static boolean shouldHideByDynamicMetadata(
            String entryName,
            CharSequence contentDesc,
            boolean hideAskMaps,
            boolean hideLiveView,
            boolean hideWatermark,
            boolean hideExploreTabs) {
        String id = entryName != null ? entryName.toLowerCase(Locale.ROOT) : "";
        String desc = contentDesc != null ? contentDesc.toString().toLowerCase(Locale.ROOT) : "";

        if (hideAskMaps && (id.contains("ask_maps") || id.contains("gemini")
                || desc.contains("ask maps") || desc.contains("hỏi maps"))) {
            return true;
        }
        if (hideLiveView && (id.contains("live_view") || id.contains("ar_walking")
                || desc.equals("live view") || desc.contains("chế độ xem trực tiếp"))) {
            return true;
        }
        if (hideWatermark && (id.contains("watermark") || id.contains("google_logo"))) {
            return true;
        }
        if (hideExploreTabs && (id.contains("explore_tab") || id.contains("contribute_tab")
                || id.contains("updates_tab"))) {
            return true;
        }
        return false;
    }

    public static void onActivityResume(final Activity activity) {
        if (activity == null || !MapsWindowSecurity.isMainMapsActivity(activity)) return;
        if (!ZaxorMapsPrefs.declutterOledPatched()) return;
        applyWindowOledChrome(activity);
        if (HOOKS.containsKey(activity)) {
            schedulePass(activity);
            return;
        }
        try {
            Window w = activity.getWindow();
            if (w == null) return;
            View decor = w.getDecorView();
            if (decor == null) return;
            final WeakReference<Activity> ref = new WeakReference<>(activity);
            ViewTreeObserver.OnGlobalLayoutListener l = () -> {
                Activity a = ref.get();
                if (a != null && !a.isFinishing() && !a.isDestroyed()) {
                    schedulePass(a);
                }
            };
            HOOKS.put(activity, new HostHook(l));
            decor.getViewTreeObserver().addOnGlobalLayoutListener(l);
            schedulePass(activity);
        } catch (Throwable ignored) {}
    }

    public static void onActivityPause(Activity activity) {
        if (activity == null) return;
        HostHook hook = HOOKS.remove(activity);
        if (hook == null) return;
        try {
            Window w = activity.getWindow();
            if (w != null && w.getDecorView() != null) {
                ViewTreeObserver vto = w.getDecorView().getViewTreeObserver();
                if (vto.isAlive()) {
                    vto.removeOnGlobalLayoutListener(hook.listener);
                }
            }
        } catch (Throwable ignored) {}
    }

    private static void schedulePass(final Activity activity) {
        final HostHook hook = HOOKS.get(activity);
        if (hook == null || hook.scheduled) return;
        long now = SystemClock.uptimeMillis();
        long delay = Math.max(0L, PASS_THROTTLE_MS - (now - hook.lastRunMs));
        hook.scheduled = true;
        final WeakReference<Activity> ref = new WeakReference<>(activity);
        MAIN.postDelayed(() -> {
            hook.scheduled = false;
            hook.lastRunMs = SystemClock.uptimeMillis();
            Activity a = ref.get();
            if (a != null && !a.isFinishing() && !a.isDestroyed()) {
                runPass(a);
            }
        }, delay);
    }

    private static void applyWindowOledChrome(Activity activity) {
        if (!ZaxorMapsPrefs.OLED_TRUE_BLACK || ZaxorMapsPrefs.isMasterPaused()) return;
        try {
            Window w = activity.getWindow();
            if (w == null) return;
            w.setBackgroundDrawable(new ColorDrawable(Color.BLACK));
            w.setNavigationBarColor(Color.BLACK);
            ZaxorMapsPrefs.recordHit("oled.window_black");
        } catch (Throwable ignored) {}
    }

    private static void runPass(Activity activity) {
        if (ZaxorMapsPrefs.isMasterPaused()) return;
        boolean anyActive = ZaxorMapsPrefs.HIDE_ADS
                || ZaxorMapsPrefs.HIDE_ASK_MAPS
                || ZaxorMapsPrefs.HIDE_LIVE_VIEW
                || ZaxorMapsPrefs.HIDE_WATERMARK
                || ZaxorMapsPrefs.HIDE_EXPLORE_TABS
                || ZaxorMapsPrefs.OLED_TRUE_BLACK
                || ZaxorMapsPrefs.RECTANGLE_CARDS;
        if (!anyActive) return;

        Window w = activity.getWindow();
        if (w == null) return;
        View root = w.getDecorView();
        if (root == null) return;

        int[] budget = {MAX_NODES_PER_PASS};
        traverse(root, activity.getResources(), 0, budget);
    }

    private static void traverse(View v, Resources res, int depth, int[] budget) {
        if (v == null || depth > MAX_TREE_DEPTH || budget[0] <= 0) return;
        budget[0]--;

        // Never touch KazeXor's own overlays
        Object tag = v.getTag();
        if (tag instanceof String && ((String) tag).startsWith("zaxor_")) return;

        // 1. Dynamic ID / contentDescription declutter (0 hardcoded hex IDs)
        String entryName = safeEntryName(res, v.getId());
        if (shouldHideByDynamicMetadata(
                entryName,
                v.getContentDescription(),
                ZaxorMapsPrefs.HIDE_ASK_MAPS,
                ZaxorMapsPrefs.HIDE_LIVE_VIEW,
                ZaxorMapsPrefs.HIDE_WATERMARK,
                ZaxorMapsPrefs.HIDE_EXPLORE_TABS)) {
            if (v.getVisibility() != View.GONE) {
                v.setVisibility(View.GONE);
                v.setTag(TAG_DECLUTTERED, Boolean.TRUE);
                ZaxorMapsPrefs.recordHit("declutter.surface_hidden");
            }
            return;
        }

        // 2. Sponsored / Ad card declutter
        if (ZaxorMapsPrefs.HIDE_ADS && v instanceof TextView) {
            CharSequence txt = ((TextView) v).getText();
            if (isSponsoredLabel(txt)) {
                View card = findEnclosingAdContainer(v);
                if (card != null && card.getVisibility() != View.GONE) {
                    card.setVisibility(View.GONE);
                    card.setTag(TAG_DECLUTTERED, Boolean.TRUE);
                    ZaxorMapsPrefs.recordHit("declutter.ad_card_hidden");
                    return;
                }
            }
        }

        // 3. OLED True-Black surface conversion & compact rectangle corners
        if (ZaxorMapsPrefs.OLED_TRUE_BLACK || ZaxorMapsPrefs.RECTANGLE_CARDS) {
            Drawable bg = v.getBackground();
            if (ZaxorMapsPrefs.OLED_TRUE_BLACK && bg instanceof ColorDrawable) {
                int color = ((ColorDrawable) bg).getColor();
                if (isDarkGrayOledCandidate(color)) {
                    v.setBackgroundColor(Color.BLACK);
                }
            } else if (bg instanceof GradientDrawable) {
                if (ZaxorMapsPrefs.RECTANGLE_CARDS) {
                    try {
                        Drawable mutated = bg.mutate();
                        if (mutated instanceof GradientDrawable) {
                            ((GradientDrawable) mutated).setCornerRadius(4f);
                        }
                    } catch (Throwable ignored) {}
                }
            }
        }

        if (v instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) v;
            int count = vg.getChildCount();
            for (int i = 0; i < count && budget[0] > 0; i++) {
                traverse(vg.getChildAt(i), res, depth + 1, budget);
            }
        }
    }

    private static View findEnclosingAdContainer(View badge) {
        View cur = badge;
        for (int hop = 0; hop < 4; hop++) {
            if (!(cur.getParent() instanceof ViewGroup)) break;
            ViewGroup p = (ViewGroup) cur.getParent();
            String cls = p.getClass().getName();
            if (cls.contains("RecyclerView") || cls.contains("ListView") || cls.contains("ScrollView")) {
                return cur;
            }
            cur = p;
        }
        return badge;
    }

    private static String safeEntryName(Resources res, int id) {
        if (res == null || id == View.NO_ID || (id >>> 24) == 0) return "";
        try {
            return res.getResourceEntryName(id);
        } catch (Throwable ignored) {
            return "";
        }
    }
}
