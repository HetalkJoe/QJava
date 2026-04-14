package com.example.qmovie.ui.search;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.qmovie.data.model.Movie;
import com.example.qmovie.data.repository.MovieRepository;
import com.example.qmovie.rx.RxSchedulers;
import com.example.qmovie.ui.base.BaseViewModel;
import com.example.qmovie.util.Resource;
import io.reactivex.rxjava3.android.schedulers.AndroidSchedulers;
import io.reactivex.rxjava3.schedulers.Schedulers;
import io.reactivex.rxjava3.subjects.PublishSubject;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 搜索页 ViewModel：使用 RxJava 的 PublishSubject 构建响应式搜索管道。
 * 用户输入 → debounce 300ms 防抖 → filter 过滤空串 → distinctUntilChanged 去重
 * → switchMap 发起请求（自动取消上一个未完成的请求）
 */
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

    /** EditText 每次文字变化都推入 Subject，由 RxJava 管道处理节流和去重 */
    public void onSearchTextChanged(String text) {
        searchSubject.onNext(text);
    }

    public void clearSearch() {
        isInitialState.setValue(true);
        searchResults.setValue(null);
    }

    private void setupSearchPipeline() {
        addDisposable(searchSubject
                .debounce(300, TimeUnit.MILLISECONDS)          // 300ms 内无新输入才发起请求
                .filter(query -> {
                    if (query.trim().isEmpty()) {
                        // 输入为空时回到初始状态，在主线程更新 LiveData
                        new android.os.Handler(android.os.Looper.getMainLooper()).post(() -> {
                            isInitialState.setValue(true);
                            searchResults.setValue(null);
                        });
                        return false;
                    }
                    return true;
                })
                .distinctUntilChanged()                        // 内容没变就不重复搜索
                .switchMapSingle(query -> {                    // switchMap 自动取消上一个搜索请求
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
