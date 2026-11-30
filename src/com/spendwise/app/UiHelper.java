package com.spendwise.app;

import android.animation.ObjectAnimator;
import android.content.Context;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.EditText;
import android.widget.ProgressBar;

/**
 * Shared UI animation and styling helpers for SpendWise's fintech design system.
 */
public class UiHelper {

    public static void attachBounce(View view) {
        if (view == null) return;
        view.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(80).start();
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.animate().scaleX(1f).scaleY(1f).setDuration(140)
                            .setInterpolator(new OvershootInterpolator(1.5f)).start();
                    break;
            }
            return false;
        });
    }

    public static void animateEntrance(View view, int index) {
        if (view == null) return;
        view.setAlpha(0f);
        view.setTranslationY(dpToPx(view.getContext(), 14));
        long delay = Math.min(index * 40L, 240L);
        view.animate()
                .alpha(1f)
                .translationY(0f)
                .setDuration(260)
                .setStartDelay(delay)
                .setInterpolator(new DecelerateInterpolator())
                .start();
    }

    public static void animateProgress(ProgressBar pb, int targetProgress) {
        if (pb == null) return;
        int start = pb.getProgress();
        ObjectAnimator anim = ObjectAnimator.ofInt(pb, "progress", start, targetProgress);
        anim.setDuration(480);
        anim.setInterpolator(new DecelerateInterpolator());
        anim.start();
    }

    public static void styleInput(EditText et, Context ctx) {
        if (et == null) return;
        int padH = dpToPx(ctx, 14);
        int padV = dpToPx(ctx, 12);
        et.setBackgroundResource(R.drawable.input_field_bg);
        et.setPadding(padH, padV, padH, padV);
        et.setTextColor(ctx.getColor(R.color.text_primary));
        et.setHintTextColor(ctx.getColor(R.color.text_muted));
        et.setTextSize(14);
    }

    public static int dpToPx(Context ctx, int dp) {
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }
}
