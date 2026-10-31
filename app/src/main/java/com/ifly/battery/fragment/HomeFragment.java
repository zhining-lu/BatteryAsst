package com.ifly.battery.fragment;

import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.app.NotificationCompat;
import com.ifly.battery.R;
import com.ifly.battery.base.BaseFragment;
import com.ifly.battery.bean.Record;
import com.ifly.battery.bean.VoltPoint;
import com.ifly.battery.event.EventMessage;
import com.ifly.battery.ui.HistoryActivity;
import com.ifly.battery.utils.CsvExporter;
import com.ifly.battery.utils.FDVoice;
import com.ifly.battery.utils.SpUtils;
import com.ifly.battery.view.DonutProgress;
import com.ifly.battery.view.VoltChart;
import java.text.SimpleDateFormat;
import java.util.List;
import org.litepal.crud.DataSupport;

/* loaded from: classes.dex */
public class HomeFragment extends BaseFragment {
    private DonutProgress donutProgress;
    private FDVoice fdVoice;
    private long lastTime;
    private TextView tvNumber;
    private TextView tvStatus;
    private TextView tvStatus1;
    private VoltChart vcChart;
    float progress = 0.0f;
    public Handler handler = new Handler(Looper.getMainLooper()) { // from class: com.ifly.battery.fragment.HomeFragment.2
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            super.handleMessage(message);
            if (message.what != 2) {
                return;
            }
            HomeFragment.this.progress = (float) (HomeFragment.this.progress + 0.5d);
            if (HomeFragment.this.progress > 100.0f) {
                HomeFragment.this.progress = 0.5f;
            }
            HomeFragment.this.donutProgress.setProgress(HomeFragment.this.progress);
            HomeFragment.this.handler.sendEmptyMessageDelayed(2, 800L);
        }
    };
    private boolean isInit = false;
    private boolean isFirst = false;
    boolean isStart = false;
    private long startTime = -1;

    public class ExportLongClick implements View.OnLongClickListener {
        public ExportLongClick() {
        }

        @Override // android.view.View.OnLongClickListener
        public boolean onLongClick(View view) {
            String str;
            long currentTimeMillis = System.currentTimeMillis();
            String export = CsvExporter.export(view.getContext(), currentTimeMillis - 3600000, currentTimeMillis);
            if (export != null) {
                str = "已导出：" + export;
            } else {
                str = "导出失败：最近 1 小时没有电压数据";
            }
            Toast.makeText(view.getContext(), str, 1).show();
            return true;
        }
    }

    @Override // com.ifly.battery.base.BaseFragment
    public int getLayoutId() {
        return R.layout.fragment_home1;
    }

    @Override // com.ifly.battery.base.BaseFragment
    public void onNetLoad() {
    }

    @Override // com.ifly.battery.base.BaseFragment
    protected boolean regEvent() {
        return true;
    }

    public static HomeFragment newInstance() {
        return new HomeFragment();
    }

    @Override // com.ifly.battery.base.BaseFragment
    public void initView() {
        this.fdVoice = new FDVoice(getContext(), 2);
        this.donutProgress = (DonutProgress) this.rootView.findViewById(R.id.donut_progress);
        this.tvNumber = (TextView) this.rootView.findViewById(R.id.tv_number);
        VoltChart voltChart = (VoltChart) this.rootView.findViewById(R.id.vc_chart);
        this.vcChart = voltChart;
        voltChart.setOnLongClickListener(new ExportLongClick());
        this.tvStatus = (TextView) this.rootView.findViewById(R.id.tv_status);
        this.tvStatus1 = (TextView) this.rootView.findViewById(R.id.tv_status1);
        this.rootView.findViewById(R.id.tv_enlarge).setOnClickListener(new View.OnClickListener() { // from class: com.ifly.battery.fragment.HomeFragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                HomeFragment.this.getActivity().startActivity(new Intent(HomeFragment.this.getContext(), (Class<?>) HistoryActivity.class));
            }
        });
    }

    @Override // com.ifly.battery.base.BaseFragment, androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
    }

    @Override // com.ifly.battery.base.BaseFragment
    public void onEventBus(EventMessage eventMessage) {
        super.onEventBus(eventMessage);
        if (eventMessage.getCode() == 103) {
            this.vcChart.setList(null, 0L, 0L);
            this.tvStatus1.setText("");
            this.tvNumber.setText("0v");
            this.tvStatus.setText(getResources().getString(R.string.dl) + ":-%");
            this.handler.removeMessages(2);
            this.progress = 0.0f;
            this.donutProgress.setProgress(0.0f);
            this.isFirst = false;
            return;
        }
        if (!this.isFirst) {
            this.handler.sendEmptyMessageDelayed(2, 800L);
            this.isFirst = true;
        }
        if (!this.isInit) {
            this.vcChart.invalidate();
        }
        if (eventMessage.getCode() == 102) {
            String str = (String) eventMessage.getData();
            this.tvNumber.setText(str + "v");
            setValues();
            checkNumber();
            if (Double.parseDouble(str) > 13.5d) {
                this.tvStatus1.setText(R.string.cdz);
                this.lastTime = 0L;
                return;
            }
            if (Double.parseDouble(str) <= 13.5d && Double.parseDouble(str) > 11.5d) {
                this.tvStatus1.setText(R.string.dczc);
                this.lastTime = 0L;
                return;
            }
            this.tvStatus1.setText(R.string.dyyc);
            if (!SpUtils.getSp(getContext()).getBoolean(NotificationCompat.CATEGORY_ALARM, true) || Double.parseDouble(str) >= 11.0d || System.currentTimeMillis() - this.lastTime <= 30000) {
                return;
            }
            this.fdVoice.playerWarning();
            this.lastTime = System.currentTimeMillis();
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroy() {
        super.onDestroy();
        this.fdVoice.release();
    }

    private void setValues() {
        int i = 1;
        List<VoltPoint> find = DataSupport.where("time > ?", String.valueOf(System.currentTimeMillis() - 300000)).find(VoltPoint.class);
        ((SimpleDateFormat) SimpleDateFormat.getInstance()).applyPattern("HH:mm");
        while (i < find.size()) {
            VoltPoint voltPoint = find.get(i);
            i++;
            voltPoint.index = i;
        }
        this.vcChart.setList(find, System.currentTimeMillis() - 300000, 60000L);
    }

    private synchronized void checkNumber() {
        long currentTimeMillis = System.currentTimeMillis();
        long j = currentTimeMillis - 10000;
        long j2 = currentTimeMillis - 5000;
        List find = DataSupport.where("time > ?", j + "").find(VoltPoint.class);
        ((SimpleDateFormat) SimpleDateFormat.getInstance()).applyPattern("HH:mm");
        float f = 0.0f;
        float f2 = 18.0f;
        for (int i = 0; i < find.size(); i++) {
            if (((VoltPoint) find.get(i)).time < j2) {
                if (((VoltPoint) find.get(i)).voltage > f) {
                    f = ((VoltPoint) find.get(i)).voltage;
                }
                if (((VoltPoint) find.get(i)).voltage < f2) {
                    f2 = ((VoltPoint) find.get(i)).voltage;
                }
            }
        }
        List find2 = DataSupport.where("time > ?", j2 + "").find(VoltPoint.class);
        int i2 = 0;
        boolean z = true;
        while (true) {
            if (i2 >= find2.size()) {
                break;
            }
            if (((VoltPoint) find2.get(i2)).voltage <= 13.0f || ((VoltPoint) find2.get(i2)).voltage >= 14.0f) {
                if (this.startTime == -1) {
                    this.startTime = System.currentTimeMillis();
                }
                i2++;
                z = false;
            } else if (z && this.startTime != -1) {
                Record record = new Record();
                record.setStartTime(this.startTime);
                record.setEndTime(System.currentTimeMillis());
                record.save();
                this.startTime = -1L;
            }
        }
        float f3 = ((VoltPoint) find2.get(find2.size() - 1)).voltage;
        if (f3 > 12.5d) {
            this.tvStatus.setText(getString(R.string.dl) + ":100%");
        } else {
            int i3 = (int) (100.0f - (((12.5f - f3) / 0.1f) * 2.0f));
            if (i3 > 0) {
                this.tvStatus.setText(getString(R.string.dl) + ":" + i3 + "%");
            }
        }
    }
}
