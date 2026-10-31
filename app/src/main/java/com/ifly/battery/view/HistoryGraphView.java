package com.ifly.battery.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.TextView;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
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
    private List<Object[]> list;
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

    private float caculatePercent(float f) {
        float f2 = (f - 12.0f) / 0.6f;
        if (f2 < 0.0f) {
            return 0.0f;
        }
        return f2;
    }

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
        this.gridPaint.setColor(2013265919);
        Paint paint2 = new Paint();
        this.textPaint = paint2;
        paint2.setAntiAlias(true);
        this.textPaint.setColor(2013265919);
        this.textPaint.setStrokeWidth(8.0f);
        TextView textView = new TextView(getContext());
        textView.setTextSize(2, 14.0f);
        this.textPaint.setTextSize(textView.getTextSize());
        Paint paint3 = new Paint();
        this.graphPaint = paint3;
        paint3.setAntiAlias(true);
        this.graphPaint.setStrokeWidth(3.0f);
        this.graphPaint.setStyle(Paint.Style.STROKE);
        this.graphPaint.setColor(-9715415);
        Paint paint4 = new Paint();
        this.selectedPaint = paint4;
        paint4.setAntiAlias(true);
        this.selectedPaint.setStrokeWidth(2.0f);
        textView.setTextSize(2, 14.0f);
        this.selectedPaint.setTextSize(textView.getTextSize());
        this.selectedPaint.setColor(-1418992);
        Paint paint5 = new Paint();
        this.selectedValPaint = paint5;
        paint5.setAntiAlias(true);
        this.selectedValPaint.setStrokeWidth(3.0f);
        textView.setTextSize(2, 16.0f);
        this.selectedValPaint.setTextSize(textView.getTextSize());
        this.selectedValPaint.setColor(-1418992);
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

    public void setData(List<Object[]> list) {
        this.list = list;
        int i = 0;
        int i2 = 0;
        while (true) {
            float[] fArr = this.datas;
            if (i2 >= fArr.length) {
                break;
            }
            fArr[i2] = -1.0f;
            i2++;
        }
        new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
        Calendar calendar = Calendar.getInstance();
        if (list == null || list.isEmpty()) {
            while (true) {
                float[] fArr2 = this.datas;
                if (i >= fArr2.length) {
                    break;
                }
                fArr2[i] = -1.0f;
                i++;
            }
        } else {
            for (int i3 = 0; i3 < list.size(); i3++) {
                try {
                    calendar.setTime(new Date(((Long) list.get(i3)[1]).longValue()));
                    this.datas[((calendar.get(11) * 60) + calendar.get(12)) / 2] = ((Float) list.get(i3)[0]).floatValue();
                } catch (Exception unused) {
                }
            }
            calendar.setTime(new Date(((Long) list.get(list.size() - 1)[1]).longValue()));
            int i4 = (((calendar.get(11) * 60) + calendar.get(12)) / 2) + 1;
            while (true) {
                float[] fArr3 = this.datas;
                if (i4 >= fArr3.length) {
                    break;
                }
                fArr3[i4] = -1.0f;
                i++;
                i4++;
            }
            Log.d("DataSync", "data size=" + this.datas.length + " count=" + i);
        }
        invalidate();
    }

    private float caculateXPreMunite() {
        return this.xDistance / 60.0f;
    }

    private float caculateYPercent() {
        return this.yDistance / 0.25f;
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
        System.out.println("开始画图");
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

    private void drawData(Canvas canvas) {
        boolean z;
        float f;
        float f2;
        float f3;
        float f4;
        Log.d("DataSync", "画点开始");
        this.pointS.clear();
        Path path = new Path();
        float caculateXPreMunite = caculateXPreMunite() + this.x0;
        float caculateYPercent = this.y0 - (caculateYPercent() * caculatePercent(this.datas[0]));
        float caculateYPercent2 = caculateYPercent();
        if (caculateYPercent < getPaddingTop()) {
            caculateYPercent = getPaddingTop();
        }
        float f5 = caculateYPercent;
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        Calendar calendar = Calendar.getInstance();
        try {
            calendar.setTime(simpleDateFormat.parse("00:01"));
        } catch (ParseException e) {
            e.printStackTrace();
        }
        simpleDateFormat.format(calendar.getTime());
        Log.d("historyData", "y0=" + this.y0);
        Log.d("historyData", "tempY=" + caculateYPercent2);
        int i = 0;
        boolean z2 = false;
        while (i < this.datas.length) {
            float caculateXPreMunite2 = caculateXPreMunite + (caculateXPreMunite() * 2.0f);
            float[] fArr = this.datas;
            if (fArr[i] != -1.0f) {
                if (fArr[i] < 11.0f) {
                    if (fArr[i] < 9.0f) {
                        fArr[i] = 9.0f;
                    }
                    f3 = this.y0;
                    f4 = ((this.datas[i] - 9.0f) * (caculateYPercent2 / 4.0f)) / 2.0f;
                    f5 = f3 - f4;
                } else if (fArr[i] > 13.0f) {
                    if (fArr[i] > 15.0f) {
                        fArr[i] = 15.0f;
                    }
                    f3 = this.y0;
                    float f6 = caculateYPercent2 / 4.0f;
                    f4 = (((this.datas[i] - 13.0f) * f6) / 2.0f) + (f6 * 3.0f);
                    f5 = f3 - f4;
                } else {
                    // 11~13V 区间：y 直接由电压换算，不再走 f3/f4 分支
                    float f7 = caculateYPercent2 / 4.0f;
                    f5 = this.y0 - (((fArr[i] - 11.0f) * f7) + f7);
                }
                Log.d("historyData", "datas" + i + "=" + this.datas[i]);
                StringBuilder sb = new StringBuilder();
                sb.append("y=");
                sb.append(f5);
                Log.d("historyData", sb.toString());
            }
            if (f5 < getPaddingTop()) {
                f5 = getPaddingTop();
            }
            if (z2) {
                z = z2;
            } else {
                path.moveTo(caculateXPreMunite2, f5);
                z = true;
            }
            float paddingTop = f5 < ((float) getPaddingTop()) ? getPaddingTop() : f5;
            if (this.datas[i] != -1.0f) {
                path.lineTo(caculateXPreMunite2, paddingTop);
                canvas.drawPoint(caculateXPreMunite2, paddingTop, this.graphPaint);
                f = paddingTop;
                f2 = caculateYPercent2;
                this.pointS.add(new PointInfo(caculateXPreMunite2, paddingTop, this.datas[i], simpleDateFormat.format(calendar.getTime())));
                z2 = z;
            } else {
                f = paddingTop;
                f2 = caculateYPercent2;
                z2 = false;
            }
            calendar.add(12, 2);
            i++;
            caculateXPreMunite = caculateXPreMunite2;
            caculateYPercent2 = f2;
            f5 = f;
        }
        canvas.drawPath(path, this.graphPaint);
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
