# Quickstart: QMovie App

**Feature**: 001-qmovie-app | **Date**: 2026-04-13

## 前置条件

| 项目 | 要求 |
|------|------|
| Android Studio | Hedgehog (2023.1) 或更新 |
| JDK | 11+ |
| Android SDK | API 28 (min) + API 34 (target) |
| Gradle | 8.x (AGP 8.x) |
| TMDB API Key | 在 [TMDB](https://www.themoviedb.org/settings/api) 注册获取免费 API Key |

## 快速开始

### 1. 创建项目

在 Android Studio 中创建新项目：
- Template: Empty Views Activity
- Language: **Java**
- Minimum SDK: **API 28 (Android 9.0)**
- Package name: `com.example.qmovie`

### 2. 配置 API Key

在项目根目录的 `local.properties` 中添加（此文件已在 .gitignore 中）：

```properties
TMDB_API_KEY=your_api_key_here
```

在 `app/build.gradle` 中读取：

```groovy
android {
    defaultConfig {
        buildConfigField "String", "TMDB_API_KEY", "\"${project.findProperty('TMDB_API_KEY') ?: ''}\""
    }
    buildFeatures {
        buildConfig true
    }
}
```

### 3. 添加依赖

`app/build.gradle`:

```groovy
dependencies {
    // Retrofit + OkHttp
    implementation 'com.squareup.retrofit2:retrofit:2.9.0'
    implementation 'com.squareup.retrofit2:converter-gson:2.9.0'
    implementation 'com.squareup.retrofit2:adapter-rxjava3:2.9.0'
    implementation 'com.squareup.okhttp3:okhttp:4.12.0'
    implementation 'com.squareup.okhttp3:logging-interceptor:4.12.0'
    
    // RxJava 3
    implementation 'io.reactivex.rxjava3:rxjava:3.1.8'
    implementation 'io.reactivex.rxjava3:rxandroid:3.0.2'
    
    // Room
    implementation 'androidx.room:room-runtime:2.6.1'
    implementation 'androidx.room:room-rxjava3:2.6.1'
    annotationProcessor 'androidx.room:room-compiler:2.6.1'
    
    // Lifecycle (ViewModel + LiveData)
    implementation 'androidx.lifecycle:lifecycle-viewmodel:2.7.0'
    implementation 'androidx.lifecycle:lifecycle-livedata:2.7.0'
    
    // UI
    implementation 'com.github.bumptech.glide:glide:4.16.0'
    annotationProcessor 'com.github.bumptech.glide:compiler:4.16.0'
    implementation 'androidx.swiperefreshlayout:swiperefreshlayout:1.1.0'
    
    // Gson
    implementation 'com.google.code.gson:gson:2.10.1'
}
```

### 4. 网络权限

`AndroidManifest.xml`:

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

### 5. 创建包结构

```
com.example.qmovie/
├── app/              → QMovieApp.java
├── data/
│   ├── remote/response/
│   ├── remote/mapper/
│   ├── local/db/
│   ├── local/entity/
│   ├── repository/
│   └── model/
├── ui/
│   ├── home/
│   ├── search/
│   ├── detail/
│   ├── favorite/
│   ├── base/
│   └── adapter/
├── network/
│   ├── interceptor/
│   └── (ApiClient, ApiService, BaseResponse)
├── rx/
└── util/
```

### 6. 验证环境

创建完项目骨架后，写一个最简测试来验证 Retrofit + RxJava 能正常工作：

```java
// 在 MainActivity 或测试中临时调用
ApiClient.getInstance()
    .getApiService()
    .getNowPlaying(1)
    .subscribeOn(Schedulers.io())
    .observeOn(AndroidSchedulers.mainThread())
    .subscribe(
        response -> Log.d("QMovie", "Success: " + response.getResults().size() + " movies"),
        error -> Log.e("QMovie", "Error: " + error.getMessage())
    );
```

如果 Logcat 中看到 "Success: 20 movies"，说明网络层 + RxJava 配置正确。

## 开发阶段顺序

| 阶段 | 内容 | 核心知识点 |
|------|------|-----------|
| 1 | 项目骨架 + 依赖配置 | Gradle, Application |
| 2 | 网络层 (Retrofit + RxJava) | Single, Interceptor, Builder |
| 3 | 基础架构 (Resource, BaseAdapter, BaseViewModel) | Generics, DiffUtil, CompositeDisposable |
| 4 | 首页 | MVVM 基础流, 分页, SwipeRefresh |
| 5 | 搜索页 | debounce, switchMap, filter, distinctUntilChanged |
| 6 | 详情页 | zip 并行请求, onErrorReturn |
| 7 | 收藏页 | Room, Flowable, Completable, ItemTouchHelper |

## 常见问题

**Q: 编译报错找不到 BuildConfig.TMDB_API_KEY？**
A: 确认 `build.gradle` 中配置了 `buildConfigField`，然后 Build → Clean Project → Rebuild。

**Q: 网络请求返回 401？**
A: 检查 `local.properties` 中的 API Key 是否正确，是否在 TMDB 网站上激活。

**Q: Room 编译报错？**
A: 确认使用了 `annotationProcessor`（不是 `kapt`，因为我们用 Java 不是 Kotlin）。
