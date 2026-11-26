package com.example.tsundere;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.TextView;

public class BubbleService extends Service {

    private WindowManager windowManager;
    private TextView bubbleView;

    @Override
    public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        CharacterStyle style = CharacterStyle.load(this);

        bubbleView = new TextView(this);
        bubbleView.setText(style.getBadge());
        bubbleView.setTextSize(22f);
        bubbleView.setTextColor(Color.WHITE);
        bubbleView.setGravity(Gravity.CENTER);
        int size = Ui.dp(this, 56);
        bubbleView.setWidth(size);
        bubbleView.setHeight(size);
        bubbleView.setBackground(Ui.buttonBackground(style.getAccentHex(), size / 2));

        int type = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                size, size, type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 50;
        params.y = 250;

        bubbleView.setOnClickListener(v -> {
            CharacterStyle latest = CharacterStyle.load(this);
            bubbleView.setText(latest.getBadge());
            bubbleView.setBackground(Ui.buttonBackground(latest.getAccentHex(), size / 2));
            Intent popup = new Intent(this, PopupActivity.class);
            popup.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(popup);
        });

        windowManager.addView(bubbleView, params);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (bubbleView != null && windowManager != null) {
            windowManager.removeView(bubbleView);
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
