package com.ifly.battery.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Shader;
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
    /** 曲线下方的渐隐填充区域 */
    private final Path fillPath = new Path();
    private final Paint fillPaint = new Paint(1);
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
    /**
     * 时间轴总窗口长度（毫秒），与 times 刻度一起决定"一个点槽代表多少时间"。
     * 默认 5 分钟（6 个刻度 × 60s），与 setStartTime / setDatas 的刻度重建同步更新。
     */
    private long windowMs = 300000L;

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
        paint.setColor(context.getResources().getColor(R.color.ui_chart_curve));
        this.paint1.setStyle(Paint.Style.STROKE);
        this.paint1.setStrokeWidth(ScreenUtils.dp2px(context, 2.0f));
        this.paint1.setStrokeJoin(Paint.Join.ROUND);
        this.paint1.setStrokeCap(Paint.Cap.ROUND);
        Paint paint2 = new Paint(1);
        this.paint = paint2;
        paint2.setTextAlign(Paint.Align.CENTER);
        this.paint.setTextSize(dp2px);
        // 刻度文字用次级色，不抢曲线的视觉重心（原来是纯白）
        this.paint.setColor(context.getResources().getColor(R.color.ui_text_2));
        Paint paint3 = new Paint(1);
        this.paint2 = paint3;
        paint3.setColor(context.getResources().getColor(R.color.ui_accent_40));
        this.paint2.setStyle(Paint.Style.STROKE);
        this.paint2.setStrokeWidth(1.5f);
        Paint paint4 = new Paint(1);
        this.y = paint4;
        paint4.setColor(context.getResources().getColor(R.color.ui_text));
        paint4.setTextAlign(Paint.Align.LEFT);
        this.y.setTextSize(ScreenUtils.dp2px(context, 12.0f));
        this.path = new Path();
        this.times = new String[this.q];
        // 初始刻度对齐到「整 5 分钟」分段（15:30 / 15:35 …），刻度值就是钟表分钟；
        // 真正使用的起点由调用方通过 setList/setStartTime 传入（同样是分块对齐的）覆盖。
        long now = System.currentTimeMillis();
        this.m = now - (now % this.windowMs);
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
        // 曲线下方的渐隐填充（薄荷绿 → 透明），先画填充再画线，线才不会被盖住
        if (!this.fillPath.isEmpty()) {
            float top = this.j + this.o;
            float bottom = (this.c - this.k) - this.o;
            int accent = getContext().getResources().getColor(R.color.ui_chart_curve);
            this.fillPaint.setShader(new LinearGradient(0.0f, top, 0.0f, bottom,
                    (accent & 0x00FFFFFF) | 0x59000000, accent & 0x00FFFFFF, Shader.TileMode.CLAMP));
            canvas.drawPath(this.fillPath, this.fillPaint);
        }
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

        // 时间轴起点：调用方给了 startTime 就用它，否则沿用 setStartTime 维护的滚动窗口起点。
        // 注意判定方向必须是 j > 0，原来写成 j <= 0，等于把「有起点」的情况丢掉，只处理了 j=0。
        long windowStart = j > 0 ? j : this.m;

        if (j > 0) {
            // 先重建刻度，保证下面的点槽换算与屏幕上的时间刻度是同一套参数
            if (j2 > 0) {
                this.windowMs = (this.times.length - 1) * j2;
            }
            SimpleDateFormat simpleDateFormat = (SimpleDateFormat) SimpleDateFormat.getInstance();
            simpleDateFormat.applyPattern("HH:mm");
            for (int i3 = 0; i3 < this.times.length; i3++) {
                this.times[i3] = simpleDateFormat.format(Long.valueOf((i3 * j2) + j));
            }
            this.m = j;
        }

        this.path.reset();
        this.fillPath.reset();
        if (list != null && !list.isEmpty()) {
            this.assignIndexByTime(list, windowStart);
            float firstX = 0.0f;
            float lastX = 0.0f;
            for (int i2 = 0; i2 < list.size(); i2++) {
                float x = this.o + (list.get(i2).index * this.n) + this.i;
                float y = b(list.get(i2).voltage);
                if (i2 == 0) {
                    firstX = x;
                    this.path.moveTo(x, y);
                    this.fillPath.moveTo(x, y);
                } else {
                    lastX = x;
                    this.path.lineTo(x, y);
                    this.fillPath.lineTo(x, y);
                }
            }
            if (list.size() == 1) {
                lastX = firstX;
            }
            // 填充区域：曲线 → 右下角 → 左下角闭合，绘图区底部与 X 轴刻度文字上方对齐
            float bottom = (this.c - this.k) - this.o;
            this.fillPath.lineTo(lastX, bottom);
            this.fillPath.lineTo(firstX, bottom);
            this.fillPath.close();
        }
        this.v = false;
        postInvalidate();
    }

    /**
     * 把每个点的 index 换算成「距时间轴起点的点槽数」。
     * <p>
     * 原来的实现直接用列表下标当 index：采样约 0.5s 一条，5 分钟窗口内有 600 个点，
     * 而绘图区只有 300 个槽位，于是后面的点全被画到屏幕外，右半屏显示的是 2 分钟前的数据，
     * 与右下角的"当前时间"刻度过不上。改成由 time 换算后，X 轴与时间刻度严格一致。
     */
    private void assignIndexByTime(List<VoltPoint> list, long windowStart) {
        if (windowStart <= 0) {
            // 没有可用的时间基准时保持调用方给的 index，避免整条曲线消失
            return;
        }
        int slots = this.p > 0 ? this.p : 300;
        long msPerSlot = this.windowMs / slots;
        if (msPerSlot <= 0) {
            msPerSlot = 1000L;
        }
        for (int i = 0; i < list.size(); i++) {
            VoltPoint voltPoint = list.get(i);
            long offset = voltPoint.time - windowStart;
            if (offset < 0) {
                offset = 0;
            }
            long index = offset / msPerSlot;
            // 超出窗口的点照常画到图外，由 Canvas 自己裁掉（不要往边界上堆，否则右边缘会出现一条竖线）
            if (index > slots * 4L) {
                index = slots * 4L;
            }
            voltPoint.index = (int) index;
        }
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
        // 这里的刻度固定是每分钟一格，窗口总长 = (刻度数-1) × 60s
        this.windowMs = (this.times.length - 1) * 60000L;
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
