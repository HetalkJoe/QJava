package com.example.qmovie.ui.home;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.qmovie.data.model.Movie;
import com.example.qmovie.data.repository.MovieRepository;
import com.example.qmovie.ui.base.BaseViewModel;
import com.example.qmovie.util.Resource;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.schedulers.Schedulers;
import java.util.ArrayList;
import java.util.List;

public class HomeViewModel extends BaseViewModel {

    private final MovieRepository repository = MovieRepository.getInstance();
    private final MutableLiveData<Resource<List<Movie>>> moviesLiveData = new MutableLiveData<>();
    private final MutableLiveData<Boolean> loadingMore = new MutableLiveData<>(false);

    private int currentPage = 1;
    private boolean isLastPage = false;
    private final List<Movie> allMovies = new ArrayList<>();

    public LiveData<Resource<List<Movie>>> getMoviesLiveData() {
        return moviesLiveData;
    }

    public LiveData<Boolean> getLoadingMore() {
        return loadingMore;
    }

    public boolean isLastPage() {
        return isLastPage;
    }

    public void loadMovies() {
        currentPage = 1;
        isLastPage = false;
        allMovies.clear();
        moviesLiveData.setValue(Resource.loading());
        fetchPage(currentPage, false);
    }

    public void refreshMovies() {
        currentPage = 1;
        isLastPage = false;
        allMovies.clear();
        fetchPage(currentPage, false);
    }

    public void loadMore() {
        if (isLastPage || Boolean.TRUE.equals(loadingMore.getValue())) return;
        loadingMore.setValue(true);
        fetchPage(currentPage, true);
    }

    private void fetchPage(int page, boolean isLoadMore) {
        addDisposable(repository.getNowPlaying(page)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                        movies -> {
                            allMovies.addAll(movies);
                            moviesLiveData.setValue(Resource.success(new ArrayList<>(allMovies)));
                            currentPage++;
                            if (movies.isEmpty()) isLastPage = true;
                            if (isLoadMore) loadingMore.setValue(false);
                        },
                        error -> {
                            if (isLoadMore) {
                                loadingMore.setValue(false);
                            }
                            if (allMovies.isEmpty()) {
                                moviesLiveData.setValue(Resource.error(error.getMessage()));
                            } else {
                                moviesLiveData.setValue(Resource.error(error.getMessage(), new ArrayList<>(allMovies)));
                            }
                        }
                ));
    }
}
