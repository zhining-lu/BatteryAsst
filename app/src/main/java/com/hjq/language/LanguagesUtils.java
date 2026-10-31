package com.hjq.language;

import android.app.LocaleManager;
import android.content.Context;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.LocaleList;
import java.util.Locale;

/* loaded from: classes.dex */
final class LanguagesUtils {
    LanguagesUtils() {
    }

    static Locale getLocale(Context context) {
        return getLocale(context.getResources().getConfiguration());
    }

    static Locale getLocale(Configuration configuration) {
        if (Build.VERSION.SDK_INT >= 24) {
            return configuration.getLocales().get(0);
        }
        return configuration.locale;
    }

    static void setLocale(Configuration configuration, Locale locale) {
        if (Build.VERSION.SDK_INT >= 24) {
            configuration.setLocales(new LocaleList(locale));
        } else if (Build.VERSION.SDK_INT >= 17) {
            configuration.setLocale(locale);
        } else {
            configuration.locale = locale;
        }
    }

    static Locale getSystemLocale(Context context) {
        LocaleManager localeManager;
        if (Build.VERSION.SDK_INT >= 33 && (localeManager = (LocaleManager) context.getSystemService(LocaleManager.class)) != null) {
            return localeManager.getSystemLocales().get(0);
        }
        return getLocale(Resources.getSystem().getConfiguration());
    }

    static void setDefaultLocale(Context context) {
        Configuration configuration = context.getResources().getConfiguration();
        if (Build.VERSION.SDK_INT >= 24) {
            LocaleList.setDefault(configuration.getLocales());
        } else {
            Locale.setDefault(configuration.locale);
        }
    }

    static Context attachLanguages(Context context, Locale locale) {
        Resources resources = context.getResources();
        Configuration configuration = new Configuration(resources.getConfiguration());
        setLocale(configuration, locale);
        if (Build.VERSION.SDK_INT >= 17) {
            context = context.createConfigurationContext(configuration);
        }
        resources.updateConfiguration(configuration, resources.getDisplayMetrics());
        return context;
    }

    static void updateLanguages(Resources resources, Locale locale) {
        Configuration configuration = resources.getConfiguration();
        setLocale(configuration, locale);
        resources.updateConfiguration(configuration, resources.getDisplayMetrics());
    }

    static void updateConfigurationChanged(Context context, Configuration configuration) {
        Configuration configuration2 = new Configuration(configuration);
        setLocale(configuration2, LanguagesConfig.readAppLanguageSetting(context));
        Resources resources = context.getResources();
        resources.updateConfiguration(configuration2, resources.getDisplayMetrics());
    }

    static Resources getLanguageResources(Context context, Locale locale) {
        Configuration configuration = new Configuration();
        setLocale(configuration, locale);
        if (Build.VERSION.SDK_INT >= 17) {
            return context.createConfigurationContext(configuration).getResources();
        }
        return new Resources(context.getAssets(), context.getResources().getDisplayMetrics(), configuration);
    }
}
