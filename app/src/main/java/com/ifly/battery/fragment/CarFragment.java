package com.ifly.battery.fragment;

import android.content.Intent;
import android.graphics.PointF;
import android.view.View;
import android.widget.TextView;
import com.ifly.battery.R;
import com.ifly.battery.base.BaseFragment;
import com.ifly.battery.bean.VoltPoint;
import com.ifly.battery.event.EventMessage;
import com.ifly.battery.ui.TestActivity;
import com.ifly.battery.view.StripeProgress;
import com.ifly.battery.view.VoltChart;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.litepal.crud.DataSupport;

/* loaded from: classes.dex */
public class CarFragment extends BaseFragment {
    private VoltChart bmChart;
    int minIndex = 0;
    private int status;
    private StripeProgress stripProgress;
    private TextView tvStatus;
    private TextView tv_test_state;
    private TextView tv_test_time;

    @Override // com.ifly.battery.base.BaseFragment
    public int getLayoutId() {
        return R.layout.fragment_start;
    }

    @Override // com.ifly.battery.base.BaseFragment
    public void onNetLoad() {
    }

    @Override // com.ifly.battery.base.BaseFragment
    protected boolean regEvent() {
        return true;
    }

    public static CarFragment newInstance() {
        return new CarFragment();
    }

    @Override // com.ifly.battery.base.BaseFragment
    public void initView() {
        this.stripProgress = (StripeProgress) this.rootView.findViewById(R.id.strip_progress);
        this.bmChart = (VoltChart) this.rootView.findViewById(R.id.vc_chart);
        this.tvStatus = (TextView) this.rootView.findViewById(R.id.tvStatus);
        this.tv_test_time = (TextView) this.rootView.findViewById(R.id.tv_test_time);
        this.tv_test_state = (TextView) this.rootView.findViewById(R.id.tv_test_state);
        this.rootView.findViewById(R.id.iv_info).setOnClickListener(new View.OnClickListener() { // from class: com.ifly.battery.fragment.CarFragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                CarFragment.this.startActivity(new Intent(CarFragment.this.getActivity(), (Class<?>) TestActivity.class));
            }
        });
    }

    @Override // com.ifly.battery.base.BaseFragment
    public void onEventBus(EventMessage eventMessage) {
        super.onEventBus(eventMessage);
        if (eventMessage.getCode() != 103 && eventMessage.getCode() == 102) {
            checkNumber();
            setValues();
        }
    }

    private synchronized void checkNumber() {
        long currentTimeMillis = System.currentTimeMillis();
        long j = currentTimeMillis - 5000;
        List find = DataSupport.where("time > ?", (currentTimeMillis - 10000) + "").find(VoltPoint.class);
        ((SimpleDateFormat) SimpleDateFormat.getInstance()).applyPattern("HH:mm");
        float f = 0.0f;
        float f2 = 18.0f;
        for (int i = 0; i < find.size(); i++) {
            if (((VoltPoint) find.get(i)).time < j) {
                if (((VoltPoint) find.get(i)).voltage > f) {
                    f = ((VoltPoint) find.get(i)).voltage;
                }
                if (((VoltPoint) find.get(i)).voltage < f2) {
                    f2 = ((VoltPoint) find.get(i)).voltage;
                }
            }
        }
        List find2 = DataSupport.where("time > ?", (currentTimeMillis - 60000) + "").find(VoltPoint.class);
        float f3 = ((VoltPoint) find2.get(0)).voltage;
        boolean z = false;
        for (int i2 = 0; i2 < find2.size(); i2++) {
            if (((VoltPoint) find2.get(i2)).voltage < f3) {
                f3 = ((VoltPoint) find2.get(i2)).voltage;
                this.minIndex = i2;
                z = true;
            }
        }
        if (z) {
            this.stripProgress.setProgress((int) ((f3 / 15.0f) * 100.0f));
            this.stripProgress.a(f3, true);
            this.tv_test_time.setText(getTime(new Date()));
            if (f3 < 9.5d) {
                this.stripProgress.setLevel(StripeProgress.Type.WARNING);
                this.tv_test_state.setText(getString(R.string.dlpd));
                this.tvStatus.setText(getString(R.string.crank_volt) + f3 + "v," + getString(R.string.dlpd));
            } else {
                this.stripProgress.setLevel(StripeProgress.Type.NORMAL);
                this.tv_test_state.setText(getString(R.string.dyzc));
                this.tvStatus.setText(getString(R.string.crank_volt) + f3 + "v," + getString(R.string.dyzc));
            }
            ArrayList arrayList = new ArrayList();
            int i3 = this.minIndex;
            if (i3 + 5 > find2.size()) {
                i3 = find2.size() - 5;
            }
            for (int i4 = i3; i4 < i3 + 5; i4++) {
                try {
                    PointF pointF = new PointF();
                    pointF.x = i4 - i3;
                    pointF.y = ((VoltPoint) find2.get(i4)).voltage;
                    arrayList.add(pointF);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void setValues() {
        long startTime = this.bmChart.getStartTime();
        long now = System.currentTimeMillis();
        // 窗口宽 5 分钟：曲线走到最右边才向前滚 1 分钟。
        // 原来在 start+240s 就滚动，最新那 1 分钟的点会落到图外看不见。
        while (startTime + 300000L < now) {
            startTime += 60000L;
        }
        if (startTime != this.bmChart.getStartTime()) {
            this.bmChart.setStartTime(startTime);
        }
        List<VoltPoint> find = DataSupport.where("time > ?", String.valueOf(startTime))
                .order("time asc").find(VoltPoint.class);
        // X 坐标由 VoltCurve 按 (time - startTime) 换算（起点沿用 setStartTime 维护的窗口）
        this.bmChart.setList(find, 0L, 1000L);
    }

    private String getTime(Date date) {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(date);
    }
}
