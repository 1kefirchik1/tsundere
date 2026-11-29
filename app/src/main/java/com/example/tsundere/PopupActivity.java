package com.example.tsundere;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Bundle;
import android.view.ViewGroup;
import android.widget.Toast;

/** Окно из меню выделения текста и из "Поделиться". */
public class PopupActivity extends Activity {
    private ResultPanel panel;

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
        boolean canReplace = fromSelection
                && !intent.getBooleanExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, false);

        panel = new ResultPanel(this, text.toString(), canReplace ? "Заменить" : "Копировать",
                result -> {
                    if (canReplace) {
                        setResult(RESULT_OK, new Intent()
                                .putExtra(Intent.EXTRA_PROCESS_TEXT, (CharSequence) result));
                    } else {
                        getSystemService(ClipboardManager.class)
                                .setPrimaryClip(ClipData.newPlainText("Стилька", result));
                        Toast.makeText(this, "Скопировано", Toast.LENGTH_SHORT).show();
                    }
                    finish();
                }, this::finish);
        setContentView(panel.view);
        getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }

    @Override
    protected void onDestroy() {
        if (panel != null) panel.close();
        super.onDestroy();
    }
}
