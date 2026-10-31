package com.ifly.battery.ui;

import com.ifly.battery.R;
import com.ifly.battery.base.BaseActivity;

/* loaded from: classes.dex */
public class CommonActivity extends BaseActivity {
    @Override // com.ifly.battery.base.BaseActivity
    protected int getLayoutId() {
        return R.layout.activity_test;
    }

    @Override // com.ifly.battery.base.BaseActivity
    protected void initData() {
    }

    @Override // com.ifly.battery.base.BaseActivity
    protected void initView() {
        onSetTitle(getString(R.string.cjwt));
    }
}
