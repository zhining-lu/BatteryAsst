package com.ifly.battery.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import com.ifly.battery.R;
import com.ifly.battery.bean.VoltPoint;
import com.ifly.battery.utils.LogUtils;
import com.ifly.battery.utils.ScreenUtils;
import java.text.SimpleDateFormat;
import java.util.List;

/* loaded from: classes.dex */
public class VoltCurve extends View {
    public static final float DEFAULT_MAX_SCALE = 3.0f;
    public static final float DEFAULT_MID_SCALE = 1.75f;
    public static final float DEFAULT_MIN_SCALE = 1.0f;
    public static final int DEFAULT_ZOOM_DURATION = 200;
    private int c;
    private VoltCurveListener curveListener;
    private int d;
    private int e;
    private int f;
    private float i;
    private float j;
    private float k;
    private float l;
    private long m;
    private float n;
    private float o;
    private int p;
    private Paint paint;
    private Paint paint1;
    private Paint paint2;
    private Path path;
    private int q;
    private boolean r;
    private SimpleDateFormat simpleDateFormat;
    private String[] times;
    private boolean v;
    private List<VoltPoint> voltPoints;
    private float w;
    private float x;
    private Paint y;
    private String z;

    public interface VoltCurveListener {
        void voltCurever();
    }

    public VoltCurve(Context context) {
        this(context, null);
    }

    public VoltCurve(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public VoltCurve(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        setDatas(context);
    }

    private void setDatas(Context context) {
        this.q = 6;
        this.p = 300;
        float dp2px = ScreenUtils.dp2px(context, 10.0f);
        this.p = 300;
        this.d = ScreenUtils.dp2px(context, 200.0f);
        this.e = ScreenUtils.dp2px(context, 300.0f);
        Paint paint = new Paint(1);
        this.paint1 = paint;
        paint.setColor(context.getResources().getColor(R.color.bt_line_color));
        this.paint1.setStyle(Paint.Style.STROKE);
        this.paint1.setStrokeWidth(5.0f);
        Paint paint2 = new Paint(1);
        this.paint = paint2;
        paint2.setTextAlign(Paint.Align.CENTER);
        this.paint.setTextSize(dp2px);
        this.paint.setColor(-1);
        Paint paint3 = new Paint(1);
        this.paint2 = paint3;
        paint3.setColor(context.getResources().getColor(R.color.bt_line_color));
        this.paint2.setStyle(Paint.Style.STROKE);
        this.paint2.setStrokeWidth(3.0f);
        Paint paint4 = new Paint(1);
        this.y = paint4;
        paint4.setColor(context.getResources().getColor(R.color.bt_line_color));
        this.y.setTextSize(ScreenUtils.dp2px(context, 12.0f));
        this.path = new Path();
        this.times = new String[this.q];
        this.m = System.currentTimeMillis();
        SimpleDateFormat simpleDateFormat = (SimpleDateFormat) SimpleDateFormat.getInstance();
        this.simpleDateFormat = simpleDateFormat;
        simpleDateFormat.applyPattern("HH:mm");
        int i = 0;
        while (true) {
            String[] strArr = this.times;
            if (i < strArr.length) {
                strArr[i] = this.simpleDateFormat.format(Long.valueOf(this.m + (60000 * i)));
                i++;
            } else {
                float textSize = this.paint.getTextSize();
                this.k = textSize;
                this.j = textSize;
                this.i = this.paint.measureText("18.0v");
                this.o = ScreenUtils.dp2px(context, 3.0f);
                return;
            }
        }
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        VoltCurveListener voltCurveListener;
        super.onMeasure(i, i2);
        this.c = setDatas(this.d, i2);
        int datas = setDatas(this.e, i);
        this.f = datas;
        float f = this.i;
        float f2 = this.o;
        this.l = ((datas - f) - f2) / (this.times.length - 1);
        this.n = ((datas - f) - f2) / this.p;
        if (datas == 0 || this.c == 0 || (voltCurveListener = this.curveListener) == null) {
            return;
        }
        voltCurveListener.voltCurever();
    }

    private int setDatas(int i, int i2) {
        int mode = View.MeasureSpec.getMode(i2);
        int size = View.MeasureSpec.getSize(i2);
        return mode == 1073741824 ? size : mode == Integer.MIN_VALUE ? Math.min(i, size) : i;
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        b(canvas);
        if (!this.path.isEmpty()) {
            canvas.drawPath(this.path, this.paint1);
        }
        if (this.r && this.v) {
            setDatas(canvas);
        }
    }

    /**
     * 绘制“选中点”的竖线与其电压文本（原 jadx 未能还原，按 smali + CFR 输出重写，逻辑等价）。
     */
    private void setDatas(Canvas canvas) {
        if (TextUtils.isEmpty(this.z)) {
            return;
        }
        float selectedX = this.w;
        float innerLeft = this.i;
        float innerOffset = this.o;

        // 选中点竖线：从水平轴画到绘图区顶部
        canvas.drawLine(selectedX + (innerLeft + innerOffset),
                innerOffset + this.j,
                selectedX + (innerLeft + innerOffset),
                this.c - this.k - innerOffset,
                this.paint2);

        // 电压文本：靠左、靠右、居中三种贴边处理
        this.y.setTextAlign(Paint.Align.CENTER);
        float half = this.y.measureText(this.z) / 2.0f;
        float textX;
        if (selectedX < half) {
            textX = innerLeft + innerOffset + half;
        } else if (this.f - innerLeft - innerOffset - selectedX < half) {
            textX = this.f - half;
        } else {
            textX = innerLeft + innerOffset + selectedX;
        }
        canvas.drawText(this.z, textX, this.j, this.y);
        this.y.setTextAlign(Paint.Align.LEFT);

        // 右侧当前值文本（形如 12.5v）
        String valueText = String.valueOf(this.x) + "v";
        float valueWidth = this.y.measureText(valueText);
        float valueX;
        if (this.f - innerLeft - innerOffset - selectedX - 20.0f < valueWidth) {
            valueX = innerLeft + innerOffset + selectedX - 20.0f - valueWidth;
        } else {
            valueX = innerLeft + innerOffset + selectedX + 20.0f;
        }
        float valueY = this.j + innerOffset + (this.c - this.j - this.k - innerOffset * 2.0f) / 2.0f;
        canvas.drawText(valueText, valueX, valueY, this.y);
    }

    private void b(Canvas canvas) {
        int i = 0;
        while (true) {
            String[] strArr = this.times;
            if (i >= strArr.length) {
                return;
            }
            if (i == 0) {
                canvas.drawText(strArr[i], this.i + this.o + (i * this.l) + (this.paint.measureText(strArr[i]) / 2.0f), this.c, this.paint);
            } else if (i == strArr.length - 1) {
                canvas.drawText(strArr[i], ((this.i + this.o) + (i * this.l)) - (this.paint.measureText(strArr[i]) / 2.0f), this.c, this.paint);
            } else {
                canvas.drawText(strArr[i], this.i + this.o + (i * this.l), this.c, this.paint);
            }
            i++;
        }
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        if (this.r) {
            float x = motionEvent.getX();
            int action = motionEvent.getAction();
            if (action != 0) {
                if (action == 2) {
                    setDatas(x);
                    LogUtils.e("VoltCurve", "onTouchEvent: " + x);
                }
            }
            return true;
        }
        return super.onTouchEvent(motionEvent);
    }

    private void setDatas(float f) {
        List<VoltPoint> list = this.voltPoints;
        if (list == null || list.size() <= 0) {
            return;
        }
        int i = 0;
        if (f > (this.voltPoints.get(0).index * this.n) - 10.0f) {
            List<VoltPoint> list2 = this.voltPoints;
            if (f < (list2.get(list2.size() - 1).index * this.n) + 10.0f) {
                this.v = true;
                int size = this.voltPoints.size() - 1;
                while (true) {
                    if (size <= i) {
                        break;
                    }
                    int i2 = (size + i) >>> 1;
                    if (f == this.voltPoints.get(i2).index * this.n) {
                        this.w = this.voltPoints.get(i2).index * this.n;
                        this.x = this.voltPoints.get(i2).voltage;
                        this.z = this.simpleDateFormat.format(Long.valueOf(this.voltPoints.get(i2).time));
                        break;
                    }
                    if (f < this.voltPoints.get(i2).index * this.n) {
                        size = i2 - 1;
                    } else if (f > this.voltPoints.get(i2).index * this.n) {
                        i = i2 + 1;
                    }
                    int i3 = size - i;
                    if (f - (this.voltPoints.get(i).index * this.n) > (this.voltPoints.get(size).index * this.n) - f) {
                        this.w = this.voltPoints.get(size).index * this.n;
                        this.x = this.voltPoints.get(size).voltage;
                        this.z = this.simpleDateFormat.format(Long.valueOf(this.voltPoints.get(size).time));
                    } else {
                        this.w = this.voltPoints.get(i).index * this.n;
                        this.x = this.voltPoints.get(i).voltage;
                        this.z = this.simpleDateFormat.format(Long.valueOf(this.voltPoints.get(i).time));
                    }
                }
                postInvalidate();
            }
        }
    }

    public long getStartTime() {
        return this.m;
    }

    public void setDatas(List<VoltPoint> list, long j, long j2) {
        this.voltPoints = list;
        if (list != null && j <= 0) {
            this.m = j;
            int size = list.size();
            for (int i = 0; i < size; i++) {
                VoltPoint voltPoint = list.get(i);
                voltPoint.index = ((int) (voltPoint.time - j)) / 1000;
            }
        }
        this.path.reset();
        if (list != null) {
            for (int i2 = 0; i2 < list.size(); i2++) {
                if (i2 == 0) {
                    this.path.moveTo(this.o + (list.get(i2).index * this.n) + this.i, b(list.get(i2).voltage));
                } else {
                    this.path.lineTo(this.o + (list.get(i2).index * this.n) + this.i, b(list.get(i2).voltage));
                }
            }
        }
        if (j > 0) {
            SimpleDateFormat simpleDateFormat = (SimpleDateFormat) SimpleDateFormat.getInstance();
            simpleDateFormat.applyPattern("HH:mm");
            int i3 = 0;
            while (true) {
                String[] strArr = this.times;
                if (i3 >= strArr.length) {
                    break;
                }
                strArr[i3] = simpleDateFormat.format(Long.valueOf((i3 * j2) + j));
                i3++;
            }
            this.m = j;
        }
        this.v = false;
        postInvalidate();
    }

    private float b(float f) {
        if (f < 9.0f) {
            return (this.c - this.k) - this.o;
        }
        if (f < 11.0f) {
            int i = this.c;
            float f2 = this.k;
            float f3 = this.o;
            return ((i - f2) - f3) - ((((((i - this.j) - f2) - (f3 * 2.0f)) / 4.0f) * (f - 9.0f)) / 2.0f);
        }
        if (f < 12.0f) {
            int i2 = this.c;
            float f4 = this.k;
            float f5 = this.o;
            return ((i2 - f4) - f5) - (((((i2 - this.j) - f4) - (f5 * 2.0f)) / 4.0f) * ((f - 11.0f) + 1.0f));
        }
        if (f < 13.0f) {
            int i3 = this.c;
            float f6 = this.k;
            float f7 = this.o;
            return ((i3 - f6) - f7) - (((((i3 - this.j) - f6) - (f7 * 2.0f)) / 4.0f) * ((f - 12.0f) + 2.0f));
        }
        if (f < 15.0f) {
            int i4 = this.c;
            float f8 = this.k;
            float f9 = this.o;
            return ((i4 - f8) - f9) - (((((i4 - this.j) - f8) - (f9 * 2.0f)) / 4.0f) * (((f - 13.0f) / 2.0f) + 3.0f));
        }
        return this.j + this.o;
    }

    public void setStartTime(long j) {
        this.m = j;
        int i = 0;
        while (true) {
            String[] strArr = this.times;
            if (i < strArr.length) {
                strArr[i] = this.simpleDateFormat.format(Long.valueOf(this.m + (60000 * i)));
                i++;
            } else {
                postInvalidate();
                return;
            }
        }
    }

    public void setLeftSpace(float f) {
        this.i = f;
        postInvalidate();
    }

    public void setPointCount(int i) {
        this.p = i;
        postInvalidate();
    }

    public void setAbscissaNum(int i) {
        this.q = i;
        if (i == 25) {
            this.r = true;
            this.times = new String[25];
            this.paint1.setColor(getContext().getResources().getColor(R.color.history_curve_color));
            for (int i2 = 0; i2 < i; i2++) {
                this.times[i2] = String.valueOf(i2);
            }
        }
        postInvalidate();
    }

    public void setVoltCurveListener(VoltCurveListener voltCurveListener) {
        this.curveListener = voltCurveListener;
    }
}
