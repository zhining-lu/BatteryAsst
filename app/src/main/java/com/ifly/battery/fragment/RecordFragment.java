package com.ifly.battery.fragment;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.chad.library.adapter.base.BaseQuickAdapter;
import com.chad.library.adapter.base.listener.OnItemLongClickListener;
import com.ifly.battery.MainActivity;
import com.ifly.battery.R;
import com.ifly.battery.adapter.RecordAdapter;
import com.ifly.battery.base.BaseFragment;
import com.ifly.battery.bean.Record;
import com.ifly.battery.bean.VoltPoint;
import com.ifly.battery.ui.HistoryActivity;
import com.ifly.battery.utils.CsvExporter;
import com.ifly.battery.utils.DbExecutor;
import com.ifly.battery.utils.DbTask;
import com.ifly.battery.utils.ThreadPoolUtils;
import com.ifly.battery.utils.TimeUtils;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import org.litepal.crud.DataSupport;

/* loaded from: classes.dex */
public class RecordFragment extends BaseFragment {
    private static final int REQ_WRITE_STORAGE = 10001;
    private RecordAdapter adapter;
    private List<Record> list = new ArrayList();
    RecyclerView mRecyclerView;
    SwipeRefreshLayout swipeRefreshLayout;

    /** 底部「导出全部数据」：置灰 -> 后台线程导出 -> 回主线程恢复并提示 */
    public class ExportAll implements View.OnClickListener {
        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            Button button = (Button) view;
            // 文案全走资源，按钮状态（导出中/导出）也要跟着系统语言走
            String restoreText = view.getContext().getString(R.string.export_all);
            button.setEnabled(false);
            button.setText(R.string.exporting);

            // Android 9 及以下写公共下载目录需要存储权限
            if (Build.VERSION.SDK_INT < 29
                    && ContextCompat.checkSelfPermission(view.getContext(),
                            Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                FragmentActivity activity = RecordFragment.this.getActivity();
                if (activity != null) {
                    ActivityCompat.requestPermissions(activity,
                            new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQ_WRITE_STORAGE);
                    button.setEnabled(true);
                    button.setText(restoreText);
                    Toast.makeText(view.getContext(),
                            "需要存储权限才能写入下载目录，允许后再点一次导出", Toast.LENGTH_LONG).show();
                    return;
                }
            }
            ThreadPoolUtils.execute(new ExportJob(view.getContext(), button, restoreText));
        }
    }

    /** 后台线程：查库 + 写文件 */
    public class ExportJob implements Runnable {
        private final Button btn;
        private final Context ctx;
        private final String restoreText;

        ExportJob(Context context, Button button, String restoreText) {
            this.ctx = context;
            this.btn = button;
            this.restoreText = restoreText;
        }

        @Override // java.lang.Runnable
        public void run() {
            String path;
            try {
                long start = SystemClock.elapsedRealtime();
                path = CsvExporter.exportAll(this.ctx);
                Log.i("CsvExportElapsed", String.valueOf(SystemClock.elapsedRealtime() - start));
            } catch (Throwable t) {
                Log.e("CsvExportJob", Log.getStackTraceString(t));
                path = null;
            }
            new Handler(Looper.getMainLooper()).post(new ExportDone(this.btn, path, this.restoreText));
        }
    }

    /** 回主线程更新按钮与提示 */
    public class ExportDone implements Runnable {
        private final Button btn;
        private final String path;
        private final String restoreText;

        ExportDone(Button button, String path, String restoreText) {
            this.btn = button;
            this.path = path;
            this.restoreText = restoreText;
        }

        @Override // java.lang.Runnable
        public void run() {
            this.btn.setEnabled(true);
            this.btn.setText(this.restoreText);
            String msg = this.path != null
                    ? "已导出：" + this.path
                    : "导出失败：数据库里没有电压数据";
            Toast.makeText(this.btn.getContext(), msg, Toast.LENGTH_LONG).show();
        }
    }

    /** 底部「模拟数据」：开关无设备演示模式，返回值翻译成按钮文案 + Toast */
    public class SimClick implements View.OnClickListener {
        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            FragmentActivity activity = RecordFragment.this.getActivity();
            if (activity == null || !(activity instanceof MainActivity)) {
                return;
            }
            int result = ((MainActivity) activity).toggleSimulation();
            Button button = (Button) view;
            String msg;
            if (result == 1) {
                button.setText(R.string.sim_data);
                msg = "已关闭模拟数据";
            } else if (result == 2) {
                button.setText(R.string.sim_stop);
                msg = "正在使用模拟数据：每 0.6 秒生成一条 5~14V 随机电压";
            } else if (result == 3) {
                msg = "设备已连接，无需模拟数据";
            } else {
                return;
            }
            Toast.makeText(view.getContext(), msg, Toast.LENGTH_LONG).show();
        }
    }

    /** 底部「清理数据」：先确认，确认后后台清空电压明细 + 检测记录，再刷新列表 */
    public class ClearClick implements View.OnClickListener {
        @Override // android.view.View.OnClickListener
        public void onClick(View view) {
            FragmentActivity activity = RecordFragment.this.getActivity();
            if (activity == null || activity.isFinishing()) {
                return;
            }
            new AlertDialog.Builder(activity)
                    .setTitle(R.string.clear_data)
                    .setMessage(R.string.clear_data_confirm)
                    .setNegativeButton(R.string.cancel, null)
                    .setPositiveButton(R.string.confirm, (dialog, which) -> clearData())
                    .show();
        }
    }

    /**
     * 清空 VoltPoint（电压明细）和 Record（检测记录会话）。
     * 只清 VoltPoint 会留下指向空数据的空记录，所以两张表一起删；
     * 一次可能删几十万行，必须排到数据库串行线程，删完回主线程重查列表。
     */
    private void clearData() {
        FragmentActivity activity = getActivity();
        if (activity == null) {
            return;
        }
        String doneMsg = activity.getString(R.string.clear_data_done);
        DbExecutor.execute(() -> {
            DataSupport.deleteAll(VoltPoint.class);
            DataSupport.deleteAll(Record.class);
            DbExecutor.post(() -> {
                if (!isAdded()) {
                    return;
                }
                Toast.makeText(activity, doneMsg, Toast.LENGTH_SHORT).show();
                loadData();
            });
        });
    }

    /** 长按记录条目：打开该小时的历史曲线 */    public class ViewCurve implements OnItemLongClickListener {
        public ViewCurve() {
        }

        @Override // com.chad.library.adapter.base.listener.OnItemLongClickListener
        public boolean onItemLongClick(BaseQuickAdapter baseQuickAdapter, View view, int i) {
            Record record = (Record) baseQuickAdapter.getData().get(i);
            if (record == null) {
                return true;
            }
            Calendar calendar = Calendar.getInstance();
            calendar.setTimeInMillis(record.getStartTime());
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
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

        recordAdapter.setOnItemLongClickListener(new ViewCurve());

        // 底部按钮 -> 导出全部时间段数据
        View exportButton = this.rootView.findViewById(R.id.btn_export);
        if (exportButton != null) {
            exportButton.setOnClickListener(new ExportAll());
        }
        // 「模拟数据」按钮 -> 开关无设备演示模式
        View simButton = this.rootView.findViewById(R.id.btn_sim);
        if (simButton != null) {
            simButton.setOnClickListener(new SimClick());
        }
        // 「清理数据」按钮 -> 确认后清空全部检测数据
        View clearButton = this.rootView.findViewById(R.id.btn_clear);
        if (clearButton != null) {
            clearButton.setOnClickListener(new ClearClick());
        }

        loadData();
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void loadData() {
        this.swipeRefreshLayout.setRefreshing(false);
        this.loadTask.request();
    }

    /** 记录列表：后台查库，回主线程一次性替换（不要先清空再查，RecyclerView 会读到不存在的下标） */
    private final DbTask<List<Record>> loadTask = new DbTask<>(() -> {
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
        return findAll;
    }, records -> {
        if (!isAdded()) {
            return;
        }
        this.list.clear();
        this.list.addAll(records);
        this.adapter.notifyDataSetChanged();
        // 空态提示：没有记录时居中显示"暂无检测记录"
        View empty = this.rootView.findViewById(R.id.tv_empty);
        if (empty != null) {
            empty.setVisibility(records.isEmpty() ? View.VISIBLE : View.GONE);
        }
    });
}
