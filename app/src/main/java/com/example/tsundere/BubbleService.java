package com.example.tsundere;

import android.accessibilityservice.AccessibilityService;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.DisplayMetrics;
import android.view.ContextThemeWrapper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.Toast;

/**
 * Плавающая кнопка поверх приложений. Текст читается только по нажатию на неё
 * и только из активного поля ввода.
 */
public class BubbleService extends AccessibilityService {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private WindowManager windows;
    private Context themed;
    private View bubble;
    private WindowManager.LayoutParams bubbleParams;
    private View panelView;
    private ResultPanel panel;

    // Ссылку нужно хранить, иначе слушатель удалит сборщик мусора.
    private final SharedPreferences.OnSharedPreferenceChangeListener listener = (prefs, key) -> {
        if ("bubble".equals(key)) updateBubble();
    };

    @Override
    protected void onServiceConnected() {
        windows = (WindowManager) getSystemService(WINDOW_SERVICE);
        themed = new ContextThemeWrapper(this, android.R.style.Theme_Material);
        Ai.prefs(this).registerOnSharedPreferenceChangeListener(listener);
        updateBubble();
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        // События не нужны: поле читается только по нажатию на кнопку.
    }

    @Override
    public void onInterrupt() {
    }

    @Override
    public void onConfigurationChanged(Configuration config) {
        super.onConfigurationChanged(config);
        if (bubble != null) {
            clamp();
            windows.updateViewLayout(bubble, bubbleParams);
        }
    }

    @Override
    public void onDestroy() {
        Ai.prefs(this).unregisterOnSharedPreferenceChangeListener(listener);
        closePanel();
        removeBubble();
        super.onDestroy();
    }

    private WindowManager.LayoutParams params(int width, int height) {
        return new WindowManager.LayoutParams(width, height,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                // Окно не забирает фокус у поля ввода под ним.
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
    }

    private void updateBubble() {
        if (windows == null) return;
        if (!Ai.prefs(this).getBoolean("bubble", true)) {
            closePanel();
            removeBubble();
            return;
        }
        if (bubble != null) return;

        ImageView view = new ImageView(themed);
        view.setImageResource(R.drawable.face);
        GradientDrawable circle = Ui.rounded(themed, Ui.VIOLET, 28);
        circle.setStroke(Ui.dp(themed, 3), Ui.ACCENT);
        view.setBackground(circle);
        int inset = Ui.dp(themed, 7);
        view.setPadding(inset, inset, inset, inset);
        view.setContentDescription("Переписать в выбранном стиле");
        view.setElevation(Ui.dp(themed, 6));

        int size = Ui.dp(themed, 52);
        bubbleParams = params(size, size);
        bubbleParams.gravity = Gravity.TOP | Gravity.START;
        bubbleParams.x = Ai.prefs(this).getInt("x", 0);
        bubbleParams.y = Ai.prefs(this).getInt("y", Ui.dp(themed, 200));
        clamp();
        view.setOnTouchListener(new Drag());
        bubble = view;
        windows.addView(bubble, bubbleParams);
    }

    private void clamp() {
        DisplayMetrics m = getResources().getDisplayMetrics();
        bubbleParams.x = Math.max(0, Math.min(bubbleParams.x, m.widthPixels - bubbleParams.width));
        bubbleParams.y = Math.max(0, Math.min(bubbleParams.y, m.heightPixels - bubbleParams.height));
    }

    private void removeBubble() {
        if (bubble != null) {
            windows.removeView(bubble);
            bubble = null;
        }
    }

    /** Нажатие открывает панель, перетаскивание двигает, долгое нажатие прячет. */
    private class Drag implements View.OnTouchListener {
        private float downX, downY;
        private int startX, startY;
        private boolean moved, held;
        private final Runnable hide = () -> {
            held = true;
            toast("Кнопка скрыта. Вернуть можно в приложении.");
            Ai.prefs(BubbleService.this).edit().putBoolean("bubble", false).apply();
        };

        @Override
        public boolean onTouch(View v, MotionEvent e) {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    downX = e.getRawX();
                    downY = e.getRawY();
                    startX = bubbleParams.x;
                    startY = bubbleParams.y;
                    moved = false;
                    held = false;
                    handler.postDelayed(hide, 900);
                    return true;
                case MotionEvent.ACTION_MOVE:
                    float dx = e.getRawX() - downX;
                    float dy = e.getRawY() - downY;
                    if (!held && (moved || Math.hypot(dx, dy)
                            > ViewConfiguration.get(themed).getScaledTouchSlop())) {
                        moved = true;
                        handler.removeCallbacks(hide);
                        if (bubble != null) {
                            bubbleParams.x = startX + (int) dx;
                            bubbleParams.y = startY + (int) dy;
                            clamp();
                            windows.updateViewLayout(bubble, bubbleParams);
                        }
                    }
                    return true;
                case MotionEvent.ACTION_UP:
                    handler.removeCallbacks(hide);
                    if (moved) {
                        Ai.prefs(BubbleService.this).edit()
                                .putInt("x", bubbleParams.x).putInt("y", bubbleParams.y).apply();
                    } else if (!held) {
                        v.performClick();
                        openPanel();
                    }
                    return true;
                case MotionEvent.ACTION_CANCEL:
                    handler.removeCallbacks(hide);
                    return true;
                default:
                    return false;
            }
        }
    }

    /** Активное поле ввода или null. Поля паролей не читаются. */
    private AccessibilityNodeInfo field() {
        AccessibilityNodeInfo node = findFocus(AccessibilityNodeInfo.FOCUS_INPUT);
        if (node == null || !node.isEditable() || node.isPassword()) return null;
        return node;
    }

    private static String textOf(AccessibilityNodeInfo node) {
        CharSequence text = node.getText();
        return text == null || node.isShowingHintText() ? "" : text.toString();
    }

    private void openPanel() {
        if (panelView != null) {
            closePanel();
            return;
        }
        AccessibilityNodeInfo target = field();
        if (target == null || textOf(target).trim().isEmpty()) {
            toast("Сначала напиши текст в поле ввода, потом нажми на облачко");
            return;
        }
        String source = textOf(target);
        panel = new ResultPanel(themed, source, "Вставить",
                result -> insert(target, source, result), this::closePanel);

        FrameLayout frame = new FrameLayout(themed);
        int pad = Ui.dp(themed, 12);
        frame.setPadding(pad, pad, pad, pad);
        frame.addView(panel.view);
        WindowManager.LayoutParams p = params(
                WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        p.gravity = Gravity.TOP;
        p.y = Ui.dp(themed, 24);
        panelView = frame;
        windows.addView(panelView, p);
    }

    private void insert(AccessibilityNodeInfo target, String source, String result) {
        AccessibilityNodeInfo now = field();
        boolean inserted = false;
        // Вставляем только в то же поле и только если текст в нём не менялся.
        if (now != null && now.equals(target) && source.equals(textOf(now))) {
            Bundle args = new Bundle();
            args.putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, result);
            inserted = now.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args);
        }
        if (!inserted) {
            getSystemService(ClipboardManager.class)
                    .setPrimaryClip(ClipData.newPlainText("Стилька", result));
            toast("Вставить не вышло, текст скопирован");
        }
        closePanel();
    }

    private void closePanel() {
        if (panel != null) {
            panel.close();
            panel = null;
        }
        if (panelView != null) {
            windows.removeView(panelView);
            panelView = null;
        }
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
