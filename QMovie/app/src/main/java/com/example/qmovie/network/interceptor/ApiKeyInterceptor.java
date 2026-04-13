package com.example.qmovie.network.interceptor;

import com.example.qmovie.BuildConfig;
import java.io.IOException;
import okhttp3.HttpUrl;
import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class ApiKeyInterceptor implements Interceptor {

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request original = chain.request();
        HttpUrl url = original.url().newBuilder()
                .addQueryParameter("api_key", BuildConfig.TMDB_API_KEY)
                .addQueryParameter("language", "zh-CN")
                .addQueryParameter("region", "CN")
                .build();
        Request request = original.newBuilder().url(url).build();
        return chain.proceed(request);
    }
}
