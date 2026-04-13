# Research: QMovie Technology Decisions

**Feature**: 001-qmovie-app | **Date**: 2026-04-13

## 1. RxJava 版本选择

- **Decision**: RxJava 3.1.x + RxAndroid 3.0.x
- **Rationale**: RxJava 3 是当前主流版本，与 RxJava 2 相比改进了 Nullability（不允许 null 值）、新增 Flowable 的背压支持更成熟。RxAndroid 3 提供 `AndroidSchedulers.mainThread()`。项目所有异步操作统一使用 RxJava，不混用 Coroutines（因为是 Java 项目）。
- **Alternatives considered**:
  - RxJava 2：已进入维护模式，不建议新项目使用
  - AsyncTask：已在 API 30 中被废弃
  - 原生 `ExecutorService` + `Handler`：保留 `AppExecutors` 作为对比学习，但主数据流用 RxJava

## 2. Retrofit 与 RxJava 桥接方案

- **Decision**: `adapter-rxjava3` (com.squareup.retrofit2:adapter-rxjava3)
- **Rationale**: 官方提供的 CallAdapter，让 Retrofit 接口直接返回 `Single<T>` / `Observable<T>` / `Completable`。无需手动封装 Call → Observable 的转换。
- **Alternatives considered**:
  - 手动封装 `Call.enqueue()` + `PublishSubject`：代码冗余，容易出错
  - Kotlin Coroutines Adapter：本项目是纯 Java，不适用

## 3. 网络请求返回类型约定

- **Decision**: 网络请求统一使用 `Single<T>`，数据库查询使用 `Flowable<T>`，写入操作使用 `Completable`
- **Rationale**:
  - `Single`：网络请求只有一次成功/失败结果，语义最匹配
  - `Flowable`：Room 数据库的实时观察需要背压支持（数据可能快速变化）
  - `Completable`：收藏的插入/删除操作无返回值
  - `Observable` 保留给搜索场景的 `PublishSubject`（EditText 输入流）
- **Alternatives considered**:
  - 全部使用 `Observable`：语义不精确，Single 更清晰表达"一次性结果"
  - `Maybe`：收藏查询用 Maybe 表示"可能没有结果"，但 Room 对 Flowable 支持更好

## 4. 缓存策略实现

- **Decision**: OkHttp `CacheInterceptor` 实现 24 小时缓存，基于 HTTP Cache-Control header
- **Rationale**: TMDB API 支持标准 HTTP 缓存头。有网时使用网络响应并更新缓存，无网或缓存未过期时使用本地缓存。24 小时过期策略通过 `max-age` 和 `max-stale` 控制。缓存过期且无网时展示旧数据并附带"数据可能过期"提示。
- **Alternatives considered**:
  - Room 缓存所有 API 响应：增加复杂度（需要额外的 Entity/DAO），对学习项目过重
  - 不缓存：不满足离线需求
  - Retrofit `@Headers` 注解：不够灵活，无法根据网络状态动态切换

## 5. 图片加载库

- **Decision**: Glide 4.16+
- **Rationale**: 使用最广泛的 Android 图片加载库，内置内存/磁盘缓存、占位图、错误图、圆角等功能。一行代码加载海报图片，不是本项目的学习重点，选最成熟的方案。
- **Alternatives considered**:
  - Picasso：功能稍弱，社区活跃度不如 Glide
  - Coil：Kotlin-first 库，不适合纯 Java 项目
  - 手动下载 + Bitmap：不必要的复杂度

## 6. 错误处理策略

- **Decision**: 不自动重试，显示错误信息 + 手动重试按钮
- **Rationale**: Clarification 阶段用户确认不需要自动重试。错误场景统一通过 `Resource.Error` 状态传递到 UI 层，UI 显示错误文案和重试按钮。RxJava 的 `onErrorReturn` 用于详情页的部分降级（某个子请求失败不影响整体）。
- **Alternatives considered**:
  - `retry(2)` 自动重试：用户明确选择不需要
  - 全局 ErrorHandler：过度设计，每个 ViewModel 独立处理即可

## 7. 收藏容量上限实现

- **Decision**: 代码层面在 Repository 中检查数量，达到 500 时阻止添加并通知 UI
- **Rationale**: 在 Repository 的 `addFavorite()` 方法中先查询当前数量，达到上限则返回特定错误状态。不在 Room 层做约束（SQLite 不方便做行数限制），而是在业务逻辑层控制。
- **Alternatives considered**:
  - SQLite Trigger：复杂且 Room 对 Trigger 支持有限
  - 不限制：用户选择了设置上限

## 8. 搜索防抖实现

- **Decision**: `PublishSubject` + `debounce(300ms)` + `filter` + `distinctUntilChanged` + `switchMap`
- **Rationale**: 这是 RxJava 搜索防抖的经典组合。`PublishSubject` 作为 EditText 文本变化的事件入口，`debounce` 300ms 防抖，`filter` 过滤空字符串，`distinctUntilChanged` 避免相同查询重复请求，`switchMap` 保证只有最新请求的结果被采纳（旧请求自动取消）。
- **Alternatives considered**:
  - RxBinding `RxTextView.textChanges()`：额外依赖，且 PublishSubject 更能理解底层原理
  - Handler.postDelayed：不够声明式，且作为对比学习保留在文档中

## 9. LiveData 与 RxJava 的衔接

- **Decision**: ViewModel 内部用 RxJava 处理数据流，最终通过 `MutableLiveData.postValue()` 暴露给 UI
- **Rationale**: RxJava 负责数据处理管道（线程切换、变换、合并、防抖），LiveData 负责生命周期安全的 UI 通知。不使用 `LiveDataReactiveStreams`（额外依赖），手动 `subscribe` 并 `postValue` 更清晰可控。
- **Alternatives considered**:
  - `LiveDataReactiveStreams.fromPublisher()`：封装隐藏了订阅细节，不利于学习理解
  - 直接在 UI 层订阅 RxJava：违反 MVVM 原则，UI 层不应处理异步逻辑

## 10. 分页方案

- **Decision**: 手动分页（维护 page 变量，滚动到底触发加载下一页）
- **Rationale**: 使用 RecyclerView.OnScrollListener 检测滚动到底，触发 ViewModel 加载下一页。不使用 Paging 3 Library，因为：(1) Paging 3 是 Kotlin-first，Java 支持体验差；(2) 手动分页更能理解底层逻辑；(3) 只有一个分页列表，不值得引入重量级框架。
- **Alternatives considered**:
  - Paging 3 Library：Kotlin-first 设计，Java API 不友好
  - 无限列表加载全部数据：TMDB API 是分页的，全加载不现实
