package com.example.tsundere;

import android.accessibilityservice.AccessibilityServiceInfo;
import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.view.View;
import android.view.accessibility.AccessibilityManager;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

/** Главный экран: включение кнопки и настройки. */
public class MainActivity extends Activity {
    private TextView status;
    private EditText key, url, model, prompt;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        int pad = Ui.dp(this, 16);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);

        Ui.add(root, Ui.title(this, "Цундере ♡", 30), 8);
        Ui.add(root, Ui.text(this, "Н-не то чтобы я хотела тебе помогать...", 14, Ui.MUTED), 4);

        LinearLayout overlay = Ui.add(root, Ui.card(this), 20);
        Ui.add(overlay, Ui.title(this, "Плавающая кнопка", 18), 0);
        status = Ui.add(overlay, Ui.text(this, "", 14, Ui.MUTED), 6);
        Switch show = new Switch(this);
        show.setText("Показывать кнопку");
        show.setTextColor(Ui.TEXT);
        show.setChecked(Ai.prefs(this).getBoolean("bubble", true));
        show.setOnCheckedChangeListener((v, on) ->
                Ai.prefs(this).edit().putBoolean("bubble", on).apply());
        // Если кнопку скрыли долгим нажатием, переключатель обновится при возврате.
        show.setTag("bubble");
        Ui.add(overlay, show, 12);
        Ui.add(overlay, Ui.button(this, "Открыть спец. возможности", true,
                v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))), 12);
        Ui.add(overlay, Ui.button(this, "Настройки приложения", false,
                v -> startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                        Uri.fromParts("package", getPackageName(), null)))), 8);
        Ui.add(overlay, Ui.text(this, "Если Android пишет «настройка ограничена»: открой настройки "
                + "приложения, нажми ⋮ вверху и разреши ограниченные настройки.", 13, Ui.MUTED), 10);

        LinearLayout api = Ui.add(root, Ui.card(this), 12);
        Ui.add(api, Ui.title(this, "Нейросеть", 18), 0);
        key = field(api, "API-ключ", Ai.prefs(this).getString("key", ""));
        key.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);

        LinearLayout extra = new LinearLayout(this);
        extra.setOrientation(LinearLayout.VERTICAL);
        extra.setVisibility(View.GONE);
        url = field(extra, "Адрес API", Ai.prefs(this).getString("url", Ai.DEFAULT_URL));
        model = field(extra, "Модель", Ai.prefs(this).getString("model", Ai.DEFAULT_MODEL));
        prompt = field(extra, "Стиль (промпт)", Ai.prefs(this).getString("prompt", Ai.DEFAULT_PROMPT));
        Ui.add(api, Ui.button(this, "Дополнительно", false, v -> extra.setVisibility(
                extra.getVisibility() == View.GONE ? View.VISIBLE : View.GONE)), 12);
        Ui.add(api, extra, 0);

        LinearLayout check = Ui.add(root, Ui.card(this), 12);
        Ui.add(check, Ui.title(this, "Проверка", 18), 0);
        EditText test = field(check, "Напиши что-нибудь", "Привет, пошли гулять");
        Ui.add(check, Ui.button(this, "Попробовать", true, v -> {
            save();
            startActivity(new Intent(this, PopupActivity.class)
                    .setAction(Intent.ACTION_SEND)
                    .setType("text/plain")
                    .putExtra(Intent.EXTRA_TEXT, test.getText().toString()));
        }), 12);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Switch show = getWindow().getDecorView().findViewWithTag("bubble");
        show.setChecked(Ai.prefs(this).getBoolean("bubble", true));
        status.setText(serviceEnabled()
                ? "Служба включена. Напиши сообщение в любом чате и нажми ♡. "
                        + "Долгое нажатие прячет кнопку."
                : "Выключена. Включи «Цундере» в специальных возможностях.");
    }

    @Override
    protected void onPause() {
        save();
        super.onPause();
    }

    private boolean serviceEnabled() {
        AccessibilityManager manager = getSystemService(AccessibilityManager.class);
        for (AccessibilityServiceInfo info : manager.getEnabledAccessibilityServiceList(
                AccessibilityServiceInfo.FEEDBACK_ALL_MASK)) {
            if (getPackageName().equals(info.getResolveInfo().serviceInfo.packageName)) return true;
        }
        return false;
    }

    private void save() {
        Ai.prefs(this).edit()
                .putString("key", key.getText().toString().trim())
                .putString("url", url.getText().toString().trim())
                .putString("model", model.getText().toString().trim())
                .putString("prompt", prompt.getText().toString().trim())
                .apply();
    }

    private EditText field(LinearLayout parent, String label, String value) {
        Ui.add(parent, Ui.text(this, label, 13, Ui.MUTED), 12);
        EditText edit = new EditText(this);
        edit.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        edit.setText(value);
        edit.setTextSize(15);
        edit.setTextColor(Ui.TEXT);
        edit.setBackground(Ui.rounded(this, Ui.FIELD, 12));
        int pad = Ui.dp(this, 12);
        edit.setPadding(pad, pad, pad, pad);
        return Ui.add(parent, edit, 4);
    }
}
