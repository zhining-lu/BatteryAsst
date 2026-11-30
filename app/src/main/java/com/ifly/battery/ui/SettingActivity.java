package com.ifly.battery.ui;

import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.NotificationCompat;
import com.clj.fastble.BleManager;
import com.clj.fastble.data.BleDevice;
import com.ifly.battery.R;
import com.ifly.battery.base.BaseActivity;
import com.ifly.battery.bean.Record;
import com.ifly.battery.bean.VoltPoint;
import com.ifly.battery.event.EventBusUtils;
import com.ifly.battery.event.EventMessage;
import com.ifly.battery.utils.DbExecutor;
import com.ifly.battery.utils.LanguageUtil;
import com.ifly.battery.utils.SpUtils;
import com.ifly.battery.utils.ToastUtils;
import com.ifly.battery.view.AlarmView;
import java.util.Locale;
import org.litepal.crud.DataSupport;

/* loaded from: classes.dex */
public class SettingActivity extends BaseActivity implements View.OnClickListener {
    AlarmView alarmView;
    private BottomListDialog bottom;
    private TextView device_status;
    ImageView ivDailyNotifySwitch;
    ImageView ivNotifySwitch;
    ImageView ivPowerAlarmSwitch;
    private TextView tv_language;

    @Override // com.ifly.battery.base.BaseActivity
    protected int getLayoutId() {
        return R.layout.activity_set;
    }

    @Override // com.ifly.battery.base.BaseActivity
    protected void initData() {
        switchDaily();
        switchNotify();
    }

    @Override // com.ifly.battery.base.BaseActivity
    protected void initView() {
        onSetTitle(getString(R.string.setting));
        findViewById(R.id.cl_about).setOnClickListener(this);
        this.ivNotifySwitch = (ImageView) findViewById(R.id.abnormal_notify_switch);
        this.ivPowerAlarmSwitch = (ImageView) findViewById(R.id.power_alarm_switch);
        this.ivDailyNotifySwitch = (ImageView) findViewById(R.id.daily_notify_switch);
        this.alarmView = (AlarmView) findViewById(R.id.alarm_view);
        this.device_status = (TextView) findViewById(R.id.device_status);
        this.tv_language = (TextView) findViewById(R.id.tv_language);
        this.ivNotifySwitch.setOnClickListener(this);
        this.ivDailyNotifySwitch.setOnClickListener(this);
        findViewById(R.id.cl_question).setOnClickListener(this);
        findViewById(R.id.device_manager).setOnClickListener(this);
        findViewById(R.id.device_language).setOnClickListener(this);
        findViewById(R.id.cl_clear_data).setOnClickListener(this);
        this.ivPowerAlarmSwitch.setOnClickListener(this);
        this.alarmView.a(7, 7);
        updateLanguage();
        showVersion();
    }

    /** 版本行：原来在布局里写死 "V1.0.5"，改为读实际的 versionName */
    private void showVersion() {
        TextView version = findViewById(R.id.tv_version);
        try {
            String name = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
            version.setText("V" + name);
        } catch (Exception e) {
            version.setText("");
        }
    }

    private void updateLanguage() {
        String string = SpUtils.getSp(getApplicationContext()).getString("LANGUAGE", Locale.getDefault().getLanguage());
        if (LanguageUtil.languages.containsKey(string)) {
            this.tv_language.setText(LanguageUtil.languages.get(string));
        } else {
            this.tv_language.setText(R.string.system_default);
        }
    }

    @Override // android.app.Activity
    protected void onRestart() {
        super.onRestart();
        updateLanguage();
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        check();
    }

    public void check() {
        String string = SpUtils.getSp(this).getString("MAC", "");
        if (TextUtils.isEmpty(string)) {
            this.device_status.setText(getString(R.string.connect_fail));
        } else {
            this.device_status.setText(string);
        }
    }

    @Override // android.view.View.OnClickListener
    public void onClick(View view) {
        int switchId = view.getId();
        if (switchId == R.id.abnormal_notify_switch) {
                    SpUtils.getSp(this).put("NOTIFY", Boolean.valueOf(!SpUtils.getSp(this).getBoolean("NOTIFY", true)));
                    switchNotify();
        }
        if (switchId == R.id.cl_about) {
                    about();
        }
        if (switchId == R.id.cl_clear_data) {
                    confirmClearData();
        }
        if (switchId == R.id.cl_question) {
                    question();
        }
        if (switchId == R.id.daily_notify_switch) {
                    SpUtils.getSp(this).put("daily", Boolean.valueOf(!SpUtils.getSp(this).getBoolean("daily", true)));
                    switchDaily();
        }
        if (switchId == R.id.device_language) {
                    startActivity(new Intent(this, (Class<?>) LanguageActivity.class));
        }
        if (switchId == R.id.device_manager) {
                    startScan();
        }
        if (switchId == R.id.power_alarm_switch) {
                    SpUtils.getSp(this).put(NotificationCompat.CATEGORY_ALARM, Boolean.valueOf(!SpUtils.getSp(this).getBoolean(NotificationCompat.CATEGORY_ALARM, true)));
                    switchAlarm();
        }
    }

    private void question() {
        startActivity(new Intent(this, (Class<?>) CommonActivity.class));
    }

    /**
     * 手动清理数据（原先是启动时自动删 7 天前数据，现改为用户在设置页手动触发）。
     * 一次可能删几十万行，必须排到数据库串行线程；删完回主线程提示并发刷新事件。
     */
    private void confirmClearData() {
        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.clear_data))
                .setMessage(getString(R.string.clear_data_confirm))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.confirm, (dialog, which) -> clearData())
                .show();
    }

    private void clearData() {
        // 主线程先取好提示文案，避免后台线程回调时再碰 Activity 资源
        String doneMsg = getString(R.string.clear_data_done);
        // VoltPoint 是电压曲线明细，Record 是检测记录会话，两者一起清，
        // 避免留下指向已删数据的空记录
        DbExecutor.execute(() -> {
            DataSupport.deleteAll(VoltPoint.class);
            DataSupport.deleteAll(Record.class);
            DbExecutor.post(() -> {
                ToastUtils.showToast(doneMsg);
                // 通知其他页面（记录列表、历史曲线等）刷新，沿用 104（数据变化）事件
                EventBusUtils.post(new EventMessage(104));
            });
        });
    }

    private void switchDaily() {
        if (SpUtils.getSp(this).getBoolean("daily", true)) {
            this.ivDailyNotifySwitch.setImageResource(R.drawable.ui_switch_on);
            findViewById(R.id.cl_daily_notify_frequency).setVisibility(0);
        } else {
            this.ivDailyNotifySwitch.setImageResource(R.drawable.ui_switch_off);
            findViewById(R.id.cl_daily_notify_frequency).setVisibility(8);
        }
    }

    private void switchAlarm() {
        if (SpUtils.getSp(this).getBoolean(NotificationCompat.CATEGORY_ALARM, true)) {
            this.ivPowerAlarmSwitch.setImageResource(R.drawable.ui_switch_on);
            findViewById(R.id.cl_power_alarm).setVisibility(0);
        } else {
            this.ivPowerAlarmSwitch.setImageResource(R.drawable.ui_switch_off);
            findViewById(R.id.cl_power_alarm).setVisibility(8);
        }
    }

    private void switchNotify() {
        if (SpUtils.getSp(this).getBoolean("NOTIFY", true)) {
            this.ivNotifySwitch.setImageResource(R.drawable.ui_switch_on);
            findViewById(R.id.cl_abnormal_notify_frequency).setVisibility(0);
        } else {
            this.ivNotifySwitch.setImageResource(R.drawable.ui_switch_off);
            findViewById(R.id.cl_abnormal_notify_frequency).setVisibility(8);
        }
    }

    private void about() {
        startActivity(new Intent(this, (Class<?>) AboutActivity.class));
    }

    private void startScan() {
        startActivityForResult(new Intent(this, (Class<?>) DeviceScanActivity.class), 200);
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i2 == -1 && i == 200) {
            BleDevice bleDevice = (BleDevice) intent.getParcelableExtra("EXTRA_DEVICE");
            if (BleManager.getInstance().isConnected(bleDevice)) {
                return;
            }
            BleManager.getInstance().cancelScan();
            SpUtils.getSp(this).put("mac", bleDevice.getDevice().getAddress());
            EventBusUtils.post(new EventMessage(104));
            new Handler(Looper.getMainLooper()).postDelayed(new Runnable() { // from class: com.ifly.battery.ui.SettingActivity.1
                @Override // java.lang.Runnable
                public void run() {
                    SettingActivity.this.check();
                }
            }, 2000L);
        }
    }
}
