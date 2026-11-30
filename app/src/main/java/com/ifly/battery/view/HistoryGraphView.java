package com.ifly.battery.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;
import com.ifly.battery.R;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/* loaded from: classes.dex */
public class HistoryGraphView extends View {
    private float areaHeigth;
    private float areaWidth;
    private float[] datas;
    private Paint graphPaint;
    private Paint gridPaint;
    private List<PointInfo> pointS;
    private float rx;
    private float ry;
    private float sHeight;
    private float sWidth;
    private float scaleRateX;
    private float scaleRateY;
    private Paint selectedPaint;
    private int selectedPointIndex;
    private Paint selectedValPaint;
    private Paint textPaint;
    private float x0;
    private int xCount;
    private float xDistance;
    private String[] xScaleText;
    private float y0;
    private int yCount;
    private float yDistance;
    private String[] yScaleText;
    /** 当前这 720 个槽（每槽 5 秒）对应的时间窗起点，就是选中整点的小时起点 */
    private long startTime;

    public void setXLabels(String[] strArr) {
        this.xScaleText = strArr;
        this.xCount = strArr.length;
        caculateGridDistance();
        invalidate();
    }

    public HistoryGraphView(Context context) {
        super(context);
        this.datas = new float[720];
        this.pointS = new ArrayList();
        this.scaleRateX = 1.0f;
        this.scaleRateY = 1.0f;
        this.selectedPointIndex = 0;
        this.xCount = 25;
        this.xScaleText = new String[]{"0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24"};
        String[] strArr = {"9.0v", "11.0v", "12.0v", "13.0v", "15.0v"};
        this.yScaleText = strArr;
        this.yCount = strArr.length;
    }

    public HistoryGraphView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.datas = new float[720];
        this.pointS = new ArrayList();
        this.scaleRateX = 1.0f;
        this.scaleRateY = 1.0f;
        this.selectedPointIndex = 0;
        this.xCount = 25;
        this.xScaleText = new String[]{"0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24"};
        String[] strArr = {"9.0v", "11.0v", "12.0v", "13.0v", "15.0v"};
        this.yScaleText = strArr;
        this.yCount = strArr.length;
        init();
    }

    public HistoryGraphView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.datas = new float[720];
        this.pointS = new ArrayList();
        this.scaleRateX = 1.0f;
        this.scaleRateY = 1.0f;
        this.selectedPointIndex = 0;
        this.xCount = 25;
        this.xScaleText = new String[]{"0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19", "20", "21", "22", "23", "24"};
        String[] strArr = {"9.0v", "11.0v", "12.0v", "13.0v", "15.0v"};
        this.yScaleText = strArr;
        this.yCount = strArr.length;
    }

    private void init() {
        setClickable(true);
        Paint paint = new Paint();
        this.gridPaint = paint;
        paint.setAntiAlias(true);
        this.gridPaint.setColor(getContext().getResources().getColor(R.color.ui_chart_grid));
        Paint paint2 = new Paint();
        this.textPaint = paint2;
        paint2.setAntiAlias(true);
        this.textPaint.setColor(getContext().getResources().getColor(R.color.ui_text_2));
        this.textPaint.setStrokeWidth(8.0f);
        TextView textView = new TextView(getContext());
        textView.setTextSize(2, 14.0f);
        this.textPaint.setTextSize(textView.getTextSize());
        Paint paint3 = new Paint();
        this.graphPaint = paint3;
        paint3.setAntiAlias(true);
        this.graphPaint.setStrokeWidth(3.0f);
        this.graphPaint.setStyle(Paint.Style.STROKE);
        this.graphPaint.setColor(getContext().getResources().getColor(R.color.ui_chart_curve));
        Paint paint4 = new Paint();
        this.selectedPaint = paint4;
        paint4.setAntiAlias(true);
        this.selectedPaint.setStrokeWidth(2.0f);
        textView.setTextSize(2, 14.0f);
        this.selectedPaint.setTextSize(textView.getTextSize());
        this.selectedPaint.setColor(getContext().getResources().getColor(R.color.ui_blue));
        Paint paint5 = new Paint();
        this.selectedValPaint = paint5;
        paint5.setAntiAlias(true);
        this.selectedValPaint.setStrokeWidth(3.0f);
        textView.setTextSize(2, 16.0f);
        this.selectedValPaint.setTextSize(textView.getTextSize());
        this.selectedValPaint.setColor(getContext().getResources().getColor(R.color.ui_blue));
        int i = 0;
        while (true) {
            float[] fArr = this.datas;
            if (i >= fArr.length) {
                return;
            }
            fArr[i] = -1.0f;
            i++;
        }
    }

    @Override // android.view.View
    public void onSizeChanged(int i, int i2, int i3, int i4) {
        super.onSizeChanged(i, i2, i3, i4);
        caculateScaleArea();
        caculateGridWidth();
        caculateGridDistance();
        caculateZeroPoint();
    }

    /**
     * 灌入一小时的数据。
     * <p>
     * 原来的实现按「一天中的第几分钟 / 2」换算数组下标（一天 720 格），但调用方
     * {@code HistoryActivity.buildBuckets} 给的是「距所选整点 5 秒一格」的 720 个桶（正好 1 小时），
     * 两套坐标差了 24 倍，数据点全被画到图宽 2.6 倍以外，所以历史页一条线都看不到。
     * 现在直接用桶在列表中的位置当下标，1 小时 = 720 格，与刻度（10 分钟一格）严格对应。
     *
     * @param list      每项为 {Float 电压（无数据为 -1）, Long 该桶起始毫秒}
     * @param startTime 时间窗起点（选中整点的小时起点）
     */
    public void setData(List<Object[]> list, long startTime) {
        this.startTime = startTime;
        for (int i = 0; i < this.datas.length; i++) {
            this.datas[i] = -1.0f;
        }
        if (list != null) {
            int size = Math.min(list.size(), this.datas.length);
            for (int i = 0; i < size; i++) {
                try {
                    this.datas[i] = ((Float) list.get(i)[0]).floatValue();
                } catch (Exception ignored) {
                }
            }
        }
        invalidate();
    }

    private void caculateScaleArea() {
        this.sWidth = ((getWidth() - getPaddingLeft()) - getPaddingRight()) / 8.0f;
        this.sHeight = ((getHeight() - getPaddingTop()) - getPaddingBottom()) / 6.0f;
    }

    private void caculateGridWidth() {
        this.areaWidth = ((getWidth() - getPaddingLeft()) - getPaddingRight()) - this.sWidth;
        this.areaHeigth = ((getHeight() - getPaddingTop()) - getPaddingBottom()) - this.sHeight;
    }

    private void caculateGridDistance() {
        this.xDistance = this.areaWidth / (this.xCount - 1);
        this.yDistance = this.areaHeigth / (this.yCount - 1);
    }

    private void caculateZeroPoint() {
        this.x0 = getPaddingLeft() + this.sWidth;
        this.y0 = (getHeight() - getPaddingBottom()) - this.sHeight;
    }

    @Override // android.view.View
    public void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        drawGrid(canvas);
        drawScaleText(canvas);
        drawData(canvas);
        drawSelectedLineAndPoint(canvas);
    }

    private void drawGrid(Canvas canvas) {
        float f = this.y0;
        float paddingLeft = getPaddingLeft() + this.sWidth;
        for (int i = 0; i < this.yCount; i++) {
            canvas.drawLine(paddingLeft, f, paddingLeft + this.areaWidth, f, this.gridPaint);
            f -= this.yDistance;
        }
        float f2 = this.x0;
        do {
            if (f2 >= getPaddingLeft() + this.sWidth) {
                float f3 = this.y0;
                canvas.drawLine(f2, f3 - this.areaHeigth, f2, f3, this.gridPaint);
            }
            f2 += this.xDistance;
        } while (f2 <= getWidth() - getPaddingRight());
        canvas.drawLine(getPaddingLeft() + this.sWidth, getPaddingTop(), getPaddingLeft() + this.sWidth, getPaddingTop() + this.areaHeigth, this.gridPaint);
        canvas.drawLine(getWidth() - getPaddingRight(), getPaddingTop(), getWidth() - getPaddingRight(), getPaddingTop() + this.areaHeigth, this.gridPaint);
    }

    private void drawScaleText(Canvas canvas) {
        float paddingLeft = (getPaddingLeft() + this.sWidth) * 0.875f;
        float measureText = this.y0 + (this.textPaint.measureText("M") / 3.0f);
        int i = 0;
        for (int i2 = 0; i2 < this.yCount; i2++) {
            String[] strArr = this.yScaleText;
            canvas.drawText(strArr[i2], paddingLeft - this.textPaint.measureText(strArr[i2]), measureText, this.textPaint);
            measureText -= this.yDistance;
        }
        float f = this.x0;
        float height = (getHeight() - getPaddingBottom()) - (this.sHeight / 2.0f);
        while (true) {
            String[] strArr2 = this.xScaleText;
            if (i >= strArr2.length) {
                return;
            }
            String str = strArr2[i];
            if (f + 2.0f >= getPaddingLeft() + this.sWidth) {
                canvas.drawText(str, f - (this.textPaint.measureText(str) / 2.0f), height, this.textPaint);
            }
            f += this.xDistance;
            if (f - 2.0f > getWidth() - getPaddingRight()) {
                return;
            } else {
                i++;
            }
        }
    }

    /**
     * 画曲线：720 个槽（每槽 5 秒）铺满 1 小时，一个刻度间距（10 分钟）= 120 个槽。
     * 原来按「2 分钟一格 × 720 格 = 24 小时」来排 x，和 1 小时的刻度完全对不上。
     */
    private void drawData(Canvas canvas) {
        this.pointS.clear();
        Path path = new Path();
        float stepX = this.xDistance / 120.0f;
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        float x = this.x0;
        boolean started = false;
        for (int i = 0; i < this.datas.length; i++) {
            float voltage = this.datas[i];
            if (voltage != -1.0f) {
                float y = voltageToY(voltage);
                if (!started) {
                    path.moveTo(x, y);
                    started = true;
                }
                path.lineTo(x, y);
                canvas.drawPoint(x, y, this.graphPaint);
                this.pointS.add(new PointInfo(x, y, voltage,
                        simpleDateFormat.format(new Date(this.startTime + i * 5000L))));
            } else {
                // 断档：断开当前子路径，下一段重新 moveTo
                started = false;
            }
            x += stepX;
        }
        canvas.drawPath(path, this.graphPaint);
    }

    /**
     * 电压 → y 坐标。纵轴刻度 9 / 11 / 12 / 13 / 15V 对应 y0 往上 0/1/2/3/4 格，
     * 9~11V 压成半格、13~15V 压成半格，保持原图的分段比例。
     */
    private float voltageToY(float voltage) {
        if (voltage < 9.0f) {
            voltage = 9.0f;
        } else if (voltage > 15.0f) {
            voltage = 15.0f;
        }
        float y;
        if (voltage < 11.0f) {
            y = this.y0 - ((voltage - 9.0f) * this.yDistance / 2.0f);
        } else if (voltage <= 13.0f) {
            y = this.y0 - (((voltage - 11.0f) * this.yDistance) + this.yDistance);
        } else {
            y = this.y0 - ((((voltage - 13.0f) * this.yDistance) / 2.0f) + (this.yDistance * 3.0f));
        }
        return Math.max(y, getPaddingTop());
    }

    private void drawSelectedLineAndPoint(Canvas canvas) {
        if (this.pointS.isEmpty()) {
            return;
        }
        if (this.pointS.size() <= this.selectedPointIndex) {
            this.selectedPointIndex = this.pointS.size() - 1;
        }
        float f = this.pointS.get(this.selectedPointIndex).x;
        float f2 = this.pointS.get(this.selectedPointIndex).y;
        String str = String.valueOf(this.pointS.get(this.selectedPointIndex).vol) + "v";
        String str2 = this.pointS.get(this.selectedPointIndex).time;
        canvas.drawCircle(f, f2, 5.0f, this.selectedPaint);
        canvas.drawLine(f, getPaddingTop(), f, getPaddingTop() + this.areaHeigth, this.selectedPaint);
        float measureText = this.selectedValPaint.measureText(str);
        float measureText2 = this.selectedValPaint.measureText("H");
        float f3 = f + 3.0f;
        float f4 = f2 - 3.0f;
        float f5 = f3 + measureText > ((float) (getWidth() - getPaddingRight())) ? f3 - (measureText + 6.0f) : f3;
        if (f4 - measureText2 < getPaddingTop()) {
            f4 = getPaddingTop() + measureText2 + 3.0f;
        }
        canvas.drawText(str, f5, f4, this.selectedValPaint);
        float measureText3 = this.selectedPaint.measureText(str2);
        if (f3 + measureText3 > getWidth() - getPaddingRight()) {
            f3 -= measureText3 + 6.0f;
        }
        canvas.drawText(str2, f3, getPaddingTop(), this.selectedPaint);
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        int action = motionEvent.getAction();
        if (action == 0) {
            touchSelectedPoint(motionEvent);
        } else if (action == 2) {
            touchSelectedPoint(motionEvent);
        }
        return super.onTouchEvent(motionEvent);
    }

    private void touchSelectedPoint(MotionEvent motionEvent) {
        float x = motionEvent.getX();
        if (this.selectedPointIndex < this.pointS.size()) {
            for (int i = 0; i < this.pointS.size(); i++) {
                if (this.pointS.get(i).x >= x) {
                    this.selectedPointIndex = i;
                    invalidate();
                    return;
                } else {
                    if (i == this.pointS.size() - 1) {
                        this.selectedPointIndex = this.pointS.size() - 1;
                        invalidate();
                    }
                }
            }
        }
    }

    public class PointInfo {
        String time;
        float vol;
        float x;
        float y;

        public PointInfo(float f, float f2, float f3, String str) {
            this.x = f;
            this.y = f2;
            this.vol = f3;
            this.time = str;
        }
    }
}
