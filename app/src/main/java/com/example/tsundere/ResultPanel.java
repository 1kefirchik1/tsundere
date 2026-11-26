package com.example.tsundere;

import android.content.Context;
import android.graphics.Color;
import android.widget.LinearLayout;
import android.widget.TextView;

public class ResultPanel extends LinearLayout {
    private final TextView bodyView;
    private String currentText = "";

    public ResultPanel(Context context) {
        super(context);
        setOrientation(VERTICAL);
        int pad = Ui.dp(context, 16);
        setPadding(pad, pad, pad, pad);
        setBackground(Ui.messageBoxBackground(context));

        bodyView = new TextView(context);
        bodyView.setTextSize(15f);
        bodyView.setLineSpacing(Ui.dp(context, 3), 1.0f);
        bodyView.setTextColor(Color.parseColor("#F3EDF7"));
        addView(bodyView);
    }

    public void showMessage(String message) {
        currentText = (message != null) ? message : "";
        bodyView.setText(currentText);
    }

    public String getCurrentText() {
        return currentText;
    }
}
