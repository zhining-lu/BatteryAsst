package com.ifly.battery.adapter;

import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.viewholder.BaseViewHolder;
import com.ifly.battery.R;
import com.ifly.battery.bean.Record;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/* loaded from: classes.dex */
public class RecordAdapter extends BaseQuickAdapter<Record, BaseViewHolder> {
    public RecordAdapter(List<Record> list) {
        super(R.layout.item_record, list);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.chad.library.adapter.base.BaseQuickAdapter
    public void convert(BaseViewHolder baseViewHolder, Record record) {
        baseViewHolder.setText(R.id.tvStart, baseViewHolder.itemView.getContext().getString(R.string.qdsj) + dateStr(record.getStartTime()));
        baseViewHolder.setText(R.id.tvEnd, baseViewHolder.itemView.getContext().getString(R.string.xhsj) + dateStr(record.getEndTime().longValue()));
        baseViewHolder.setText(R.id.tvDrive, baseViewHolder.itemView.getContext().getString(R.string.xssj) + TimeUnit.MILLISECONDS.toMinutes(record.getEndTime().longValue() - record.getStartTime()) + baseViewHolder.itemView.getContext().getString(R.string.fz));
        if (record.isHasHeader()) {
            baseViewHolder.setVisible(R.id.tvDate, true);
            baseViewHolder.setText(R.id.tvDate, dateStr2(record.getStartTime()));
        } else {
            baseViewHolder.setGone(R.id.tvDate, true);
        }
    }

    public static String dateStr(long j) {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date(j));
    }

    public static String dateStr2(long j) {
        return new SimpleDateFormat("MM-dd").format(new Date(j));
    }
}
