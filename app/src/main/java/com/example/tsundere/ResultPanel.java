package com.example.tsundere;

import android.content.Context;
import android.graphics.Color;
import android.widget.LinearLayout;
import android.widget.TextView;

public class ResultPanel extends LinearLayout {
    private final TextView titleView;
    private final TextView bodyView;

    public ResultPanel(Context context) {
        super(context);
        setOrientation(VERTICAL);
        int pad = Ui.dp(context, 16);
        setPadding(pad, pad, pad, pad);

        titleView = new TextView(context);
        titleView.setTextSize(16f);
        titleView.setTextColor(Color.WHITE);

        bodyView = new TextView(context);
        bodyView.setTextSize(15f);
        bodyView.setTextColor(Color.parseColor("#EAEAEA"));
        bodyView.setPadding(0, Ui.dp(context, 8), 0, 0);

        addView(titleView);
        addView(bodyView);
        applyStyle(CharacterStyle.TSUNDERE);
    }

    public void applyStyle(CharacterStyle style) {
        setBackground(Ui.cardBackground(style.getAccentHex(), Ui.dp(getContext(), 14)));
        titleView.setText(style.getBadge() + " " + style.getDisplayName());
    }

    public void showMessage(CharacterStyle style, String message) {
        applyStyle(style);
        bodyView.setText(message);
    }
}
