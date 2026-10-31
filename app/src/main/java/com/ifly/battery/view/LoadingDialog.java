package com.ifly.battery.view;

import android.app.Dialog;
import android.content.Context;
import android.view.View;
import android.widget.FrameLayout;
import com.ifly.battery.R;

/* loaded from: classes.dex */
public class LoadingDialog {
    private boolean cancelable = true;
    private Context context;
    private boolean isShow;
    private Dialog mLoadingDialog;
    private CircleView vIvAnim;

    public LoadingDialog(Context context) {
        this.context = context;
    }

    public LoadingDialog setCancelable(boolean z) {
        this.cancelable = z;
        return this;
    }

    public void show() {
        View inflate = View.inflate(this.context, R.layout.layout_dialog_loading, null);
        ShadowLayout shadowLayout = (ShadowLayout) inflate.findViewById(R.id.dialog_view);
        CircleView circleView = (CircleView) inflate.findViewById(R.id.ivAnim);
        this.vIvAnim = circleView;
        circleView.startAnim();
        Dialog dialog = new Dialog(this.context, R.style.LoadingDialog);
        this.mLoadingDialog = dialog;
        dialog.setCancelable(this.cancelable);
        this.mLoadingDialog.setContentView(shadowLayout, new FrameLayout.LayoutParams(-1, -1));
        this.mLoadingDialog.show();
        this.isShow = true;
    }

    public void dismiss() {
        if (this.mLoadingDialog == null || !this.isShow) {
            return;
        }
        this.vIvAnim.stopAnim();
        this.mLoadingDialog.dismiss();
        this.mLoadingDialog = null;
        this.isShow = false;
    }

    public boolean isShowing() {
        return this.isShow;
    }
}
