package com.example.tsundere;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** Маленькое окно поверх текущего приложения. */
public class PopupActivity extends Activity {
    private TextView output;
    private Button replace, copy, retry;
    private String source;
    private String result;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);

        Intent intent = getIntent();
        boolean fromSelection = Intent.ACTION_PROCESS_TEXT.equals(intent.getAction());
        CharSequence text = intent.getCharSequenceExtra(
                fromSelection ? Intent.EXTRA_PROCESS_TEXT : Intent.EXTRA_TEXT);
        if (text == null || text.toString().trim().isEmpty()) {
            Toast.makeText(this, "Нет текста", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        source = text.toString();
        boolean canReplace = fromSelection
                && !intent.getBooleanExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, false);

        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, pad, pad, pad);

        output = new TextView(this);
        output.setTextSize(16);
        output.setTextIsSelectable(true);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(output);
        root.addView(scroll, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));

        replace = button(root, "Заменить", v -> {
            setResult(RESULT_OK, new Intent().putExtra(Intent.EXTRA_PROCESS_TEXT, (CharSequence) result));
            finish();
        });
        replace.setVisibility(canReplace ? View.VISIBLE : View.GONE);
        copy = button(root, "Копировать", v -> {
            ClipboardManager clipboard = getSystemService(ClipboardManager.class);
            clipboard.setPrimaryClip(ClipData.newPlainText("Цундере", result));
            Toast.makeText(this, "Скопировано", Toast.LENGTH_SHORT).show();
            finish();
        });
        retry = button(root, "Ещё раз", v -> generate());

        setContentView(root);
        generate();
    }

    private Button button(LinearLayout root, String label, View.OnClickListener listener) {
        Button b = new Button(this);
        b.setText(label);
        b.setOnClickListener(listener);
        root.addView(b);
        return b;
    }

    private void generate() {
        setBusy(true);
        output.setText("Д-думаю... не торопи меня!");
        new Thread(() -> {
            String value = null;
            String error = null;
            try {
                value = Ai.rewrite(getApplicationContext(), source);
            } catch (Exception e) {
                error = e.getMessage();
            }
            final String done = value;
            final String failed = error;
            runOnUiThread(() -> {
                if (isDestroyed()) return;
                result = done;
                output.setText(done != null ? done : "Не получилось: " + failed);
                setBusy(false);
            });
        }).start();
    }

    private void setBusy(boolean busy) {
        replace.setEnabled(!busy && result != null);
        copy.setEnabled(!busy && result != null);
        retry.setEnabled(!busy);
    }
}
