package com.example.tsundere;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

public class PopupActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ai ai = new Ai();
        final CharacterStyle[] currentStyle = {CharacterStyle.load(this)};

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.parseColor("#181826"));
        int pad = Ui.dp(this, 16);
        root.setPadding(pad, pad, pad, pad);

        Spinner spinner = new Spinner(this);
        CharacterStyle[] styles = CharacterStyle.values();
        String[] names = new String[styles.length];
        int sel = 0;
        for (int i = 0; i < styles.length; i++) {
            names[i] = styles[i].getBadge() + " " + styles[i].getDisplayName();
            if (styles[i] == currentStyle[0]) sel = i;
        }
        spinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, names));
        spinner.setSelection(sel);
        root.addView(spinner);

        EditText input = new EditText(this);
        input.setHint("Быстрый вопрос...");
        input.setHintTextColor(Color.GRAY);
        input.setTextColor(Color.WHITE);
        root.addView(input);

        Button sendBtn = new Button(this);
        sendBtn.setText("Отправить");
        sendBtn.setTextColor(Color.WHITE);
        root.addView(sendBtn);

        ResultPanel panel = new ResultPanel(this);
        panel.showMessage(currentStyle[0], ai.reply("", currentStyle[0]));
        root.addView(panel);

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentStyle[0] = styles[position];
                CharacterStyle.save(PopupActivity.this, currentStyle[0]);
                sendBtn.setBackground(Ui.buttonBackground(currentStyle[0].getAccentHex(), Ui.dp(PopupActivity.this, 8)));
                panel.showMessage(currentStyle[0], ai.reply(input.getText().toString(), currentStyle[0]));
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        sendBtn.setOnClickListener(v -> panel.showMessage(currentStyle[0], ai.reply(input.getText().toString(), currentStyle[0])));

        setContentView(root);
    }
}
