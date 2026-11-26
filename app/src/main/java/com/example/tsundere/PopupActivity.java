package com.example.tsundere;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class PopupActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
        getWindow().setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT);
        getWindow().setGravity(Gravity.CENTER);

        Ai ai = new Ai();
        final CharacterStyle[] currentStyle = {CharacterStyle.load(this)};
        final String[] sourceText = {readClipboardText()};

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = Ui.dp(this, 18);
        root.setPadding(pad, pad, pad, pad);
        root.setBackground(Ui.dialogBackground(this));

        TextView titleView = new TextView(this);
        titleView.setText(currentStyle[0].getDisplayName() + " " + currentStyle[0].getBadge());
        titleView.setTextColor(Color.WHITE);
        titleView.setTextSize(18f);
        root.addView(titleView);

        Spinner styleSpinner = new Spinner(this);
        CharacterStyle[] styles = CharacterStyle.values();
        String[] names = new String[styles.length];
        int sel = 0;
        for (int i = 0; i < styles.length; i++) {
            names[i] = styles[i].getDisplayName() + " " + styles[i].getBadge();
            if (styles[i] == currentStyle[0]) sel = i;
        }
        styleSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, names));
        styleSpinner.setSelection(sel);
        LinearLayout.LayoutParams spLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        spLp.topMargin = Ui.dp(this, 6);
        root.addView(styleSpinner, spLp);

        ResultPanel panel = new ResultPanel(this);
        panel.showMessage(ai.stylize(sourceText[0], currentStyle[0]));
        LinearLayout.LayoutParams panelLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        panelLp.topMargin = Ui.dp(this, 12);
        root.addView(panel, panelLp);

        Button copyBtn = new Button(this);
        copyBtn.setText("Копировать");
        copyBtn.setTextColor(Color.WHITE);
        copyBtn.setTextSize(15f);
        copyBtn.setAllCaps(false);
        copyBtn.setBackground(Ui.primaryButton(this, currentStyle[0].getAccentHex()));
        LinearLayout.LayoutParams copyLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 48)
        );
        copyLp.topMargin = Ui.dp(this, 14);
        root.addView(copyBtn, copyLp);

        LinearLayout bottomRow = new LinearLayout(this);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 46)
        );
        rowLp.topMargin = Ui.dp(this, 10);

        Button againBtn = new Button(this);
        againBtn.setText("Ещё раз");
        againBtn.setTextColor(Color.WHITE);
        againBtn.setTextSize(14f);
        againBtn.setAllCaps(false);
        againBtn.setBackground(Ui.secondaryButton(this));
        LinearLayout.LayoutParams leftBtnLp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.MATCH_PARENT, 1f
        );
        leftBtnLp.rightMargin = Ui.dp(this, 6);

        Button closeBtn = new Button(this);
        closeBtn.setText("Закрыть");
        closeBtn.setTextColor(Color.WHITE);
        closeBtn.setTextSize(14f);
        closeBtn.setAllCaps(false);
        closeBtn.setBackground(Ui.secondaryButton(this));
        LinearLayout.LayoutParams rightBtnLp = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.MATCH_PARENT, 1f
        );
        rightBtnLp.leftMargin = Ui.dp(this, 6);

        bottomRow.addView(againBtn, leftBtnLp);
        bottomRow.addView(closeBtn, rightBtnLp);
        root.addView(bottomRow, rowLp);

        styleSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentStyle[0] = styles[position];
                CharacterStyle.save(PopupActivity.this, currentStyle[0]);
                titleView.setText(currentStyle[0].getDisplayName() + " " + currentStyle[0].getBadge());
                copyBtn.setBackground(Ui.primaryButton(PopupActivity.this, currentStyle[0].getAccentHex()));
                panel.showMessage(ai.stylize(sourceText[0], currentStyle[0]));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        againBtn.setOnClickListener(v ->
                panel.showMessage(ai.stylize(sourceText[0], currentStyle[0]))
        );

        copyBtn.setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("styled_text", panel.getCurrentText()));
            Toast.makeText(this, "Скопировано", Toast.LENGTH_SHORT).show();
        });

        closeBtn.setOnClickListener(v -> finish());

        setContentView(root);
    }

    private String readClipboardText() {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip() != null && cm.getPrimaryClip().getItemCount() > 0) {
            CharSequence text = cm.getPrimaryClip().getItemAt(0).coerceToText(this);
            if (text != null && !text.toString().trim().isEmpty()) {
                return text.toString().trim();
            }
        }
        return "";
    }
}
