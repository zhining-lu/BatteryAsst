package com.ifly.battery.fragment;

import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.view.View;
import android.widget.TextView;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import com.ifly.battery.R;
import com.ifly.battery.base.BaseFragment;
import com.ifly.battery.bean.Record;
import com.ifly.battery.bean.VoltPoint;
import com.ifly.battery.event.EventMessage;
import com.ifly.battery.ui.HistoryActivity;
import com.ifly.battery.utils.DbTask;
import com.ifly.battery.utils.FDVoice;
import com.ifly.battery.utils.SpUtils;
import com.ifly.battery.view.DonutProgress;
import com.ifly.battery.view.VoltChart;
import java.util.List;
import org.litepal.crud.DataSupport;

/* loaded from: classes.dex */
public class HomeFragment extends BaseFragment {
    /** 5 分钟窗口的曲线数据：点列表 + 窗口起点 */
    private static final class CurveData {
        List<VoltPoint> points;
        long blockStart;
    }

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
    /** 异常段起点；只在数据库线程里读写（见 statusTask） */
    private long startTime = -1;
    /** 时间轴窗口长度：6 个「每分钟」刻度 = 5 分钟，与 setList(list, start, 60000) 对应 */
    private static final long WINDOW_MS = 300000L;

    /** 当前 5 分钟窗口的曲线：后台查库，回主线程画 */
    private final DbTask<CurveData> curveTask = new DbTask<>(() -> {
        // 时间轴按真实的 5 分钟整点分段（15:30 / 15:35 / 15:40 …），刻度就是钟表上的分钟。
        // 曲线每一笔都画在「它真实发生的时刻」对应的位置上，所以起点不会是最左边，
        // 而是它实际开始记录的那一刻（例如 15:32 打开 → 曲线从 2/5 处开始往右长）。
        long now = System.currentTimeMillis();
        CurveData data = new CurveData();
        data.blockStart = now - (now % WINDOW_MS);
        data.points = DataSupport
                .where("time >= ? and time < ?",
                        String.valueOf(data.blockStart),
                        String.valueOf(data.blockStart + WINDOW_MS))
                .order("time asc")
                .find(VoltPoint.class);
        return data;
    }, data -> {
        if (isAdded()) {
            this.vcChart.setList(data.points, data.blockStart, 60000L);
        }
    });

    /**
     * 根据"最近 5 秒"的数据算电量百分比，并检测"异常段结束"落一条 Record。
     * 结果：Integer = 要显示的百分比；null = 不更新。
     * <p>
     * 原来每条数据在主线程查 3 次库：10 秒窗口那次算出的最大/最小值根本没人用，已去掉。
     */
    private final DbTask<Integer> statusTask = new DbTask<>(() -> {
        List<VoltPoint> last5s = DataSupport
                .where("time > ?", (System.currentTimeMillis() - 5000) + "")
                .find(VoltPoint.class);
        if (last5s.isEmpty()) {
            // 最近 5 秒没有数据（刚打开 / 刚断线）。原包这里会 get(-1) 抛 IndexOutOfBounds，
            // 被 EventBus 吞掉后只是白刷一条错误日志，不更新即可。
            return null;
        }
        boolean z = true;
        // 逻辑按原包 smali 还原：从最旧的点往后找「异常段」（13.0~14.0V 之外），
        // 一旦回到正常区间就落一条记录并结束；遍历完都没回到正常区间则不记录。
        //
        // 之前 jadx 把两处 break 丢了，写成 while(true)，只有异常段分支才 i2++，
        // 只要最近 5 秒里有一条电压落在 (13.0, 14.0) 区间内，线程就在这里空转：
        // 界面卡死、电压不刷新（setText 已调用但永远到不了绘制），表现为"打开就卡住"。
        for (int i2 = 0; i2 < last5s.size(); i2++) {
            float voltage = last5s.get(i2).voltage;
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
        float latest = last5s.get(last5s.size() - 1).voltage;
        if (latest > 12.5d) {
            return 100;
        }
        int percent = (int) (100.0f - (((12.5f - latest) / 0.1f) * 2.0f));
        return percent > 0 ? percent : null;
    }, percent -> {
        if (isAdded() && percent != null) {
            this.tvStatus.setText(getString(R.string.dl) + ":" + percent + "%");
        }
    });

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
            setStatusChipNeutral();
            showVoltage("0");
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
            showVoltage(str);
            // 查库都排到数据库线程，结果回来再更新曲线和电量
            this.curveTask.request();
            this.statusTask.request();
            // 下面的充电状态/低压报警判断只用到当前这条电压，不查库
            if (Double.parseDouble(str) > 13.5d) {
                setStatusChip(R.string.cdz, R.drawable.ui_bg_chip_charging, R.color.ui_blue);
                this.lastTime = 0L;
                return;
            }
            if (Double.parseDouble(str) <= 13.5d && Double.parseDouble(str) > 11.5d) {
                setStatusChip(R.string.dczc, R.drawable.ui_bg_chip_normal, R.color.ui_accent);
                this.lastTime = 0L;
                return;
            }
            setStatusChip(R.string.dyyc, R.drawable.ui_bg_chip_warn, R.color.ui_warn);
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

    /**
     * 大号电压：数字 52sp，单位 "V" 小一号、弱化颜色。
     * 原来直接 setText("12.58v")，数字和单位一样大。
     */
    private void showVoltage(String value) {
        if (getContext() == null) {
            return;
        }
        SpannableString text = new SpannableString(value + " V");
        int unitStart = value.length();
        int unitEnd = value.length() + 2;
        text.setSpan(new RelativeSizeSpan(0.38f), unitStart, unitEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        text.setSpan(new ForegroundColorSpan(ContextCompat.getColor(getContext(), R.color.ui_text_2)),
                unitStart, unitEnd, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        this.tvNumber.setText(text);
    }

    /** 状态胶囊：文案 + 对应状态的淡底/描边/文字色 */
    private void setStatusChip(int textRes, int bgRes, int colorRes) {
        if (getContext() == null) {
            return;
        }
        this.tvStatus1.setText(textRes);
        this.tvStatus1.setBackgroundResource(bgRes);
        this.tvStatus1.setTextColor(ContextCompat.getColor(getContext(), colorRes));
    }

    /** 未连接：状态胶囊回到中性样式，显示"未连接"（原来是空胶囊） */
    private void setStatusChipNeutral() {
        if (getContext() == null) {
            return;
        }
        this.tvStatus1.setText(R.string.no_connect);
        this.tvStatus1.setBackgroundResource(R.drawable.ui_bg_chip_neutral);
        this.tvStatus1.setTextColor(ContextCompat.getColor(getContext(), R.color.ui_text_2));
    }
}
