package com.mostafa.multitouch;

import android.app.Activity;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import java.util.Locale;

public class MainActivity extends Activity {
    final boolean ar = Locale.getDefault().getLanguage().equals("ar");

    String t(String en, String a) { return ar ? a : en; }

    class Pad extends View {
        static final int MAXP = 20;
        static final int TRAIL = 40;
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        final float[][] tx = new float[MAXP][TRAIL];
        final float[][] ty = new float[MAXP][TRAIL];
        final int[] tn = new int[MAXP];
        final boolean[] down = new boolean[MAXP];
        final float[] cx = new float[MAXP];
        final float[] cy = new float[MAXP];
        int maxSeen = 0;
        final int[] cols = {0xFFE53935, 0xFF1E88E5, 0xFF43A047, 0xFFFB8C00, 0xFF8E24AA, 0xFF00ACC1, 0xFFFDD835, 0xFF6D4C41, 0xFFEC407A, 0xFF546E7A};

        Pad(Context c) { super(c); setBackgroundColor(Color.parseColor("#101418")); }

        @Override
        public boolean onTouchEvent(MotionEvent e) {
            int act = e.getActionMasked();
            if (act == MotionEvent.ACTION_DOWN || act == MotionEvent.ACTION_POINTER_DOWN) {
                int i = e.getActionIndex();
                int id = e.getPointerId(i);
                if (id < MAXP) { down[id] = true; tn[id] = 0; cx[id] = e.getX(i); cy[id] = e.getY(i); add(id, cx[id], cy[id]); }
            } else if (act == MotionEvent.ACTION_UP || act == MotionEvent.ACTION_POINTER_UP) {
                int id = e.getPointerId(e.getActionIndex());
                if (id < MAXP) down[id] = false;
            } else if (act == MotionEvent.ACTION_CANCEL) {
                for (int k = 0; k < MAXP; k++) down[k] = false;
            } else if (act == MotionEvent.ACTION_MOVE) {
                for (int i = 0; i < e.getPointerCount(); i++) {
                    int id = e.getPointerId(i);
                    if (id < MAXP && down[id]) { cx[id] = e.getX(i); cy[id] = e.getY(i); add(id, cx[id], cy[id]); }
                }
            }
            int n = 0;
            for (int k = 0; k < MAXP; k++) if (down[k]) n++;
            if (n > maxSeen) maxSeen = n;
            invalidate();
            return true;
        }

        void add(int id, float x, float y) {
            if (tn[id] == TRAIL) {
                System.arraycopy(tx[id], 1, tx[id], 0, TRAIL - 1);
                System.arraycopy(ty[id], 1, ty[id], 0, TRAIL - 1);
                tn[id]--;
            }
            tx[id][tn[id]] = x;
            ty[id][tn[id]] = y;
            tn[id]++;
        }

        @Override
        protected void onDraw(Canvas c) {
            float d = getResources().getDisplayMetrics().density;
            int n = 0;
            for (int k = 0; k < MAXP; k++) if (down[k]) n++;
            p.setColor(Color.WHITE);
            p.setTextSize(20 * d);
            p.setStyle(Paint.Style.FILL);
            c.drawText(t("Touches: ", "اللمسات: ") + n + "   " + t("Max: ", "الأقصى: ") + maxSeen, 16 * d, 36 * d, p);
            p.setTextSize(14 * d);
            p.setColor(0xFFAAAAAA);
            if (maxSeen == 0) c.drawText(t("Touch the screen with several fingers", "المس الشاشة بكذا صباع"), 16 * d, 62 * d, p);
            for (int k = 0; k < MAXP; k++) {
                if (tn[k] == 0) continue;
                int col = cols[k % cols.length];
                p.setColor(col);
                p.setStyle(Paint.Style.FILL);
                for (int j = 0; j < tn[k]; j++) c.drawCircle(tx[k][j], ty[k][j], (down[k] ? 4 : 2) * d, p);
                if (down[k]) {
                    p.setStyle(Paint.Style.STROKE);
                    p.setStrokeWidth(4 * d);
                    c.drawCircle(cx[k], cy[k], 44 * d, p);
                    p.setStyle(Paint.Style.FILL);
                    p.setTextSize(16 * d);
                    p.setColor(Color.WHITE);
                    c.drawText("#" + (k + 1) + "  " + (int) cx[k] + "," + (int) cy[k], cx[k] - 40 * d, cy[k] - 56 * d, p);
                }
            }
        }
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle(t("Multi-touch Tester", "اختبار اللمس المتعدد"));
        setContentView(new Pad(this));
    }
}
