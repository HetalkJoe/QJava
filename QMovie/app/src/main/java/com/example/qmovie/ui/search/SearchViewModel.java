package com.example.qmovie.ui.search;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.qmovie.data.model.Movie;
import com.example.qmovie.data.repository.MovieRepository;
import com.example.qmovie.ui.base.BaseViewModel;
import com.example.qmovie.util.Resource;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.schedulers.Schedulers;
import io.reactivex.rxjava3.subjects.PublishSubject;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class SearchViewModel extends BaseViewModel {

    private final MovieRepository repository = MovieRepository.getInstance();
    private final PublishSubject<String> searchSubject = PublishSubject.create();
    private final MutableLiveData<Resource<List<Movie>>> searchResults = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isInitialState = new MutableLiveData<>(true);

    public SearchViewModel() {
        setupSearchPipeline();
    }

    public LiveData<Resource<List<Movie>>> getSearchResults() {
        return searchResults;
    }

    public LiveData<Boolean> getIsInitialState() {
        return isInitialState;
    }

    public void onSearchTextChanged(String text) {
        searchSubject.onNext(text);
    }

    public void clearSearch() {
        isInitialState.setValue(true);
        searchResults.setValue(null);
    }

    private void setupSearchPipeline() {
        addDisposable(searchSubject
                .debounce(300, TimeUnit.MILLISECONDS)
                .filter(query -> {
                    if (query.trim().isEmpty()) {
                        new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                            isInitialState.setValue(true);
                            searchResults.setValue(null);
                        });
                        return false;
                    }
                    return true;
                })
                .distinctUntilChanged()
                .switchMapSingle(query -> {
                    new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                        isInitialState.setValue(false);
                        searchResults.setValue(Resource.loading());
                    });
                    return repository.searchMovies(query, 1)
                            .subscribeOn(Schedulers.io());
                })
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                        movies -> searchResults.setValue(Resource.success(movies)),
                        error -> searchResults.setValue(Resource.error(error.getMessage()))
                ));
    }
}
