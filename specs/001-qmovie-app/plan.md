# Implementation Plan: QMovie Minimal Movie App

**Branch**: `001-qmovie-app` | **Date**: 2026-04-13 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/001-qmovie-app/spec.md`

## Summary

QMovie 是一个极简 Android 影视 App，使用 TMDB API 作为数据源，核心目标是实践 Java + Android 原生开发中的高级知识点：MVVM 架构、Retrofit 网络请求、RxJava 3 响应式编程、Room 本地持久化、线程池、Handler、泛型封装和设计模式。App 包含 4 个页面（首页/搜索/详情/收藏），UI 极简，聚焦技术实践。

## Technical Context

**Language/Version**: Java 11 (Android compatible subset), minSdk 28 (Android 9.0), targetSdk 34 (Android 14)
**Primary Dependencies**: Retrofit 2.9+, OkHttp 4.12+, RxJava 3.1+, RxAndroid 3.0+, Room 2.6+, Glide 4.16+, Gson 2.10+, SwipeRefreshLayout 1.1+
**Storage**: Room (SQLite) for favorites, OkHttp disk cache for API responses, SharedPreferences for simple config
**Testing**: JUnit 4 for unit tests, Espresso for UI tests (optional, learning focused)
**Target Platform**: Android 9.0+ (API 28+), Java-only (no Kotlin)
**Project Type**: mobile-app (Android native)
**Performance Goals**: Cold start < 3s, API response rendering < 1s after network, smooth 60fps scrolling, no ANR
**Constraints**: 500 favorites max capacity, 24h cache expiration, no auto-retry on API errors, offline capable via cached data
**Scale/Scope**: Single user, 4 screens, 5 TMDB API endpoints, ~30 Java classes

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

Constitution 文件为模板占位符（项目尚未定义自定义原则），无约束性 gate 条件。

- **Gate Status**: PASS (no custom constitution constraints defined)
- **Post-Phase-1 Re-check**: Will verify after design phase

## Project Structure

### Documentation (this feature)

```text
specs/001-qmovie-app/
├── plan.md              # This file
├── research.md          # Phase 0 output - technology decisions
├── data-model.md        # Phase 1 output - entity model design
├── quickstart.md        # Phase 1 output - developer onboarding guide
├── contracts/           # Phase 1 output - API interface contracts
│   └── tmdb-api.md      # TMDB API contract definition
└── tasks.md             # Phase 2 output (created by /speckit.tasks)
```

### Source Code (repository root)

```text
app/
├── build.gradle                    # Module dependencies
└── src/main/java/com/example/qmovie/
    ├── app/
    │   └── QMovieApp.java          # Application class (singleton init)
    ├── data/
    │   ├── remote/
    │   │   ├── response/           # API response models (MovieResponse, CreditResponse)
    │   │   └── mapper/             # Response-to-domain mappers
    │   ├── local/
    │   │   ├── db/                 # Room database, DAO
    │   │   └── entity/             # Room entities (FavoriteMovie)
    │   ├── repository/             # Repository classes (MovieRepository)
    │   └── model/                  # Domain models (Movie, Cast)
    ├── ui/
    │   ├── home/                   # HomeFragment + HomeViewModel
    │   ├── search/                 # SearchFragment + SearchViewModel
    │   ├── detail/                 # DetailActivity + DetailViewModel
    │   ├── favorite/               # FavoriteFragment + FavoriteViewModel
    │   ├── base/                   # BaseActivity, BaseFragment, BaseViewModel
    │   └── adapter/                # Generic BaseAdapter<T, VH>
    ├── network/
    │   ├── ApiClient.java          # Retrofit singleton (Builder pattern)
    │   ├── ApiService.java         # Retrofit API interface (returns RxJava types)
    │   ├── interceptor/            # ApiKeyInterceptor, CacheInterceptor, LogInterceptor
    │   └── BaseResponse.java       # Generic response wrapper
    ├── rx/
    │   ├── RxSchedulers.java       # subscribeOn/observeOn scheduling helper
    │   └── AutoDispose.java        # CompositeDisposable lifecycle helper
    └── util/
        ├── AppExecutors.java       # Thread pool management (for comparison)
        └── Resource.java           # Loading/Success/Error state wrapper (generic)
```

**Structure Decision**: Mobile App (Android) structure selected. Single-module Android project with MVVM layered architecture: `data/` (repository + remote + local), `ui/` (per-screen feature packages), `network/` (API client), `rx/` (RxJava utilities), `util/` (cross-cutting utilities). No multi-module split — single module keeps the learning project simple.

## Complexity Tracking

No constitution violations to justify. The project intentionally keeps complexity low:
- Single module (no multi-module overhead)
- No DI framework (manual singleton construction)
- No DataBinding (observe LiveData manually)
- No Navigation component (manual Fragment transactions)
