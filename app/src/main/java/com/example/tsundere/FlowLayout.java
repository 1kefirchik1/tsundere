package com.example.tsundere;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;

/** Раскладывает кнопки в строки с переносом. */
final class FlowLayout extends ViewGroup {
    FlowLayout(Context context) {
        super(context);
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int width = MeasureSpec.getSize(widthSpec);
        int x = 0, y = 0, line = 0;
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            measureChildWithMargins(child, widthSpec, 0, heightSpec, 0);
            MarginLayoutParams p = (MarginLayoutParams) child.getLayoutParams();
            int w = child.getMeasuredWidth();
            int h = child.getMeasuredHeight() + p.bottomMargin;
            if (x > 0 && x + w > width) {
                x = 0;
                y += line;
                line = 0;
            }
            x += w + p.rightMargin;
            line = Math.max(line, h);
        }
        setMeasuredDimension(width, resolveSize(y + line, heightSpec));
    }

    @Override
    protected void onLayout(boolean changed, int left, int top, int right, int bottom) {
        int width = right - left;
        int x = 0, y = 0, line = 0;
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            MarginLayoutParams p = (MarginLayoutParams) child.getLayoutParams();
            int w = child.getMeasuredWidth();
            int h = child.getMeasuredHeight();
            if (x > 0 && x + w > width) {
                x = 0;
                y += line;
                line = 0;
            }
            child.layout(x, y, x + w, y + h);
            x += w + p.rightMargin;
            line = Math.max(line, h + p.bottomMargin);
        }
    }
}
