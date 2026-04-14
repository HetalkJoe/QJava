package com.example.qmovie.ui.favorite;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.qmovie.data.local.entity.FavoriteMovie;
import com.example.qmovie.data.repository.MovieRepository;
import com.example.qmovie.rx.RxSchedulers;
import com.example.qmovie.ui.base.BaseViewModel;
import java.util.List;

public class FavoriteViewModel extends BaseViewModel {

    private final MovieRepository repository;
    private final MutableLiveData<List<FavoriteMovie>> favorites = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLimitReached = new MutableLiveData<>(false);

    public FavoriteViewModel() {
        this.repository = MovieRepository.getInstance();
        loadFavorites();
    }

    /** 测试专用：不自动加载，由测试手动触发 */
    FavoriteViewModel(MovieRepository repository) {
        this.repository = repository;
    }

    public LiveData<List<FavoriteMovie>> getFavorites() { return favorites; }
    public LiveData<Boolean> getIsLimitReached() { return isLimitReached; }

    void loadFavorites() {
        addDisposable(repository.getAllFavorites()
                .compose(RxSchedulers.applyFlowableIO())
                .subscribe(list -> {
                    favorites.setValue(list);
                    isLimitReached.setValue(list.size() >= 500);
                }, error -> {}));
    }

    public void removeFavorite(int movieId) {
        addDisposable(repository.removeFavorite(movieId)
                .compose(RxSchedulers.applyCompletableIO())
                .subscribe(() -> {}, error -> {}));
    }
}
