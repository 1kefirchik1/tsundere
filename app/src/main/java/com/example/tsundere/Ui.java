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

    public static GradientDrawable dialogBackground(Context ctx) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#231D2B"));
        bg.setCornerRadius(dp(ctx, 22));
        return bg;
    }

    public static GradientDrawable messageBoxBackground(Context ctx) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#32293D"));
        bg.setCornerRadius(dp(ctx, 16));
        return bg;
    }

    public static GradientDrawable primaryButton(Context ctx, String hexColor) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor(hexColor));
        bg.setCornerRadius(dp(ctx, 14));
        return bg;
    }

    public static GradientDrawable secondaryButton(Context ctx) {
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#32293D"));
        bg.setCornerRadius(dp(ctx, 14));
        return bg;
    }
}
