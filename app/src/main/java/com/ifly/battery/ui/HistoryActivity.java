package com.ifly.battery.ui;

import android.view.View;
import android.widget.TextView;
import com.bigkoo.pickerview.builder.TimePickerBuilder;
import com.bigkoo.pickerview.listener.OnTimeSelectListener;
import com.ifly.battery.R;
import com.ifly.battery.base.BaseActivity;
import com.ifly.battery.bean.VoltPoint;
import com.ifly.battery.utils.DbTask;
import com.ifly.battery.utils.Utils;
import com.ifly.battery.view.HistoryGraphView;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import org.litepal.crud.DataSupport;

/* loaded from: classes.dex */
public class HistoryActivity extends BaseActivity {
    private HistoryGraphView graphView;
    public long hourStart;
    private TextView tvEnd;
    private TextView tvStart;

    public class NextHour implements View.OnClickListener {
        public NextHour() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            HistoryActivity historyActivity = HistoryActivity.this;
            historyActivity.gotoHour(historyActivity.hourStart + 3600000);
        }
    }

    public class PrevHour implements View.OnClickListener {
        public PrevHour() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            HistoryActivity historyActivity = HistoryActivity.this;
            historyActivity.gotoHour(historyActivity.hourStart - 3600000);
        }
    }

    private static List buildBuckets(List list, long j) {
        float[] fArr = new float[720];
        int[] iArr = new int[720];
        if (list != null) {
            int size = list.size();
            for (int i = 0; i < size; i++) {
                VoltPoint voltPoint = (VoltPoint) list.get(i);
                int i2 = ((int) (voltPoint.time - j)) / 5000;
                if (i2 >= 0 && i2 < 720) {
                    fArr[i2] = fArr[i2] + voltPoint.voltage;
                    iArr[i2] = iArr[i2] + 1;
                }
            }
        }
        ArrayList arrayList = new ArrayList();
        for (int i3 = 0; i3 < 720; i3++) {
            int i4 = iArr[i3];
            arrayList.add(new Object[]{Float.valueOf(i4 > 0 ? fArr[i3] / i4 : -1.0f), Long.valueOf((i3 * 5000) + j)});
        }
        return arrayList;
    }

    private static String[] buildLabels(long j) {
        String[] strArr = new String[7];
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        for (int i = 0; i < 7; i++) {
            strArr[i] = simpleDateFormat.format(new Date((i * 600000) + j));
        }
        return strArr;
    }

    @Override // com.ifly.battery.base.BaseActivity
    protected int getLayoutId() {
        return R.layout.activity_history;
    }

    /** 某一小时的曲线数据：带上所属小时，快速连点「前/后一小时」时不会装错小时 */
    private static final class HourData {
        long hour;
        List<Object[]> buckets;
    }

    /** 要查的小时：主线程写入，数据库线程读取（见 hourTask） */
    private long pendingHour;

    /** 一次要读一整小时（约 7200 行），以前在主线程查，现在后台查完回主线程画 */
    private final DbTask<HourData> hourTask = new DbTask<>(() -> {
        HourData data = new HourData();
        data.hour = this.pendingHour;
        data.buckets = buildBuckets(DataSupport.where("time >= ? and time < ?",
                String.valueOf(data.hour), String.valueOf(3600000 + data.hour))
                .order("time asc").find(VoltPoint.class), data.hour);
        return data;
    }, data -> {
        if (isFinishing() || isDestroyed() || data.hour != this.hourStart) {
            return;
        }
        this.graphView.setData(data.buckets, data.hour);
    });

    public void gotoHour(long j) {
        this.hourStart = j;
        this.tvStart.setText(new SimpleDateFormat(Utils.DAYFORMAT, Locale.getDefault()).format(new Date(j)));
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        this.tvEnd.setText(simpleDateFormat.format(new Date(j)) + " - " + simpleDateFormat.format(new Date(j + 3600000)));
        this.graphView.setXLabels(buildLabels(j));
        this.pendingHour = j;
        this.hourTask.request();
    }

    @Override // com.ifly.battery.base.BaseActivity
    protected void initData() {
        long longExtra = getIntent().getLongExtra("hour", 0L);
        if (longExtra <= 0) {
            Calendar calendar = Calendar.getInstance();
            calendar.set(12, 0);
            calendar.set(13, 0);
            calendar.set(14, 0);
            longExtra = calendar.getTimeInMillis();
        }
        gotoHour(longExtra);
    }

    @Override // com.ifly.battery.base.BaseActivity
    protected void initView() {
        this.graphView = (HistoryGraphView) findViewById(R.id.graph_view);
        this.tvStart = (TextView) findViewById(R.id.tv_start);
        this.tvEnd = (TextView) findViewById(R.id.tv_end);
        findViewById(R.id.hour_prev).setOnClickListener(new PrevHour());
        findViewById(R.id.hour_next).setOnClickListener(new NextHour());
        onSetTitle("");
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setTime(final boolean z) {
        new TimePickerBuilder(this, new OnTimeSelectListener() { // from class: com.ifly.battery.ui.HistoryActivity.1
            @Override // com.bigkoo.pickerview.listener.OnTimeSelectListener
            public void onTimeSelect(Date date, View view) {
                String time = HistoryActivity.this.getTime(date);
                if (z) {
                    HistoryActivity.this.tvStart.setText(time);
                    HistoryActivity.this.tvEnd.setText(HistoryActivity.this.getTime(new Date(date.getTime() + 86400000)));
                } else {
                    HistoryActivity.this.tvEnd.setText(time);
                }
                HistoryActivity.this.initData();
            }
        }).setType(new boolean[]{true, true, true, false, false, false}).build().show();
    }

    private Long stringToTime(String str) {
        Date date;
        try {
            date = new SimpleDateFormat(Utils.DAYFORMAT).parse(str);
        } catch (ParseException e) {
            e.printStackTrace();
            date = null;
        }
        return Long.valueOf(date.getTime());
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String getTime(Date date) {
        return new SimpleDateFormat(Utils.DAYFORMAT).format(date);
    }

    /* renamed from: com.ifly.battery.ui.HistoryActivity$2, reason: invalid class name */
    class AnonymousClass2 implements View.OnClickListener {
        AnonymousClass2() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            HistoryActivity.this.setTime(true);
        }
    }

    /* renamed from: com.ifly.battery.ui.HistoryActivity$3, reason: invalid class name */
    class AnonymousClass3 implements View.OnClickListener {
        AnonymousClass3() {
        }

        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            HistoryActivity.this.setTime(false);
        }
    }
}
