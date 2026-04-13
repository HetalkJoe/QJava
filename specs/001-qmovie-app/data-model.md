# Data Model: QMovie

**Feature**: 001-qmovie-app | **Date**: 2026-04-13

## Entity Relationship Diagram

```mermaid
erDiagram
    Movie {
        int id PK "TMDB movie ID (unique)"
        String title "电影标题"
        String overview "剧情简介"
        String posterPath "海报图片路径 (nullable)"
        double voteAverage "评分 0.0-10.0"
        String releaseDate "上映日期 YYYY-MM-DD"
    }
    
    CastMember {
        int id PK "TMDB person ID"
        String name "演员姓名"
        String character "角色名"
        String profilePath "头像路径 (nullable)"
    }
    
    FavoriteMovie {
        int movieId PK "TMDB movie ID (unique)"
        String title "电影标题"
        String posterPath "海报路径 (nullable)"
        double voteAverage "评分"
        long favoritedAt "收藏时间戳 (ms)"
    }
    
    MovieListResponse {
        int page "当前页码"
        int totalPages "总页数"
        int totalResults "总条数"
    }
    
    Movie }o--o{ CastMember : "has cast"
    Movie ||--o| FavoriteMovie : "can be favorited"
    MovieListResponse ||--o{ Movie : "contains"
```

## Entities

### Movie (Domain Model)

内存中的领域模型，由 API 响应映射而来。

| Field | Type | Nullable | Description |
|-------|------|----------|-------------|
| `id` | `int` | No | TMDB movie ID，全局唯一 |
| `title` | `String` | No | 电影标题 |
| `overview` | `String` | No | 剧情简介（可能为空字符串） |
| `posterPath` | `String` | Yes | 海报相对路径，拼接 base URL 后使用 |
| `voteAverage` | `double` | No | 评分 0.0 ~ 10.0 |
| `releaseDate` | `String` | Yes | 上映日期，格式 "YYYY-MM-DD" |

**Identity & Uniqueness**: `id` 字段是 TMDB 分配的唯一标识，在 App 范围内作为主键使用。

### CastMember (Domain Model)

演员信息，从 `/movie/{id}/credits` API 获取。

| Field | Type | Nullable | Description |
|-------|------|----------|-------------|
| `id` | `int` | No | TMDB person ID |
| `name` | `String` | No | 演员真实姓名 |
| `character` | `String` | No | 在影片中扮演的角色名 |
| `profilePath` | `String` | Yes | 头像相对路径 |

**Identity & Uniqueness**: `id` 是 TMDB person ID。一个演员可能在同一部电影中扮演多个角色，但 API 返回的列表中通常每人一条记录。

### FavoriteMovie (Room Entity)

本地 Room 数据库中的收藏记录。

| Field | Type | Nullable | Column | Description |
|-------|------|----------|--------|-------------|
| `movieId` | `int` | No | `movie_id` PK | TMDB movie ID |
| `title` | `String` | No | `title` | 电影标题 |
| `posterPath` | `String` | Yes | `poster_path` | 海报路径 |
| `voteAverage` | `double` | No | `vote_average` | 评分 |
| `favoritedAt` | `long` | No | `favorited_at` | 收藏时间戳 (System.currentTimeMillis()) |

**Identity & Uniqueness**: `movieId` 作为主键，一部电影只能被收藏一次。重复收藏操作通过 `OnConflictStrategy.REPLACE` 处理。

**Capacity Constraint**: 最多 500 条记录。在 Repository 层检查 `SELECT COUNT(*)` 后决定是否允许插入。

**State Transitions**:

```mermaid
stateDiagram-v2
    [*] --> NotFavorited: 初始状态
    NotFavorited --> Favorited: 用户点击收藏 (INSERT)
    Favorited --> NotFavorited: 用户取消收藏 / 左滑删除 (DELETE)
    NotFavorited --> LimitReached: 收藏数 >= 500
    LimitReached --> NotFavorited: 用户删除其他收藏
```

## API Response Models (for Gson deserialization)

这些是直接映射 TMDB API JSON 结构的数据类，与领域模型分离。

### MovieResponse

```java
public class MovieResponse {
    @SerializedName("page")
    private int page;
    
    @SerializedName("total_pages")
    private int totalPages;
    
    @SerializedName("total_results")
    private int totalResults;
    
    @SerializedName("results")
    private List<MovieDto> results;
}
```

### MovieDto (API layer)

```java
public class MovieDto {
    @SerializedName("id")
    private int id;
    
    @SerializedName("title")
    private String title;
    
    @SerializedName("overview")
    private String overview;
    
    @SerializedName("poster_path")
    private String posterPath;
    
    @SerializedName("vote_average")
    private double voteAverage;
    
    @SerializedName("release_date")
    private String releaseDate;
}
```

### CreditResponse

```java
public class CreditResponse {
    @SerializedName("id")
    private int movieId;
    
    @SerializedName("cast")
    private List<CastDto> cast;
}
```

### CastDto (API layer)

```java
public class CastDto {
    @SerializedName("id")
    private int id;
    
    @SerializedName("name")
    private String name;
    
    @SerializedName("character")
    private String character;
    
    @SerializedName("profile_path")
    private String profilePath;
}
```

## Validation Rules

| Entity | Rule | Enforcement |
|--------|------|-------------|
| Movie.id | > 0 | API guarantees positive ID |
| Movie.title | Non-empty | API guarantees non-null title |
| Movie.voteAverage | 0.0 ~ 10.0 | API range, display as-is |
| Movie.posterPath | Nullable | Show placeholder when null |
| FavoriteMovie.movieId | Unique (PK) | Room `@PrimaryKey` |
| FavoriteMovie collection | Max 500 items | Repository-level check before INSERT |
| CastMember.profilePath | Nullable | Show placeholder when null |

## Data Flow Summary

```mermaid
flowchart TD
    API["TMDB API"] -->|"JSON → Gson"| DTO["Response DTOs"]
    DTO -->|"Mapper"| Domain["Domain Models (Movie, Cast)"]
    Domain -->|"LiveData"| UI["UI Layer"]
    
    Domain -->|"收藏操作"| Entity["FavoriteMovie Entity"]
    Entity -->|"Room DAO"| DB["SQLite Database"]
    DB -->|"Flowable"| Domain
    
    API -->|"OkHttp Cache"| Cache["Disk Cache (24h)"]
    Cache -->|"缓存命中"| DTO
```
