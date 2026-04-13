package com.example.qmovie.network.interceptor;

import okhttp3.logging.HttpLoggingInterceptor;

public class LogInterceptor {

    public static HttpLoggingInterceptor create() {
        HttpLoggingInterceptor interceptor = new HttpLoggingInterceptor();
        interceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        return interceptor;
    }
}
