package com.ifly.battery.view;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PointF;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import com.ifly.battery.R;
import com.ifly.battery.utils.ScreenUtils;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class BMChart extends View {
    public static final float DEFAULT_MAX_SCALE = 3.0f;
    public static final float DEFAULT_MID_SCALE = 1.75f;
    public static final float DEFAULT_MIN_SCALE = 1.0f;
    public static final int DEFAULT_ZOOM_DURATION = 200;
    private float a;
    private float b;
    private Context c;
    private Paint d;
    private Paint e;
    private Paint f;
    private List<PointF> g;
    private Path h;
    private Path i;
    private Paint j;
    private String[] k;
    private String[] l;
    private int m;
    private int n;
    private float o;
    private float p;
    private float q;
    private float r;
    private float s;
    private float t;
    private float u;
    private float v;
    private RectF w;

    public BMChart(Context context) {
        this(context, null);
    }

    public BMChart(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public BMChart(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.g = new ArrayList();
        this.h = new Path();
        this.i = new Path();
        TypedArray obtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.BMChart);
        this.m = Color.parseColor("#66AFAFB0");
        this.n = Color.parseColor("#556A73");
        this.o = 1.0f;
        this.p = 2.0f;
        this.q = ScreenUtils.dp2px(context, 10.0f);
        obtainStyledAttributes.recycle();
        a(context);
    }

    private void a(Context context) {
        this.c = context;
        this.k = new String[]{"0s", "1s", "2s", "3s", "4s", "5s", "6s"};
        this.l = new String[]{"0.0v", "3.0v", "6.0v", "9.0v", "12.0v", "15.0v", "16.0v"};
        Paint paint = new Paint(1);
        this.d = paint;
        paint.setStyle(Paint.Style.STROKE);
        this.d.setColor(this.m);
        this.d.setStrokeWidth(this.o);
        Paint paint2 = new Paint(1);
        this.e = paint2;
        paint2.setTextAlign(Paint.Align.CENTER);
        this.e.setTextSize(this.q);
        this.e.setColor(this.n);
        Paint paint3 = new Paint(1);
        this.j = paint3;
        paint3.setStyle(Paint.Style.STROKE);
        this.j.setStrokeWidth(this.p);
        this.j.setColor(context.getResources().getColor(R.color.bt_line_color));
        this.f = new Paint(1);
        this.r = getLeftSpace();
        float textSize = this.e.getTextSize();
        this.t = textSize;
        this.s = textSize;
        float dp2px = ScreenUtils.dp2px(context, 5.0f);
        this.v = dp2px;
        this.u = dp2px;
    }

    private void a(int[] iArr) {
        if (iArr != null && iArr.length > 1) {
            float[] fArr = new float[iArr.length];
            float length = 1.0f / iArr.length;
            float f = 0.0f;
            if (iArr.length > 2) {
                for (int i = 0; i < iArr.length; i++) {
                    if (i == iArr.length - 1) {
                        fArr[i] = 1.0f;
                    } else {
                        fArr[i] = f;
                    }
                    f += length;
                }
            } else {
                fArr[0] = 0.0f;
                fArr[1] = 1.0f;
            }
            this.f.setShader(new LinearGradient(this.w.left, this.w.bottom, this.w.left, this.w.top, iArr, fArr, Shader.TileMode.CLAMP));
            return;
        }
        if (this.f.getShader() != null) {
            this.f.setShader(null);
        }
    }

    public void setLineData(List<PointF> list) {
        this.g.addAll(list);
        postInvalidate();
    }

    public int getLineCount() {
        return this.g.size();
    }

    private float getLeftSpace() {
        String[] strArr = this.k;
        if (strArr == null || strArr.length == 0) {
            return 0.0f;
        }
        int i = 0;
        int i2 = 0;
        float f = 0.0f;
        while (true) {
            String[] strArr2 = this.l;
            if (i >= strArr2.length) {
                return this.e.measureText(strArr2[i2]);
            }
            if (strArr2[i].length() > f) {
                f = this.l[i].length();
                i2 = i;
            }
            i++;
        }
    }

    @Override // android.view.View
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        super.onSizeChanged(i, i2, i3, i4);
        this.a = (i2 - getPaddingTop()) - getPaddingBottom();
        this.b = (i - getPaddingLeft()) - getPaddingRight();
        this.w = new RectF(this.r + this.u + getPaddingLeft(), this.s + getPaddingTop(), getPaddingLeft() + this.b, ((this.a - this.v) - this.t) + getPaddingTop());
        a(new int[]{this.c.getResources().getColor(R.color.bt_curve_bg1), this.c.getResources().getColor(R.color.bt_curve_bg2), this.c.getResources().getColor(R.color.bt_curve_bg3), this.c.getResources().getColor(R.color.bt_curve_bg4), this.c.getResources().getColor(R.color.bt_curve_bg5), this.c.getResources().getColor(R.color.bt_curve_bg6)});
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        c(canvas);
        b(canvas);
        a(canvas);
    }

    private void a(Canvas canvas) {
        this.h.reset();
        a(this.h);
        canvas.drawPath(this.h, this.j);
    }

    private void a(Path path) {
        path.reset();
        int i = 0;
        while (i < this.g.size() - 1) {
            PointF pointF = this.g.get(i);
            i++;
            PointF pointF2 = this.g.get(i);
            if (path.isEmpty()) {
                path.moveTo(b(pointF.x), a(pointF.y));
            }
            float f = (pointF.x + pointF2.x) / 2.0f;
            path.cubicTo(b(f), a(pointF.y), b(f), a(pointF2.y), b(pointF2.x), a(pointF2.y));
        }
    }

    private float a(float f) {
        float f2 = this.a;
        float f3 = this.s;
        float f4 = this.t;
        float f5 = this.v;
        return f <= 0.0f ? (f2 - f5) - f4 : f <= 18.0f ? ((f2 - f5) - f4) - (((((f2 - f3) - f4) - f5) / (this.l.length - 1)) * (f / 3.0f)) : f3;
    }

    private float b(float f) {
        float f2 = this.b;
        float f3 = this.r;
        float f4 = this.u;
        return f <= 0.0f ? f4 + f3 : f > 6.0f ? f2 : ((((f2 - f3) - f4) / (this.k.length - 1)) * f) + f3 + f4;
    }

    private void b(Canvas canvas) {
        float length = (((this.a - this.s) - this.t) - this.v) / (this.l.length - 1);
        int i = 0;
        while (true) {
            String[] strArr = this.l;
            if (i >= strArr.length) {
                return;
            }
            if (i == 0) {
                canvas.drawText(strArr[i], this.r / 2.0f, ((this.a - this.t) - this.v) - (i * length), this.e);
            } else {
                canvas.drawText(strArr[i], this.r / 2.0f, ((this.a - (this.t / 2.0f)) - this.v) - (i * length), this.e);
            }
            float f = this.r + this.u;
            float f2 = this.a;
            float f3 = this.t;
            float f4 = this.v;
            float f5 = i * length;
            canvas.drawLine(f, ((f2 - f3) - f4) - f5, this.b, ((f2 - f3) - f4) - f5, this.d);
            i++;
        }
    }

    private void c(Canvas canvas) {
        float length = ((this.b - this.r) - this.u) / (this.k.length - 1);
        int i = 0;
        while (true) {
            String[] strArr = this.k;
            if (i >= strArr.length) {
                return;
            }
            if (i == 0) {
                canvas.drawText(strArr[i], this.u + this.r + (i * length) + (this.e.measureText(strArr[i]) / 2.0f), this.a, this.e);
            } else if (i == strArr.length - 1) {
                canvas.drawText(strArr[i], ((this.u + this.r) + (i * length)) - (this.e.measureText(strArr[i]) / 2.0f), this.a, this.e);
            } else {
                canvas.drawText(strArr[i], this.u + this.r + (i * length), this.a, this.e);
            }
            float f = i * length;
            float f2 = this.u;
            float f3 = this.r;
            canvas.drawLine(f + f2 + f3, this.s, f + f2 + f3, (this.a - this.t) - this.v, this.d);
            i++;
        }
    }

    public void a() {
        this.g.clear();
    }
}
