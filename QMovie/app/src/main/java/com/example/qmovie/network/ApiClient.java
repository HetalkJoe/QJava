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

/**
 * 网络客户端单例，负责构建 OkHttp + Retrofit 实例。
 * 拦截器链：ApiKey注入 → 缓存策略 → 日志打印
 */
public class ApiClient {

    private static final String BASE_URL = "https://api.themoviedb.org/3/";
    private static final int CACHE_SIZE = 10 * 1024 * 1024; // 10MB 磁盘缓存
    private static final int TIMEOUT = 15;

    private static volatile ApiClient instance;
    private final ApiService apiService;

    private ApiClient() {
        File cacheDir = new File(QMovieApp.getInstance().getCacheDir(), "http_cache");
        Cache cache = new Cache(cacheDir, CACHE_SIZE);

        // OkHttp 拦截器顺序很重要：先注入参数，再处理缓存，最后打日志
        OkHttpClient client = new OkHttpClient.Builder()
                .cache(cache)
                .addInterceptor(new ApiKeyInterceptor())
                .addInterceptor(new CacheInterceptor())
                .addInterceptor(LogInterceptor.create())
                .connectTimeout(TIMEOUT, TimeUnit.SECONDS)
                .readTimeout(TIMEOUT, TimeUnit.SECONDS)
                .build();

        // RxJava3CallAdapterFactory 让 Retrofit 接口方法可以返回 Single/Completable 等 RxJava 类型
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .addCallAdapterFactory(RxJava3CallAdapterFactory.create())
                .build();

        apiService = retrofit.create(ApiService.class);
    }

    /** 双重检查锁的单例模式 */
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
