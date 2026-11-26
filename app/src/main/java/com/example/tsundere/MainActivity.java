package com.example.tsundere;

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
        scroll.setBackgroundColor(Color.parseColor("#12121C"));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int p = Ui.dp(this, 20);
        root.setPadding(p, p, p, p);

        TextView header = new TextView(this);
        header.setText("Выбор стиля персонажа");
        header.setTextColor(Color.WHITE);
        header.setTextSize(20f);
        root.addView(header);

        Spinner styleSpinner = new Spinner(this);
        CharacterStyle[] styles = CharacterStyle.values();
        String[] labels = new String[styles.length];
        int selectedIndex = 0;
        for (int i = 0; i < styles.length; i++) {
            labels[i] = styles[i].getBadge() + " " + styles[i].getDisplayName();
            if (styles[i] == currentStyle) selectedIndex = i;
        }
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, labels);
        styleSpinner.setAdapter(adapter);
        styleSpinner.setSelection(selectedIndex);
        styleSpinner.setBackgroundColor(Color.parseColor("#2A2A3D"));
        root.addView(styleSpinner);

        EditText input = new EditText(this);
        input.setHint("Напиши сообщение...");
        input.setHintTextColor(Color.GRAY);
        input.setTextColor(Color.WHITE);
        root.addView(input);

        Button askBtn = new Button(this);
        askBtn.setText("Сказать");
        askBtn.setTextColor(Color.WHITE);
        root.addView(askBtn);

        Button bubbleBtn = new Button(this);
        bubbleBtn.setText("Запустить плавающий виджет");
        bubbleBtn.setTextColor(Color.WHITE);
        root.addView(bubbleBtn);

        resultPanel = new ResultPanel(this);
        resultPanel.showMessage(currentStyle, ai.reply("", currentStyle));
        root.addView(resultPanel);

        styleSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentStyle = styles[position];
                CharacterStyle.save(MainActivity.this, currentStyle);
                askBtn.setBackground(Ui.buttonBackground(currentStyle.getAccentHex(), Ui.dp(MainActivity.this, 10)));
                resultPanel.showMessage(currentStyle, ai.reply(input.getText().toString(), currentStyle));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        askBtn.setOnClickListener(v -> {
            String reply = ai.reply(input.getText().toString(), currentStyle);
            resultPanel.showMessage(currentStyle, reply);
        });

        bubbleBtn.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            } else {
                startService(new Intent(this, BubbleService.class));
            }
        });

        scroll.addView(root);
        setContentView(scroll);
    }
}
