package com.hjq.language;

import android.app.Application;
import android.content.ComponentCallbacks;
import android.content.res.Configuration;

/* loaded from: classes.dex */
final class ConfigurationObserver implements ComponentCallbacks {
    @Override // android.content.ComponentCallbacks
    public void onLowMemory() {
    }

    ConfigurationObserver() {
    }

    static void register(Application application) {
        application.registerComponentCallbacks(new ConfigurationObserver());
    }

    @Override // android.content.ComponentCallbacks
    public void onConfigurationChanged(Configuration configuration) {
        if (configuration == null || MultiLanguages.isSystemLanguage(MultiLanguages.getApplication())) {
            return;
        }
        LanguagesUtils.updateConfigurationChanged(MultiLanguages.getApplication(), configuration);
    }
}
