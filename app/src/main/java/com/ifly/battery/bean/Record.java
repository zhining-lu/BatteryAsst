package com.ifly.battery.bean;

import org.litepal.annotation.Column;
import org.litepal.crud.DataSupport;

/* loaded from: classes.dex */
public class Record extends DataSupport {
    private long endTime;
    int id;

    @Column(ignore = true)
    private boolean isHasHeader;
    private long startTime;

    public boolean isHasHeader() {
        return this.isHasHeader;
    }

    public void setHasHeader(boolean z) {
        this.isHasHeader = z;
    }

    public int getId() {
        return this.id;
    }

    public void setId(int i) {
        this.id = i;
    }

    public long getStartTime() {
        return this.startTime;
    }

    public void setStartTime(long j) {
        this.startTime = j;
    }

    public Long getEndTime() {
        return Long.valueOf(this.endTime);
    }

    public void setEndTime(long j) {
        this.endTime = j;
    }
}
