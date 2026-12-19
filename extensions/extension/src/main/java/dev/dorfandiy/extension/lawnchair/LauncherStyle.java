package dev.dorfandiy.extension.lawnchair;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ValueAnimator;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.RenderEffect;
import android.graphics.Shader;
import android.os.Build;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Interpolator;
import android.view.animation.PathInterpolator;

import java.util.ArrayList;

/**
 * Called from the patched Lawnchair. Everything here must never throw into the launcher:
 * a failed tweak just leaves the stock behaviour.
 */
@SuppressWarnings("unused")
public final class LauncherStyle {

    static final String TAG = "DorfikStyle";
    static final String PREFS = "dorfik_style";
    static final String KEY_STYLE = "style";
    static final String KEY_BLUR = "blur";
    static final String KEY_BLUR_RADIUS = "blur_radius";

    public static final String STYLE_DEFAULT = "lawnchair";
    public static final String STYLE_EXPRESSIVE = "expressive";
    public static final String STYLE_HYPEROS = "hyperos";
    public static final String STYLE_IOS = "ios";

    /** The stock open animation runs this long; its internal timing is a share of it. */
    private static final long STOCK_DURATION = 500L;

    private LauncherStyle() {
    }

    static SharedPreferences prefs(Context context) {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    // ---------------------------------------------------------------- app launch animation

    /**
     * The stock window animation drives every property through the stock "emphasized" curve of a
     * linear 0..1 clock. To get another curve F, the clock is bent by emphasized^-1(F), so after the
     * stock curve is applied on top, the result is F.
     */
    public static void tuneOpening(Animator animation, View icon) {
        try {
            String style = prefs(icon.getContext()).getString(KEY_STYLE, STYLE_DEFAULT);
            if (STYLE_DEFAULT.equals(style) || !(animation instanceof AnimatorSet)) {
                return;
            }
            Interpolator target;
            long duration;
            switch (style) {
                case STYLE_EXPRESSIVE:
                    // Spatial spring of Material 3 Expressive: quick, with a small settle.
                    target = new SpringCurve(0.82f, 7.5f);
                    duration = 560L;
                    break;
                case STYLE_HYPEROS:
                    // Soft, long deceleration.
                    target = new PathInterpolator(0.22f, 1f, 0.36f, 1f);
                    duration = 440L;
                    break;
                case STYLE_IOS:
                    // The curve iOS uses for sheets and app launches.
                    target = new PathInterpolator(0.32f, 0.72f, 0f, 1f);
                    duration = 520L;
                    break;
                default:
                    return;
            }
            Interpolator stock = stockOpening(icon.getContext());
            Interpolator bent = stock == null ? target : new Inverse(stock, target);
            for (Animator child : ((AnimatorSet) animation).getChildAnimations()) {
                if (child instanceof ValueAnimator && child.getDuration() == STOCK_DURATION) {
                    child.setDuration(duration);
                    ((ValueAnimator) child).setInterpolator(bent);
                }
            }
        } catch (RuntimeException e) {
            Log.w(TAG, "tuneOpening failed", e);
        }
    }

    private static Interpolator stockOpening;

    private static Interpolator stockOpening(Context context) {
        if (stockOpening == null) {
            try {
                int id = context.getResources().getIdentifier("emphasized_interpolator", "interpolator", context.getPackageName());
                if (id != 0) {
                    stockOpening = android.view.animation.AnimationUtils.loadInterpolator(context, id);
                }
            } catch (RuntimeException e) {
                Log.w(TAG, "stock interpolator not found", e);
            }
        }
        return stockOpening;
    }

    /** Value t such that stock(t) == target(x), found from a table: both curves are monotonic. */
    private static final class Inverse implements Interpolator {
        private static final int N = 256;
        private final float[] table = new float[N + 1];
        private final Interpolator target;

        Inverse(Interpolator stock, Interpolator target) {
            this.target = target;
            for (int i = 0; i <= N; i++) {
                table[i] = stock.getInterpolation(i / (float) N);
            }
        }

        @Override
        public float getInterpolation(float x) {
            float want = target.getInterpolation(x);
            // Overshoot beyond the stock range cannot be reproduced: clamp it.
            if (want <= table[0]) return 0f;
            if (want >= table[N]) return 1f;
            int lo = 0;
            int hi = N;
            while (hi - lo > 1) {
                int mid = (lo + hi) >>> 1;
                if (table[mid] <= want) lo = mid; else hi = mid;
            }
            float span = table[hi] - table[lo];
            float frac = span <= 0f ? 0f : (want - table[lo]) / span;
            return (lo + frac) / N;
        }
    }

    /** Damped spring, normalised to end exactly on 1 at t = 1. */
    private static final class SpringCurve implements Interpolator {
        private final float damping;
        private final float omega;
        private final float end;

        SpringCurve(float damping, float omega) {
            this.damping = damping;
            this.omega = omega;
            this.end = raw(1f);
        }

        private float raw(float t) {
            double wd = omega * Math.sqrt(1 - damping * damping);
            double decay = Math.exp(-damping * omega * t);
            return (float) (1 - decay * (Math.cos(wd * t) + damping * omega / wd * Math.sin(wd * t)));
        }

        @Override
        public float getInterpolation(float t) {
            return raw(t) / end;
        }
    }

    // ---------------------------------------------------------------- blurred menus

    private static final ArrayList<View> BLURRED = new ArrayList<>();
    private static ValueAnimator blurAnimator;
    private static int openPopups;

    private static boolean blurWanted(Context context) {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && prefs(context).getBoolean(KEY_BLUR, true);
    }

    public static void popupOpened(View popup) {
        try {
            if (!blurWanted(popup.getContext()) || !(popup.getParent() instanceof ViewGroup)) {
                return;
            }
            openPopups++;
            ViewGroup layer = (ViewGroup) popup.getParent();
            BLURRED.clear();
            for (int i = 0; i < layer.getChildCount(); i++) {
                View child = layer.getChildAt(i);
                if (child != popup && child.getClass().getName().indexOf("popup") < 0
                        && child.getClass().getName().indexOf("AbstractFloatingView") < 0
                        && !isFloating(child)) {
                    BLURRED.add(child);
                }
            }
            animateBlur(prefs(popup.getContext()).getInt(KEY_BLUR_RADIUS, 24), 220L);
        } catch (RuntimeException e) {
            Log.w(TAG, "popupOpened failed", e);
        }
    }

    public static void popupClosed(View popup) {
        try {
            if (openPopups == 0) {
                return;
            }
            openPopups--;
            if (openPopups == 0) {
                animateBlur(0, 160L);
            }
        } catch (RuntimeException e) {
            Log.w(TAG, "popupClosed failed", e);
        }
    }

    /** Menus, folders, widget pickers and the like are floating views: they stay sharp. */
    private static boolean isFloating(View view) {
        for (Class<?> c = view.getClass(); c != null; c = c.getSuperclass()) {
            if ("com.android.launcher3.AbstractFloatingView".equals(c.getName())) {
                return true;
            }
        }
        return false;
    }

    private static void animateBlur(int toRadius, long duration) {
        if (blurAnimator != null) {
            blurAnimator.cancel();
        }
        final float from = currentRadius;
        blurAnimator = ValueAnimator.ofFloat(from, toRadius);
        blurAnimator.setDuration(duration);
        blurAnimator.addUpdateListener(a -> applyBlur((Float) a.getAnimatedValue()));
        blurAnimator.start();
    }

    private static float currentRadius;

    private static void applyBlur(float radius) {
        currentRadius = radius;
        RenderEffect effect = radius < 0.5f ? null : RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP);
        for (View view : BLURRED) {
            view.setRenderEffect(effect);
        }
        if (radius < 0.5f) {
            BLURRED.clear();
        }
    }
}
