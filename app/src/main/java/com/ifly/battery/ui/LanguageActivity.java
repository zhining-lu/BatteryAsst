package com.ifly.battery.ui;

import android.content.Intent;
import android.view.View;
import android.widget.TextView;
import com.hjq.language.MultiLanguages;
import com.ifly.battery.MainActivity;
import com.ifly.battery.R;
import com.ifly.battery.base.BaseActivity;
import com.ifly.battery.utils.AppManager;
import com.ifly.battery.utils.LanguageUtil;
import com.ifly.battery.utils.SpUtils;
import java.util.Locale;

/* loaded from: classes.dex */
public class LanguageActivity extends BaseActivity {
    @Override // com.ifly.battery.base.BaseActivity
    protected int getLayoutId() {
        return R.layout.activity_language;
    }

    @Override // com.ifly.battery.base.BaseActivity
    protected void initData() {
        TextView textView = (TextView) findViewById(R.id.tv_1);
        findViewById(R.id.tv_1).setOnClickListener(new View.OnClickListener() { // from class: com.ifly.battery.ui.LanguageActivity.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (MultiLanguages.clearAppLanguage(LanguageActivity.this.getApplicationContext())) {
                    SpUtils.getSp(LanguageActivity.this.getApplicationContext()).put("LANGUAGE", "default");
                    AppManager.getInstance().finishAllActivity();
                    Intent intent = new Intent(LanguageActivity.this.getApplicationContext(), (Class<?>) MainActivity.class);
                    intent.setFlags(268435456);
                    LanguageActivity.this.startActivity(intent);
                    LanguageActivity.this.finish();
                }
            }
        });
        TextView textView2 = (TextView) findViewById(R.id.tv_2);
        TextView textView3 = (TextView) findViewById(R.id.tv_3);
        TextView textView4 = (TextView) findViewById(R.id.tv_4);
        TextView textView5 = (TextView) findViewById(R.id.tv_5);
        TextView textView6 = (TextView) findViewById(R.id.tv_6);
        TextView textView7 = (TextView) findViewById(R.id.tv_7);
        TextView textView8 = (TextView) findViewById(R.id.tv_8);
        TextView textView9 = (TextView) findViewById(R.id.tv_9);
        textView.setTag("en");
        textView2.setTag("zh");
        textView3.setTag("fr");
        textView4.setTag("de");
        textView5.setTag("be");
        textView6.setTag("ru");
        textView7.setTag("pt");
        textView8.setTag("pl");
        textView9.setTag("it");
        TextView[] textViewArr = {textView, textView2, textView3, textView4, textView5, textView6, textView7, textView8, textView9};
        for (int i = 0; i < 9; i++) {
            textViewArr[i].setText(LanguageUtil.languages.get(textViewArr[i].getTag().toString()));
            textViewArr[i].setOnClickListener(new View.OnClickListener() { // from class: com.ifly.battery.ui.LanguageActivity.2
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    Locale locale;
                    if (LanguageUtil.languageLocales.containsKey(view.getTag().toString())) {
                        locale = LanguageUtil.languageLocales.get(view.getTag().toString());
                    } else {
                        locale = Locale.getDefault();
                    }
                    if (MultiLanguages.setAppLanguage(LanguageActivity.this.getApplicationContext(), locale)) {
                        SpUtils.getSp(LanguageActivity.this.getApplicationContext()).put("LANGUAGE", view.getTag().toString());
                        AppManager.getInstance().finishAllActivity();
                        Intent intent = new Intent(LanguageActivity.this.getApplicationContext(), (Class<?>) MainActivity.class);
                        intent.setFlags(268435456);
                        LanguageActivity.this.startActivity(intent);
                        LanguageActivity.this.finish();
                    }
                }
            });
        }
    }

    @Override // com.ifly.battery.base.BaseActivity
    protected void initView() {
        onSetTitle(getString(R.string.device_language));
    }
}
