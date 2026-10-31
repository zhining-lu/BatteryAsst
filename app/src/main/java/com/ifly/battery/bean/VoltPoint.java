package com.ifly.battery.bean;

import java.io.Serializable;
import org.litepal.crud.DataSupport;

/* loaded from: classes.dex */
public class VoltPoint extends DataSupport implements Serializable {
    public int index;
    public long time;
    public float voltage;
}
