package com.ifly.battery.fragment;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import com.ifly.battery.R;
import com.ifly.battery.base.BaseFragment;
import com.ifly.battery.bean.VoltPoint;
import com.ifly.battery.event.EventMessage;
import com.ifly.battery.ui.Test2Activity;
import com.ifly.battery.utils.ToastUtils;
import com.ifly.battery.view.StripeProgress;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import org.litepal.crud.DataSupport;

/* loaded from: classes.dex */
public class BatteryFragment extends BaseFragment {
    private StripeProgress dsProgress;
    private boolean isCheck;
    private LinearLayout llFirstStep;
    private View page2;
    private View page3;
    private StripeProgress rechartProgress;
    private TextView tvTime;
    private TextView tv_test_result;
    private TextView tv_test_result0;
    private ImageView zz;
    Handler handler = new Handler(Looper.getMainLooper()) { // from class: com.ifly.battery.fragment.BatteryFragment.4
        @Override // android.os.Handler
        public void handleMessage(Message message) {
            super.handleMessage(message);
            BatteryFragment.this.isCheck = true;
            BatteryFragment.this.checkNumber();
        }
    };
    private AnimatorSet animatorSet = new AnimatorSet();
    float maxVoltage = 0.0f;
    private boolean isInitDs = false;

    private void checkNumber2() {
    }

    @Override // com.ifly.battery.base.BaseFragment
    public int getLayoutId() {
        return R.layout.charge_page1;
    }

    @Override // com.ifly.battery.base.BaseFragment
    protected boolean regEvent() {
        return true;
    }

    public static BatteryFragment newInstance() {
        return new BatteryFragment();
    }

    @Override // com.ifly.battery.base.BaseFragment
    public void initView() {
        this.llFirstStep = (LinearLayout) this.rootView.findViewById(R.id.ll_first_step);
        this.zz = (ImageView) this.rootView.findViewById(R.id.zz);
        this.page2 = this.rootView.findViewById(R.id.page2);
        this.tv_test_result = (TextView) this.rootView.findViewById(R.id.tv_test_result);
        this.tv_test_result0 = (TextView) this.rootView.findViewById(R.id.tv_test_result0);
        this.dsProgress = (StripeProgress) this.rootView.findViewById(R.id.dsProgress);
        this.tvTime = (TextView) this.rootView.findViewById(R.id.tv_time);
        this.rechartProgress = (StripeProgress) this.rootView.findViewById(R.id.rechartProgress);
        this.page3 = this.rootView.findViewById(R.id.page3);
        this.rootView.findViewById(R.id.btn_start_test).setOnClickListener(new View.OnClickListener() { // from class: com.ifly.battery.fragment.BatteryFragment.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                List find = DataSupport.where("time > ?", (System.currentTimeMillis() - 5000) + "").find(VoltPoint.class);
                float f = 0.0f;
                for (int i = 0; i < find.size(); i++) {
                    if (((VoltPoint) find.get(i)).voltage > f) {
                        f = ((VoltPoint) find.get(i)).voltage;
                    }
                }
                if (f >= 13.5d) {
                    BatteryFragment.this.page2.setVisibility(0);
                    BatteryFragment.this.page3.setVisibility(8);
                    BatteryFragment.this.handler.sendEmptyMessageDelayed(0, 10000L);
                    return;
                }
                ToastUtils.showToast(BatteryFragment.this.getString(R.string.qdhce));
            }
        });
        this.rootView.findViewById(R.id.btn_retry).setOnClickListener(new View.OnClickListener() { // from class: com.ifly.battery.fragment.BatteryFragment.2
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                List find = DataSupport.where("time > ?", (System.currentTimeMillis() - 5000) + "").find(VoltPoint.class);
                float f = 0.0f;
                for (int i = 0; i < find.size(); i++) {
                    if (((VoltPoint) find.get(i)).voltage > f) {
                        f = ((VoltPoint) find.get(i)).voltage;
                    }
                }
                if (f >= 13.5d) {
                    BatteryFragment.this.isInitDs = false;
                    BatteryFragment.this.page2.setVisibility(8);
                    BatteryFragment.this.page3.setVisibility(8);
                    BatteryFragment.this.isCheck = false;
                    return;
                }
                ToastUtils.showToast(BatteryFragment.this.getString(R.string.qdhce));
            }
        });
        this.rootView.findViewById(R.id.iv_info).setOnClickListener(new View.OnClickListener() { // from class: com.ifly.battery.fragment.BatteryFragment.3
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                BatteryFragment.this.startActivity(new Intent(BatteryFragment.this.getActivity(), (Class<?>) Test2Activity.class));
            }
        });
    }

    @Override // com.ifly.battery.base.BaseFragment
    public void onEventBus(EventMessage eventMessage) {
        super.onEventBus(eventMessage);
        if (eventMessage.getCode() == 102) {
            checkNumber();
            setDs((String) eventMessage.getData());
        }
    }

    @Override // com.ifly.battery.base.BaseFragment
    public void onNetLoad() {
        showSpeedAnim();
    }

    public void showSpeedAnim() {
        View findViewById = this.rootView.findViewById(R.id.zz);
        ObjectAnimator createAnim = createAnim(findViewById, 270.0f, 290.0f, 330.0f);
        ObjectAnimator createAnim2 = createAnim(findViewById, 330.0f, 315.0f, 280.0f);
        ObjectAnimator createAnim3 = createAnim(findViewById, 280.0f, 310.0f, 330.0f);
        ObjectAnimator createAnim4 = createAnim(findViewById, 330.0f, 300.0f, 270.0f);
        this.animatorSet.play(createAnim).before(createAnim2);
        this.animatorSet.play(createAnim3).after(createAnim2);
        this.animatorSet.play(createAnim4).after(createAnim3);
        this.animatorSet.addListener(new Animator.AnimatorListener() { // from class: com.ifly.battery.fragment.BatteryFragment.5
            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
            }

            @Override // android.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                BatteryFragment.this.animatorSet.setStartDelay(200L);
                BatteryFragment.this.animatorSet.start();
            }
        });
        this.animatorSet.start();
    }

    private ObjectAnimator createAnim(View view, float f, float f2, float f3) {
        ObjectAnimator ofFloat = ObjectAnimator.ofFloat(view, "rotation", f, f2, f3);
        ofFloat.setDuration(800L);
        return ofFloat;
    }

    public void stopSpeedAnim() {
        this.animatorSet.cancel();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public synchronized void checkNumber() {
        if (this.isCheck) {
            List find = DataSupport.where("time > ?", (System.currentTimeMillis() - 5000) + "").find(VoltPoint.class);
            for (int i = 0; i < find.size(); i++) {
                if (((VoltPoint) find.get(i)).voltage > this.maxVoltage) {
                    this.maxVoltage = ((VoltPoint) find.get(i)).voltage;
                }
            }
            this.page2.setVisibility(8);
            this.page3.setVisibility(0);
            this.rechartProgress.setProgress((int) ((this.maxVoltage / 16.0f) * 100.0f));
            this.rechartProgress.a(this.maxVoltage, true);
            if (this.maxVoltage < 12.0f) {
                this.rechartProgress.setLevel(StripeProgress.Type.WARNING);
                this.tv_test_result.setText(getString(R.string.gscddyw) + this.maxVoltage + "v," + getString(R.string.dlpd));
            } else {
                this.rechartProgress.setLevel(StripeProgress.Type.NORMAL);
                this.tv_test_result.setText(getString(R.string.gscddyw) + this.maxVoltage + "v," + getString(R.string.dyzc));
            }
            if (this.maxVoltage < 13.5d) {
                ToastUtils.showToast(getString(R.string.qdhce));
            }
            this.tvTime.setText(getTime(new Date()));
            this.isCheck = false;
        }
    }

    private String getTime(Date date) {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(date);
    }

    public void setDs(String str) {
        if (this.isInitDs) {
            return;
        }
        if (Double.parseDouble(str) < 12.0d) {
            this.tv_test_result0.setText(getString(R.string.dsdyw) + Double.parseDouble(str) + "v," + getString(R.string.dlpd));
        } else {
            this.tv_test_result0.setText(getString(R.string.dsdyw) + Double.parseDouble(str) + "v," + getString(R.string.dyzc));
        }
        this.dsProgress.setProgress((int) ((Double.parseDouble(str) / 16.0d) * 100.0d));
        this.dsProgress.a(str, true);
        this.isInitDs = true;
    }
}
