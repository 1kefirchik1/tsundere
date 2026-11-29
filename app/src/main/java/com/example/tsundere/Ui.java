package com.example.tsundere;

import android.content.Context;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.function.Consumer;

/** Общие цвета и элементы интерфейса. */
final class Ui {
    static final int BG = 0xFF1A1030;
    static final int CARD = 0xFF291A4A;
    static final int FIELD = 0xFF170D2C;
    static final int SECONDARY = 0xFF3B2769;
    static final int ACCENT = 0xFFC4A1FF;
    static final int ON_ACCENT = 0xFF1D0B40;
    static final int VIOLET = 0xFF7C3AED;
    static final int TEXT = 0xFFF3ECFF;
    static final int MUTED = 0xFFBFAEE0;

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
        card.setBackground(rounded(c, CARD, 22));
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
        TextView b = text(c, label, 15, primary ? ON_ACCENT : TEXT);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setGravity(Gravity.CENTER);
        b.setBackground(rounded(c, primary ? ACCENT : SECONDARY, 16));
        b.setPadding(dp(c, 12), dp(c, 13), dp(c, 12), dp(c, 13));
        b.setOnClickListener(listener);
        return b;
    }

    /** Кнопки стилей в переданном контейнере. */
    static <T extends ViewGroup> T chips(Context c, T container, Consumer<Styles.Style> onSelect) {
        for (Styles.Style style : Styles.ALL) {
            TextView chip = button(c, style.name, false, v -> {
                Styles.select(c, style);
                highlight(c, container);
                onSelect.accept(style);
            });
            chip.setTag(style.id);
            ViewGroup.MarginLayoutParams p = new ViewGroup.MarginLayoutParams(-2, -2);
            p.rightMargin = dp(c, 8);
            if (container instanceof FlowLayout) p.bottomMargin = dp(c, 8);
            container.addView(chip, p);
        }
        highlight(c, container);
        return container;
    }

    /** Подсвечивает выбранный стиль. */
    static void highlight(Context c, ViewGroup row) {
        String selected = Styles.current(c).id;
        for (int i = 0; i < row.getChildCount(); i++) {
            TextView chip = (TextView) row.getChildAt(i);
            boolean on = selected.equals(chip.getTag());
            chip.setTextColor(on ? ON_ACCENT : TEXT);
            chip.setBackground(rounded(c, on ? ACCENT : SECONDARY, 16));
        }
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
