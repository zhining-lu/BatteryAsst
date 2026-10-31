package com.ifly.battery.utils;

import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import com.ifly.battery.R;
import java.lang.ref.WeakReference;

/* loaded from: classes.dex */
public class ToastUtils {
    private static Handler sHandler = new Handler(Looper.getMainLooper());
    private static Toast sToast;
    private static WeakReference<View> sViewWeakReference;

    private ToastUtils() {
    }

    public static void showToast(final String str) {
        sHandler.post(new Runnable() { // from class: com.ifly.battery.utils.-$$Lambda$ToastUtils$xa2OdjUDBWt-spNDu3tPYPmFz4k
            @Override // java.lang.Runnable
            public final void run() {
                ToastUtils.showToast(str, 0);
            }
        });
    }

    public static void showLongToast(final String str) {
        sHandler.post(new Runnable() { // from class: com.ifly.battery.utils.-$$Lambda$ToastUtils$egz_ip8mXgVXQC2S4G6d0pH5y9A
            @Override // java.lang.Runnable
            public final void run() {
                ToastUtils.showToast(str, 1);
            }
        });
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void showToast(String str, int i) {
        View view;
        if (TextUtils.isEmpty(str)) {
            return;
        }
        cancel();
        WeakReference<View> weakReference = new WeakReference<>(((LayoutInflater) AppGlobals.getApplication().getSystemService("layout_inflater")).inflate(R.layout.toast_layout, (ViewGroup) null));
        sViewWeakReference = weakReference;
        if (weakReference == null || (view = weakReference.get()) == null) {
            return;
        }
        sToast = new Toast(AppGlobals.getApplication());
        ((TextView) view.findViewById(R.id.tv_content)).setText(str);
        sToast.setView(view);
        sToast.setDuration(i);
        sToast.setGravity(17, 0, 0);
        sToast.show();
    }

    public static void cancel() {
        Toast toast = sToast;
        if (toast != null) {
            toast.cancel();
            sToast = null;
        }
    }
}
