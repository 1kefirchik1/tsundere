package com.example.tsundere;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.util.TypedValue;

public class Ui {
    public static int dp(Context ctx, int value) {
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, ctx.getResources().getDisplayMetrics()
        );
    }

    public static GradientDrawable cardBackground(String hexColor, int radiusDp) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#1E1E2E"));
        bg.setStroke(4, Color.parseColor(hexColor));
        bg.setCornerRadius(radiusDp);
        return bg;
    }

    public static GradientDrawable buttonBackground(String hexColor, int radiusDp) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(hexColor));
        bg.setCornerRadius(radiusDp);
        return bg;
    }
}
