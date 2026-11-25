package com.example.tsundere;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Общие цвета и элементы интерфейса. */
final class Ui {
    static final int BG = 0xFF17121F;
    static final int CARD = 0xFF241C31;
    static final int FIELD = 0xFF31273F;
    static final int ACCENT = 0xFFFF6FA5;
    static final int TEXT = 0xFFF6EFFA;
    static final int MUTED = 0xFFB4A6C2;

    static int dp(Context c, int value) {
        return Math.round(value * c.getResources().getDisplayMetrics().density);
    }

    static GradientDrawable rounded(Context c, int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(c, radius));
        return d;
    }

    static LinearLayout card(Context c) {
        LinearLayout card = new LinearLayout(c);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackground(rounded(c, CARD, 20));
        int pad = dp(c, 16);
        card.setPadding(pad, pad, pad, pad);
        return card;
    }

    static TextView text(Context c, String value, int size, int color) {
        TextView t = new TextView(c);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        return t;
    }

    static TextView title(Context c, String value, int size) {
        TextView t = text(c, value, size, TEXT);
        t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    static TextView button(Context c, String label, boolean primary, View.OnClickListener listener) {
        TextView b = text(c, label, 15, primary ? BG : TEXT);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setGravity(Gravity.CENTER);
        b.setBackground(rounded(c, primary ? ACCENT : FIELD, 14));
        b.setPadding(dp(c, 12), dp(c, 13), dp(c, 12), dp(c, 13));
        b.setOnClickListener(listener);
        return b;
    }

    static void enable(View view, boolean enabled) {
        view.setEnabled(enabled);
        view.setAlpha(enabled ? 1f : 0.4f);
    }

    /** Добавляет элемент на всю ширину с отступом сверху. */
    static <T extends View> T add(LinearLayout parent, T child, int top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        p.topMargin = dp(parent.getContext(), top);
        parent.addView(child, p);
        return child;
    }
}
