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
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.os.Bundle;
import android.os.SystemClock;
import android.speech.tts.TextToSpeech;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Locale;

/**
 * 100% clean-room KazeXor Universal Media Control Bar (works with ANY music app — Spotify,
 * Morphe/RVX YouTube Music, Zing MP3, Poweramp, VLC — with zero QUERY_ALL_PACKAGES) plus
 * Android System Text-To-Speech voice alert announcer.
 */
public final class MapsMediaAndVoiceControlEngine {
    public static final String TAG_MEDIA_BAR = "zaxor_maps_universal_media_bar";
    private static final long SPEAK_COOLDOWN_MS = 6000L;

    private static volatile boolean barDismissedThisSession = false;
    private static volatile TextToSpeech ttsEngine;
    private static volatile boolean ttsReady = false;
    private static volatile long lastSpeakElapsedMs = 0L;

    private MapsMediaAndVoiceControlEngine() {}

    /** Dispatches a standard Android media key event (Prev / Play-Pause / Next) to the active player. */
    public static boolean sendMediaKey(Context ctx, int keyCode) {
        if (ctx == null) return false;
        if (keyCode != KeyEvent.KEYCODE_MEDIA_PREVIOUS
                && keyCode != KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
                && keyCode != KeyEvent.KEYCODE_MEDIA_NEXT) {
            return false;
        }
        try {
            AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
            if (am == null) return false;
            long now = SystemClock.uptimeMillis();
            am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, keyCode, 0));
            am.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, keyCode, 0));
            ZaxorMapsPrefs.recordHit("media_bar.key_" + keyCode);
            return true;
        } catch (Throwable ignored) {
            return false;
        }
    }

    public static void resetMediaBarDismissed() {
        barDismissedThisSession = false;
    }

    public static void attachMediaBarIfEnabled(final Activity activity) {
        if (activity == null || !MapsWindowSecurity.isMainMapsActivity(activity)) return;
        try {
            Window w = activity.getWindow();
            if (w == null) return;
            View rawDecor = w.getDecorView();
            if (!(rawDecor instanceof ViewGroup)) return;
            ViewGroup decor = (ViewGroup) rawDecor;
            View existing = decor.findViewWithTag(TAG_MEDIA_BAR);

            boolean show = ZaxorMapsPrefs.powerMediaProxyPatched()
                    && ZaxorMapsPrefs.UNIVERSAL_MEDIA_BAR
                    && !ZaxorMapsPrefs.isMasterPaused()
                    && !barDismissedThisSession
                    && !MapsAppLock.isLockedOrUnauthenticated(activity);

            if (!show) {
                if (existing != null) decor.removeView(existing);
                return;
            }
            if (existing != null) return;

            final float d = activity.getResources().getDisplayMetrics().density;
            LinearLayout bar = new LinearLayout(activity);
            bar.setTag(TAG_MEDIA_BAR);
            bar.setOrientation(LinearLayout.HORIZONTAL);
            bar.setGravity(Gravity.CENTER_VERTICAL);
            bar.setPadding(Math.round(8 * d), Math.round(4 * d), Math.round(8 * d), Math.round(4 * d));
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(0xD80F172A);
            bg.setCornerRadius(20 * d);
            bg.setStroke(Math.max(1, Math.round(1f * d)), 0x9938BDF8);
            bar.setBackground(bg);
            bar.setElevation(6 * d);

            bar.addView(makeBtn(activity, "\u23EE", d, () -> sendMediaKey(activity, KeyEvent.KEYCODE_MEDIA_PREVIOUS)));
            bar.addView(makeBtn(activity, "\u23EF", d, () -> sendMediaKey(activity, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)));
            bar.addView(makeBtn(activity, "\u23ED", d, () -> sendMediaKey(activity, KeyEvent.KEYCODE_MEDIA_NEXT)));
            bar.addView(makeBtn(activity, "\u2715", d, () -> {
                barDismissedThisSession = true;
                decor.removeView(bar);
            }));

            FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    Gravity.BOTTOM | Gravity.END);
            lp.bottomMargin = Math.round(98 * d);
            lp.rightMargin = Math.round(12 * d);
            decor.addView(bar, lp);
        } catch (Throwable ignored) {}
    }

    private static TextView makeBtn(Context ctx, String symbol, float d, Runnable onClick) {
        TextView tv = new TextView(ctx);
        tv.setText(symbol);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setPadding(Math.round(10 * d), Math.round(6 * d), Math.round(10 * d), Math.round(6 * d));
        tv.setOnClickListener(v -> onClick.run());
        return tv;
    }

    // ---- Clean-Room System Text-to-Speech Alert Announcer ----

    public static synchronized void warmUpTts(Context ctx) {
        if (ctx == null || ttsEngine != null) return;
        if (!ZaxorMapsPrefs.powerMediaProxyPatched() || !ZaxorMapsPrefs.SYSTEM_TTS_ALERTS) return;
        Context app = ctx.getApplicationContext();
        try {
            ttsEngine = new TextToSpeech(app != null ? app : ctx, status -> {
                if (status == TextToSpeech.SUCCESS && ttsEngine != null) {
                    try {
                        ttsEngine.setAudioAttributes(new AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                                .build());
                        ttsEngine.setLanguage(Locale.getDefault());
                        ttsReady = true;
                    } catch (Throwable ignored) {}
                }
            });
        } catch (Throwable ignored) {}
    }

    public static void speakAlert(Context ctx, String message) {
        if (ctx == null || message == null || message.trim().isEmpty()) return;
        if (!ZaxorMapsPrefs.powerMediaProxyPatched() || !ZaxorMapsPrefs.SYSTEM_TTS_ALERTS || ZaxorMapsPrefs.isMasterPaused()) {
            return;
        }
        long now = SystemClock.elapsedRealtime();
        if (now - lastSpeakElapsedMs < SPEAK_COOLDOWN_MS) return;
        lastSpeakElapsedMs = now;
        if (ttsEngine == null) {
            warmUpTts(ctx);
            return;
        }
        if (!ttsReady) return;
        try {
            Bundle params = new Bundle();
            params.putInt(TextToSpeech.Engine.KEY_PARAM_STREAM, AudioManager.STREAM_MUSIC);
            ttsEngine.speak(message.trim(), TextToSpeech.QUEUE_FLUSH, params, "zaxor_nav_" + now);
            ZaxorMapsPrefs.recordHit("system_tts.spoken");
        } catch (Throwable ignored) {}
    }

    public static synchronized void shutdownTts() {
        ttsReady = false;
        if (ttsEngine != null) {
            try {
                ttsEngine.stop();
                ttsEngine.shutdown();
            } catch (Throwable ignored) {}
            ttsEngine = null;
        }
    }
}
