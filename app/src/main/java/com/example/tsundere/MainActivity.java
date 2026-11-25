package com.example.tsundere;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** Настройки и проверка. */
public class MainActivity extends Activity {
    private LinearLayout root;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);

        EditText key = field("API-ключ", Ai.prefs(this).getString("key", ""));
        key.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        EditText url = field("Адрес API", Ai.prefs(this).getString("url", Ai.DEFAULT_URL));
        EditText model = field("Модель", Ai.prefs(this).getString("model", Ai.DEFAULT_MODEL));
        EditText prompt = field("Стиль (промпт)", Ai.prefs(this).getString("prompt", Ai.DEFAULT_PROMPT));
        EditText test = field("Текст для проверки", "Привет, пошли гулять");

        Button run = new Button(this);
        run.setText("Сохранить и проверить");
        run.setOnClickListener(v -> {
            Ai.prefs(this).edit()
                    .putString("key", key.getText().toString().trim())
                    .putString("url", url.getText().toString().trim())
                    .putString("model", model.getText().toString().trim())
                    .putString("prompt", prompt.getText().toString().trim())
                    .apply();
            Toast.makeText(this, "Сохранено", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, PopupActivity.class)
                    .setAction(Intent.ACTION_SEND)
                    .setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, test.getText().toString()));
        });
        root.addView(run);

        ScrollView scroll = new ScrollView(this);
        scroll.setFitsSystemWindows(true);
        scroll.addView(root);
        setContentView(scroll);
    }

    private EditText field(String label, String value) {
        TextView title = new TextView(this);
        title.setText(label);
        root.addView(title);
        EditText edit = new EditText(this);
        edit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        edit.setText(value);
        root.addView(edit);
        return edit;
    }
}
