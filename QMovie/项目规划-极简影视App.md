# QMovie -- 极简影视 App 实践项目规划

## 设计原则

- UI 极简朴素：纯原生控件，不用任何 UI 框架，不追求美观
- 功能最小化：只做能覆盖知识点的功能，砍掉一切多余模块
- 知识点最大化：每个功能都要有明确的"练的是什么"

---

## 一、功能模块（仅 4 个页面）

```mermaid
graph TD
    subgraph pages [四个页面]
        A["首页 HomeFragment -- 热映列表 + 搜索入口"]
        B["搜索页 SearchFragment -- 关键词搜索影片"]
        C["详情页 DetailActivity -- 影片详情 + 演员 + 相似推荐"]
        D["收藏页 FavoriteFragment -- 本地收藏列表"]
    end
    
    A -->|点击影片| C
    B -->|点击影片| C
    D -->|点击影片| C
    A <-->|底部Tab| B
    A <-->|底部Tab| D
```

### 各页面功能与对应知识点

| 页面 | 功能（极简） | 练什么 |
|------|-------------|--------|
| **首页** | 一个 RecyclerView 展示热映列表，下拉刷新 + 上拉加载更多 | Retrofit + RxJava + MVVM + RecyclerView + DiffUtil + 分页 |
| **搜索页** | 一个 EditText + 一个 RecyclerView，输入后自动搜索 | RxJava debounce 防抖 + RxJava 操作符处理结果 + 线程调度 |
| **详情页** | 影片信息 + 演员列表（横向 RecyclerView）+ 相似影片列表 | RxJava zip 并行请求 + 多 LiveData 协调 |
| **收藏页** | 本地收藏列表，可增删 | Room + RxJava 观察数据变化 + Completable 异步写入 |

---

## 二、项目架构（MVVM）

```mermaid
graph TD
    subgraph ui [UI Layer]
        Activity["Activity / Fragment"]
    end
    
    subgraph vm [ViewModel Layer]
        ViewModel["ViewModel + LiveData"]
    end
    
    subgraph repo [Repository Layer]
        Repository["Repository"]
    end
    
    subgraph data [Data Layer]
        Remote["RemoteDataSource -- Retrofit + OkHttp"]
        Local["LocalDataSource -- Room + SharedPreferences"]
    end

    Activity -->|"观察 LiveData"| ViewModel
    ViewModel -->|"调用"| Repository
    Repository -->|"RxJava Single"| Remote
    Repository -->|"RxJava Flowable"| Local
```

---

## 三、包结构

```
com.example.qmovie/
  app/              -- Application 类（单例初始化）
  data/
    remote/          -- Retrofit API 接口、网络响应模型
    local/           -- Room 数据库、DAO、Entity
    repository/      -- Repository（协调远程和本地数据）
    model/           -- 业务模型（Movie, Cast 等）
  ui/
    home/            -- HomeFragment + HomeViewModel
    search/          -- SearchFragment + SearchViewModel
    detail/          -- DetailActivity + DetailViewModel
    favorite/        -- FavoriteFragment + FavoriteViewModel
    base/            -- BaseActivity, BaseFragment（泛型封装）
    adapter/         -- 通用 RecyclerView Adapter（泛型）
  network/
    ApiClient.java   -- Retrofit 单例（单例模式）
    ApiService.java  -- API 接口定义（返回 RxJava Single）
    interceptor/     -- 缓存拦截器、日志拦截器
    BaseResponse.java -- 泛型统一响应封装
  rx/
    RxSchedulers.java -- RxJava 线程调度封装（applySingleIO/applyCompletableIO/applyFlowableIO）
  util/
    AppExecutors.java -- 线程池管理（仍保留，用于非 Rx 场景对比学习）
    Resource.java     -- 封装 Loading/Success/Error 状态（泛型）
```

---

## 四、知识点与代码对应关系

### 4.1 网络层（Retrofit + RxJava + OkHttp + 泛型）

- `ApiService.java`：用 Retrofit 注解定义 TMDB API，返回值统一使用 `Single<T>`（表示单次请求结果）
- `ApiClient.java`：单例模式创建 Retrofit 实例，Builder 模式配置 OkHttpClient，添加 `RxJava3CallAdapterFactory`
- `BaseResponse<T>`：泛型统一包装网络响应
- `CacheInterceptor`：OkHttp 拦截器实现离线缓存
- `LogInterceptor`：日志拦截器

### 4.2 RxJava 响应式编程

这是本项目新增的核心知识点，RxJava 贯穿整个数据流：

| RxJava 概念 | 在哪练 | 说明 |
|------------|--------|------|
| `Single` | 网络请求返回值 | 所有 API 接口统一返回 Single（单次结果，比 Observable 更语义化） |
| `subscribeOn` / `observeOn` | 所有异步操作 | IO 线程请求，主线程更新 UI |
| `map` / `flatMap` | Repository 数据转换 | 将网络模型转为 UI 模型 |
| `zip` | 详情页并行请求 | 合并多个请求的结果 |
| `debounce` | 搜索防抖 | 替代 Handler.postDelayed |
| `switchMap` | 搜索请求 | 取消旧请求，只保留最新的 |
| `filter` / `distinctUntilChanged` | 搜索输入过滤 | 空字符串不发请求，重复不发 |
| `Flowable` | Room 数据库观察 | 支持背压的数据流 |
| `Completable` | 收藏写入操作 | 无返回值的异步操作 |
| `CompositeDisposable` | 生命周期管理 | onDestroy 统一取消订阅，防止内存泄漏 |
| `Resource<T>` 状态管理 | Loading 状态 | 订阅前手动 `setValue(Resource.loading())`，回调中设 success/error |
| 错误处理 `onErrorReturnItem` | 详情页降级处理 | 演员/相似影片请求失败时返回空列表，不影响主详情展示 |
| `flatMapCompletable` | 收藏写入 | Single 结果转 Completable 后续操作（如上限判断后插入） |
| `Maybe` + `defaultIfEmpty` | 收藏状态查询 | 数据库无记录时 Maybe 为空，兜底返回 false |

### 4.3 MVVM 架构（ViewModel + LiveData + RxJava + Repository）

- 每个页面对应一个 ViewModel，内部用 RxJava 处理异步逻辑，通过 `LiveData<Resource<T>>` 暴露给 UI
- `Resource<T>` 用泛型封装三种状态：Loading / Success / Error
- Repository 返回 RxJava 类型（`Single` / `Flowable` / `Completable`），ViewModel 通过 `.compose(RxSchedulers)` 调度线程后转为 LiveData
- Fragment/Activity 仅观察 LiveData，不直接接触 RxJava（保持 UI 层简洁）

> RxJava 和 LiveData 的分工：RxJava 负责**数据处理管道**（线程切换、转换、合并、防抖），LiveData 负责**生命周期安全的 UI 通知**。

### 4.4 多线程与线程池

- `AppExecutors.java`：统一线程池（保留，用于与 RxJava 对比学习）
- `RxSchedulers.java`：通过 `SingleTransformer` / `CompletableTransformer` / `FlowableTransformer` 封装线程调度，配合 `.compose()` 使用
- 搜索防抖：RxJava `debounce(300, TimeUnit.MILLISECONDS)` 替代 Handler.postDelayed
- 详情页：RxJava `zip()` 并行请求影片详情 + 演员 + 相似影片

### 4.5 RecyclerView 优化

- `BaseAdapter<T, VH>`：泛型封装的通用 Adapter
- 使用 DiffUtil.ItemCallback 实现高效局部更新（非 notifyDataSetChanged）
- ListAdapter 替代传统 Adapter

### 4.6 本地存储（Room + RxJava）

- Room 数据库存储收藏影片
- DAO 返回 `Flowable<List<Movie>>`（支持背压的实时观察），数据变化自动推送
- 写入操作返回 `Completable`，在 IO 线程执行
- SharedPreferences 存储 API Key 和简单配置

### 4.7 内存管理

- `CompositeDisposable`：ViewModel 中统一管理所有 RxJava 订阅，`onCleared()` 时调用 `dispose()` 一键取消
- 静态内部类 Handler + WeakReference（保留，作为对比学习）
- ViewModel 自动管理生命周期，避免泄漏

### 4.8 设计模式汇总

| 模式 | 用在哪 |
|------|--------|
| 单例 | ApiClient、AppExecutors、Room Database |
| 观察者 | RxJava Single/Flowable 订阅、LiveData 通知 UI |
| Builder | OkHttpClient.Builder、Retrofit.Builder、AlertDialog |
| 工厂 | Fragment 工厂方法 newInstance() |
| 适配器 | RecyclerView.Adapter |
| 策略 | 缓存策略（有网/无网不同行为） |
| 装饰器 | OkHttp Interceptor 链、RxJava 操作符链式组合 |
| 责任链 | OkHttp Interceptor 链、RxJava 操作符管道 |

---

## 五、TMDB API 使用（仅 5 个接口）

| 接口 | 用途 | 页面 |
|------|------|------|
| `GET /movie/now_playing` | 正在热映列表（分页） | 首页 |
| `GET /search/movie` | 搜索影片 | 搜索页 |
| `GET /movie/{id}` | 影片详情 | 详情页 |
| `GET /movie/{id}/credits` | 演员表 | 详情页 |
| `GET /movie/{id}/similar` | 相似影片 | 详情页 |

- BaseUrl: `https://api.themoviedb.org/3/`
- 图片 BaseUrl: `https://image.tmdb.org/t/p/w500`
- 所有请求需要带 `api_key` 参数（通过 OkHttp 拦截器统一注入）

---

## 六、依赖库（仅必要的）

| 库 | 用途 | 为什么需要 |
|----|------|-----------|
| Retrofit 2 | 网络请求 | 核心练习点 |
| OkHttp 3 | HTTP 客户端 | Retrofit 底层 + 拦截器 |
| Gson | JSON 解析 | Retrofit Converter |
| **RxJava 3** | 响应式异步编程 | 核心练习点：线程调度、数据流处理、防抖、并行请求 |
| **RxAndroid** | RxJava 的 Android 扩展 | 提供 `AndroidSchedulers.mainThread()` |
| **Retrofit RxJava3 Adapter** | Retrofit + RxJava 桥接 | 让 Retrofit 接口返回 Single/Completable 等 RxJava 类型 |
| Glide | 图片加载 | 海报图片（一行代码搞定，不是练习重点） |
| Room + RxRoom | 本地数据库 | 收藏功能，DAO 返回 Flowable/Completable |
| SwipeRefreshLayout | 下拉刷新 | 首页刷新（一个控件搞定） |

**不使用**：Dagger/Hilt、DataBinding、Navigation 等 -- 保持纯 Java + 原生方式，聚焦 RxJava + MVVM。

---

## 七、UI 设计（极简风）

- **首页**：SwipeRefreshLayout + RecyclerView（每个 item 只有海报缩略图 + 标题 + 评分）
- **搜索页**：顶部 EditText + 下方 RecyclerView（复用首页 item 布局）
- **详情页**：ScrollView 内垂直排列（海报 + 标题 + 简介 + 横向演员列表 + 相似影片列表），一个收藏按钮
- **收藏页**：RecyclerView（复用首页 item 布局），左滑删除
- **底部导航**：BottomNavigationView（3 个 Tab：首页/搜索/收藏）
- 全部用原生控件，不用自定义 View

---

## 八、RxJava 数据流全景图

```mermaid
graph LR
    subgraph search [搜索页数据流]
        ET["EditText 输入"] -->|PublishSubject| A1["debounce 300ms"]
        A1 --> A2["filter 非空"]
        A2 --> A3["distinctUntilChanged"]
        A3 --> A4["switchMap 发起搜索请求"]
        A4 --> A5["subscribeOn IO"]
        A5 --> A6["observeOn Main"]
        A6 --> A7["LiveData 更新 UI"]
    end

    subgraph detail [详情页数据流]
        B1["Single 影片详情"] --> Z["zip 合并"]
        B2["Single 演员表"] --> Z
        B3["Single 相似影片"] --> Z
        Z --> B4["onErrorReturn 降级"]
        B4 --> B5["LiveData 更新 UI"]
    end

    subgraph fav [收藏页数据流]
        C1["Room DAO"] -->|"Flowable 实时推送"| C2["observeOn Main"]
        C2 --> C3["LiveData 更新列表"]
        C4["收藏操作"] -->|"Completable"| C5["subscribeOn IO"]
    end
```

---

## 九、实施顺序（7 个阶段，由底层到 UI）

### 阶段 1：项目骨架
- 创建 Android 项目，配置 build.gradle 依赖
- 创建包结构
- 创建 Application 类

### 阶段 2：网络层 + RxJava 基础
- `ApiService.java`：定义 5 个 TMDB API 接口，返回值用 `Single<T>`（Retrofit + RxJava 注解）
- `ApiClient.java`：单例模式创建 Retrofit 实例 + Builder 模式配置 OkHttpClient + 添加 `RxJava3CallAdapterFactory`
- `ApiKeyInterceptor`：统一注入 api_key 参数
- `CacheInterceptor`：离线缓存拦截器
- `BaseResponse<T>`：泛型统一响应封装
- `RxSchedulers.java`：通过 Transformer 封装 `subscribeOn(io) + observeOn(main)`，支持 Single/Completable/Flowable 三种类型，ViewModel 中通过 `.compose()` 一行完成线程调度
- 数据模型类：MovieResponse、Movie、Cast、CreditResponse 等

### 阶段 3：基础架构
- `AppExecutors.java`：线程池管理（保留用于对比学习）
- `Resource<T>`：Loading / Success / Error 状态封装（泛型）
- `BaseAdapter<T, VH>`：泛型 RecyclerView Adapter + DiffUtil
- `BaseViewModel`：封装 `CompositeDisposable`，提供 `addDisposable()` 方法，`onCleared()` 自动取消订阅

### 阶段 4：首页（RxJava 基础用法）
- `MovieRepository`：返回 `Single<List<Movie>>`（网络请求 + 缓存策略）
- `HomeViewModel`：订阅 RxJava Single，用 `map` 转换数据，用 `Resource<T>` 管理 Loading/Success/Error 状态，结果写入 LiveData
- `HomeFragment`：观察 LiveData，展示 RecyclerView
- 下拉刷新（SwipeRefreshLayout）+ 上拉加载更多（分页）
- **练习重点**：`Single` / `subscribeOn` / `observeOn` / `map` / `CompositeDisposable`

### 阶段 5：搜索页（RxJava 进阶操作符）
- `SearchViewModel`：搜索逻辑
- `SearchFragment`：用 RxJava `PublishSubject` 将 EditText 的文本变化转为响应式数据流
- `debounce(300ms)` 防抖 + `filter` 过滤空字符串 + `distinctUntilChanged` 避免重复请求 + `switchMapSingle` 取消旧请求发起新请求
- **练习重点**：`PublishSubject` / `debounce` / `filter` / `distinctUntilChanged` / `switchMapSingle`

### 阶段 6：详情页（RxJava 并行请求）
- `DetailViewModel`：用 `Single.zip()` 并行发起 3 个请求（详情 + 演员 + 相似影片），合并结果
- 错误处理：`onErrorReturnItem` 降级处理（演员/相似影片失败返回空列表，不影响主详情）
- 收藏操作：`Completable` 异步写入 + `flatMapCompletable` 上限判断
- `DetailActivity`：ScrollView 布局 + 横向演员列表 + Toolbar 收藏按钮
- **练习重点**：`zip` 并行合并 / `onErrorReturnItem` / `Completable` + `compose`

### 阶段 7：收藏页（RxJava + Room）
- Room 数据库：MovieDatabase + MovieDao + FavoriteMovie Entity
- DAO 查询返回 `Flowable<List<FavoriteMovie>>`（数据变化自动推送）
- DAO 写入返回 `Completable`（无返回值的异步操作）
- `FavoriteViewModel` + `FavoriteFragment`
- ItemTouchHelper 实现左滑删除
- **练习重点**：`Flowable`（背压）/ `Completable` / Room 与 RxJava 的集成
