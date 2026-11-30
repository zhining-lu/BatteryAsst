package com.ifly.battery;

import android.app.Dialog;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattService;
import android.content.DialogInterface;
import android.content.Intent;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import com.clj.fastble.BleManager;
import com.clj.fastble.callback.BleGattCallback;
import com.clj.fastble.callback.BleNotifyCallback;
import com.clj.fastble.data.BleDevice;
import com.clj.fastble.exception.BleException;
import com.clj.fastble.utils.HexUtil;
import com.google.android.material.bottomnavigation.BottomNavigationItemView;
import com.google.android.material.bottomnavigation.BottomNavigationMenuView;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.gyf.immersionbar.ImmersionBar;
import com.ifly.battery.base.BaseActivity;
import com.ifly.battery.bean.VoltPoint;
import com.ifly.battery.event.EventBusUtils;
import com.ifly.battery.event.EventMessage;
import com.ifly.battery.fragment.BatteryFragment;
import com.ifly.battery.fragment.CarFragment;
import com.ifly.battery.fragment.HomeFragment;
import com.ifly.battery.fragment.RecordFragment;
import com.ifly.battery.ui.DeviceScanActivity;
import com.ifly.battery.ui.SettingActivity;
import com.ifly.battery.utils.DbExecutor;
import com.ifly.battery.utils.LogUtils;
import com.ifly.battery.utils.ScreenUtils;
import com.ifly.battery.utils.SpUtils;
import com.ifly.battery.utils.ToastUtils;
import com.ifly.battery.utils.Utils;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.atomic.AtomicBoolean;
import org.litepal.crud.DataSupport;

/* loaded from: classes.dex */
public class MainActivity extends BaseActivity {
    private static final String FRAGMENT_TAG_BATTERY = "fragment_battery";
    private static final String FRAGMENT_TAG_CAR = "fragment_car";
    private static final String FRAGMENT_TAG_HOME = "fragment_home";
    private static final String FRAGMENT_TAG_MINE = "fragment_mine";
    private static final String KEY_FRAGMENT_TAG = "fragment_tag";
    public static boolean d;
    /** 无设备演示模式的数据来源标记，导出 CSV 时写入 source 列 */
    public static final String SOURCE_SIM = "SIM";
    private BluetoothGattCharacteristic characteristic;
    FrameLayout container;
    private Dialog dialog;
    boolean isOpen;
    private ImageView iv_left;
    private Fragment mBatteryFragment;
    BottomNavigationView mBottomNavigationBar;
    private Fragment mCarFragment;
    private BleDevice mDevice;
    private Fragment mHomeFragment;
    private Fragment mRecordFragment;
    private TextView tvContect;
    private String[] mFragmentTags = {FRAGMENT_TAG_HOME, FRAGMENT_TAG_CAR, FRAGMENT_TAG_BATTERY, FRAGMENT_TAG_MINE};
    private String mFragmentCurrentTag = FRAGMENT_TAG_HOME;
    private final int REQUEST_CODE_PERMISSION_LOCATION = 100;
    private final int REQUEST_CODE_OPEN_GPS = 1;
    public Handler handler = new Handler(Looper.getMainLooper()) { // from class: com.ifly.battery.MainActivity.3
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            super.handleMessage(message);
            int i = message.what;
            if (i == 0) {
                String str = (new Random().nextInt(10) + 5) + "";
                EventMessage eventMessage = new EventMessage(102, str + "");
                VoltPoint voltPoint = new VoltPoint();
                voltPoint.time = System.currentTimeMillis();
                voltPoint.voltage = Float.parseFloat(str);
                voltPoint.source = SOURCE_SIM;
                // 先把 save 排进串行队列，再 post 事件：事件里各页面的查询排在 save 之后执行
                DbExecutor.execute(() -> voltPoint.save());
                EventBusUtils.postSticky(eventMessage);
                MainActivity.this.handler.sendEmptyMessageDelayed(0, 600L);
                return;
            }
            if (i == 1 && !MainActivity.this.isConnect) {
                MainActivity.this.handler.removeMessages(0);
                EventBusUtils.post(new EventMessage(103));
            }
        }
    };
    public BleGattCallback con = new BleGattCallback() { // from class: com.ifly.battery.MainActivity.6
        @Override // com.clj.fastble.callback.BleGattCallback
        public void onStartConnect() {
        }

        @Override // com.clj.fastble.callback.BleGattCallback
        public void onConnectFail(BleDevice bleDevice, BleException bleException) {
            ToastUtils.showToast(MainActivity.this.getString(R.string.connect_fail));
            MainActivity.this.tvContect.setText(R.string.no_connect);
            MainActivity.this.iv_left.setImageResource(R.drawable.ic_link_off);
            SpUtils.getSp(MainActivity.this).put("MAC", "");
            MainActivity.this.isConnect = false;
            MainActivity.this.handler.sendEmptyMessageDelayed(1, 3000L);
        }

        @Override // com.clj.fastble.callback.BleGattCallback
        public void onConnectSuccess(BleDevice bleDevice, BluetoothGatt bluetoothGatt, int i) {
            MainActivity.this.loadingDialog.dismiss();
            ToastUtils.showToast(MainActivity.this.getString(R.string.connect_success));
            MainActivity.this.tvContect.setText(R.string.connect);
            MainActivity.this.iv_left.setImageResource(R.drawable.ic_link_on);
            SpUtils.getSp(MainActivity.this).put("MAC", bleDevice.getMac());
            MainActivity.this.mDevice = bleDevice;
            MainActivity.this.isConnect = true;
            MainActivity.this.read();
        }

        @Override // com.clj.fastble.callback.BleGattCallback
        public void onDisConnected(boolean z, BleDevice bleDevice, BluetoothGatt bluetoothGatt, int i) {
            MainActivity.this.loadingDialog.dismiss();
            MainActivity.this.tvContect.setText(R.string.no_connect);
            MainActivity.this.iv_left.setImageResource(R.drawable.ic_link_off);
            SpUtils.getSp(MainActivity.this).put("MAC", "");
            if (z) {
                MainActivity mainActivity = MainActivity.this;
                Toast.makeText(mainActivity, mainActivity.getString(R.string.active_disconnected), 1).show();
            } else {
                MainActivity mainActivity2 = MainActivity.this;
                Toast.makeText(mainActivity2, mainActivity2.getString(R.string.disconnect), 1).show();
            }
            com.ifly.battery.event.EventBusUtils.post(new EventMessage(103));
            MainActivity.this.isConnect = false;
            MainActivity.this.handler.sendEmptyMessageDelayed(1, 3000L);
        }
    };
    boolean isConnect = false;
    long timeGetData = 0;

    /**
     * 「模拟数据」开关（无设备演示模式）—— 接线原本没人调用的 what=0 随机数据循环。
     *
     * @return 0 = handler 未就绪（什么都没做）
     *         1 = 已关闭模拟
     *         2 = 已开始模拟
     *         3 = 设备已连接，不允许模拟
     */
    public int toggleSimulation() {
        Handler h = this.handler;
        if (h == null) {
            return 0;
        }
        // 队列里有 what=0 就说明正在模拟，停掉即可，不需要额外状态字段
        if (h.hasMessages(0)) {
            h.removeMessages(0);
            return 1;
        }
        // 真机已连接时不要模拟，避免真假数据混在一起
        if (this.isConnect) {
            return 3;
        }
        h.sendEmptyMessageDelayed(0, 0L);
        return 2;
    }

    /** 清理任务一个进程只跑一次即可：删的是"7 天前"的数据，进程活着期间不会有新数据跨过这条线 */
    private static final AtomicBoolean sPruned = new AtomicBoolean(false);

    private static void pruneVoltPoints() {
        DataSupport.deleteAll((Class<?>) VoltPoint.class, "time < ?", String.valueOf(System.currentTimeMillis() - 604800000));
    }

    @Override // com.ifly.battery.base.BaseActivity
    protected int getLayoutId() {
        return R.layout.activity_main;
    }

    @Override // com.ifly.battery.base.BaseActivity
    public boolean isWhite() {
        return true;
    }

    @Override // com.ifly.battery.base.BaseActivity
    protected boolean regEvent() {
        return true;
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    public void onSaveInstanceState(Bundle bundle) {
        bundle.putString(KEY_FRAGMENT_TAG, this.mFragmentCurrentTag);
        super.onSaveInstanceState(bundle);
    }

    @Override // com.ifly.battery.base.BaseActivity
    protected void initSavedInstanceState(Bundle bundle) {
        if (bundle != null) {
            restoreFragments();
            this.mFragmentCurrentTag = bundle.getString(KEY_FRAGMENT_TAG);
        }
    }

    private void restoreFragments() {
        FragmentManager supportFragmentManager = getSupportFragmentManager();
        FragmentTransaction beginTransaction = supportFragmentManager.beginTransaction();
        for (String str : this.mFragmentTags) {
            Fragment findFragmentByTag = supportFragmentManager.findFragmentByTag(str);
            if (findFragmentByTag instanceof HomeFragment) {
                this.mHomeFragment = findFragmentByTag;
            } else if (findFragmentByTag instanceof RecordFragment) {
                this.mRecordFragment = findFragmentByTag;
            } else if (findFragmentByTag instanceof CarFragment) {
                this.mCarFragment = findFragmentByTag;
            } else if (findFragmentByTag instanceof BatteryFragment) {
                this.mBatteryFragment = findFragmentByTag;
            }
            if (findFragmentByTag != null) {
                beginTransaction.hide(findFragmentByTag);
            }
        }
        beginTransaction.commit();
    }

    @Override // com.ifly.battery.base.BaseActivity
    protected void initView() {
        ImmersionBar.setTitleBar(this, findViewById(R.id.toolbar));
        this.container = (FrameLayout) findViewById(R.id.container);
        this.tvContect = (TextView) findViewById(R.id.tv_contect);
        this.iv_left = (ImageView) findViewById(R.id.iv_left);
        findViewById(R.id.iv_right).setOnClickListener(new View.OnClickListener() { // from class: com.ifly.battery.MainActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.startActivity(new Intent(MainActivity.this, (Class<?>) SettingActivity.class));
            }
        });
        this.iv_left.setOnClickListener(new View.OnClickListener() { // from class: com.ifly.battery.MainActivity.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (MainActivity.this.hasBluetoothPermission()) {
                    MainActivity.this.startActivityForResult(new Intent(MainActivity.this, (Class<?>) DeviceScanActivity.class), 200);
                    return;
                }
                Intent intent = new Intent();
                intent.addFlags(268435456);
                intent.setAction("android.settings.APPLICATION_DETAILS_SETTINGS");
                intent.setData(Uri.fromParts("package", MainActivity.this.getApplication().getPackageName(), null));
                MainActivity.this.startActivity(intent);
            }
        });
        BottomNavigationView bottomNavigationView = (BottomNavigationView) findViewById(R.id.bottom_navigation_bar);
        this.mBottomNavigationBar = bottomNavigationView;
        // 底部导航：矢量图标 24dp，由 nav_icon_tint 着色（选中薄荷绿）
        setImageSize(bottomNavigationView, ScreenUtils.dp2px(this, 24.0f), ScreenUtils.dp2px(this, 24.0f));
        this.mBottomNavigationBar.setItemIconTintList(
                ContextCompat.getColorStateList(this, R.color.nav_icon_tint));
        this.mBottomNavigationBar.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() { // from class: com.ifly.battery.-$$Lambda$MainActivity$3mgtQq7s3dwKHTu4Iok1picMQ_E
            @Override // com.google.android.material.bottomnavigation.BottomNavigationView.OnNavigationItemSelectedListener
            public final boolean onNavigationItemSelected(MenuItem menuItem) {
                return MainActivity.this.lambda$initView$0$MainActivity(menuItem);
            }
        });
        if (this.mCarFragment == null) {
            this.mCarFragment = CarFragment.newInstance();
        }
        if (TextUtils.equals(FRAGMENT_TAG_HOME, this.mFragmentCurrentTag)) {
            BottomNavigationView bottomNavigationView2 = this.mBottomNavigationBar;
            bottomNavigationView2.setSelectedItemId(bottomNavigationView2.getMenu().getItem(0).getItemId());
            return;
        }
        if (TextUtils.equals(FRAGMENT_TAG_CAR, this.mFragmentCurrentTag)) {
            BottomNavigationView bottomNavigationView3 = this.mBottomNavigationBar;
            bottomNavigationView3.setSelectedItemId(bottomNavigationView3.getMenu().getItem(1).getItemId());
        } else if (TextUtils.equals(FRAGMENT_TAG_BATTERY, this.mFragmentCurrentTag)) {
            BottomNavigationView bottomNavigationView4 = this.mBottomNavigationBar;
            bottomNavigationView4.setSelectedItemId(bottomNavigationView4.getMenu().getItem(2).getItemId());
        } else if (TextUtils.equals(FRAGMENT_TAG_MINE, this.mFragmentCurrentTag)) {
            BottomNavigationView bottomNavigationView5 = this.mBottomNavigationBar;
            bottomNavigationView5.setSelectedItemId(bottomNavigationView5.getMenu().getItem(3).getItemId());
        }
    }

    public /* synthetic */ boolean lambda$initView$0$MainActivity(MenuItem menuItem) {
        // 原为 switch(menuItem.getItemId())，因 R.id 在 AGP 下不是编译期常量，改为 if/else
        int itemId = menuItem.getItemId();
        if (itemId == R.id.menu_battery) {
            ontBottomSelect(FRAGMENT_TAG_BATTERY);
        } else if (itemId == R.id.menu_car) {
            ontBottomSelect(FRAGMENT_TAG_CAR);
        } else if (itemId == R.id.menu_home) {
            ontBottomSelect(FRAGMENT_TAG_HOME);
        } else if (itemId == R.id.menu_me) {
            ontBottomSelect(FRAGMENT_TAG_MINE);
        }
        return true;
    }

    public void changeTab() {
        BottomNavigationView bottomNavigationView = this.mBottomNavigationBar;
        bottomNavigationView.setSelectedItemId(bottomNavigationView.getMenu().getItem(1).getItemId());
    }

    @Override // com.ifly.battery.base.BaseActivity
    protected void initData() {
        // 删 7 天前的旧数据一次可能涉及几十万行，以前在主线程跑是启动卡顿的来源之一，
        // 现在排到数据库线程（排在建索引之后）
        if (sPruned.compareAndSet(false, true)) {
            DbExecutor.execute(MainActivity::pruneVoltPoints);
        }
        checkPermissions();
    }

    @Override // com.ifly.battery.base.BaseActivity
    public void onEventBus(EventMessage eventMessage) {
        super.onEventBus(eventMessage);
        eventMessage.getCode();
        if (eventMessage.getCode() == 104) {
            initData();
        }
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
    }

    public static void setImageSize(BottomNavigationView bottomNavigationView, int i, int i2) {
        BottomNavigationMenuView bottomNavigationMenuView = (BottomNavigationMenuView) bottomNavigationView.getChildAt(0);
        for (int i3 = 0; i3 < bottomNavigationMenuView.getChildCount(); i3++) {
            try {
                ImageView imageView = (ImageView) ((BottomNavigationItemView) bottomNavigationMenuView.getChildAt(i3)).findViewById(R.id.icon);
                imageView.getLayoutParams().width = i;
                imageView.getLayoutParams().height = i2;
            } catch (Exception e) {
                e.printStackTrace();
                return;
            }
        }
    }

    private void checkPermissions() {
        if (!BluetoothAdapter.getDefaultAdapter().isEnabled()) {
            ToastUtils.showToast(getString(R.string.please_open_blue));
            return;
        }
        String[] strArr = {"android.permission.ACCESS_FINE_LOCATION"};
        if (Build.VERSION.SDK_INT >= 31) {
            strArr = new String[]{"android.permission.ACCESS_FINE_LOCATION", "android.permission.BLUETOOTH_CONNECT", "android.permission.BLUETOOTH_ADVERTISE", "android.permission.BLUETOOTH_SCAN"};
        }
        ArrayList arrayList = new ArrayList();
        for (String str : strArr) {
            if (ContextCompat.checkSelfPermission(this, str) == 0) {
                onPermissionGranted(str);
            } else {
                arrayList.add(str);
            }
        }
        if (!arrayList.isEmpty()) {
            ActivityCompat.requestPermissions(this, (String[]) arrayList.toArray(new String[arrayList.size()]), 100);
            return;
        }
        String string = SpUtils.getSp(this).getString("mac", "");
        if (TextUtils.isEmpty(string)) {
            return;
        }
        connectByMac(string);
    }

    private void connectByMac(String str) {
        BleManager.getInstance().connect(str, this.con);
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity, androidx.core.app.ActivityCompat.OnRequestPermissionsResultCallback
    public final void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        if (i == 100 && iArr.length > 0) {
            for (int i2 = 0; i2 < iArr.length; i2++) {
                if (iArr[i2] == 0) {
                    onPermissionGranted(strArr[i2]);
                }
            }
        }
    }

    private void onPermissionGranted(String str) {
        if (((str.hashCode() == -1888586689 && str.equals("android.permission.ACCESS_FINE_LOCATION")) ? (char) 0 : (char) 65535) != 0) {
            return;
        }
        if (Build.VERSION.SDK_INT >= 23 && !checkGPSIsOpen()) {
            new AlertDialog.Builder(this).setTitle(R.string.notifyTitle).setMessage(R.string.gpsNotifyMsg).setNegativeButton(R.string.cancel, new DialogInterface.OnClickListener() { // from class: com.ifly.battery.MainActivity.5
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    MainActivity.this.finish();
                }
            }).setPositiveButton(R.string.setting, new DialogInterface.OnClickListener() { // from class: com.ifly.battery.MainActivity.4
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    MainActivity.this.startActivityForResult(new Intent("android.settings.LOCATION_SOURCE_SETTINGS"), 1);
                }
            }).setCancelable(false).show();
        } else {
            this.isOpen = true;
        }
    }

    private boolean checkGPSIsOpen() {
        LocationManager locationManager = (LocationManager) getSystemService("location");
        if (locationManager == null) {
            return false;
        }
        return locationManager.isProviderEnabled("gps");
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i == 1 && checkGPSIsOpen()) {
            this.isOpen = true;
        }
        if (i2 == -1 && i == 200) {
            this.mDevice = (BleDevice) intent.getParcelableExtra("EXTRA_DEVICE");
            if (!BleManager.getInstance().isConnected(this.mDevice)) {
                BleManager.getInstance().cancelScan();
                SpUtils.getSp(this).put("mac", this.mDevice.getDevice().getAddress());
            }
            initData();
        }
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    public void ontBottomSelect(String str) {
        char c;
        switch (str.hashCode()) {
            case -859194002:
                if (str.equals(FRAGMENT_TAG_HOME)) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case -859050782:
                if (str.equals(FRAGMENT_TAG_MINE)) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case 332719902:
                if (str.equals(FRAGMENT_TAG_BATTERY)) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            case 1911941477:
                if (str.equals(FRAGMENT_TAG_CAR)) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            default:
                c = 65535;
                break;
        }
        if (c == 0) {
            if (this.mHomeFragment == null) {
                this.mHomeFragment = HomeFragment.newInstance();
            }
            switchFragment(this.mHomeFragment, FRAGMENT_TAG_HOME);
            return;
        }
        if (c == 1) {
            if (this.mCarFragment == null) {
                this.mCarFragment = CarFragment.newInstance();
            }
            switchFragment(this.mCarFragment, FRAGMENT_TAG_CAR);
        } else if (c == 2) {
            if (this.mBatteryFragment == null) {
                this.mBatteryFragment = BatteryFragment.newInstance();
            }
            switchFragment(this.mBatteryFragment, FRAGMENT_TAG_BATTERY);
        } else {
            if (c != 3) {
                return;
            }
            if (this.mRecordFragment == null) {
                this.mRecordFragment = RecordFragment.newInstance();
            }
            switchFragment(this.mRecordFragment, FRAGMENT_TAG_MINE);
        }
    }

    private void switchFragment(Fragment fragment, String str) {
        FragmentManager supportFragmentManager = getSupportFragmentManager();
        FragmentTransaction beginTransaction = supportFragmentManager.beginTransaction();
        hideFragments(supportFragmentManager, beginTransaction);
        this.mFragmentCurrentTag = str;
        if (!fragment.isAdded()) {
            beginTransaction.add(R.id.container, fragment, str);
        }
        beginTransaction.show(fragment).commit();
    }

    private void hideFragments(FragmentManager fragmentManager, FragmentTransaction fragmentTransaction) {
        for (String str : this.mFragmentTags) {
            Fragment findFragmentByTag = fragmentManager.findFragmentByTag(str);
            if (findFragmentByTag != null && findFragmentByTag.isVisible()) {
                fragmentTransaction.hide(findFragmentByTag);
            }
        }
    }

    @Override // com.ifly.battery.base.BaseActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        BleManager.getInstance().disconnectAllDevice();
        BleManager.getInstance().destroy();
        super.onDestroy();
        Dialog dialog = this.dialog;
        if (dialog != null) {
            dialog.cancel();
            this.dialog = null;
        }
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.core.app.ComponentActivity, android.app.Activity, android.view.Window.Callback
    public boolean dispatchKeyEvent(KeyEvent keyEvent) {
        if (keyEvent.getAction() == 0 && keyEvent.getKeyCode() == 4) {
            if (Utils.checkTime(2000L)) {
                ToastUtils.showToast("再按一次返回键,退出应用");
                return false;
            }
            finish();
            return false;
        }
        return super.dispatchKeyEvent(keyEvent);
    }

    public void setCharacteristic(BluetoothGattCharacteristic bluetoothGattCharacteristic) {
        this.characteristic = bluetoothGattCharacteristic;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void read() {
        Iterator<BluetoothGattService> it = BleManager.getInstance().getBluetoothGatt(this.mDevice).getServices().iterator();
        while (it.hasNext()) {
            for (BluetoothGattCharacteristic bluetoothGattCharacteristic : it.next().getCharacteristics()) {
                if (bluetoothGattCharacteristic.getUuid().toString().contains("ae02")) {
                    setCharacteristic(bluetoothGattCharacteristic);
                }
            }
        }
        BleManager.getInstance().notify(this.mDevice, this.characteristic.getService().getUuid().toString(), this.characteristic.getUuid().toString(), new BleNotifyCallback() { // from class: com.ifly.battery.MainActivity.7
            @Override // com.clj.fastble.callback.BleNotifyCallback
            public void onNotifySuccess() {
                MainActivity.this.runOnUiThread(new Runnable() { // from class: com.ifly.battery.MainActivity.7.1
                    @Override // java.lang.Runnable
                    public void run() {
                        LogUtils.e("读取成功");
                    }
                });
            }

            @Override // com.clj.fastble.callback.BleNotifyCallback
            public void onNotifyFailure(BleException bleException) {
                MainActivity.this.runOnUiThread(new Runnable() { // from class: com.ifly.battery.MainActivity.7.2
                    @Override // java.lang.Runnable
                    public void run() {
                        LogUtils.e("读取失败");
                    }
                });
            }

            @Override // com.clj.fastble.callback.BleNotifyCallback
            public void onCharacteristicChanged(final byte[] bArr) {
                MainActivity.this.runOnUiThread(new Runnable() { // from class: com.ifly.battery.MainActivity.7.3
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            MainActivity.this.addText(HexUtil.formatHexString(new byte[]{bArr[1], bArr[2]}));
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    }
                });
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void addText(String str) {
        String format = new DecimalFormat("0.00", DecimalFormatSymbols.getInstance(Locale.ENGLISH)).format(Integer.valueOf(Integer.parseInt(str, 16)).intValue() / 62.0f);
        if (System.currentTimeMillis() - this.timeGetData > 500) {
            this.timeGetData = System.currentTimeMillis();
            EventMessage eventMessage = new EventMessage(102, format);
            VoltPoint voltPoint = new VoltPoint();
            voltPoint.time = System.currentTimeMillis();
            voltPoint.voltage = Float.parseFloat(format);
            voltPoint.source = currentSource();
            // 先把 save 排进串行队列，再 post 事件：事件里各页面的查询排在 save 之后执行，
            // 一定查得到刚落的这一条。save 不再占主线程。
            DbExecutor.execute(() -> voltPoint.save());
            EventBusUtils.post(eventMessage);
        }
    }

    /**
     * 当前数据的来源标记，写进 VoltPoint.source 后导出 CSV 直接可见。
     * 形如 "BLE:AA:BB:CC:DD:EE:01"；取不到 MAC 时退化成 "BLE"。
     */
    private String currentSource() {
        BleDevice device = this.mDevice;
        String mac = device != null ? device.getMac() : null;
        if (TextUtils.isEmpty(mac)) {
            // 落库的 key 历史上有大小写两种写法（onConnectSuccess 写 "MAC"，扫描结果写 "mac"），都试一遍
            mac = SpUtils.getSp(this).getString("mac", "");
            if (TextUtils.isEmpty(mac)) {
                mac = SpUtils.getSp(this).getString("MAC", "");
            }
        }
        if (TextUtils.isEmpty(mac)) {
            return "BLE";
        }
        return "BLE:" + mac.trim().toUpperCase(Locale.US);
    }
}
