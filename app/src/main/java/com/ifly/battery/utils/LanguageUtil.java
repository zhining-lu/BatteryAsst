package com.ifly.battery.utils;

import java.util.HashMap;
import java.util.Locale;

/* loaded from: classes.dex */
public class LanguageUtil {
    public static final HashMap<String, String> languages = new HashMap<>();
    public static final HashMap<String, Locale> languageLocales = new HashMap<>();

    static {
        languages.put("en", "English");
        languages.put("zh", "中文");
        languages.put("fr", "Français");
        languages.put("de", "Deutsch");
        languages.put("be", "Беларуская");
        languages.put("ru", "Русский язык");
        languages.put("pt", "Português");
        languages.put("pl", "Polska");
        languages.put("it", "Italiana");
        languageLocales.put("en", Locale.ENGLISH);
        languageLocales.put("zh", Locale.SIMPLIFIED_CHINESE);
        languageLocales.put("fr", Locale.FRANCE);
        languageLocales.put("de", Locale.GERMANY);
        languageLocales.put("be", new Locale("be", "BY"));
        languageLocales.put("ru", new Locale("ru", "RU"));
        languageLocales.put("pt", new Locale("pt", "PT"));
        languageLocales.put("pl", new Locale("pl", "PL"));
        languageLocales.put("it", Locale.ITALIAN);
    }
}
