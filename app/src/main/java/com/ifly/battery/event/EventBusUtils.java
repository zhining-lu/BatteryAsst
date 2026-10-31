package com.ifly.battery.event;

import android.os.Bundle;
import org.greenrobot.eventbus.EventBus;

/* loaded from: classes.dex */
public class EventBusUtils {
    private EventBusUtils() {
    }

    public static void register(Object obj) {
        EventBus eventBus = EventBus.getDefault();
        if (eventBus.isRegistered(obj)) {
            return;
        }
        eventBus.register(obj);
    }

    public static void unregister(Object obj) {
        EventBus eventBus = EventBus.getDefault();
        if (eventBus.isRegistered(obj)) {
            eventBus.unregister(obj);
        }
    }

    public static void post(Object obj) {
        EventBus.getDefault().post(obj);
    }

    public static void post(int i, Bundle bundle) {
        EventBus.getDefault().post(new EventMessage(i, bundle));
    }

    public static void postSticky(Object obj) {
        EventBus.getDefault().postSticky(obj);
    }
}
