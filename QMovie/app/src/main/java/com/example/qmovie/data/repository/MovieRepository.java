package com.example.qmovie.data.repository;

import com.example.qmovie.data.local.db.FavoriteMovieDao;
import com.example.qmovie.data.local.db.QMovieDatabase;
import com.example.qmovie.data.local.entity.FavoriteMovie;
import com.example.qmovie.data.model.CastMember;
import com.example.qmovie.data.model.Movie;
import com.example.qmovie.data.remote.mapper.CastMapper;
import com.example.qmovie.data.remote.mapper.MovieMapper;
import com.example.qmovie.network.ApiClient;
import com.example.qmovie.network.ApiService;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Single;
import java.util.List;

/**
 * 数据仓库层：统一管理远程 API 和本地数据库的数据访问。
 * ViewModel 只与 Repository 交互，不直接接触 ApiService 或 Dao。
 */
public class MovieRepository {

    private static volatile MovieRepository instance;
    private final ApiService apiService;
    private final FavoriteMovieDao favoriteDao;

    private static final int MAX_FAVORITES = 500;

    private MovieRepository() {
        apiService = ApiClient.getInstance().getApiService();
        favoriteDao = QMovieDatabase.getInstance().favoriteMovieDao();
    }

    /** 测试专用：允许注入 mock 依赖 */
    MovieRepository(ApiService apiService, FavoriteMovieDao favoriteDao) {
        this.apiService = apiService;
        this.favoriteDao = favoriteDao;
    }

    public static MovieRepository getInstance() {
        if (instance == null) {
            synchronized (MovieRepository.class) {
                if (instance == null) {
                    instance = new MovieRepository();
                }
            }
        }
        return instance;
    }

    /** 获取正在热映的影片列表，DTO → Domain 转换在 Mapper 中完成 */
    public Single<List<Movie>> getNowPlaying(int page) {
        return apiService.getNowPlaying(page)
                .map(response -> MovieMapper.toDomainList(response.getResults()));
    }

    public Single<List<Movie>> searchMovies(String query, int page) {
        return apiService.searchMovies(query, page)
                .map(response -> MovieMapper.toDomainList(response.getResults()));
    }

    public Single<Movie> getMovieDetail(int movieId) {
        return apiService.getMovieDetail(movieId)
                .map(MovieMapper::toDomain);
    }

    public Single<List<CastMember>> getMovieCredits(int movieId) {
        return apiService.getMovieCredits(movieId)
                .map(response -> CastMapper.toDomainList(response.getCast()));
    }

    public Single<List<Movie>> getSimilarMovies(int movieId) {
        return apiService.getSimilarMovies(movieId)
                .map(response -> MovieMapper.toDomainList(response.getResults()));
    }

    /**
     * 添加收藏：先检查数量是否达到上限（500），未达上限才执行插入。
     * flatMapCompletable 将 Single<Integer> 的结果转为 Completable 的后续操作。
     */
    public Completable addFavorite(Movie movie) {
        return favoriteDao.getCount()
                .flatMapCompletable(count -> {
                    if (count >= MAX_FAVORITES) {
                        return Completable.error(new FavoriteLimitReachedException());
                    }
                    FavoriteMovie fav = new FavoriteMovie(
                            movie.getId(),
                            movie.getTitle(),
                            movie.getPosterPath(),
                            movie.getVoteAverage(),
                            System.currentTimeMillis()
                    );
                    return favoriteDao.insert(fav);
                });
    }

    public Completable removeFavorite(int movieId) {
        return favoriteDao.deleteByMovieId(movieId);
    }

    /** 返回 Flowable 实现收藏列表的实时观察：数据库变更时自动推送新列表 */
    public Flowable<List<FavoriteMovie>> getAllFavorites() {
        return favoriteDao.getAllFavorites();
    }

    /** Maybe → defaultIfEmpty：数据库无记录时 Maybe 为空，defaultIfEmpty 兜底返回 false */
    public Single<Boolean> isFavorited(int movieId) {
        return favoriteDao.getFavoriteById(movieId)
                .map(fav -> true)
                .defaultIfEmpty(false);
    }

    public Single<Integer> getFavoriteCount() {
        return favoriteDao.getCount();
    }

    public static class FavoriteLimitReachedException extends Exception {
        public FavoriteLimitReachedException() {
            super("Favorite limit reached (500)");
        }
    }
}
