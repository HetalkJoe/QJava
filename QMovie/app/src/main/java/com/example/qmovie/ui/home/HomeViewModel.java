package com.example.qmovie.ui.home;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import com.example.qmovie.data.model.Movie;
import com.example.qmovie.data.repository.MovieRepository;
import com.example.qmovie.rx.RxSchedulers;
import com.example.qmovie.ui.base.BaseViewModel;
import com.example.qmovie.util.Resource;
import java.util.ArrayList;
import java.util.List;

/**
 * 首页 ViewModel：管理热映影片的分页加载。
 * allMovies 在内存中累积所有已加载的页，每次网络请求成功后合并并推送给 UI。
 */
public class HomeViewModel extends BaseViewModel {

    private final MovieRepository repository;

    public HomeViewModel() {
        this.repository = MovieRepository.getInstance();
    }

    /** 测试专用：允许注入 mock Repository */
    HomeViewModel(MovieRepository repository) {
        this.repository = repository;
    }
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

    /** 首次加载：重置页码，清空缓存，显示 loading 状态 */
    public void loadMovies() {
        currentPage = 1;
        isLastPage = false;
        allMovies.clear();
        moviesLiveData.setValue(Resource.loading());
        fetchPage(currentPage, false);
    }

    /** 下拉刷新：重置分页但不显示全屏 loading（SwipeRefresh 自带动画） */
    public void refreshMovies() {
        currentPage = 1;
        isLastPage = false;
        allMovies.clear();
        fetchPage(currentPage, false);
    }

    /** 上拉加载更多：防重复请求，到达最后一页后不再请求 */
    public void loadMore() {
        if (isLastPage || Boolean.TRUE.equals(loadingMore.getValue())) return;
        loadingMore.setValue(true);
        fetchPage(currentPage, true);
    }

    private void fetchPage(int page, boolean isLoadMore) {
        addDisposable(repository.getNowPlaying(page)
                .compose(RxSchedulers.applySingleIO())
                .subscribe(
                        movies -> {
                            allMovies.addAll(movies);
                            // 传入新的 ArrayList 副本，确保 DiffUtil 能检测到列表变化
                            moviesLiveData.setValue(Resource.success(new ArrayList<>(allMovies)));
                            currentPage++;
                            if (movies.isEmpty()) isLastPage = true;
                            if (isLoadMore) loadingMore.setValue(false);
                        },
                        error -> {
                            if (isLoadMore) {
                                loadingMore.setValue(false);
                            }
                            // 已有数据时仅 Toast 提示，不清空列表；无数据时显示全屏错误
                            if (allMovies.isEmpty()) {
                                moviesLiveData.setValue(Resource.error(error.getMessage()));
                            } else {
                                moviesLiveData.setValue(Resource.error(error.getMessage(), new ArrayList<>(allMovies)));
                            }
                        }
                ));
    }
}
