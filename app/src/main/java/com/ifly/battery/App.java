package com.ifly.battery;

import android.content.Context;
import com.clj.fastble.BleManager;
import com.hjq.language.MultiLanguages;
import com.ifly.battery.utils.DbExecutor;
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
        // 给 voltpoint.time 建索引（幂等）。老库第一次升级时 100 万行建索引要一两秒，
        // 所以排到数据库线程做；它排在队列最前面，后面的清理/查询都能直接用上索引。
        DbExecutor.execute(DbExecutor::ensureVoltPointIndex);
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
