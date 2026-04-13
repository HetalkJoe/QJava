package com.example.qmovie.ui.favorite;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.qmovie.data.local.entity.FavoriteMovie;
import com.example.qmovie.data.repository.MovieRepository;
import com.example.qmovie.ui.base.BaseViewModel;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.schedulers.Schedulers;
import java.util.List;

public class FavoriteViewModel extends BaseViewModel {

    private final MovieRepository repository = MovieRepository.getInstance();
    private final MutableLiveData<List<FavoriteMovie>> favorites = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLimitReached = new MutableLiveData<>(false);

    public FavoriteViewModel() {
        loadFavorites();
    }

    public LiveData<List<FavoriteMovie>> getFavorites() { return favorites; }
    public LiveData<Boolean> getIsLimitReached() { return isLimitReached; }

    private void loadFavorites() {
        addDisposable(repository.getAllFavorites()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(list -> {
                    favorites.setValue(list);
                    isLimitReached.setValue(list.size() >= 500);
                }, error -> {}));
    }

    public void removeFavorite(int movieId) {
        addDisposable(repository.removeFavorite(movieId)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(() -> {}, error -> {}));
    }
}
