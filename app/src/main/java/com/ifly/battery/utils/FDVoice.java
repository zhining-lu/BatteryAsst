package com.ifly.battery.utils;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.SoundPool;
import java.lang.ref.WeakReference;

/* loaded from: classes.dex */
public class FDVoice {
    public static final int FD_All_VOICE = 3;
    public static final int FD_CAMERA_VOICE = 1;
    public static final int FD_NONE_VOICE = 0;
    public static final int FD_WARNING_VOICE = 2;
    private boolean isLoadComplete;
    private SoundPool.OnLoadCompleteListener listener = new SoundPool.OnLoadCompleteListener() { // from class: com.ifly.battery.utils.FDVoice.1
        @Override // android.media.SoundPool.OnLoadCompleteListener
        public void onLoadComplete(SoundPool soundPool, int i, int i2) {
            if (i2 == 0) {
                FDVoice.this.isLoadComplete = true;
            }
        }
    };
    private AssetFileDescriptor mRecordVideoFd;
    private AssetFileDescriptor mTakePhotoShutterFd;
    private AssetFileDescriptor mWarningFd;
    private WeakReference<Context> mWeakReference;
    private int recordId;
    private SoundPool soundPool;
    private int takePhotoId;
    private int warningId;

    public FDVoice(Context context, int i) {
        this.takePhotoId = 0;
        this.recordId = 1;
        this.warningId = 2;
        this.mWeakReference = new WeakReference<>(context);
        try {
            SoundPool build = new SoundPool.Builder().setMaxStreams(5).build();
            this.soundPool = build;
            build.setOnLoadCompleteListener(this.listener);
            if (i == 1 || i == 3) {
                this.mTakePhotoShutterFd = this.mWeakReference.get().getAssets().openFd("shutter.wav");
                this.mRecordVideoFd = this.mWeakReference.get().getAssets().openFd("record.wav");
                this.takePhotoId = this.soundPool.load(this.mTakePhotoShutterFd, 1);
                this.recordId = this.soundPool.load(this.mRecordVideoFd, 1);
            }
            if (i == 2 || i == 3) {
                AssetFileDescriptor openFd = this.mWeakReference.get().getAssets().openFd("di.wav");
                this.mWarningFd = openFd;
                this.warningId = this.soundPool.load(openFd, 1);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void playerRecordVideo() {
        ThreadPoolUtils.execute(new Runnable() { // from class: com.ifly.battery.utils.-$$Lambda$FDVoice$vlDMKvL4IxxOKuVptOuO9Bc7Y48
            @Override // java.lang.Runnable
            public final void run() {
                FDVoice.this.lambda$playerRecordVideo$0$FDVoice();
            }
        });
    }

    public /* synthetic */ void lambda$playerRecordVideo$0$FDVoice() {
        try {
            if (this.soundPool == null || !this.isLoadComplete) {
                return;
            }
            this.soundPool.play(this.recordId, 1.0f, 1.0f, 1, 0, 1.0f);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void playerTakePhoto() {
        ThreadPoolUtils.execute(new Runnable() { // from class: com.ifly.battery.utils.-$$Lambda$FDVoice$CBAwBEa3oq_6IUJ9bTO8rDC6e3Q
            @Override // java.lang.Runnable
            public final void run() {
                FDVoice.this.lambda$playerTakePhoto$1$FDVoice();
            }
        });
    }

    public /* synthetic */ void lambda$playerTakePhoto$1$FDVoice() {
        try {
            if (this.soundPool == null || !this.isLoadComplete) {
                return;
            }
            this.soundPool.play(this.takePhotoId, 1.0f, 1.0f, 1, 0, 1.0f);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void playerWarning() {
        ThreadPoolUtils.execute(new Runnable() { // from class: com.ifly.battery.utils.-$$Lambda$FDVoice$Sn3WVoQfMsSouPZ9DWkikF0Q4UY
            @Override // java.lang.Runnable
            public final void run() {
                FDVoice.this.lambda$playerWarning$2$FDVoice();
            }
        });
    }

    public /* synthetic */ void lambda$playerWarning$2$FDVoice() {
        try {
            if (this.soundPool == null || !this.isLoadComplete) {
                return;
            }
            this.soundPool.play(this.warningId, 1.0f, 1.0f, 1, 0, 1.0f);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void release() {
        try {
            if (this.soundPool != null) {
                this.soundPool.release();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
