package com.ifly.battery.view;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Region;
import android.graphics.Shader;
import android.os.Handler;
import android.os.Message;
import android.util.AttributeSet;
import android.view.View;
import androidx.core.internal.view.SupportMenu;
import androidx.core.view.ViewCompat;
import com.ifly.battery.R;

/* loaded from: classes.dex */
public class StripeProgress extends View implements Handler.Callback {
    public static final float DEFAULT_MAX_SCALE = 3.0f;
    public static final float DEFAULT_MID_SCALE = 1.75f;
    public static final float DEFAULT_MIN_SCALE = 1.0f;
    public static final int DEFAULT_ZOOM_DURATION = 200;
    private int A;
    private int B;
    private int C;
    private float D;
    private int E;
    private int F;
    private String G;
    private int H;
    private int I;
    private int J;
    private int K;
    private Type L;
    private float M;
    private int N;
    private Handler O;
    private Paint a;
    private Paint b;
    private Paint c;
    private Paint d;
    private Paint e;
    private Paint f;
    private Paint g;
    private int h;
    private int i;
    private int j;
    private int k;
    private int l;
    private int m;
    private int n;
    private int o;
    private int[] p;
    private int[] q;
    private int[] r;
    private int[] s;
    private int t;
    private int u;
    private int v;
    private String w;
    private float x;
    private float y;
    private int z;

    public enum Type {
        NORMAL,
        WARNING,
        SERIOUS
    }

    public StripeProgress(Context context) {
        super(context);
        this.N = this.K;
        this.O = new Handler(this);
        init(null);
    }

    public StripeProgress(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.N = this.K;
        this.O = new Handler(this);
        init(attributeSet);
    }

    public StripeProgress(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.N = this.K;
        this.O = new Handler(this);
        init(attributeSet);
    }

    private void init(AttributeSet attributeSet) {
        setLayerType(1, null);
        this.h = b(12.0f);
        this.l = b(1.0f);
        this.m = ViewCompat.MEASURED_STATE_MASK;
        this.n = -37632;
        this.o = -65505;
        this.i = b(22.0f);
        this.j = -14345448;
        this.k = -11974584;
        this.p = new int[]{-12996278, -9319361, 872415231, -12983734};
        this.q = new int[]{-1285376, -282565, 872415231, -552162};
        this.r = new int[]{SupportMenu.CATEGORY_MASK, SupportMenu.CATEGORY_MASK, 872415231, -1487807};
        this.s = new int[]{b(12.0f), b(8.0f)};
        int a = a(12.0f);
        this.t = -7340186;
        this.u = -37888;
        this.v = -46775;
        this.w = "%.2fv";
        this.z = b(12.0f);
        this.A = -7340186;
        this.B = -37888;
        this.C = -46775;
        this.L = Type.NORMAL;
        this.E = b(16.0f);
        this.F = -1;
        this.G = "xxxxx";
        this.H = a(12.0f);
        this.I = 60;
        this.J = 80;
        if (attributeSet != null) {
            TypedArray obtainStyledAttributes = getContext().obtainStyledAttributes(attributeSet, R.styleable.StripeProgress);
            a(obtainStyledAttributes.getInteger(7, 0), false);
            a(obtainStyledAttributes.getFloat(28, this.x), false);
            setLevel(obtainStyledAttributes.getInt(27, 0));
            b(obtainStyledAttributes.getDimensionPixelSize(1, this.h), false);
            c(obtainStyledAttributes.getDimensionPixelSize(14, this.l), false);
            t(obtainStyledAttributes.getColor(11, this.m), false);
            s(obtainStyledAttributes.getColor(13, this.n), false);
            r(obtainStyledAttributes.getColor(12, this.o), false);
            q(obtainStyledAttributes.getDimensionPixelSize(8, this.i), false);
            p(obtainStyledAttributes.getColor(10, this.j), false);
            o(obtainStyledAttributes.getColor(9, this.k), false);
            d(new int[]{obtainStyledAttributes.getColor(15, this.p[0]), obtainStyledAttributes.getColor(16, this.p[1]), obtainStyledAttributes.getColor(17, this.p[2]), obtainStyledAttributes.getColor(18, this.p[3])}, false);
            c(new int[]{obtainStyledAttributes.getColor(23, this.q[0]), obtainStyledAttributes.getColor(24, this.q[1]), obtainStyledAttributes.getColor(25, this.q[2]), obtainStyledAttributes.getColor(26, this.q[3])}, false);
            b(new int[]{obtainStyledAttributes.getColor(19, this.r[0]), obtainStyledAttributes.getColor(20, this.r[1]), obtainStyledAttributes.getColor(21, this.r[2]), obtainStyledAttributes.getColor(22, this.r[3])}, false);
            a(new int[]{obtainStyledAttributes.getDimensionPixelSize(0, this.s[0]), obtainStyledAttributes.getDimensionPixelSize(1, this.s[1])}, false);
            a = obtainStyledAttributes.getDimensionPixelSize(37, a);
            n(obtainStyledAttributes.getColor(35, this.t), false);
            m(obtainStyledAttributes.getColor(38, this.u), false);
            u(obtainStyledAttributes.getColor(36, this.v), false);
            a(obtainStyledAttributes.getString(39), false);
            l(obtainStyledAttributes.getDimensionPixelSize(6, this.z), false);
            k(obtainStyledAttributes.getColor(3, this.A), false);
            j(obtainStyledAttributes.getColor(5, this.B), false);
            i(obtainStyledAttributes.getColor(4, this.C), false);
            h(obtainStyledAttributes.getDimensionPixelSize(31, this.E), false);
            g(obtainStyledAttributes.getColor(29, this.F), false);
            b(obtainStyledAttributes.getString(33), false);
            f(obtainStyledAttributes.getDimensionPixelSize(34, this.H), false);
            e(obtainStyledAttributes.getInteger(32, this.I), false);
            d(obtainStyledAttributes.getInteger(30, this.J), false);
            obtainStyledAttributes.recycle();
        }
        Paint paint = new Paint();
        this.a = paint;
        paint.setAntiAlias(true);
        this.a.setStyle(Paint.Style.FILL);
        Paint paint2 = new Paint();
        this.b = paint2;
        paint2.setAntiAlias(true);
        this.b.setStyle(Paint.Style.STROKE);
        Paint paint3 = new Paint();
        this.f = paint3;
        paint3.setAntiAlias(true);
        this.f.setStyle(Paint.Style.FILL);
        Paint paint4 = new Paint();
        this.g = paint4;
        paint4.setAntiAlias(true);
        this.g.setStyle(Paint.Style.FILL);
        Paint paint5 = new Paint();
        this.d = paint5;
        paint5.setAntiAlias(true);
        this.d.setTextSize(a);
        Paint paint6 = new Paint();
        this.c = paint6;
        paint6.setAntiAlias(true);
        Paint paint7 = new Paint();
        this.e = paint7;
        paint7.setAntiAlias(true);
        this.e.setColor(this.F);
        this.e.setTextSize(this.H);
        this.e.setStrokeWidth(2.0f);
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        super.onMeasure(i, i2);
        int size = View.MeasureSpec.getSize(i);
        int mode = View.MeasureSpec.getMode(i2);
        float size2 = View.MeasureSpec.getSize(i2);
        this.M = b(3.0f);
        this.y = this.d.measureText("M");
        this.D = ((float) Math.sin(1.0471975511965976d)) * this.z;
        if (mode == Integer.MIN_VALUE || mode == 0) {
            float paddingTop = getPaddingTop() + getPaddingBottom() + this.y;
            float f = this.M;
            setMeasuredDimension(size, (int) (paddingTop + f + this.D + f + this.i + this.E));
        } else if (i2 == 1073741824) {
            float paddingTop2 = ((size2 - getPaddingTop()) - getPaddingBottom()) - this.y;
            float f2 = this.M;
            this.i = (int) ((((paddingTop2 - f2) - this.D) - f2) - this.E);
        }
    }

    @Override // android.view.View
    protected void onSizeChanged(int i, int i2, int i3, int i4) {
        super.onSizeChanged(i, i2, i3, i4);
        this.a.setShader(a(this.j, this.k));
    }

    private void a() {
        this.O.removeMessages(1);
        int i = this.N;
        int i2 = this.K;
        if (i < i2) {
            int i3 = i + 3;
            this.N = i3;
            if (i3 > i2) {
                this.N = i2;
            }
            this.O.sendEmptyMessageDelayed(1, 25L);
            return;
        }
        invalidate();
    }

    @Override // android.os.Handler.Callback
    public boolean handleMessage(Message message) {
        if (message.what != 1) {
            return false;
        }
        a();
        invalidate();
        return false;
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        b(canvas);
        c(canvas);
        a(canvas);
        d(canvas);
        e(canvas);
    }

    private void a(Canvas canvas) {
        canvas.drawPath(getBackgroundPath(), this.a);
    }

    private void b(Canvas canvas) {
        String str;
        this.d.setColor(getTextColors());
        try {
            str = String.format(this.w, Float.valueOf(this.x));
        } catch (Exception unused) {
            str = this.w;
        }
        float measureText = this.d.measureText(str);
        float paddingStart = ((getPaddingStart() + (this.z / 2.0f)) + ((((getWidth() - getPaddingStart()) - getPaddingEnd()) - this.z) * (this.N / 100.0f))) - (measureText / 2.0f);
        float paddingTop = getPaddingTop() + this.y;
        if (paddingStart < 0.0f) {
            paddingStart = 0.0f;
        }
        if (paddingStart + measureText > getWidth()) {
            paddingStart = getWidth() - measureText;
        }
        canvas.drawText(str, paddingStart, paddingTop, this.d);
    }

    private void c(Canvas canvas) {
        this.c.setColor(getCursorColor());
        float paddingStart = getPaddingStart() + (this.z / 2.0f) + ((((getWidth() - getPaddingStart()) - getPaddingEnd()) - this.z) * (this.N / 100.0f));
        float paddingTop = getPaddingTop() + this.y + this.D + this.M;
        Path path = new Path();
        path.moveTo(paddingStart, paddingTop);
        float f = paddingStart - (this.z / 2.0f);
        float f2 = paddingTop - this.D;
        path.lineTo(f, f2);
        path.lineTo(f + this.z, f2);
        path.close();
        canvas.drawPath(path, this.c);
    }

    private void d(Canvas canvas) {
        if (this.N > 100) {
            this.N = 100;
        }
        int i = 0;
        if (this.N < 0) {
            this.N = 0;
        }
        if (this.N > 0) {
            int[] progressColors = getProgressColors();
            Path path = new Path();
            float paddingStart = getPaddingStart() + (this.z / 2);
            float paddingTop = (this.M * 2.0f) + getPaddingTop() + this.y + this.D;
            RectF rectF = new RectF(paddingStart, paddingTop, ((((getWidth() - getPaddingStart()) - getPaddingEnd()) - this.z) * (this.N / 100.0f)) + paddingStart, (getHeight() - getPaddingBottom()) - this.E);
            int i2 = this.h;
            path.addRoundRect(rectF, i2, i2, Path.Direction.CCW);
            canvas.save();
            canvas.clipPath(getBackgroundPath(), Region.Op.INTERSECT);
            this.f.setShader(a(progressColors[0], progressColors[1]));
            canvas.drawPath(path, this.f);
            canvas.clipPath(path, Region.Op.INTERSECT);
            int i3 = this.i;
            int paddingStart2 = (getPaddingStart() + i3) * (-1);
            int i4 = (int) paddingTop;
            int height = getHeight() - getPaddingBottom();
            Path path2 = new Path();
            this.g.setShader(a(progressColors[0], progressColors[1]));
            while (paddingStart2 <= getWidth() - getPaddingEnd()) {
                int i5 = i % 2;
                if (i5 == 1) {
                    path2.reset();
                    path2.set(a(paddingStart2, i4, height, this.s[i5], i3));
                    canvas.drawPath(path2, this.g);
                }
                paddingStart2 += this.s[i5];
                i++;
            }
            canvas.restore();
        }
    }

    private void e(Canvas canvas) {
        if (this.E > 0) {
            float measureText = this.e.measureText("M");
            float width = ((getWidth() - getPaddingStart()) - getPaddingEnd()) - this.z;
            float paddingStart = getPaddingStart() + (this.z / 2.0f);
            float f = ((this.I / 100.0f) * width) + paddingStart;
            int height = getHeight() - getPaddingBottom();
            int i = this.E;
            float f2 = height - i;
            float f3 = f2 + (i / 4.0f);
            canvas.drawLine(f, f2, f, f3, this.e);
            float f4 = paddingStart + ((this.J / 100.0f) * width);
            canvas.drawLine(f4, f2, f4, f3, this.e);
            String str = this.G;
            canvas.drawText(str, (((f4 - f) / 2.0f) + f) - (this.e.measureText(str) / 2.0f), (this.E / 2.0f) + f2 + (measureText / 2.0f), this.e);
        }
    }

    private Path getBackgroundPath() {
        Path path = new Path();
        RectF rectF = new RectF(getPaddingStart() + (this.z / 2), getPaddingTop() + this.y + this.D + (this.M * 2.0f), (getWidth() - getPaddingEnd()) - (this.z / 2), (getHeight() - getPaddingBottom()) - this.E);
        int i = this.h;
        path.addRoundRect(rectF, i, i, Path.Direction.CCW);
        return path;
    }

    private Path a(int i, int i2, int i3, int i4, int i5) {
        Path path = new Path();
        float f = i3;
        path.moveTo(i, f);
        int i6 = i + i4;
        path.lineTo(i6, f);
        float f2 = i2;
        int i7 = i6 + ((int) (i5 * Math.atan(0.6632251157578452d)));
        path.lineTo(i7, f2);
        path.lineTo(i7 - i4, f2);
        return path;
    }

    /* renamed from: com.ifly.battery.view.StripeProgress$1, reason: invalid class name */
    static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$ifly$battery$view$StripeProgress$Type;

        static {
            int[] iArr = new int[Type.values().length];
            $SwitchMap$com$ifly$battery$view$StripeProgress$Type = iArr;
            try {
                iArr[Type.SERIOUS.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$ifly$battery$view$StripeProgress$Type[Type.WARNING.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$ifly$battery$view$StripeProgress$Type[Type.NORMAL.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
        }
    }

    private int[] getProgressColors() {
        int i = AnonymousClass1.$SwitchMap$com$ifly$battery$view$StripeProgress$Type[this.L.ordinal()];
        if (i == 1) {
            return this.r;
        }
        if (i == 2) {
            return this.q;
        }
        if (i == 3) {
            return this.p;
        }
        return this.p;
    }

    private int getProgressBorderColor() {
        int i = AnonymousClass1.$SwitchMap$com$ifly$battery$view$StripeProgress$Type[this.L.ordinal()];
        if (i == 1) {
            return this.o;
        }
        if (i == 2) {
            return this.n;
        }
        if (i == 3) {
            return this.m;
        }
        return this.m;
    }

    private int getTextColors() {
        int i = AnonymousClass1.$SwitchMap$com$ifly$battery$view$StripeProgress$Type[this.L.ordinal()];
        if (i == 1) {
            return this.v;
        }
        if (i == 2) {
            return this.u;
        }
        if (i == 3) {
            return this.t;
        }
        return this.t;
    }

    private int getCursorColor() {
        int i = AnonymousClass1.$SwitchMap$com$ifly$battery$view$StripeProgress$Type[this.L.ordinal()];
        if (i == 1) {
            return this.C;
        }
        if (i == 2) {
            return this.B;
        }
        if (i == 3) {
            return this.A;
        }
        return this.A;
    }

    private Shader a(int i, int i2) {
        float paddingStart = (this.z / 2.0f) + getPaddingStart();
        float paddingTop = (this.M * 2.0f) + getPaddingTop() + this.y + this.D;
        return new LinearGradient(paddingStart, paddingTop, paddingStart, paddingTop + this.i, i, i2, Shader.TileMode.REPEAT);
    }

    private int a(float f) {
        return (int) ((getResources().getDisplayMetrics().scaledDensity * f) + 0.5f);
    }

    private int b(float f) {
        return (int) ((getResources().getDisplayMetrics().density * f) + 0.5f);
    }

    public void a(String str, boolean z) {
        if (str == null) {
            str = this.w;
        }
        this.w = str;
        if (z) {
            invalidate();
        }
    }

    public void setUnitStrFormat(String str) {
        a(str, true);
    }

    public void a(int i, float f, Type type, boolean z) {
        if (i > 100) {
            i = 100;
        } else if (i < 0) {
            i = 0;
        }
        this.K = i;
        this.x = f;
        this.L = type;
        if (z) {
            this.N = 0;
            a();
        } else {
            this.N = i;
            invalidate();
        }
    }

    public void setProgress(int i) {
        a(i, true);
    }

    public void a(int i, boolean z) {
        if (i > 100) {
            i = 100;
        } else if (i < 0) {
            i = 0;
        }
        this.K = i;
        this.N = i;
        if (z) {
            invalidate();
        }
    }

    public void setShowValue(float f) {
        a(f, true);
    }

    public void a(float f, boolean z) {
        this.x = f;
        if (z) {
            invalidate();
        }
    }

    private void setLevel(int i) {
        if (i == 1) {
            this.L = Type.WARNING;
        } else if (i == 2) {
            this.L = Type.SERIOUS;
        } else {
            this.L = Type.NORMAL;
        }
    }

    public void setLevel(Type type) {
        this.L = type;
    }

    public void b(int i, boolean z) {
        this.h = i;
        if (z) {
            invalidate();
        }
    }

    public void setCornerRadius(int i) {
        b(i, true);
    }

    public void c(int i, boolean z) {
        this.l = i;
        if (z) {
            invalidate();
        }
    }

    public void setProgressBorderWidth(int i) {
        c(i, true);
    }

    public int getDrawProgress() {
        return this.K;
    }

    public void d(int i, boolean z) {
        this.J = i;
        if (z) {
            invalidate();
        }
    }

    public void setStandardAreaEnd(int i) {
        d(i, true);
    }

    public void e(int i, boolean z) {
        this.I = i;
        if (z) {
            invalidate();
        }
    }

    public void setStandardAreaStart(int i) {
        e(i, true);
    }

    public void f(int i, boolean z) {
        this.H = i;
        if (z) {
            invalidate();
        }
    }

    public void setStandardAreaTextSize(int i) {
        f(i, true);
    }

    public void b(String str, boolean z) {
        if (str == null) {
            str = this.G;
        }
        this.G = str;
        if (z) {
            invalidate();
        }
    }

    public void setStandardAreaText(String str) {
        b(str, true);
    }

    public void g(int i, boolean z) {
        this.F = i;
        if (z) {
            invalidate();
        }
    }

    public void setStandardAreaColor(int i) {
        g(i, true);
    }

    public void h(int i, boolean z) {
        this.E = i;
        if (z) {
            invalidate();
        }
    }

    public void setStandardAreaHeight(int i) {
        h(i, true);
    }

    public void i(int i, boolean z) {
        this.C = i;
        if (z) {
            invalidate();
        }
    }

    public void setCursorSeriousColor(int i) {
        i(i, true);
    }

    public void j(int i, boolean z) {
        this.B = i;
        if (z) {
            invalidate();
        }
    }

    public void setCursorWarningColor(int i) {
        j(i, true);
    }

    public void k(int i, boolean z) {
        this.A = i;
        if (z) {
            invalidate();
        }
    }

    public void setCursorNormalColor(int i) {
        k(i, true);
    }

    public void l(int i, boolean z) {
        this.z = i;
        if (z) {
            invalidate();
        }
    }

    public void setCursorWidth(int i) {
        l(i, true);
    }

    public void m(int i, boolean z) {
        this.u = i;
        if (z) {
            invalidate();
        }
    }

    public void setTextWarningColor(int i) {
        m(i, true);
    }

    public void n(int i, boolean z) {
        this.t = i;
        if (z) {
            invalidate();
        }
    }

    public void setTextNormalColor(int i) {
        n(i, true);
    }

    public void a(int[] iArr, boolean z) {
        this.s = iArr;
        if (z) {
            invalidate();
        }
    }

    public void setColorDivOffset(int[] iArr) {
        if (iArr == null || iArr.length != 2) {
            return;
        }
        a(iArr, true);
    }

    public void b(int[] iArr, boolean z) {
        if (iArr == null || iArr.length != 4) {
            return;
        }
        this.r = iArr;
        if (z) {
            invalidate();
        }
    }

    public void setProgressSeriousColors(int[] iArr) {
        b(iArr, true);
    }

    public void c(int[] iArr, boolean z) {
        if (iArr == null || iArr.length != 4) {
            return;
        }
        this.q = iArr;
        if (z) {
            invalidate();
        }
    }

    public void setProgressWarningColors(int[] iArr) {
        c(iArr, true);
    }

    public void d(int[] iArr, boolean z) {
        if (iArr == null || iArr.length != 4) {
            return;
        }
        this.p = iArr;
        if (z) {
            invalidate();
        }
    }

    public void setProgressNormalColors(int[] iArr) {
        d(iArr, true);
    }

    public void o(int i, boolean z) {
        this.k = i;
        if (z) {
            invalidate();
        }
    }

    public void setProgressBgColorDown(int i) {
        o(i, true);
    }

    public void p(int i, boolean z) {
        this.j = i;
        if (z) {
            invalidate();
        }
    }

    public void setProgressBgColorUp(int i) {
        p(i, true);
    }

    public void q(int i, boolean z) {
        this.i = i;
        if (z) {
            invalidate();
        }
    }

    public void setProgressBarHeight(int i) {
        q(i, true);
    }

    public void r(int i, boolean z) {
        this.o = i;
        if (z) {
            invalidate();
        }
    }

    public void setProgressBorderSeriousColor(int i) {
        r(i, true);
    }

    public void s(int i, boolean z) {
        this.n = i;
        if (z) {
            invalidate();
        }
    }

    public void setProgressBorderWarningColor(int i) {
        s(i, true);
    }

    public void t(int i, boolean z) {
        this.m = i;
        if (z) {
            invalidate();
        }
    }

    public void setProgressBorderNormalColor(int i) {
        t(i, true);
    }

    public void u(int i, boolean z) {
        this.v = i;
        if (z) {
            invalidate();
        }
    }

    public void setTextSeriousColor(int i) {
        u(i, true);
    }
}
