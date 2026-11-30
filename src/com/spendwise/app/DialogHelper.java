package com.spendwise.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Builds consistent, rounded, animated fintech modal popups across the app.
 */
public class DialogHelper {

    public interface OnChoiceListener {
        void onChosen(int index);
    }

    public static AlertDialog showInfoDialog(Activity activity, String title, String message, String btnText) {
        return showCustomDialog(activity, title, message, null,
                btnText != null ? btnText : "Got It", null,
                null, null, null, null, false, true);
    }

    public static AlertDialog showConfirmDialog(Activity activity, String title, String message,
                                                String positiveText, Runnable onPositive,
                                                String negativeText, boolean isDangerPositive) {
        return showCustomDialog(activity, title, message, null,
                positiveText, onPositive,
                negativeText != null ? negativeText : "Cancel", null,
                null, null, isDangerPositive, true);
    }

    public static AlertDialog showChoiceDialog(Activity activity, String title, String[] items, OnChoiceListener listener) {
        LinearLayout listLayout = new LinearLayout(activity);
        listLayout.setOrientation(LinearLayout.VERTICAL);

        final AlertDialog[] dialogRef = new AlertDialog[1];
        for (int i = 0; i < items.length; i++) {
            final int idx = i;
            TextView row = new TextView(activity);
            row.setText(items[i]);
            row.setTextSize(14);
            row.setTypeface(null, Typeface.BOLD);
            row.setTextColor(activity.getColor(R.color.text_primary));
            row.setBackgroundResource(R.drawable.input_field_bg);
            int padH = UiHelper.dpToPx(activity, 16);
            int padV = UiHelper.dpToPx(activity, 13);
            row.setPadding(padH, padV, padH, padV);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            if (i < items.length - 1) {
                lp.bottomMargin = UiHelper.dpToPx(activity, 8);
            }
            row.setLayoutParams(lp);
            UiHelper.attachBounce(row);
            row.setOnClickListener(v -> {
                if (dialogRef[0] != null) dialogRef[0].dismiss();
                if (listener != null) listener.onChosen(idx);
            });
            listLayout.addView(row);
        }

        ScrollView scroll = new ScrollView(activity);
        scroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
        scroll.addView(listLayout);

        dialogRef[0] = showCustomDialog(activity, title, null, scroll,
                null, null, "Close", null, null, null, false, true);
        return dialogRef[0];
    }

    public static AlertDialog showCustomDialog(
            Activity activity,
            String title,
            String message,
            View customBody,
            String positiveText, Runnable onPositive,
            String negativeText, Runnable onNegative,
            String neutralText, Runnable onNeutral,
            boolean isDangerPositive,
            boolean cancelable) {

        LinearLayout root = new LinearLayout(activity);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundResource(R.drawable.dialog_surface);
        int pad = UiHelper.dpToPx(activity, 22);
        root.setPadding(pad, pad, pad, UiHelper.dpToPx(activity, 18));

        if (title != null && !title.isEmpty()) {
            TextView tvTitle = new TextView(activity);
            tvTitle.setText(title);
            tvTitle.setTextSize(18);
            tvTitle.setTypeface(null, Typeface.BOLD);
            tvTitle.setTextColor(activity.getColor(R.color.text_primary));
            LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            titleLp.bottomMargin = UiHelper.dpToPx(activity, 10);
            tvTitle.setLayoutParams(titleLp);
            root.addView(tvTitle);
        }

        if (message != null && !message.isEmpty()) {
            ScrollView msgScroll = new ScrollView(activity);
            msgScroll.setOverScrollMode(View.OVER_SCROLL_NEVER);
            TextView tvMsg = new TextView(activity);
            tvMsg.setText(message);
            tvMsg.setTextSize(14);
            tvMsg.setLineSpacing(UiHelper.dpToPx(activity, 3), 1.0f);
            tvMsg.setTextColor(activity.getColor(R.color.text_secondary));
            msgScroll.addView(tvMsg);

            LinearLayout.LayoutParams msgLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            msgLp.bottomMargin = UiHelper.dpToPx(activity, 16);
            msgScroll.setLayoutParams(msgLp);
            root.addView(msgScroll);
        }

        if (customBody != null) {
            LinearLayout.LayoutParams bodyLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            bodyLp.bottomMargin = UiHelper.dpToPx(activity, 16);
            customBody.setLayoutParams(bodyLp);
            root.addView(customBody);
        }

        AlertDialog dialog = new AlertDialog.Builder(activity)
                .setView(root)
                .setCancelable(cancelable)
                .create();

        if (positiveText != null || negativeText != null || neutralText != null) {
            LinearLayout btnRow = new LinearLayout(activity);
            btnRow.setOrientation(LinearLayout.HORIZONTAL);
            btnRow.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            rowLp.topMargin = UiHelper.dpToPx(activity, 4);
            btnRow.setLayoutParams(rowLp);

            if (neutralText != null) {
                TextView btnNeutral = new TextView(activity);
                btnNeutral.setText(neutralText);
                btnNeutral.setTextSize(13);
                btnNeutral.setTypeface(null, Typeface.BOLD);
                btnNeutral.setTextColor(activity.getColor(R.color.accent_rose));
                btnNeutral.setPadding(UiHelper.dpToPx(activity, 8), UiHelper.dpToPx(activity, 10),
                        UiHelper.dpToPx(activity, 12), UiHelper.dpToPx(activity, 10));
                UiHelper.attachBounce(btnNeutral);
                btnNeutral.setOnClickListener(v -> {
                    dialog.dismiss();
                    if (onNeutral != null) onNeutral.run();
                });
                btnRow.addView(btnNeutral);
            }

            View spacer = new View(activity);
            spacer.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f));
            btnRow.addView(spacer);

            if (negativeText != null) {
                Button btnNeg = new Button(activity);
                btnNeg.setText(negativeText);
                btnNeg.setAllCaps(false);
                btnNeg.setTextSize(13);
                btnNeg.setTypeface(null, Typeface.BOLD);
                btnNeg.setTextColor(activity.getColor(R.color.text_primary));
                btnNeg.setBackgroundResource(R.drawable.btn_secondary_outline);
                btnNeg.setPadding(UiHelper.dpToPx(activity, 16), 0, UiHelper.dpToPx(activity, 16), 0);
                LinearLayout.LayoutParams negLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT, UiHelper.dpToPx(activity, 42));
                if (positiveText != null) negLp.rightMargin = UiHelper.dpToPx(activity, 8);
                btnNeg.setLayoutParams(negLp);
                UiHelper.attachBounce(btnNeg);
                btnNeg.setOnClickListener(v -> {
                    dialog.dismiss();
                    if (onNegative != null) onNegative.run();
                });
                btnRow.addView(btnNeg);
            }

            if (positiveText != null) {
                Button btnPos = new Button(activity);
                btnPos.setText(positiveText);
                btnPos.setAllCaps(false);
                btnPos.setTextSize(13);
                btnPos.setTypeface(null, Typeface.BOLD);
                btnPos.setTextColor(Color.WHITE);
                if (isDangerPositive) {
                    GradientDrawable gd = new GradientDrawable();
                    gd.setColor(activity.getColor(R.color.accent_rose));
                    gd.setCornerRadius(UiHelper.dpToPx(activity, 14));
                    btnPos.setBackground(gd);
                } else {
                    btnPos.setBackgroundResource(R.drawable.gradient_button);
                }
                btnPos.setPadding(UiHelper.dpToPx(activity, 18), 0, UiHelper.dpToPx(activity, 18), 0);
                LinearLayout.LayoutParams posLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.WRAP_CONTENT, UiHelper.dpToPx(activity, 42));
                btnPos.setLayoutParams(posLp);
                UiHelper.attachBounce(btnPos);
                btnPos.setOnClickListener(v -> {
                    dialog.dismiss();
                    if (onPositive != null) onPositive.run();
                });
                btnRow.addView(btnPos);
            }

            root.addView(btnRow);
        }

        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.getAttributes().windowAnimations = R.style.FintechDialogAnim;
        }
        dialog.show();
        return dialog;
    }
}
