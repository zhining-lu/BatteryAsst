package com.ifly.battery.fragment;

import android.content.Intent;
import android.view.View;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import com.ifly.battery.R;
import com.ifly.battery.base.BaseFragment;
import com.ifly.battery.bean.VoltPoint;
import com.ifly.battery.event.EventMessage;
import com.ifly.battery.ui.TestActivity;
import com.ifly.battery.utils.DbTask;
import com.ifly.battery.view.StripeProgress;
import com.ifly.battery.view.VoltChart;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import org.litepal.crud.DataSupport;

/* loaded from: classes.dex */
public class CarFragment extends BaseFragment {
    private StripeProgress stripProgress;
    private int status;
    private TextView tvStatus;
    private TextView tv_test_state;
    private TextView tv_test_time;
    private VoltChart bmChart;
    /** 曲线窗口起点：主线程写入，数据库线程读取（见 curveTask） */
    private long windowStart;

    /**
     * 起动机检测：最近 1 分钟里是否出现过低于起始值的压降。
     * 结果 Float = 压降到的最低电压；null = 没有压降，或最近 1 分钟没有数据。
     * <p>
     * 原来每条数据在主线程查 2 次库：10 秒窗口那次算出的最大/最小值根本没人用，已去掉；
     * 原包 find2.get(0) 在没有数据时会越界（被 EventBus 吞掉只刷错误日志），这里直接返回 null。
     */
    private final DbTask<Float> crankTask = new DbTask<>(() -> {
        List<VoltPoint> lastMinute = DataSupport
                .where("time > ?", (System.currentTimeMillis() - 60000) + "")
                .find(VoltPoint.class);
        if (lastMinute.isEmpty()) {
            return null;
        }
        float min = lastMinute.get(0).voltage;
        boolean dipped = false;
        for (int i = 0; i < lastMinute.size(); i++) {
            float voltage = lastMinute.get(i).voltage;
            if (voltage < min) {
                min = voltage;
                dipped = true;
            }
        }
        return dipped ? Float.valueOf(min) : null;
    }, min -> {
        if (isAdded() && min != null) {
            showCrank(min);
        }
    });

    /** 曲线窗口内的点：后台查库，回主线程画 */
    private final DbTask<List<VoltPoint>> curveTask = new DbTask<>(() -> DataSupport
            .where("time > ?", String.valueOf(this.windowStart))
            .order("time asc")
            .find(VoltPoint.class), points -> {
        if (isAdded()) {
            // X 坐标由 VoltCurve 按 (time - startTime) 换算（起点沿用 setStartTime 维护的窗口）
            this.bmChart.setList(points, 0L, 1000L);
        }
    });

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
            this.crankTask.request();
            setValues();
        }
    }

    /** 检测到压降：更新起动机检测结果（原来在 checkNumber 尾部，逻辑未变） */
    private void showCrank(float min) {
        this.stripProgress.setProgress((int) ((min / 15.0f) * 100.0f));
        this.stripProgress.a(min, true);
        this.tv_test_time.setText(getTime(new Date()));
        if (min < 9.5d) {
            this.stripProgress.setLevel(StripeProgress.Type.WARNING);
            this.tv_test_state.setText(getString(R.string.dlpd));
            this.tvStatus.setText(getString(R.string.crank_volt) + min + "v," + getString(R.string.dlpd));
            setChip(R.drawable.ui_bg_chip_warn, R.color.ui_warn);
        } else {
            this.stripProgress.setLevel(StripeProgress.Type.NORMAL);
            this.tv_test_state.setText(getString(R.string.dyzc));
            this.tvStatus.setText(getString(R.string.crank_volt) + min + "v," + getString(R.string.dyzc));
            setChip(R.drawable.ui_bg_chip_normal, R.color.ui_accent);
        }
    }

    /** 结果胶囊：随检测结果切换淡底/描边/文字色 */
    private void setChip(int bgRes, int colorRes) {
        if (getContext() == null) {
            return;
        }
        this.tv_test_state.setBackgroundResource(bgRes);
        this.tv_test_state.setTextColor(ContextCompat.getColor(getContext(), colorRes));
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
        this.windowStart = startTime;
        this.curveTask.request();
    }

    private String getTime(Date date) {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(date);
    }
}
