package com.ifly.battery.base;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;
import com.ifly.battery.event.EventBusUtils;
import com.ifly.battery.event.EventMessage;
import com.ifly.battery.utils.ToastUtils;
import com.ifly.battery.view.LoadingDialog;
import org.greenrobot.eventbus.Subscribe;
import org.greenrobot.eventbus.ThreadMode;

/* loaded from: classes.dex */
public abstract class BaseFragment extends Fragment {
    private boolean isFirst = false;
    protected boolean isVisible = false;
    public LoadingDialog loadingDialog;
    public Context mContext;
    public View rootView;

    public abstract int getLayoutId();

    public abstract void initView();

    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onEventBus(EventMessage eventMessage) {
    }

    protected void onHidden() {
    }

    public abstract void onNetLoad();

    protected void onVisible() {
    }

    protected boolean regEvent() {
        return false;
    }

    @Override // androidx.fragment.app.Fragment
    public void onAttach(Context context) {
        super.onAttach(context);
        this.mContext = context;
    }

    @Override // androidx.fragment.app.Fragment
    public void setUserVisibleHint(boolean z) {
        super.setUserVisibleHint(z);
        if (this.isFirst && z) {
            onNetLoad();
            this.isFirst = false;
        }
        if (getUserVisibleHint()) {
            if (this.isVisible) {
                return;
            }
            this.isVisible = true;
            onVisible();
            return;
        }
        if (this.isVisible) {
            this.isVisible = false;
            onHidden();
        }
    }

    @Override // androidx.fragment.app.Fragment
    public View onCreateView(LayoutInflater layoutInflater, ViewGroup viewGroup, Bundle bundle) {
        this.rootView = layoutInflater.inflate(getLayoutId(), viewGroup, false);
        setHasOptionsMenu(true);
        initView();
        this.isFirst = true;
        this.loadingDialog = new LoadingDialog(getActivity());
        if (getUserVisibleHint()) {
            onNetLoad();
            this.isFirst = false;
        }
        if (regEvent()) {
            EventBusUtils.register(this);
        }
        return this.rootView;
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        if (!isAdded() || isHidden()) {
            return;
        }
        onVisible();
        this.isVisible = true;
    }

    @Override // androidx.fragment.app.Fragment
    public void onPause() {
        if (isVisible() || this.isVisible) {
            onHidden();
            this.isVisible = false;
        }
        super.onPause();
    }

    @Override // androidx.fragment.app.Fragment
    public void onDestroyView() {
        super.onDestroyView();
        this.isFirst = false;
        if (regEvent()) {
            EventBusUtils.unregister(this);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onHiddenChanged(boolean z) {
        super.onHiddenChanged(z);
        if (!z) {
            onVisible();
            this.isVisible = true;
        } else {
            onHidden();
            this.isVisible = false;
        }
    }

    public void showLoading() {
        LoadingDialog loadingDialog = this.loadingDialog;
        if (loadingDialog == null || loadingDialog.isShowing()) {
            return;
        }
        this.loadingDialog.show();
    }

    public void hideLoading() {
        LoadingDialog loadingDialog = this.loadingDialog;
        if (loadingDialog == null || !loadingDialog.isShowing()) {
            return;
        }
        this.loadingDialog.dismiss();
    }

    public void onError(String str) {
        ToastUtils.showToast(str);
    }

    @Override // androidx.fragment.app.Fragment
    public void onDetach() {
        super.onDetach();
        this.mContext = null;
    }
}
