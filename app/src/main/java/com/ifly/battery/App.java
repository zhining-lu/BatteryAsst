package com.ifly.battery;

import android.content.Context;
import com.clj.fastble.BleManager;
import com.hjq.language.MultiLanguages;
import com.ifly.battery.utils.LanguageUtil;
import com.ifly.battery.utils.SpUtils;
import org.litepal.LitePal;
import org.litepal.LitePalApplication;

/* loaded from: classes.dex */
public class App extends LitePalApplication {
    @Override // android.app.Application
    public void onCreate() {
        super.onCreate();
        LitePal.initialize(this);
        BleManager.getInstance().enableLog(true).setReConnectCount(3, 5000L).setSplitWriteNum(20).setConnectOverTime(10000L).setOperateTimeout(5000).init(this);
        MultiLanguages.init(this);
        String string = SpUtils.getSp(getApplicationContext()).getString("LANGUAGE", "default");
        if (LanguageUtil.languageLocales.containsKey(string)) {
            MultiLanguages.setAppLanguage(getApplicationContext(), LanguageUtil.languageLocales.get(string));
        }
    }

    @Override // android.content.ContextWrapper
    protected void attachBaseContext(Context context) {
        super.attachBaseContext(MultiLanguages.attach(context));
    }
}
