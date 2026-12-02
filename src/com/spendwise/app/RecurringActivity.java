package com.spendwise.app;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class RecurringActivity extends Activity {

    private SpendWiseDbHelper db;
    private boolean isPrivacyMode;
    private NumberFormat currencyFormat;

    private TextView tvTotal;
    private TextView tvSub;
    private LinearLayout layoutBills;
    private TextView tvDetectedHeader;
    private LinearLayout layoutDetected;

    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(ThemeHelper.applyThemeContext(newBase));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeHelper.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recurring);

        db = new SpendWiseDbHelper(this);
        SharedPreferences prefs = getSharedPreferences("spendwise_prefs", MODE_PRIVATE);
        isPrivacyMode = prefs.getBoolean("privacy_mode", false);
        currencyFormat = NumberFormat.getNumberInstance(new Locale("en", "IN"));
        currencyFormat.setMaximumFractionDigits(0);

        tvTotal = findViewById(R.id.tv_recurring_total);
        tvSub = findViewById(R.id.tv_recurring_sub);
        layoutBills = findViewById(R.id.layout_recurring_list);
        tvDetectedHeader = findViewById(R.id.tv_detected_header);
        layoutDetected = findViewById(R.id.layout_detected_repeats);

        findViewById(R.id.btn_recurring_back).setOnClickListener(v -> finish());
        View btnAdd = findViewById(R.id.btn_add_recurring);
        UiHelper.attachBounce(btnAdd);
        btnAdd.setOnClickListener(v -> promptAddBill(null, null, 0));

        refreshBills();
    }

    private void refreshBills() {
        List<SpendWiseDbHelper.RecurringBill> bills = db.getAllRecurringBills();
        double total = db.getTotalRecurringBills();

        tvTotal.setText(formatMoney(total));
        tvSub.setText(bills.size() + (bills.size() == 1 ? " active subscription / bill" : " active subscriptions & bills"));

        layoutBills.removeAllViews();
        int todayDay = Calendar.getInstance().get(Calendar.DAY_OF_MONTH);

        if (bills.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No recurring bills added yet.\nTap '+ Add Bill' above to track Netflix, Wi-Fi, Rent, or Milk.");
            empty.setTextColor(getColor(R.color.text_secondary));
            empty.setTextSize(13);
            empty.setGravity(Gravity.CENTER);
            empty.setBackgroundResource(R.drawable.card_surface);
            int pad = UiHelper.dpToPx(this, 20);
            empty.setPadding(pad, pad, pad, pad);
            layoutBills.addView(empty);
        } else {
            for (int i = 0; i < bills.size(); i++) {
                SpendWiseDbHelper.RecurringBill bill = bills.get(i);
                LinearLayout card = new LinearLayout(this);
                card.setOrientation(LinearLayout.HORIZONTAL);
                card.setGravity(Gravity.CENTER_VERTICAL);
                card.setBackgroundResource(R.drawable.card_surface);
                int pad = UiHelper.dpToPx(this, 14);
                card.setPadding(pad, pad, pad, pad);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                lp.bottomMargin = UiHelper.dpToPx(this, 10);
                card.setLayoutParams(lp);

                TextView emoji = new TextView(this);
                emoji.setText(ExpenseParser.getEmoji(bill.category));
                emoji.setTextSize(18);
                emoji.setGravity(Gravity.CENTER);
                emoji.setBackgroundResource(R.drawable.action_circle_bg);
                LinearLayout.LayoutParams eLp = new LinearLayout.LayoutParams(UiHelper.dpToPx(this, 42), UiHelper.dpToPx(this, 42));
                eLp.rightMargin = UiHelper.dpToPx(this, 12);
                emoji.setLayoutParams(eLp);
                card.addView(emoji);

                LinearLayout info = new LinearLayout(this);
                info.setOrientation(LinearLayout.VERTICAL);
                info.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

                TextView tvName = new TextView(this);
                tvName.setText(bill.title);
                tvName.setTextColor(getColor(R.color.text_primary));
                tvName.setTextSize(15);
                tvName.setTypeface(null, Typeface.BOLD);
                info.addView(tvName);

                String dueStatus;
                int daysLeft = bill.dueDay - todayDay;
                if (daysLeft == 0) {
                    dueStatus = "Due Today! 🔔";
                } else if (daysLeft > 0 && daysLeft <= 3) {
                    dueStatus = "Due in " + daysLeft + "d (Day " + bill.dueDay + ") ⏰";
                } else {
                    dueStatus = "Monthly on Day " + bill.dueDay;
                }

                TextView tvMeta = new TextView(this);
                tvMeta.setText(dueStatus + " • " + bill.category);
                tvMeta.setTextColor(daysLeft >= 0 && daysLeft <= 3 ? getColor(R.color.accent_amber) : getColor(R.color.text_secondary));
                tvMeta.setTextSize(12);
                info.addView(tvMeta);
                card.addView(info);

                TextView tvAmt = new TextView(this);
                tvAmt.setText(formatMoney(bill.amount));
                tvAmt.setTextColor(getColor(R.color.text_primary));
                tvAmt.setTextSize(15);
                tvAmt.setTypeface(null, Typeface.BOLD);
                tvAmt.setPadding(0, 0, UiHelper.dpToPx(this, 10), 0);
                card.addView(tvAmt);

                TextView btnDel = new TextView(this);
                btnDel.setText("✕");
                btnDel.setTextSize(14);
                btnDel.setTypeface(null, Typeface.BOLD);
                btnDel.setTextColor(getColor(R.color.accent_rose));
                btnDel.setPadding(UiHelper.dpToPx(this, 8), UiHelper.dpToPx(this, 6), UiHelper.dpToPx(this, 4), UiHelper.dpToPx(this, 6));
                btnDel.setOnClickListener(v -> DialogHelper.showConfirmDialog(
                        this,
                        "Remove Bill?",
                        "Stop tracking '" + bill.title + "' as a recurring bill?",
                        "Remove", () -> {
                            db.deleteRecurringBill(bill.id);
                            refreshBills();
                        },
                        "Cancel", true
                ));
                card.addView(btnDel);

                layoutBills.addView(card);
                UiHelper.animateEntrance(card, i);
            }
        }

        renderDetectedRepeats(bills);
    }

    private void renderDetectedRepeats(List<SpendWiseDbHelper.RecurringBill> existing) {
        List<Expense> all = db.getAllExpenses();
        Map<String, List<Expense>> grouped = new HashMap<>();
        for (Expense e : all) {
            if (e.title == null || e.title.trim().isEmpty()) continue;
            String key = e.title.trim().toLowerCase();
            if (!grouped.containsKey(key)) grouped.put(key, new ArrayList<>());
            grouped.get(key).add(e);
        }

        List<Expense> suggestions = new ArrayList<>();
        for (List<Expense> group : grouped.values()) {
            if (group.size() >= 2) {
                Expense sample = group.get(0);
                boolean alreadyAdded = false;
                for (SpendWiseDbHelper.RecurringBill b : existing) {
                    if (b.title.equalsIgnoreCase(sample.title)) {
                        alreadyAdded = true;
                        break;
                    }
                }
                if (!alreadyAdded) {
                    suggestions.add(sample);
                }
            }
        }

        layoutDetected.removeAllViews();
        if (suggestions.isEmpty()) {
            tvDetectedHeader.setVisibility(View.GONE);
            return;
        }

        tvDetectedHeader.setVisibility(View.VISIBLE);
        int limit = Math.min(5, suggestions.size());
        for (int i = 0; i < limit; i++) {
            Expense exp = suggestions.get(i);
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackgroundResource(R.drawable.card_surface);
            int pad = UiHelper.dpToPx(this, 14);
            row.setPadding(pad, pad, pad, pad);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = UiHelper.dpToPx(this, 8);
            row.setLayoutParams(lp);

            LinearLayout info = new LinearLayout(this);
            info.setOrientation(LinearLayout.VERTICAL);
            info.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

            TextView tvName = new TextView(this);
            tvName.setText(ExpenseParser.getEmoji(exp.category) + "  " + exp.title);
            tvName.setTextColor(getColor(R.color.text_primary));
            tvName.setTextSize(14);
            tvName.setTypeface(null, Typeface.BOLD);
            info.addView(tvName);

            TextView tvSubInfo = new TextView(this);
            tvSubInfo.setText("Repeat spend detected • ~" + formatMoney(exp.amount));
            tvSubInfo.setTextColor(getColor(R.color.text_secondary));
            tvSubInfo.setTextSize(12);
            info.addView(tvSubInfo);
            row.addView(info);

            Button btnQuickAdd = new Button(this);
            btnQuickAdd.setText("+ Track");
            btnQuickAdd.setAllCaps(false);
            btnQuickAdd.setTextSize(12);
            btnQuickAdd.setTypeface(null, Typeface.BOLD);
            btnQuickAdd.setTextColor(getColor(R.color.accent_indigo));
            btnQuickAdd.setBackgroundResource(R.drawable.btn_secondary_outline);
            btnQuickAdd.setPadding(UiHelper.dpToPx(this, 12), 0, UiHelper.dpToPx(this, 12), 0);
            btnQuickAdd.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, UiHelper.dpToPx(this, 34)));
            btnQuickAdd.setOnClickListener(v -> promptAddBill(exp.title, exp.category, exp.amount));
            row.addView(btnQuickAdd);

            layoutDetected.addView(row);
        }
    }

    private void promptAddBill(String prefillTitle, String prefillCat, double prefillAmount) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        final EditText etTitle = new EditText(this);
        etTitle.setHint("Bill / Subscription (e.g. Netflix, Wi-Fi, Rent)");
        if (prefillTitle != null) etTitle.setText(prefillTitle);
        UiHelper.styleInput(etTitle, this);
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp1.bottomMargin = UiHelper.dpToPx(this, 10);
        etTitle.setLayoutParams(lp1);
        layout.addView(etTitle);

        final EditText etAmount = new EditText(this);
        etAmount.setHint("Monthly Amount in ₹");
        etAmount.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        if (prefillAmount > 0) etAmount.setText(String.valueOf((int) Math.round(prefillAmount)));
        UiHelper.styleInput(etAmount, this);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp2.bottomMargin = UiHelper.dpToPx(this, 10);
        etAmount.setLayoutParams(lp2);
        layout.addView(etAmount);

        final EditText etDueDay = new EditText(this);
        etDueDay.setHint("Due Day of Month (1 - 31, e.g. 5)");
        etDueDay.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        etDueDay.setText("5");
        UiHelper.styleInput(etDueDay, this);
        LinearLayout.LayoutParams lp3 = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp3.bottomMargin = UiHelper.dpToPx(this, 10);
        etDueDay.setLayoutParams(lp3);
        layout.addView(etDueDay);

        final Spinner spCat = new Spinner(this);
        String[] cats = new String[]{
                "💡 Bills & Utilities", "🎬 Entertainment", "🛒 Groceries",
                "🍔 Food & Dining", "🚗 Travel & Commute", "🛍️ Shopping",
                "💊 Health & Medical", "💼 Work & Education", "📦 Others"
        };
        spCat.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, cats));
        if (prefillCat != null) {
            for (int i = 0; i < cats.length; i++) {
                if (cats[i].equalsIgnoreCase(prefillCat)) {
                    spCat.setSelection(i);
                    break;
                }
            }
        }
        spCat.setBackgroundResource(R.drawable.input_field_bg);
        spCat.setPadding(UiHelper.dpToPx(this, 8), UiHelper.dpToPx(this, 6), UiHelper.dpToPx(this, 8), UiHelper.dpToPx(this, 6));
        layout.addView(spCat);

        DialogHelper.showCustomDialog(
                this,
                "Add Recurring Bill 🔁",
                null,
                layout,
                "Save Bill", () -> {
                    String title = etTitle.getText().toString().trim();
                    String amtStr = etAmount.getText().toString().trim();
                    String dayStr = etDueDay.getText().toString().trim();
                    if (!title.isEmpty() && !amtStr.isEmpty()) {
                        try {
                            double amt = Double.parseDouble(amtStr);
                            int day = dayStr.isEmpty() ? 1 : Math.max(1, Math.min(31, Integer.parseInt(dayStr)));
                            if (amt > 0) {
                                db.insertRecurringBill(title, spCat.getSelectedItem().toString(), amt, day);
                                refreshBills();
                                Toast.makeText(this, "Added bill: " + title, Toast.LENGTH_SHORT).show();
                            }
                        } catch (Exception ignored) {
                            Toast.makeText(this, "Invalid input", Toast.LENGTH_SHORT).show();
                        }
                    }
                },
                "Cancel", null,
                null, null, false, true
        );
    }

    private String formatMoney(double amount) {
        if (isPrivacyMode) return "₹****";
        return "₹" + currencyFormat.format(Math.round(amount));
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }
}
