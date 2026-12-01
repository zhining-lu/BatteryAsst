package com.ifly.battery.base;

import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.gyf.immersionbar.ImmersionBar;
import com.hjq.language.MultiLanguages;
import com.ifly.battery.R;
import com.ifly.battery.event.EventBusUtils;
import com.ifly.battery.event.EventMessage;
import com.ifly.battery.utils.AppManager;
import com.ifly.battery.view.LoadingDialog;
import java.util.ArrayList;
import java.util.List;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

/* loaded from: classes.dex */
public abstract class BaseActivity extends AppCompatActivity {
    public LoadingDialog loadingDialog;
    private BaseActivity mConetxt;

    protected abstract int getLayoutId();

    protected abstract void initData();

    protected void initSavedInstanceState(Bundle bundle) {
    }

    protected abstract void initView();

    public boolean isWhite() {
        return true;
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEventBus(EventMessage eventMessage) {
    }

    protected boolean regEvent() {
        return false;
    }

    protected boolean transparentStatusBar() {
        return true;
    }

    static {
        AppCompatDelegate.setCompatVectorFromResourcesEnabled(true);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, androidx.activity.ComponentActivity, androidx.core.app.ComponentActivity, android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        // 屏幕常亮：测量时要一直盯着电压/曲线，别因为超时锁屏。
        // FLAG_KEEP_SCREEN_ON 只作用于当前窗口，Activity 退到后台/被销毁时系统自动失效，
        // 不需要 WAKE_LOCK 权限，也不会在后台偷偷耗电。
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        this.mConetxt = this;
        initSavedInstanceState(bundle);
        int layoutId = getLayoutId();
        if (layoutId != 0) {
            setContentView(layoutId);
        }
        if (regEvent()) {
            EventBusUtils.register(this);
        }
        if (isWhite()) {
            ImmersionBar.with(this).transparentStatusBar().statusBarDarkFont(false).init();
        } else {
            ImmersionBar.with(this).transparentStatusBar().statusBarDarkFont(true, 0.2f).init();
        }
        AppManager.getInstance().addActivity(this);
        this.loadingDialog = new LoadingDialog(this);
        initView();
        initData();
    }

    public Boolean checkPermissions(String... strArr) {
        if (Build.VERSION.SDK_INT >= 23) {
            return Boolean.valueOf(findDeniedPermissions(strArr).size() <= 0);
        }
        return true;
    }

    private List<String> findDeniedPermissions(String... strArr) {
        ArrayList arrayList = new ArrayList();
        for (String str : strArr) {
            if (ContextCompat.checkSelfPermission(this, str) != 0 || ActivityCompat.shouldShowRequestPermissionRationale(this, str)) {
                arrayList.add(str);
            }
        }
        return arrayList;
    }

    public boolean hasBluetoothPermission() {
        if (Build.VERSION.SDK_INT >= 31) {
            return checkPermissions("android.permission.BLUETOOTH_CONNECT", "android.permission.BLUETOOTH_ADVERTISE", "android.permission.BLUETOOTH_SCAN", "android.permission.ACCESS_FINE_LOCATION").booleanValue();
        }
        return checkPermissions("android.permission.ACCESS_FINE_LOCATION").booleanValue();
    }

    public void onSetTitle(String str) {
        Toolbar toolbar = (Toolbar) findViewById(R.id.toolbar);
        ImmersionBar.setTitleBar(this, toolbar);
        if (toolbar == null) {
            return;
        }
        setSupportActionBar(toolbar);
        toolbar.setTitle("");
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        toolbar.setNavigationIcon(R.drawable.ic_back);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() { // from class: com.ifly.battery.base.-$$Lambda$BaseActivity$vjz9PNcUEjWrry_5A4hmdIH3Ke4
            @Override // android.view.View.OnClickListener
            public final void onClick(View view) {
                BaseActivity.this.lambda$onSetTitle$0$BaseActivity(view);
            }
        });
        TextView textView = (TextView) toolbar.findViewById(R.id.tv_title);
        if (textView != null) {
            textView.setText(str);
        }
    }

    public /* synthetic */ void lambda$onSetTitle$0$BaseActivity(View view) {
        onReturn();
    }

    public void onReturn() {
        finish();
    }

    @Override // androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        super.onDestroy();
        if (regEvent()) {
            EventBusUtils.unregister(this);
        }
        AppManager.getInstance().removeActivity(this);
    }

    @Override // androidx.appcompat.app.AppCompatActivity, android.app.Activity, android.view.ContextThemeWrapper, android.content.ContextWrapper
    protected void attachBaseContext(Context context) {
        super.attachBaseContext(MultiLanguages.attach(context));
    }
}
