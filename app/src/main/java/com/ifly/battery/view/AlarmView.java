package com.ifly.battery.view;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.customview.widget.ViewDragHelper;
import com.ifly.battery.R;
import com.ifly.battery.utils.DpUtils;

/* loaded from: classes.dex */
public class AlarmView extends LinearLayout {
    private a b;
    private TextView c;
    private TextView d;
    private int e;
    private int f;
    ViewDragHelper viewDragHelper;

    public interface a {
        void a(int i);

        void b(int i);
    }

    public AlarmView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.viewDragHelper = ViewDragHelper.create(this, new ViewDragHelper.Callback() { // from class: com.ifly.battery.view.AlarmView.1
            @Override // androidx.customview.widget.ViewDragHelper.Callback
            public boolean tryCaptureView(View view, int i) {
                return true;
            }

            @Override // androidx.customview.widget.ViewDragHelper.Callback
            public int clampViewPositionHorizontal(View view, int i, int i2) {
                int width;
                int measuredWidth;
                if (view == AlarmView.this.c) {
                    if (i < 0) {
                        return 0;
                    }
                    if (i <= AlarmView.this.d.getLeft() - view.getMeasuredWidth()) {
                        return i;
                    }
                    width = AlarmView.this.d.getLeft();
                    measuredWidth = view.getMeasuredWidth();
                } else {
                    if (view != AlarmView.this.d) {
                        return i;
                    }
                    if (i < AlarmView.this.c.getLeft() + AlarmView.this.c.getMeasuredWidth()) {
                        return AlarmView.this.c.getLeft() + AlarmView.this.c.getMeasuredWidth();
                    }
                    if (i <= AlarmView.this.getWidth() - view.getMeasuredWidth()) {
                        return i;
                    }
                    width = AlarmView.this.getWidth();
                    measuredWidth = view.getMeasuredWidth();
                }
                return width - measuredWidth;
            }

            @Override // androidx.customview.widget.ViewDragHelper.Callback
            public int clampViewPositionVertical(View view, int i, int i2) {
                return view.getTop();
            }

            @Override // androidx.customview.widget.ViewDragHelper.Callback
            public void onViewReleased(View view, float f, float f2) {
                int left = ((view.getLeft() + (view.getMeasuredWidth() / 2)) * 10) / AlarmView.this.getWidth();
                AlarmView.this.viewDragHelper.settleCapturedViewAt(((AlarmView.this.getWidth() / 10) * left) + (((AlarmView.this.getWidth() / 10) - view.getMeasuredWidth()) / 2), view.getTop());
                if (view == AlarmView.this.c) {
                    TextView textView = AlarmView.this.c;
                    StringBuilder sb = new StringBuilder();
                    int i = left + 1;
                    sb.append(i * 10);
                    sb.append("%");
                    textView.setText(sb.toString());
                    if (AlarmView.this.b != null) {
                        AlarmView.this.b.a(i);
                    }
                } else if (view == AlarmView.this.d) {
                    TextView textView2 = AlarmView.this.d;
                    StringBuilder sb2 = new StringBuilder();
                    int i2 = left + 1;
                    sb2.append(i2 * 10);
                    sb2.append("%");
                    textView2.setText(sb2.toString());
                    if (AlarmView.this.b != null) {
                        AlarmView.this.b.b(i2);
                    }
                }
                AlarmView.this.invalidate();
            }
        });
    }

    @Override // android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        return this.viewDragHelper.shouldInterceptTouchEvent(motionEvent);
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        this.viewDragHelper.processTouchEvent(motionEvent);
        return true;
    }

    @Override // android.view.View
    protected void onFinishInflate() {
        super.onFinishInflate();
        this.c = (TextView) findViewById(R.id.tv_alarm_value1);
        this.d = (TextView) findViewById(R.id.tv_alarm_value2);
        Drawable drawable = getResources().getDrawable(R.drawable.icon_bell);
        drawable.setBounds(0, 0, DpUtils.a(getContext(), 20.0f, true), DpUtils.a(getContext(), 20.0f, true));
        this.c.setCompoundDrawables(null, null, null, drawable);
        this.c.setCompoundDrawablePadding(DpUtils.a(getContext(), 4.0f, true));
        this.d.setCompoundDrawables(null, null, null, drawable);
        this.d.setCompoundDrawablePadding(DpUtils.a(getContext(), 4.0f, true));
    }

    @Override // android.view.View
    public void computeScroll() {
        super.computeScroll();
        if (this.viewDragHelper.continueSettling(true)) {
            invalidate();
        }
    }

    @Override // android.widget.LinearLayout, android.view.ViewGroup, android.view.View
    protected void onLayout(boolean z, int i, int i2, int i3, int i4) {
        super.onLayout(z, i, i2, i3, i4);
        int paddingLeft = ((i3 - i) - getPaddingLeft()) - getPaddingRight();
        TextView textView = this.c;
        int i5 = paddingLeft / 10;
        textView.setLeft(((this.e - 1) * i5) + ((i5 - textView.getMeasuredWidth()) / 2));
        TextView textView2 = this.c;
        textView2.setRight(((this.e - 1) * i5) + ((i5 - textView2.getMeasuredWidth()) / 2) + this.c.getMeasuredWidth());
        TextView textView3 = this.d;
        textView3.setLeft(((this.f - 1) * i5) + ((i5 - textView3.getMeasuredWidth()) / 2));
        TextView textView4 = this.d;
        textView4.setRight(((i5 - textView4.getMeasuredWidth()) / 2) + (i5 * (this.f - 1)) + this.d.getMeasuredWidth());
        this.c.setText((this.e * 10) + "%");
        this.d.setText((this.f * 10) + "%");
    }

    public void a(int i, int i2) {
        this.e = i;
        this.f = i2;
    }

    public void setAlarmViewListener(a aVar) {
        this.b = aVar;
    }
}
