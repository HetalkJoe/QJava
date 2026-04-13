# Tasks: QMovie Minimal Movie App

**Input**: Design documents from `/specs/001-qmovie-app/`
**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/tmdb-api.md, quickstart.md

**Tests**: 不包含测试任务（Spec 未明确要�?TDD�?

**Organization**: 按用户故事分组，每个故事可独立实现和测试�?

## Format: `[ID] [P?] [Story] Description`

- **[P]**: 可并行执行（不同文件，无依赖�?
- **[Story]**: 所属用户故事（US1, US2, US3, US4�?
- 所有路径均基于 `app/src/main/java/com/example/qmovie/`

---

## Phase 1: Setup (项目初始�?

**Purpose**: 创建 Android 项目骨架、配置所有依赖、建立包结构

- [x] T001 创建 Android 项目，配�?`app/build.gradle` 添加所有依赖（Retrofit 2.9+, OkHttp 4.12+, RxJava 3.1+, RxAndroid 3.0+, Room 2.6+, Glide 4.16+, Gson 2.10+, SwipeRefreshLayout 1.1+, Lifecycle ViewModel/LiveData 2.7+�?
- [x] T002 配置 `build.gradle` 中的 `buildConfigField` 读取 `local.properties` 中的 `TMDB_API_KEY`，启�?`buildFeatures.buildConfig`
- [x] T003 [P] 创建完整包结构（app/, data/remote/response/, data/remote/mapper/, data/local/db/, data/local/entity/, data/repository/, data/model/, ui/home/, ui/search/, ui/detail/, ui/favorite/, ui/base/, ui/adapter/, network/, network/interceptor/, rx/, util/�?
- [x] T004 [P] 添加网络权限�?`app/src/main/AndroidManifest.xml`（INTERNET + ACCESS_NETWORK_STATE�?
- [x] T005 [P] 创建 `colors.xml` 靛青色主题色彩体系（Primary #00695C, PrimaryDark #004D40, Accent #00BFA5 等），创�?`styles.xml` AppTheme（Theme.MaterialComponents.Light.NoActionBar），�?`QMovie/ui.md` 设计规范配置
- [x] T006 创建 Application �?`app/QMovieApp.java`，初始化全局单例（后续阶段填充）

**Checkpoint**: 项目可编译运行，显示空白 Activity

---

## Phase 2: Foundational (基础架构 �?阻塞所有用户故�?

**Purpose**: 核心基础设施，所有用户故事的前置依赖

**⚠️ CRITICAL**: 必须全部完成后才能开始任何用户故�?

### 网络�?

- [x] T007 [P] 创建 API 响应模型 `data/remote/response/MovieResponse.java`（page, totalPages, totalResults, List\<MovieDto\>）和 `data/remote/response/MovieDto.java`（id, title, overview, posterPath, voteAverage, releaseDate），使用 `@SerializedName` 注解
- [x] T008 [P] 创建 API 响应模型 `data/remote/response/CreditResponse.java`（movieId, List\<CastDto\>）和 `data/remote/response/CastDto.java`（id, name, character, profilePath�?
- [x] T009 [P] 创建域模�?`data/model/Movie.java`（id, title, overview, posterPath, voteAverage, releaseDate）和 `data/model/CastMember.java`（id, name, character, profilePath�?
- [x] T010 [P] 创建 DTO→Domain 映射�?`data/remote/mapper/MovieMapper.java`（MovieDto→Movie, List\<MovieDto\>→List\<Movie\>）和 `data/remote/mapper/CastMapper.java`（CastDto→CastMember�?
- [x] T011 创建 Retrofit API 接口 `network/ApiService.java`，定�?5 个端点（getNowPlaying, searchMovies, getMovieDetail, getMovieCredits, getSimilarMovies），所有返回值使�?`Single<T>`
- [x] T012 [P] 创建 `network/interceptor/ApiKeyInterceptor.java`，从 BuildConfig 读取 API Key 并注入到每个请求�?query 参数
- [x] T013 [P] 创建 `network/interceptor/CacheInterceptor.java`，实�?24 小时缓存策略（有网用网络响应，无�?缓存未过期用本地缓存，`max-age=86400`, `max-stale=86400`�?
- [x] T014 [P] 创建 `network/interceptor/LogInterceptor.java`，打印请�?响应日志�?Logcat
- [x] T015 创建 `network/ApiClient.java`，单例模�?+ Builder 模式构建 OkHttpClient（添�?3 个拦截器 + 10MB 缓存目录）和 Retrofit 实例（baseUrl + GsonConverterFactory + RxJava3CallAdapterFactory�?

### RxJava 工具�?

- [x] T016 [P] 创建 `rx/RxSchedulers.java`，封�?`subscribeOn(Schedulers.io()) + observeOn(AndroidSchedulers.mainThread())` 的通用 Transformer 方法
- [x] T017 [P] 创建 `rx/AutoDispose.java`，封�?CompositeDisposable �?add/dispose 操作

### 通用工具�?

- [x] T018 [P] 创建 `util/Resource.java`，泛型封�?Loading/Success/Error 三种状态（`Resource<T>`），包含 status 枚举、data 字段、message 字段、静态工厂方�?
- [x] T019 [P] 创建 `util/AppExecutors.java`，线程池管理（diskIO 单线程、networkIO 3 线程、mainThread Handler），用于�?RxJava 对比学习

### 基础 UI 组件

- [x] T020 [P] 创建 `ui/base/BaseViewModel.java`，封�?`CompositeDisposable` + `addDisposable()` + `onCleared()` 自动 dispose
- [x] T021 [P] 创建 `ui/base/BaseFragment.java`，封装通用 Fragment 基类（ViewBinding 获取、ViewModel 获取模板方法�?
- [x] T022 [P] 创建 `ui/base/BaseActivity.java`，封装通用 Activity 基类
- [x] T023 创建 `ui/adapter/BaseAdapter.java`，泛�?RecyclerView Adapter `BaseAdapter<T, VH>`，集�?`DiffUtil.ItemCallback<T>` �?`ListAdapter`，提�?`onBind(VH, T)` 抽象方法
- [x] T024 创建 `network/BaseResponse.java`，泛型统一响应封装 `BaseResponse<T>`

### 主界面框�?

- [x] T025 创建 `MainActivity.java` + `activity_main.xml`，配�?BottomNavigationView�? �?Tab：首�?搜索/收藏，靛青色选中�?#00695C，灰色未选中 #757575�? Fragment 容器 + Toolbar（靛青背�?#00695C, elevation 0dp�?
- [x] T026 创建 `item_movie.xml` 通用影片列表 Item 布局（左侧海�?80×120dp + 右侧标题 14sp Bold + 评分 12sp + 日期 12sp�?dp divider），�?ui.md 规范配置颜色和间�?

**Checkpoint**: 基础架构就绪 �?App 可运行，显示 3 Tab 底部导航，网络层可发起请�?

---

## Phase 3: User Story 1 �?浏览热映列表 (Priority: P1) 🎯 MVP

**Goal**: 用户打开 App 立即看到热映影片列表，可下拉刷新 + 上拉加载更多

**Independent Test**: 启动 App �?首页显示影片列表 �?下拉刷新 �?滚动到底加载下一�?�?断网显示缓存/错误

### Implementation

- [x] T027 [US1] 创建 `data/repository/MovieRepository.java`，实�?`getNowPlaying(int page)` 方法返回 `Single<List<Movie>>`（调�?ApiService �?MovieMapper 转换），实现网络不可用时的缓存过期提示标�?
- [x] T028 [US1] 创建 `ui/home/HomeViewModel.java`，持�?`MutableLiveData<Resource<List<Movie>>>`，实�?`loadMovies()` 首次加载 + `refreshMovies()` 刷新 + `loadMore()` 分页加载（维�?currentPage 变量），�?`doOnSubscribe/doFinally` 控制 Loading 状态，通过 `addDisposable()` 管理订阅
- [x] T029 [US1] 创建 `ui/adapter/MovieAdapter.java`，继�?`BaseAdapter<Movie, MovieViewHolder>`，实�?`onBind` 绑定海报（Glide 加载 + 占位图）、标题、评分（�?ui.md 颜色规则�?=7 靛青/#00695C, 4~6.9 灰色, <4 红色）、日�?
- [x] T030 [US1] 创建 `ui/home/HomeFragment.java` + `fragment_home.xml`，实�?SwipeRefreshLayout（颜�?#00BFA5�? RecyclerView + 滚动到底监听（OnScrollListener 触发 loadMore�? 观察 LiveData 处理 Loading/Success/Error 三种状�?
- [x] T031 [US1] 实现首页�?Loading 状态（首次居中 ProgressBar 靛青色）、Error 状态（居中错误图标 + 文案 + "点击重试" 按钮靛青色）、Empty 状态（"暂无热映影片"）、加载更多底�?ProgressBar、缓存过期提示条（浅靛青背景 #B2DFDB + "数据可能已过�?�?
- [x] T032 [US1] �?MainActivity 中注�?HomeFragment 到首�?Tab，确保启动后默认显示首页

**Checkpoint**: MVP 完成 �?App 启动显示热映列表，可刷新、分页、离线展示缓�?

---

## Phase 4: User Story 2 �?搜索影片 (Priority: P2)

**Goal**: 用户在搜索页输入关键词，300ms 防抖后自动搜索，旧请求自动取�?

**Independent Test**: 切换到搜�?Tab �?输入 "Inception" �?停顿 300ms �?搜索结果自动展示 �?快速修改为 "Avatar" �?只显�?Avatar 结果

### Implementation

- [x] T033 [US2] �?`MovieRepository.java` 中添�?`searchMovies(String query, int page)` 方法，返�?`Single<List<Movie>>`
- [x] T034 [US2] 创建 `ui/search/SearchViewModel.java`，实�?`PublishSubject<String>` 搜索入口 + `debounce(300ms)` + `filter(非空)` + `distinctUntilChanged()` + `switchMap(发起搜索请求)` �?RxJava 链，结果写入 `LiveData<Resource<List<Movie>>>`
- [x] T035 [US2] 创建 `ui/search/SearchFragment.java` + `fragment_search.xml`，实现搜索框（圆�?22dp 浅靛青背�?#B2DFDB + 搜索图标 #00695C + hint "搜索电影..."�? RecyclerView（复�?MovieAdapter�? TextWatcher 将输入推送到 ViewModel �?PublishSubject
- [x] T036 [US2] 实现搜索页状态：初始状态（居中 "输入关键词搜索电�?）、搜索中（搜索框下方水平 ProgressBar 靛青色细条）、无结果�?未找到相关影�?）、Error 状�?
- [x] T037 [US2] �?MainActivity 中注�?SearchFragment 到搜�?Tab

**Checkpoint**: 搜索功能完成 �?防抖搜索、旧请求取消、状态展示齐�?

---

## Phase 5: User Story 3 �?查看影片详情 (Priority: P2)

**Goal**: 用户点击任意影片，进入详情页查看大海�?+ 简�?+ 演员横向列表 + 相似影片，三个请求并行加�?

**Independent Test**: 从首�?搜索/收藏页点击影�?�?详情页展示完整信�?�?某个子请求失败时部分降级 �?可收�?取消收藏

**Note**: 收藏功能�?Room 持久化依�?Phase 6，本阶段先实现收藏按钮的 UI �?ViewModel 接口预留

### Implementation

- [x] T038 [P] [US3] 创建 `ui/adapter/CastAdapter.java`，横�?RecyclerView Adapter，展示圆形头�?60dp（Glide + 圆形裁剪 + 灰色占位�? 演员�?12sp + 角色�?10sp
- [x] T039 [P] [US3] 创建 `ui/adapter/SimilarMovieAdapter.java`，横�?RecyclerView Adapter，展示小海报 100×150dp + 标题 12sp 最�?2 �?
- [x] T040 [US3] �?`MovieRepository.java` 中添�?`getMovieDetail(int movieId)` 返回 `Single<Movie>`、`getMovieCredits(int movieId)` 返回 `Single<List<CastMember>>`、`getSimilarMovies(int movieId)` 返回 `Single<List<Movie>>`
- [x] T041 [US3] 创建 `ui/detail/DetailViewModel.java`，用 `Single.zip()` 并行发起 3 个请求（详情 + 演员 + 相似），对每个子请求�?`onErrorReturn` 降级（演员失败返回空列表，相似影片失败返回空列表），合并结果写入 LiveData，预�?`toggleFavorite()` �?`isFavorited` LiveData 接口
- [x] T042 [US3] 创建 `ui/detail/DetailActivity.java` + `activity_detail.xml`，实�?ScrollView 布局：Toolbar（靛青背�?+ 返回�?+ "电影详情" + 收藏心形图标白色�? 大海�?280dp + 标题 18sp Bold + 评分靛青�?+ 日期 + 简�?14sp�? 行省�?展开�? "演员" overline 标题 + 横向 RecyclerView + "相似影片" overline 标题 + 横向 RecyclerView
- [x] T043 [US3] 实现详情页状态：全屏 Loading ProgressBar、演员区域独立降级（"演员信息加载失败" 灰色文字）、相似影片区域独立降级、无海报时靛青占位图
- [x] T044 [US3] �?MovieAdapter �?Item 点击事件中启�?DetailActivity，传�?movieId 参数（Intent extra�?

**Checkpoint**: 详情页完�?�?并行加载、部分降级、点击跳转正常（收藏持久化待 Phase 6�?

---

## Phase 6: User Story 4 �?管理收藏影片 (Priority: P3)

**Goal**: 用户可在详情页收�?取消收藏，收藏页实时展示列表，支持左滑删除，上限 500

**Independent Test**: 详情页点收藏 �?收藏 Tab 立即看到 �?左滑删除 �?列表更新 �?收藏 500 部后提示上限

### Implementation

- [x] T045 [P] [US4] 创建 Room Entity `data/local/entity/FavoriteMovie.java`（@Entity, @PrimaryKey movieId, title, posterPath, voteAverage, favoritedAt），�?data-model.md 规范
- [x] T046 [P] [US4] 创建 Room DAO `data/local/db/FavoriteMovieDao.java`，定�?`getAllFavorites()` 返回 `Flowable<List<FavoriteMovie>>`、`getFavoriteById(int movieId)` 返回 `Maybe<FavoriteMovie>`、`getCount()` 返回 `Single<Integer>`、`insert(FavoriteMovie)` 返回 `Completable`、`delete(FavoriteMovie)` 返回 `Completable`、`deleteByMovieId(int movieId)` 返回 `Completable`
- [x] T047 [US4] 创建 Room Database `data/local/db/QMovieDatabase.java`，单例模式，包含 FavoriteMovieDao，在 QMovieApp 中初始化
- [x] T048 [US4] �?`MovieRepository.java` 中添加收藏相关方法：`addFavorite(Movie)` 返回 `Completable`（先�?count�?=500 则返回错误）、`removeFavorite(int movieId)` 返回 `Completable`、`getAllFavorites()` 返回 `Flowable<List<FavoriteMovie>>`、`isFavorited(int movieId)` 返回 `Single<Boolean>`
- [x] T049 [US4] 完善 `DetailViewModel.java` 的收藏逻辑：实�?`toggleFavorite()` 调用 Repository �?add/remove、`checkFavoriteStatus()` 更新 `isFavorited` LiveData、处�?500 上限错误状�?
- [x] T050 [US4] 完善 `DetailActivity.java` 的收藏按钮交互：观察 `isFavorited` LiveData 切换心形图标（实�?空心白色）、点击触�?`toggleFavorite()`、达到上限时 Toast 提示
- [x] T051 [US4] 创建 `ui/favorite/FavoriteViewModel.java`，通过 Repository �?`getAllFavorites()` 获取 `Flowable`，`observeOn(mainThread)` 后写�?`LiveData<List<FavoriteMovie>>`
- [x] T052 [US4] 创建 `ui/favorite/FavoriteFragment.java` + `fragment_favorite.xml`，实�?RecyclerView（复�?改�?MovieAdapter 展示 FavoriteMovie�? ItemTouchHelper 左滑删除（红色背�?#D32F2F + 白色垃圾桶图标）+ 空状态（靛青心形图标 + "还没有收藏影�? + "去首页看�?�? 上限提示条（靛青背景 #00695C + 白色文字 "已达 500 部收藏上�?�?
- [x] T053 [US4] �?MainActivity 中注�?FavoriteFragment 到收�?Tab

**Checkpoint**: 收藏功能完成 �?Room 实时推送、左滑删除�?00 上限、详情页收藏按钮联动

---

## Phase 7: Polish & Cross-Cutting Concerns

**Purpose**: 跨故事的优化和收尾工�?

- [x] T054 [P] 实现全局内存泄漏防护：确认所�?ViewModel（HomeViewModel, SearchViewModel, DetailViewModel, FavoriteViewModel）的 `onCleared()` 正确 dispose CompositeDisposable，特别验�?DetailViewModel �?`Single.zip()` 的订阅在 Activity 销毁时被正确取消，确认 DetailActivity �?dispose �?`onDestroy` 前完�?
- [x] T055 [P] �?Glide 配置全局占位图和错误图（电影海报用靛青占�?#B2DFDB + 胶片图标，演员头像用灰色 #E0E0E0 + 人物图标�?
- [x] T056 [P] 优化 RecyclerView 性能：确认所有列表使�?DiffUtil 局部更新（�?notifyDataSetChanged），设置 `setHasFixedSize(true)`，Glide 图片使用 `override()` 控制尺寸
- [x] T057 在搜索页 Fragment �?`onDestroyView()` 中确�?PublishSubject 相关订阅正确取消，避免内存泄�?
- [x] T058 [P] 添加网络状态检测工具方法到 `util/NetworkUtil.java`，供 CacheInterceptor 判断在线/离线状�?
- [x] T059 统一检查所有页面的 Error 状态重试逻辑：点击重试按�?�?重新发起请求 �?更新状�?
- [x] T060 [P] 集成 LeakCanary debug 依赖�?`app/build.gradle`（debugImplementation），配置 StrictMode �?`QMovieApp.java` �?debug 构建中启用（detectDiskReads, detectDiskWrites, detectNetwork on main thread），用于验证 SC-005（无 ANR）和 SC-007（无内存泄漏�?

---

## Dependencies & Execution Order

### Phase Dependencies

- **Phase 1 (Setup)**: 无依�?�?立即开�?
- **Phase 2 (Foundational)**: 依赖 Phase 1 完成 �?**阻塞所有用户故�?*
- **Phase 3 (US1 首页)**: 依赖 Phase 2 完成
- **Phase 4 (US2 搜索)**: 依赖 Phase 2 完成，可�?Phase 3 并行
- **Phase 5 (US3 详情)**: 依赖 Phase 2 完成，可�?Phase 3/4 并行（收藏按钮预留接口）
- **Phase 6 (US4 收藏)**: 依赖 Phase 2 完成 + Phase 5 �?DetailViewModel 接口预留
- **Phase 7 (Polish)**: 依赖所有用户故事完�?

### User Story Dependencies

```mermaid
graph LR
    P1["Phase 1: Setup"] --> P2["Phase 2: Foundational"]
    P2 --> US1["US1: 首页热映 (P1) 🎯MVP"]
    P2 --> US2["US2: 搜索影片 (P2)"]
    P2 --> US3["US3: 影片详情 (P2)"]
    US3 -->|"收藏接口预留"| US4["US4: 收藏管理 (P3)"]
    US1 --> Polish["Phase 7: Polish"]
    US2 --> Polish
    US3 --> Polish
    US4 --> Polish
```

- **US1 (首页)**: Phase 2 完成后即可开始，无故事间依赖
- **US2 (搜索)**: Phase 2 完成后即可开始，�?US1 独立（复�?MovieAdapter�?
- **US3 (详情)**: Phase 2 完成后即可开始，�?US1/US2 独立（接�?movieId 参数即可�?
- **US4 (收藏)**: 依赖 US3 �?DetailViewModel 收藏接口预留，但 Room 层可独立开�?

### Within Each User Story

- Repository 方法 �?ViewModel �?Fragment/Activity �?状态处�?
- Adapter 可与 ViewModel 并行开发（不同文件�?

### Parallel Opportunities

- **Phase 1**: T003, T004, T005 可并�?
- **Phase 2**: T007~T010 模型类可并行；T012~T014 拦截器可并行；T016~T019 工具类可并行；T020~T022 基类可并�?
- **Phase 3~5**: US1, US2, US3 可并行开发（Phase 2 完成后）
- **Phase 5**: T038, T039 两个 Adapter 可并�?
- **Phase 6**: T045, T046 Entity �?DAO 可并�?

---

## Parallel Example: Phase 2 Foundational

```text
# 批次 1 �?所有模型类（并行）:
T007: MovieResponse + MovieDto
T008: CreditResponse + CastDto
T009: Movie + CastMember (domain)
T010: MovieMapper + CastMapper

# 批次 2 �?所有拦截器（并行）:
T012: ApiKeyInterceptor
T013: CacheInterceptor
T014: LogInterceptor

# 批次 3 �?依赖上面�?
T011: ApiService (depends on T007, T008)
T015: ApiClient (depends on T011, T012, T013, T014)

# 批次 4 �?工具�?+ 基类（并行）:
T016: RxSchedulers
T017: AutoDispose
T018: Resource<T>
T019: AppExecutors
T020: BaseViewModel
T021: BaseFragment
T022: BaseActivity

# 批次 5 �?依赖基类:
T023: BaseAdapter (depends on T020)
T024: BaseResponse
T025: MainActivity + BottomNav
T026: item_movie.xml
```

---

## Implementation Strategy

### MVP First (�?User Story 1)

1. 完成 Phase 1: Setup
2. 完成 Phase 2: Foundational（关键阻塞点�?
3. 完成 Phase 3: US1 首页热映列表
4. **验证**: 启动 App �?看到影片列表 �?下拉刷新 �?上拉加载 �?断网显示缓存
5. MVP 交付�?

### Incremental Delivery

1. Setup + Foundational �?骨架就绪
2. +US1 首页 �?可浏览影片（MVP!�?
3. +US2 搜索 �?可搜索影�?
4. +US3 详情 �?可查看详�?+ 并行请求
5. +US4 收藏 �?完整 App（Room + 实时更新�?
6. +Polish �?性能优化 + 内存检�?

---

## Notes

- [P] 任务 = 不同文件，无依赖，可并行
- [Story] 标签映射�?spec.md 中的用户故事
- 每个用户故事独立可测�?
- 每完成一个任务或逻辑组后建议 commit
- 在每�?Checkpoint 处验证当前故事是否独立可�?
