package com.ifly.battery.fragment;

import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.view.View;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import com.ifly.battery.R;
import com.ifly.battery.base.BaseFragment;
import com.ifly.battery.bean.Record;
import com.ifly.battery.bean.VoltPoint;
import com.ifly.battery.event.EventMessage;
import com.ifly.battery.ui.HistoryActivity;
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
    /** 时间轴窗口长度：6 个「每分钟」刻度 = 5 分钟，与 setList(list, start, 60000) 对应 */
    private static final long WINDOW_MS = 300000L;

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
        long now = System.currentTimeMillis();
        // 时间轴按真实的 5 分钟整点分段（15:30 / 15:35 / 15:40 …），刻度就是钟表上的分钟。
        // 曲线每一笔都画在「它真实发生的时刻」对应的位置上，所以起点不会是最左边，
        // 而是它实际开始记录的那一刻（例如 15:32 打开 → 曲线从 2/5 处开始往右长）。
        long blockStart = now - (now % WINDOW_MS);
        List<VoltPoint> find = DataSupport
                .where("time >= ? and time < ?",
                        String.valueOf(blockStart),
                        String.valueOf(blockStart + WINDOW_MS))
                .order("time asc")
                .find(VoltPoint.class);
        this.vcChart.setList(find, blockStart, 60000L);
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
        if (find2.isEmpty()) {
            // 最近 5 秒没有数据（刚打开 / 刚断线）。原包这里会 get(-1) 抛 IndexOutOfBounds，
            // 被 EventBus 吞掉后只是白刷一条错误日志，直接返回即可。
            return;
        }
        boolean z = true;
        // 逻辑按原包 smali 还原：从最旧的点往后找「异常段」（13.0~14.0V 之外），
        // 一旦回到正常区间就落一条记录并结束；遍历完都没回到正常区间则不记录。
        //
        // 之前 jadx 把两处 break 丢了，写成 while(true)，只有异常段分支才 i2++，
        // 只要最近 5 秒里有一条电压落在 (13.0, 14.0) 区间内，主线程就在这里空转：
        // 界面卡死、电压不刷新（setText 已调用但永远到不了绘制），表现为"打开就卡住"。
        for (int i2 = 0; i2 < find2.size(); i2++) {
            float voltage = ((VoltPoint) find2.get(i2)).voltage;
            if (voltage > 13.0f && voltage < 14.0f) {
                if (!z && this.startTime != -1) {
                    Record record = new Record();
                    record.setStartTime(this.startTime);
                    record.setEndTime(System.currentTimeMillis());
                    record.save();
                    this.startTime = -1L;
                }
                break;
            }
            if (this.startTime == -1) {
                this.startTime = System.currentTimeMillis();
            }
            z = false;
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
