package com.ifly.battery.ui;

import android.content.Intent;
import android.os.Handler;
import android.text.TextUtils;
import android.view.View;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.listener.OnItemClickListener;
import com.clj.fastble.BleManager;
import com.clj.fastble.callback.BleScanCallback;
import com.clj.fastble.data.BleDevice;
import com.ifly.battery.R;
import com.ifly.battery.adapter.DeviceAdapter;
import com.ifly.battery.base.BaseActivity;
import com.ifly.battery.event.EventBusUtils;
import com.ifly.battery.event.EventMessage;
import com.ifly.battery.utils.SpUtils;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class DeviceScanActivity extends BaseActivity {
    private DeviceAdapter adapter;
    private List<BleDevice> list = new ArrayList();
    private RecyclerView mRecyclerView;

    @Override // com.ifly.battery.base.BaseActivity
    protected int getLayoutId() {
        return R.layout.activity_device_scan;
    }

    @Override // com.ifly.battery.base.BaseActivity
    protected void initData() {
        RecyclerView recyclerView = (RecyclerView) findViewById(R.id.list);
        this.mRecyclerView = recyclerView;
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        DeviceAdapter deviceAdapter = new DeviceAdapter(this.list);
        this.adapter = deviceAdapter;
        this.mRecyclerView.setAdapter(deviceAdapter);
        this.adapter.setOnItemClickListener(new OnItemClickListener() { // from class: com.ifly.battery.ui.DeviceScanActivity.1
            @Override // com.chad.library.adapter.base.listener.OnItemClickListener
            public void onItemClick(final BaseQuickAdapter<?, ?> baseQuickAdapter, View view, int i) {
                BleDevice bleDevice = (BleDevice) DeviceScanActivity.this.list.get(i);
                if (BleManager.getInstance().getConnectState(bleDevice) == 2) {
                    BleManager.getInstance().disconnect(bleDevice);
                    EventBusUtils.post(new EventMessage(103));
                    new Handler().postDelayed(new Runnable() { // from class: com.ifly.battery.ui.DeviceScanActivity.1.1
                        @Override // java.lang.Runnable
                        public void run() {
                            baseQuickAdapter.notifyDataSetChanged();
                        }
                    }, 2000L);
                } else {
                    Intent intent = new Intent();
                    intent.putExtra("EXTRA_DEVICE", bleDevice);
                    DeviceScanActivity.this.setResult(-1, intent);
                    DeviceScanActivity.this.finish();
                }
            }
        });
    }

    @Override // com.ifly.battery.base.BaseActivity
    protected void initView() {
        onSetTitle(getString(R.string.device_manager));
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onResume() {
        super.onResume();
        startScan();
    }

    @Override // androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onPause() {
        super.onPause();
    }

    @Override // com.ifly.battery.base.BaseActivity, androidx.appcompat.app.AppCompatActivity, androidx.fragment.app.FragmentActivity, android.app.Activity
    protected void onDestroy() {
        this.loadingDialog.dismiss();
        if (this.loadingDialog != null) {
            this.loadingDialog.dismiss();
            this.loadingDialog = null;
        }
        super.onDestroy();
    }

    private void startScan() {
        String string = SpUtils.getSp(this).getString("mac", "");
        if (!TextUtils.isEmpty(string) && BleManager.getInstance().isConnected(string)) {
            this.list.addAll(BleManager.getInstance().getAllConnectedDevice());
            this.adapter.notifyItemInserted(this.list.size());
        }
        BleManager.getInstance().scan(new BleScanCallback() { // from class: com.ifly.battery.ui.DeviceScanActivity.2
            @Override // com.clj.fastble.callback.BleScanCallback
            public void onScanFinished(List<BleDevice> list) {
            }

            @Override // com.clj.fastble.callback.BleScanPresenterImp
            public void onScanStarted(boolean z) {
            }

            @Override // com.clj.fastble.callback.BleScanPresenterImp
            public void onScanning(BleDevice bleDevice) {
                boolean z = false;
                int i = 0;
                while (true) {
                    if (i >= DeviceScanActivity.this.list.size()) {
                        break;
                    }
                    if (((BleDevice) DeviceScanActivity.this.list.get(i)).getMac().equals(bleDevice.getMac())) {
                        z = true;
                        break;
                    }
                    i++;
                }
                if (z || bleDevice.getName() == null || !bleDevice.getName().equals("Battery Asst")) {
                    return;
                }
                DeviceScanActivity.this.list.add(bleDevice);
                DeviceScanActivity.this.adapter.notifyItemInserted(DeviceScanActivity.this.list.size());
            }
        });
    }
}
