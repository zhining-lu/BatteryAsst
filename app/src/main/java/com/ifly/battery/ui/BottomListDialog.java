package com.ifly.battery.ui;

import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.TextView;
import com.clj.fastble.data.BleDevice;
import com.ifly.battery.R;
import com.ifly.battery.utils.SpUtils;
import java.util.ArrayList;
import java.util.List;

/* loaded from: classes.dex */
public class BottomListDialog extends Dialog {
    static String mac;
    private View mContentView;

    public void addList(List<BleDevice> list) {
    }

    public BottomListDialog(Context context) {
        super(context, R.style.BottomDialog);
        mac = SpUtils.getSp(context).getString("MAC", "");
    }

    public BottomListDialog(Context context, int i) {
        super(context, i);
    }

    protected BottomListDialog(Context context, boolean z, DialogInterface.OnCancelListener onCancelListener) {
        super(context, z, onCancelListener);
    }

    @Override // android.app.Dialog
    public void setContentView(int i) {
        View inflate = LayoutInflater.from(getContext()).inflate(i, (ViewGroup) null);
        this.mContentView = inflate;
        super.setContentView(inflate);
    }

    @Override // android.app.Dialog
    public void setContentView(View view, ViewGroup.LayoutParams layoutParams) {
        this.mContentView = view;
        super.setContentView(view, layoutParams);
    }

    @Override // android.app.Dialog
    public void setContentView(View view) {
        this.mContentView = view;
        super.setContentView(view);
    }

    public static class Builder<T> {
        private boolean cancelable;
        private ListAdapter mAdapter;
        private View mBottom;
        private Context mContext;
        private BottomListDialog mDialog;
        private List<BleDevice> mList;
        private ListView mListView;
        private DialogInterface.OnDismissListener mOnDismissListener;
        private OnItemClickListener mOnItemClickListener;
        private boolean mShowCancel;

        public interface OnItemClickListener {
            void onClick(BottomListDialog bottomListDialog, View view, int i);
        }

        public Builder setOutSideCancelable(boolean z) {
            this.cancelable = z;
            return this;
        }

        public Builder(Context context) {
            this(context, false);
        }

        public Builder(Context context, boolean z) {
            this.cancelable = true;
            this.mContext = context;
            this.mList = new ArrayList();
            this.mShowCancel = z;
        }

        public Builder addList(List<BleDevice> list) {
            this.mList.addAll(list);
            return this;
        }

        public Builder addItem(BleDevice bleDevice) {
            this.mList.add(bleDevice);
            return this;
        }

        public Builder setOnItemClickListener(OnItemClickListener onItemClickListener) {
            this.mOnItemClickListener = onItemClickListener;
            return this;
        }

        public Builder setOnDismissListener(DialogInterface.OnDismissListener onDismissListener) {
            this.mOnDismissListener = onDismissListener;
            return this;
        }

        public BottomListDialog build() {
            this.mDialog = new BottomListDialog(this.mContext);
            View inflate = View.inflate(this.mContext, R.layout.list_dialog, null);
            this.mListView = (ListView) inflate.findViewById(R.id.listview);
            this.mBottom = inflate.findViewById(R.id.ll_bottom);
            View findViewById = inflate.findViewById(R.id.rl_close);
            if (this.mShowCancel) {
                this.mBottom.setVisibility(0);
            } else {
                this.mBottom.setVisibility(8);
            }
            Window window = this.mDialog.getWindow();
            if (window != null) {
                window.getDecorView().setPadding(0, 0, 0, 0);
                window.setWindowAnimations(R.style.picker_view_slide_anim);
                window.setGravity(80);
                window.getDecorView().setPadding(0, 0, 0, 0);
                WindowManager.LayoutParams attributes = window.getAttributes();
                attributes.width = -1;
                attributes.height = -2;
                window.setAttributes(attributes);
            }
            this.mDialog.setCancelable(this.cancelable);
            ListAdapter listAdapter = new ListAdapter();
            this.mAdapter = listAdapter;
            this.mListView.setAdapter((android.widget.ListAdapter) listAdapter);
            this.mDialog.setContentView(inflate, new ViewGroup.LayoutParams(-1, -2));
            DialogInterface.OnDismissListener onDismissListener = this.mOnDismissListener;
            if (onDismissListener != null) {
                this.mDialog.setOnDismissListener(onDismissListener);
            }
            findViewById.setOnClickListener(new View.OnClickListener() { // from class: com.ifly.battery.ui.BottomListDialog.Builder.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    Builder.this.mDialog.dismiss();
                }
            });
            return this.mDialog;
        }

        private static class ViewHolder {
            TextView tvItem;
            TextView tv_status;
            View viewLine;

            private ViewHolder() {
            }
        }

        private class ListAdapter extends BaseAdapter {
            @Override // android.widget.Adapter
            public long getItemId(int i) {
                return i;
            }

            private ListAdapter() {
            }

            private String getContentText(BleDevice bleDevice) {
                return bleDevice == null ? "" : bleDevice.getMac();
            }

            @Override // android.widget.Adapter
            public int getCount() {
                return Builder.this.mList.size();
            }

            @Override // android.widget.Adapter
            public BleDevice getItem(int i) {
                return (BleDevice) Builder.this.mList.get(i);
            }

            @Override // android.widget.Adapter
            public View getView(final int i, View view, ViewGroup viewGroup) {
                ViewHolder viewHolder;
                String contentText = getContentText(getItem(i));
                if (view == null) {
                    view = LayoutInflater.from(Builder.this.mContext).inflate(R.layout.item_bottom_dialog, viewGroup, false);
                    viewHolder = new ViewHolder();
                    viewHolder.viewLine = view.findViewById(R.id.view_line);
                    viewHolder.tvItem = (TextView) view.findViewById(R.id.tv_item);
                    viewHolder.tv_status = (TextView) view.findViewById(R.id.tv_status);
                    view.setTag(viewHolder);
                } else {
                    viewHolder = (ViewHolder) view.getTag();
                }
                if (!TextUtils.isEmpty(BottomListDialog.mac) && contentText.equals(BottomListDialog.mac)) {
                    viewHolder.tv_status.setText("已连接");
                } else {
                    viewHolder.tv_status.setText("");
                }
                viewHolder.tvItem.setText(contentText);
                if (i == Builder.this.mList.size() - 1) {
                    viewHolder.viewLine.setVisibility(8);
                } else {
                    viewHolder.viewLine.setVisibility(0);
                }
                view.setOnClickListener(new View.OnClickListener() { // from class: com.ifly.battery.ui.BottomListDialog.Builder.ListAdapter.1
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view2) {
                        if (Builder.this.mOnItemClickListener != null) {
                            Builder.this.mOnItemClickListener.onClick(Builder.this.mDialog, view2, i);
                        }
                    }
                });
                return view;
            }
        }
    }
}
