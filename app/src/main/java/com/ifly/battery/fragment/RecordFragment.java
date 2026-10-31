package com.ifly.battery.fragment;

import android.content.Intent;
import android.view.View;
import android.widget.Toast;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.listener.OnItemClickListener;
import com.chad.library.adapter.base.listener.OnItemLongClickListener;
import com.ifly.battery.R;
import com.ifly.battery.adapter.RecordAdapter;
import com.ifly.battery.base.BaseFragment;
import com.ifly.battery.bean.Record;
import com.ifly.battery.ui.HistoryActivity;
import com.ifly.battery.utils.CsvExporter;
import com.ifly.battery.utils.TimeUtils;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import org.litepal.crud.DataSupport;

/* loaded from: classes.dex */
public class RecordFragment extends BaseFragment {
    private RecordAdapter adapter;
    private List<Record> list = new ArrayList();
    RecyclerView mRecyclerView;
    SwipeRefreshLayout swipeRefreshLayout;

    public class ExportClick implements OnItemClickListener {
        public ExportClick() {
        }

        @Override // com.chad.library.adapter.base.listener.OnItemClickListener
        public void onItemClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
            String str;
            Record record = (Record) baseQuickAdapter.getData().get(i);
            if (record == null) {
                String export = CsvExporter.export(view.getContext(), record.getStartTime(), record.getEndTime());
                if (export != null) {
                    str = "已导出：" + export;
                } else {
                    str = "导出失败：该时段没有电压数据";
                }
            } else {
                str = "导出失败：记录为空";
            }
            Toast.makeText(view.getContext(), str, 1).show();
        }
    }

    public class ViewCurve implements OnItemLongClickListener {
        public ViewCurve() {
        }

        @Override // com.chad.library.adapter.base.listener.OnItemLongClickListener
        public boolean onItemLongClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
            Record record = (Record) baseQuickAdapter.getData().get(i);
            if (record != null) {
                return true;
            }
            Calendar calendar = Calendar.getInstance();
            calendar.setTimeInMillis(record.getStartTime());
            calendar.set(12, 0);
            calendar.set(13, 0);
            calendar.set(14, 0);
            long timeInMillis = calendar.getTimeInMillis();
            FragmentActivity activity = RecordFragment.this.getActivity();
            activity.startActivity(new Intent(activity, (Class<?>) HistoryActivity.class).putExtra("hour", timeInMillis));
            return true;
        }
    }

    @Override // com.ifly.battery.base.BaseFragment
    public int getLayoutId() {
        return R.layout.fragment_record;
    }

    @Override // com.ifly.battery.base.BaseFragment
    public void onNetLoad() {
    }

    public static RecordFragment newInstance() {
        return new RecordFragment();
    }

    @Override // com.ifly.battery.base.BaseFragment
    public void initView() {
        this.swipeRefreshLayout = (SwipeRefreshLayout) this.rootView.findViewById(R.id.mSwipeRefreshLayout);
        this.mRecyclerView = (RecyclerView) this.rootView.findViewById(R.id.mRecyclerView);
        this.swipeRefreshLayout.setOnRefreshListener(new SwipeRefreshLayout.OnRefreshListener() { // from class: com.ifly.battery.fragment.RecordFragment.1
            @Override // androidx.swiperefreshlayout.widget.SwipeRefreshLayout.OnRefreshListener
            public void onRefresh() {
                RecordFragment.this.loadData();
            }
        });
        this.mRecyclerView.setLayoutManager(new LinearLayoutManager(getActivity()));
        RecordAdapter recordAdapter = new RecordAdapter(this.list);
        this.adapter = recordAdapter;
        this.mRecyclerView.setAdapter(recordAdapter);
        recordAdapter.setOnItemClickListener(new ExportClick());
        recordAdapter.setOnItemLongClickListener(new ViewCurve());
        loadData();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadData() {
        this.list.clear();
        this.swipeRefreshLayout.setRefreshing(false);
        List findAll = DataSupport.findAll(Record.class, new long[0]);
        Collections.sort(findAll, new Comparator<Record>() { // from class: com.ifly.battery.fragment.RecordFragment.2
            @Override // java.util.Comparator
            public int compare(Record record, Record record2) {
                if (record.getStartTime() > record2.getStartTime()) {
                    return -1;
                }
                return record.getStartTime() == record2.getStartTime() ? 0 : 1;
            }
        });
        for (int i = 0; i < findAll.size(); i++) {
            if (i == 0) {
                ((Record) findAll.get(i)).setHasHeader(true);
            } else if (TimeUtils.dateStr(((Record) findAll.get(i - 1)).getStartTime()).equals(TimeUtils.dateStr(((Record) findAll.get(i)).getStartTime()))) {
                ((Record) findAll.get(i)).setHasHeader(false);
            } else {
                ((Record) findAll.get(i)).setHasHeader(true);
            }
        }
        this.list.addAll(findAll);
        this.adapter.notifyDataSetChanged();
    }
}
