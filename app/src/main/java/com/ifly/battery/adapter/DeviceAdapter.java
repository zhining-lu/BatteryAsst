package com.ifly.battery.adapter;

import android.widget.ImageView;
import android.widget.TextView;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.viewholder.BaseViewHolder;
import com.clj.fastble.BleManager;
import com.clj.fastble.data.BleDevice;
import com.ifly.battery.R;
import java.util.List;

/* loaded from: classes.dex */
public class DeviceAdapter extends BaseQuickAdapter<BleDevice, BaseViewHolder> {
    public DeviceAdapter(List<BleDevice> list) {
        super(R.layout.item_scan_layout, list);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.chad.library.adapter.base.BaseQuickAdapter
    public void convert(BaseViewHolder baseViewHolder, BleDevice bleDevice) {
        int connectState = BleManager.getInstance().getConnectState(bleDevice);
        ImageView imageView = (ImageView) baseViewHolder.getView(R.id.ivRight);
        if (connectState == 2) {
            imageView.setVisibility(0);
        } else {
            imageView.setVisibility(8);
        }
        TextView textView = (TextView) baseViewHolder.getView(R.id.device_name);
        TextView textView2 = (TextView) baseViewHolder.getView(R.id.device_mac);
        String name = bleDevice.getDevice().getName();
        if (name != null && !name.isEmpty()) {
            textView.setText(name);
        } else {
            textView.setText("--");
        }
        textView2.setText(bleDevice.getDevice().getAddress());
    }
}
