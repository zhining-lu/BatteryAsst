package com.ifly.battery.bean;

import java.io.Serializable;
import org.litepal.crud.DataSupport;

/* loaded from: classes.dex */
public class VoltPoint extends DataSupport implements Serializable {
    public int index;
    public long time;
    public float voltage;
    /**
     * 数据来源：真机采样写 "BLE:<设备 MAC>"，无设备演示模式写 "SIM"。
     * 加这个字段之前入库的老数据为 null，导出时按 UNKNOWN 输出。
     */
    public String source;
}
