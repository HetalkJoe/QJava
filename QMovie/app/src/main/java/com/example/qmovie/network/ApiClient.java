package com.example.qmovie.network;

import com.example.qmovie.app.QMovieApp;
import com.example.qmovie.network.interceptor.ApiKeyInterceptor;
import com.example.qmovie.network.interceptor.CacheInterceptor;
import com.example.qmovie.network.interceptor.LogInterceptor;
import java.io.File;
import okhttp3.Cache;
import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava3.RxJava3CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;
import java.util.concurrent.TimeUnit;

public class ApiClient {

    private static final String BASE_URL = "https://api.themoviedb.org/3/";
    private static final int CACHE_SIZE = 10 * 1024 * 1024;
    private static final int TIMEOUT = 15;

    private static volatile ApiClient instance;
    private final ApiService apiService;

    private ApiClient() {
        File cacheDir = new File(QMovieApp.getInstance().getCacheDir(), "http_cache");
        Cache cache = new Cache(cacheDir, CACHE_SIZE);

        OkHttpClient client = new OkHttpClient.Builder()
                .cache(cache)
                .addInterceptor(new ApiKeyInterceptor())
                .addInterceptor(new CacheInterceptor())
                .addInterceptor(LogInterceptor.create())
                .connectTimeout(TIMEOUT, TimeUnit.SECONDS)
                .readTimeout(TIMEOUT, TimeUnit.SECONDS)
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .addCallAdapterFactory(RxJava3CallAdapterFactory.create())
                .build();

        apiService = retrofit.create(ApiService.class);
    }

    public static ApiClient getInstance() {
        if (instance == null) {
            synchronized (ApiClient.class) {
                if (instance == null) {
                    instance = new ApiClient();
                }
            }
        }
        return instance;
    }

    public ApiService getApiService() {
        return apiService;
    }
}
