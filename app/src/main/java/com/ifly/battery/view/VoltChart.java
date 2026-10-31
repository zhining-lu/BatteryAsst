package com.ifly.battery.view;

import android.content.Context;
import android.util.AttributeSet;
import android.view.LayoutInflater;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import com.ifly.battery.R;
import com.ifly.battery.bean.VoltPoint;
import com.ifly.battery.view.VoltCurve;
import java.util.List;

/* loaded from: classes.dex */
public class VoltChart extends FrameLayout {
    private VoltChartBg voltChartBg;
    private VoltCurve voltCurve;

    public VoltChart(Context context) {
        this(context, null);
    }

    public VoltChart(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public VoltChart(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        LayoutInflater.from(context).inflate(R.layout.view_volt_chart, (ViewGroup) this, true);
        setList();
    }

    private void setList() {
        this.voltCurve = (VoltCurve) findViewById(R.id.vc_curve);
        this.voltChartBg = (VoltChartBg) findViewById(R.id.vc_bg);
    }

    public long getStartTime() {
        return this.voltCurve.getStartTime();
    }

    public void setList(List<VoltPoint> list, long j, long j2) {
        this.voltCurve.setDatas(list, j, j2);
    }

    public void setStartTime(long j) {
        this.voltCurve.setStartTime(j);
    }

    public void setOrdinateValues(String[] strArr) {
        this.voltChartBg.setOrdinateValues(strArr);
        this.voltCurve.setLeftSpace(this.voltChartBg.getLeftTextMaxWidth());
    }

    public void setAbscissaNum(int i) {
        this.voltCurve.setAbscissaNum(i);
        this.voltChartBg.setAbscissaNem(i);
    }

    public void setPointCount(int i) {
        this.voltCurve.setPointCount(i);
    }

    public void setVoltCurveListener(VoltCurve.VoltCurveListener voltCurveListener) {
        this.voltCurve.setVoltCurveListener(voltCurveListener);
    }
}
