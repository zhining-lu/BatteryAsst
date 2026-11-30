package com.ifly.battery.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import com.ifly.battery.R;
import com.ifly.battery.utils.ScreenUtils;

/* loaded from: classes.dex */
public class VoltChartBg extends View {
    public static final float DEFAULT_MAX_SCALE = 3.0f;
    public static final float DEFAULT_MID_SCALE = 1.75f;
    public static final float DEFAULT_MIN_SCALE = 1.0f;
    public static final int DEFAULT_ZOOM_DURATION = 200;
    private float a;
    private int b;
    private int c;
    private Canvas canvas2;
    private int d;
    private int e;
    private int f;
    private String[] g;
    private Paint h;
    private Paint i;
    private float j;
    private float k;
    private float l;

    public VoltChartBg(Context context) {
        this(context, null);
    }

    public VoltChartBg(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public VoltChartBg(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.g = new String[]{"9.0v", "11.0v", "12.0v", "13.0v", "15.0v"};
        a(context);
    }

    private void a(Context context) {
        this.f = 6;
        // 网格线：弱化的深色线；刻度文字：次级文字色（原来是纯白，太抢眼）
        int color = context.getResources().getColor(R.color.ui_chart_grid);
        float dp2px = ScreenUtils.dp2px(context, 10.0f);
        Paint paint = new Paint(1);
        this.i = paint;
        paint.setStyle(Paint.Style.STROKE);
        this.i.setColor(color);
        this.i.setStrokeWidth(1.0f);
        Paint paint2 = new Paint(1);
        this.h = paint2;
        paint2.setColor(context.getResources().getColor(R.color.ui_text_2));
        this.h.setTextAlign(Paint.Align.CENTER);
        this.h.setTextSize(dp2px);
        this.b = ScreenUtils.dp2px(context, 300.0f);
        this.c = ScreenUtils.dp2px(context, 200.0f);
        float textSize = this.h.getTextSize();
        this.k = textSize;
        this.j = textSize;
        this.l = getLeftTextMaxWidth();
        this.a = ScreenUtils.dp2px(context, 3.0f);
    }

    public float getLeftTextMaxWidth() {
        int i = 0;
        int i2 = 0;
        float f = 0.0f;
        while (true) {
            String[] strArr = this.g;
            if (i >= strArr.length) {
                return this.h.measureText(strArr[i2]);
            }
            if (strArr[i].length() > f) {
                f = this.g[i].length();
                i2 = i;
            }
            i++;
        }
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        super.onMeasure(i, i2);
        this.d = a(this.c, i2);
        this.e = a(this.b, i);
    }

    private int a(int i, int i2) {
        int mode = View.MeasureSpec.getMode(i2);
        int size = View.MeasureSpec.getSize(i2);
        return mode == 1073741824 ? size : mode == Integer.MIN_VALUE ? Math.min(i, size) : i;
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        a(canvas);
    }

    private void a(Canvas canvas) {
        int i = 0;
        int i2 = 0;
        while (true) {
            if (i2 >= this.f) {
                break;
            }
            float f = i2;
            int i3 = this.e;
            float f2 = this.l;
            float f3 = this.a;
            canvas.drawLine(((((i3 - f2) - f3) * f) / (this.f - 1)) + f2 + f3, this.j + f3, f2 + f3 + ((f * ((i3 - f2) - f3)) / (this.f - 1)), (this.d - this.k) - f3, this.i);
            i2++;
        }
        while (true) {
            if (i >= this.g.length) {
                return;
            }
            this.canvas2 = canvas;
            float f4 = this.a;
            float f5 = this.l + f4;
            float f6 = i;
            int i4 = this.d;
            float f7 = this.j;
            float f8 = this.k;
            canvas.drawLine(f5, (((((i4 - f7) - f8) - (f4 * 2.0f)) * f6) / (this.g.length - 1)) + f7 + f4, this.e, f7 + f4 + (((((i4 - f7) - f8) - (f4 * 2.0f)) * f6) / (this.g.length - 1)), this.i);
            String str = this.g[(this.g.length - 1) - i];
            float f9 = this.l / 2.0f;
            float f10 = this.j;
            float f11 = this.a;
            canvas.drawText(str, f9, f10 + f11 + ((f6 * (((this.d - f10) - this.k) - (f11 * 2.0f))) / (this.g.length - 1)), this.h);
            i++;
        }
    }

    public void setOrdinateValues(String[] strArr) {
        this.g = strArr;
        postInvalidate();
    }

    public void setAbscissaNem(int i) {
        this.f = i;
    }
}
