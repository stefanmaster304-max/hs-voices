package com.hsvoices.app;

import android.app.Activity;
import android.os.Build;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

/** Small helpers for accessible programmatic layouts (TalkBack-first). */
final class Ui {
    private Ui() {}

    static ScrollView scroll(Activity a, LinearLayout content) {
        ScrollView sv = new ScrollView(a);
        int pad = dp(a, 20);
        content.setPadding(pad, pad, pad, pad);
        content.setOrientation(LinearLayout.VERTICAL);
        sv.addView(content);
        return sv;
    }

    static LinearLayout column(Activity a) {
        LinearLayout l = new LinearLayout(a);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    static TextView text(Activity a, String s, float sizeSp) {
        TextView t = new TextView(a);
        t.setText(s);
        t.setTextSize(sizeSp);
        t.setPadding(0, dp(a, 8), 0, dp(a, 8));
        return t;
    }

    static Button button(Activity a, String label, View.OnClickListener listener) {
        Button b = new Button(a);
        b.setText(label);
        b.setContentDescription(label);
        b.setMinHeight(dp(a, 56));
        b.setOnClickListener(listener);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(a, 6), 0, dp(a, 6));
        b.setLayoutParams(lp);
        return b;
    }

    interface SliderListener {
        void onValue(int value);
    }

    /** Label + SeekBar; label announces name and current value. */
    static void slider(Activity a, LinearLayout parent, String label,
                       int min, int max, int value, String suffix,
                       SliderListener listener) {
        TextView tv = text(a, label + ": " + value + suffix, 18);
        parent.addView(tv);
        SeekBar bar = new SeekBar(a);
        bar.setMax(max - min);
        bar.setProgress(value - min);
        bar.setContentDescription(label + ": " + value + suffix);
        // TalkBack otherwise announces progress as a percent of the
        // SeekBar maximum (100 of 200 reads as "50%"). Expose the real
        // value range so it announces e.g. "150%" for volume.
        bar.setAccessibilityDelegate(new View.AccessibilityDelegate() {
            @Override
            public void onInitializeAccessibilityNodeInfo(View host,
                    AccessibilityNodeInfo info) {
                super.onInitializeAccessibilityNodeInfo(host, info);
                int v = bar.getProgress() + min;
                info.setRangeInfo(AccessibilityNodeInfo.RangeInfo.obtain(
                        AccessibilityNodeInfo.RangeInfo.RANGE_TYPE_PERCENT,
                        min, max, v));
                if (Build.VERSION.SDK_INT >= 30) {
                    info.setStateDescription(v + suffix);
                }
            }
        });
        bar.setMinHeight(dp(a, 56));
        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int v = progress + min;
                tv.setText(label + ": " + v + suffix);
                seekBar.setContentDescription(label + ": " + v + suffix);
                if (fromUser) listener.onValue(v);
            }

            @Override public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                int v = seekBar.getProgress() + min;
                tv.announceForAccessibility(label + ": " + v + suffix);
            }
        });
        parent.addView(bar);
    }

    static int dp(Activity a, int dp) {
        return (int) (dp * a.getResources().getDisplayMetrics().density + 0.5f);
    }
}
