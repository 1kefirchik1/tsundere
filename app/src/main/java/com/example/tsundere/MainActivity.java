package com.example.tsundere;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private Ai ai;
    private CharacterStyle currentStyle;
    private ResultPanel resultPanel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ai = new Ai();
        currentStyle = CharacterStyle.load(this);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.parseColor("#16121C"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int p = Ui.dp(this, 20);
        root.setPadding(p, p, p, p);

        TextView header = new TextView(this);
        header.setText("Стиль сообщения");
        header.setTextColor(Color.WHITE);
        header.setTextSize(20f);
        root.addView(header);

        Spinner styleSpinner = new Spinner(this);
        CharacterStyle[] styles = CharacterStyle.values();
        String[] labels = new String[styles.length];
        int selectedIndex = 0;
        for (int i = 0; i < styles.length; i++) {
            labels[i] = styles[i].getDisplayName() + " " + styles[i].getBadge();
            if (styles[i] == currentStyle) selectedIndex = i;
        }
        styleSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, labels));
        styleSpinner.setSelection(selectedIndex);
        root.addView(styleSpinner);

        EditText input = new EditText(this);
        input.setHint("Введи текст для изменения стиля...");
        input.setHintTextColor(Color.GRAY);
        input.setTextColor(Color.WHITE);
        root.addView(input);

        resultPanel = new ResultPanel(this);
        resultPanel.showMessage(ai.stylize(input.getText().toString(), currentStyle));
        LinearLayout.LayoutParams panelLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT
        );
        panelLp.topMargin = Ui.dp(this, 14);
        root.addView(resultPanel, panelLp);

        Button copyBtn = new Button(this);
        copyBtn.setText("Копировать");
        copyBtn.setTextColor(Color.WHITE);
        copyBtn.setAllCaps(false);
        copyBtn.setBackground(Ui.primaryButton(this, currentStyle.getAccentHex()));
        LinearLayout.LayoutParams copyLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 48)
        );
        copyLp.topMargin = Ui.dp(this, 14);
        root.addView(copyBtn, copyLp);

        Button againBtn = new Button(this);
        againBtn.setText("Ещё раз");
        againBtn.setTextColor(Color.WHITE);
        againBtn.setAllCaps(false);
        againBtn.setBackground(Ui.secondaryButton(this));
        LinearLayout.LayoutParams againLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 46)
        );
        againLp.topMargin = Ui.dp(this, 10);
        root.addView(againBtn, againLp);

        Button bubbleBtn = new Button(this);
        bubbleBtn.setText("Включить оверлей");
        bubbleBtn.setTextColor(Color.WHITE);
        bubbleBtn.setAllCaps(false);
        bubbleBtn.setBackground(Ui.secondaryButton(this));
        LinearLayout.LayoutParams bubbleLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Ui.dp(this, 46)
        );
        bubbleLp.topMargin = Ui.dp(this, 10);
        root.addView(bubbleBtn, bubbleLp);

        styleSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentStyle = styles[position];
                CharacterStyle.save(MainActivity.this, currentStyle);
                copyBtn.setBackground(Ui.primaryButton(MainActivity.this, currentStyle.getAccentHex()));
                resultPanel.showMessage(ai.stylize(input.getText().toString(), currentStyle));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        againBtn.setOnClickListener(v ->
                resultPanel.showMessage(ai.stylize(input.getText().toString(), currentStyle))
        );

        copyBtn.setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("styled_text", resultPanel.getCurrentText()));
            Toast.makeText(this, "Скопировано", Toast.LENGTH_SHORT).show();
        });

        bubbleBtn.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            } else {
                startService(new Intent(this, BubbleService.class));
                Toast.makeText(this, "Оверлей запущен", Toast.LENGTH_SHORT).show();
            }
        });

        scroll.addView(root);
        setContentView(scroll);
    }
}
