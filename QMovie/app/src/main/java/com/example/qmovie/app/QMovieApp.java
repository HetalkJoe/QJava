package com.example.qmovie.app;

import android.app.Application;
import android.os.Build;
import android.os.StrictMode;
import com.example.qmovie.BuildConfig;

public class QMovieApp extends Application {

    private static QMovieApp instance;

    @Override
    public void onCreate() {
        super.onCreate();
        instance = this;

        if (BuildConfig.DEBUG) {
            StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder()
                    .detectDiskReads()
                    .detectDiskWrites()
                    .detectNetwork()
                    .penaltyLog()
                    .build());
            StrictMode.setVmPolicy(new StrictMode.VmPolicy.Builder()
                    .detectLeakedClosableObjects()
                    .detectActivityLeaks()
                    .penaltyLog()
                    .build());
        }
    }

    public static QMovieApp getInstance() {
        return instance;
    }
}
