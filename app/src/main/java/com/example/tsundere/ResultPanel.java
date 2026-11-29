package com.example.tsundere;

import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/** Карточка с результатом: общая для оверлея и окна из меню выделения. */
final class ResultPanel {
    interface Action {
        void run(String result);
    }

    final LinearLayout view;
    private final Context context;
    private final String source;
    private final TextView output;
    private final TextView main;
    private final TextView retry;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private String result;
    private boolean closed;
    private int request;

    ResultPanel(Context context, String source, String mainLabel, Action action, Runnable onClose) {
        this.context = context;
        this.source = source;
        view = Ui.card(context);
        GradientDrawable frame = Ui.rounded(context, Ui.CARD, 26);
        frame.setStroke(Ui.dp(context, 2), Ui.VIOLET);
        view.setBackground(frame);

        Ui.add(view, Ui.title(context, "Выбери стиль", 18), 0);
        HorizontalScrollView styles = new HorizontalScrollView(context);
        styles.setHorizontalScrollBarEnabled(false);
        styles.addView(Ui.chips(context, new LinearLayout(context), style -> generate()));
        Ui.add(view, styles, 10);

        output = Ui.text(context, "", 16, Ui.TEXT);
        output.setBackground(Ui.rounded(context, Ui.FIELD, 18));
        int pad = Ui.dp(context, 12);
        output.setPadding(pad, pad, pad, pad);
        // Длинный текст прокручивается, а кнопки остаются на экране.
        ScrollView scroll = new ScrollView(context) {
            @Override
            protected void onMeasure(int width, int height) {
                int max = getResources().getDisplayMetrics().heightPixels * 3 / 10;
                super.onMeasure(width, MeasureSpec.makeMeasureSpec(max, MeasureSpec.AT_MOST));
            }
        };
        scroll.addView(output);
        Ui.add(view, scroll, 12);

        main = Ui.add(view, Ui.button(context, mainLabel, true, v -> {
            if (result != null) action.run(result);
        }), 12);

        LinearLayout row = new LinearLayout(context);
        retry = Ui.button(context, "Ещё раз", false, v -> generate());
        TextView close = Ui.button(context, "Закрыть", false, v -> onClose.run());
        LinearLayout.LayoutParams left = new LinearLayout.LayoutParams(0, -2, 1);
        LinearLayout.LayoutParams right = new LinearLayout.LayoutParams(0, -2, 1);
        right.leftMargin = Ui.dp(context, 8);
        row.addView(retry, left);
        row.addView(close, right);
        Ui.add(view, row, 8);

        generate();
    }

    /** После закрытия ответы от сервера игнорируются. */
    void close() {
        closed = true;
    }

    private void generate() {
        // Ответ на предыдущий запрос больше не нужен.
        final int current = ++request;
        result = null;
        Ui.enable(main, false);
        Ui.enable(retry, false);
        output.setText(Styles.current(context).loading);
        Context app = context.getApplicationContext();
        new Thread(() -> {
            String value = null;
            String error = null;
            try {
                value = Ai.rewrite(app, source);
            } catch (Exception e) {
                error = e.getMessage();
            }
            final String done = value;
            final String failed = error;
            handler.post(() -> {
                if (closed || current != request) return;
                result = done;
                output.setText(done != null ? done : "Не получилось: " + failed);
                Ui.enable(main, done != null);
                Ui.enable(retry, true);
            });
        }).start();
    }
}
