# API Contract: TMDB API Usage

**Feature**: 001-qmovie-app | **Date**: 2026-04-13

## Base Configuration

| Property | Value |
|----------|-------|
| Base URL | `https://api.themoviedb.org/3/` |
| Image Base URL | `https://image.tmdb.org/t/p/w500` |
| Auth | Query parameter `api_key={key}` (injected by `ApiKeyInterceptor`) |
| Response Format | JSON |
| Error Strategy | No auto-retry; display error + manual retry button |

## Endpoints

### 1. GET /movie/now_playing

**Used by**: HomeFragment (首页热映列表)

**Request**:

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `api_key` | string | Yes | Auto-injected by interceptor |
| `page` | int | No | Page number (default: 1) |
| `language` | string | No | e.g. "zh-CN" |

**Response** (200 OK):

```json
{
  "page": 1,
  "total_pages": 100,
  "total_results": 2000,
  "results": [
    {
      "id": 12345,
      "title": "Movie Title",
      "overview": "Plot description...",
      "poster_path": "/abc123.jpg",
      "vote_average": 7.5,
      "release_date": "2026-03-15"
    }
  ]
}
```

**Retrofit Interface**:

```java
@GET("movie/now_playing")
Single<MovieResponse> getNowPlaying(@Query("page") int page);
```

---

### 2. GET /search/movie

**Used by**: SearchFragment (搜索页)

**Request**:

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `api_key` | string | Yes | Auto-injected |
| `query` | string | Yes | Search keyword |
| `page` | int | No | Page number (default: 1) |

**Response** (200 OK): Same structure as `/movie/now_playing`

**Retrofit Interface**:

```java
@GET("search/movie")
Single<MovieResponse> searchMovies(@Query("query") String query, @Query("page") int page);
```

---

### 3. GET /movie/{movie_id}

**Used by**: DetailActivity (详情页 — 影片基本信息)

**Request**:

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `movie_id` | int | Yes | Path parameter |
| `api_key` | string | Yes | Auto-injected |

**Response** (200 OK):

```json
{
  "id": 12345,
  "title": "Movie Title",
  "overview": "Plot description...",
  "poster_path": "/abc123.jpg",
  "vote_average": 7.5,
  "release_date": "2026-03-15",
  "runtime": 120,
  "genres": [{"id": 28, "name": "Action"}]
}
```

**Retrofit Interface**:

```java
@GET("movie/{movie_id}")
Single<MovieDto> getMovieDetail(@Path("movie_id") int movieId);
```

---

### 4. GET /movie/{movie_id}/credits

**Used by**: DetailActivity (详情页 — 演员列表)

**Request**:

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `movie_id` | int | Yes | Path parameter |
| `api_key` | string | Yes | Auto-injected |

**Response** (200 OK):

```json
{
  "id": 12345,
  "cast": [
    {
      "id": 6789,
      "name": "Actor Name",
      "character": "Character Name",
      "profile_path": "/def456.jpg"
    }
  ]
}
```

**Retrofit Interface**:

```java
@GET("movie/{movie_id}/credits")
Single<CreditResponse> getMovieCredits(@Path("movie_id") int movieId);
```

---

### 5. GET /movie/{movie_id}/similar

**Used by**: DetailActivity (详情页 — 相似推荐)

**Request**:

| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `movie_id` | int | Yes | Path parameter |
| `api_key` | string | Yes | Auto-injected |

**Response** (200 OK): Same structure as `/movie/now_playing`

**Retrofit Interface**:

```java
@GET("movie/{movie_id}/similar")
Single<MovieResponse> getSimilarMovies(@Path("movie_id") int movieId);
```

## Error Responses

| HTTP Code | Meaning | App Behavior |
|-----------|---------|--------------|
| 200 | Success | Parse and display |
| 401 | Invalid API key | Show "API Key 无效" error |
| 404 | Resource not found | Show "未找到" error |
| 429 | Rate limit exceeded | Show error + manual retry button |
| 500-503 | Server error | Show "服务器错误" + manual retry button |
| Network timeout | No connection | Show "网络不可用" + retry button; display cached data if available |

## Complete ApiService Interface

```java
public interface ApiService {
    
    @GET("movie/now_playing")
    Single<MovieResponse> getNowPlaying(@Query("page") int page);
    
    @GET("search/movie")
    Single<MovieResponse> searchMovies(
        @Query("query") String query, 
        @Query("page") int page
    );
    
    @GET("movie/{movie_id}")
    Single<MovieDto> getMovieDetail(@Path("movie_id") int movieId);
    
    @GET("movie/{movie_id}/credits")
    Single<CreditResponse> getMovieCredits(@Path("movie_id") int movieId);
    
    @GET("movie/{movie_id}/similar")
    Single<MovieResponse> getSimilarMovies(@Path("movie_id") int movieId);
}
```
