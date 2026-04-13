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

        Single<Movie> detailSingle = repository.getMovieDetail(movieId)
                .subscribeOn(Schedulers.io());
        Single<List<CastMember>> castSingle = repository.getMovieCredits(movieId)
                .subscribeOn(Schedulers.io())
                .onErrorReturnItem(new ArrayList<>());
        Single<List<Movie>> similarSingle = repository.getSimilarMovies(movieId)
                .subscribeOn(Schedulers.io())
                .onErrorReturnItem(new ArrayList<>());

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
