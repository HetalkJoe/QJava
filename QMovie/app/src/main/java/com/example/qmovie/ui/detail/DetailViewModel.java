package com.example.qmovie.ui.detail;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.qmovie.data.model.CastMember;
import com.example.qmovie.data.model.Movie;
import com.example.qmovie.data.repository.MovieRepository;
import com.example.qmovie.ui.base.BaseViewModel;
import com.example.qmovie.util.Resource;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.schedulers.Schedulers;
import java.util.ArrayList;
import java.util.List;

/**
 * 详情页 ViewModel：通过 Single.zip 并行请求影片详情、演员、相似影片三个接口，
 * 合并结果后一次性更新 UI。演员和相似影片的失败不影响主详情展示。
 */
public class DetailViewModel extends BaseViewModel {

    private final MovieRepository repository = MovieRepository.getInstance();
    private final MutableLiveData<Resource<Movie>> movieDetail = new MutableLiveData<>();
    private final MutableLiveData<List<CastMember>> castList = new MutableLiveData<>();
    private final MutableLiveData<List<Movie>> similarMovies = new MutableLiveData<>();
    private final MutableLiveData<Boolean> castLoadFailed = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> similarLoadFailed = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> isFavorited = new MutableLiveData<>(false);
    private final MutableLiveData<String> favoriteError = new MutableLiveData<>();

    private Movie currentMovie;

    public LiveData<Resource<Movie>> getMovieDetail() { return movieDetail; }
    public LiveData<List<CastMember>> getCastList() { return castList; }
    public LiveData<List<Movie>> getSimilarMovies() { return similarMovies; }
    public LiveData<Boolean> getCastLoadFailed() { return castLoadFailed; }
    public LiveData<Boolean> getSimilarLoadFailed() { return similarLoadFailed; }
    public LiveData<Boolean> getIsFavorited() { return isFavorited; }
    public LiveData<String> getFavoriteError() { return favoriteError; }

    public void loadMovieDetail(int movieId) {
        movieDetail.setValue(Resource.loading());

        // 三个请求并行发起，演员和相似影片失败时降级为空列表而非整体失败
        Single<Movie> detailSingle = repository.getMovieDetail(movieId)
                .subscribeOn(Schedulers.io());
        Single<List<CastMember>> castSingle = repository.getMovieCredits(movieId)
                .subscribeOn(Schedulers.io())
                .onErrorReturnItem(new ArrayList<>());
        Single<List<Movie>> similarSingle = repository.getSimilarMovies(movieId)
                .subscribeOn(Schedulers.io())
                .onErrorReturnItem(new ArrayList<>());

        // Single.zip：等三个请求全部完成后合并结果，在主线程更新 LiveData
        addDisposable(Single.zip(detailSingle, castSingle, similarSingle,
                (movie, cast, similar) -> new DetailResult(movie, cast, similar))
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                        result -> {
                            currentMovie = result.movie;
                            movieDetail.setValue(Resource.success(result.movie));
                            castList.setValue(result.cast);
                            similarMovies.setValue(result.similar);
                            castLoadFailed.setValue(result.cast.isEmpty());
                            similarLoadFailed.setValue(result.similar.isEmpty());
                        },
                        error -> movieDetail.setValue(Resource.error(error.getMessage()))
                ));

        checkFavoriteStatus(movieId);
    }

    public void checkFavoriteStatus(int movieId) {
        addDisposable(repository.isFavorited(movieId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                        isFav -> isFavorited.setValue(isFav),
                        error -> {}
                ));
    }

    /** 切换收藏状态：已收藏则删除，未收藏则添加。达到上限时通过 favoriteError 通知 UI */
    public void toggleFavorite() {
        if (currentMovie == null) return;
        Boolean fav = isFavorited.getValue();
        if (Boolean.TRUE.equals(fav)) {
            addDisposable(repository.removeFavorite(currentMovie.getId())
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(
                            () -> isFavorited.setValue(false),
                            error -> favoriteError.setValue(error.getMessage())
                    ));
        } else {
            addDisposable(repository.addFavorite(currentMovie)
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(
                            () -> isFavorited.setValue(true),
                            error -> {
                                if (error instanceof MovieRepository.FavoriteLimitReachedException) {
                                    favoriteError.setValue("LIMIT_REACHED");
                                } else {
                                    favoriteError.setValue(error.getMessage());
                                }
                            }
                    ));
        }
    }

    /** 聚合三个并行请求的结果 */
    private static class DetailResult {
        final Movie movie;
        final List<CastMember> cast;
        final List<Movie> similar;
        DetailResult(Movie movie, List<CastMember> cast, List<Movie> similar) {
            this.movie = movie;
            this.cast = cast;
            this.similar = similar;
        }
    }
}
