package com.example.qmovie.util;

import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import com.example.qmovie.app.QMovieApp;

public class NetworkUtil {

    public static boolean isNetworkAvailable() {
        ConnectivityManager cm = (ConnectivityManager) QMovieApp.getInstance()
                .getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;
        NetworkInfo info = cm.getActiveNetworkInfo();
        return info != null && info.isConnected();
    }
}
