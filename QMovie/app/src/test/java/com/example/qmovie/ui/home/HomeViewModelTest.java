package com.example.qmovie.ui.home;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.qmovie.data.model.Movie;
import com.example.qmovie.data.repository.MovieRepository;
import com.example.qmovie.testutil.LiveDataTestExtension;
import com.example.qmovie.testutil.RxTestExtension;
import com.example.qmovie.testutil.TestDataFactory;
import com.example.qmovie.util.Resource;
import io.reactivex.rxjava3.core.Single;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * 【教学】HomeViewModel 单元测试
 *
 * ============================================================
 *  这个测试比 RepositoryTest 复杂一步：
 *    - 需要 RxTestExtension（同步化 RxJava 调度器）
 *    - 需要 LiveDataTestExtension（同步化 LiveData）
 *    - 需要 MockitoExtension（自动初始化 @Mock）
 *
 *  多个 @ExtendWith 可以同时使用，它们各自负责不同的"准备工作"。
 *
 *  测试策略：
 *    - Mock 掉 MovieRepository
 *    - 验证 loadMovies / refreshMovies / loadMore 的行为：
 *      LiveData 的值是否正确变化、分页页码是否递增等
 * ============================================================
 */
@ExtendWith({MockitoExtension.class, RxTestExtension.class, LiveDataTestExtension.class})
@DisplayName("HomeViewModel 单元测试")
class HomeViewModelTest {

    @Mock MovieRepository repository;

    private HomeViewModel viewModel;

    @BeforeEach
    void setUp() {
        viewModel = new HomeViewModel(repository);
    }

    @Test
    @DisplayName("loadMovies：成功时 LiveData 应从 LOADING → SUCCESS")
    void loadMovies_success_shouldEmitLoadingThenSuccess() {
        /*
         * 【重点】一个方法调用中 LiveData 会经历多次 setValue：
         *   1. loadMovies() 内部先 setValue(Resource.loading())
         *   2. 网络请求成功后 setValue(Resource.success(movies))
         *
         * 我们用一个 List 记录所有状态变化，最后统一验证。
         */
        List<Resource<List<Movie>>> emitted = new ArrayList<>();

        List<Movie> fakeMovies = TestDataFactory.createMovieList(3);
        when(repository.getNowPlaying(1)).thenReturn(Single.just(fakeMovies));

        // 开始观察（observeForever 不需要 LifecycleOwner，适合测试）
        viewModel.getMoviesLiveData().observeForever(emitted::add);
        // 触发加载
        viewModel.loadMovies();

        /*
         * 因为 RxTestExtension 让所有调度器同步执行，
         * 所以走到这一行时，整个 RxJava 链已经跑完了。
         *
         * emitted 应该收到 2 个值：[LOADING, SUCCESS]
         */
        assertEquals(2, emitted.size(), "应产生 2 次状态变化");
        assertTrue(emitted.get(0).isLoading(), "第 1 次应是 LOADING");
        assertTrue(emitted.get(1).isSuccess(), "第 2 次应是 SUCCESS");
        assertEquals(3, emitted.get(1).getData().size(), "应包含 3 部电影");
    }

    @Test
    @DisplayName("loadMovies：网络失败时 LiveData 应从 LOADING → ERROR")
    void loadMovies_error_shouldEmitLoadingThenError() {
        List<Resource<List<Movie>>> emitted = new ArrayList<>();

        when(repository.getNowPlaying(1))
                .thenReturn(Single.error(new RuntimeException("网络异常")));

        viewModel.getMoviesLiveData().observeForever(emitted::add);
        viewModel.loadMovies();

        assertEquals(2, emitted.size());
        assertTrue(emitted.get(0).isLoading());
        assertTrue(emitted.get(1).isError());
        assertEquals("网络异常", emitted.get(1).getMessage());
    }

    @Test
    @DisplayName("loadMore：应加载下一页并累积数据")
    void loadMore_shouldAppendToExistingData() {
        List<Resource<List<Movie>>> emitted = new ArrayList<>();

        // 第 1 页返回 3 部
        when(repository.getNowPlaying(1))
                .thenReturn(Single.just(TestDataFactory.createMovieList(3)));
        // 第 2 页返回 2 部
        List<Movie> page2 = TestDataFactory.createMovieList(2);
        when(repository.getNowPlaying(2)).thenReturn(Single.just(page2));

        viewModel.getMoviesLiveData().observeForever(emitted::add);

        // 先加载第 1 页
        viewModel.loadMovies();
        // 再加载更多（第 2 页）
        viewModel.loadMore();

        /*
         * emitted 序列：[LOADING, SUCCESS(3部), SUCCESS(5部)]
         *   - loadMovies 产生 LOADING + SUCCESS(3)
         *   - loadMore 产生 SUCCESS(3+2=5)
         */
        Resource<List<Movie>> lastResource = emitted.get(emitted.size() - 1);
        assertTrue(lastResource.isSuccess());
        assertEquals(5, lastResource.getData().size(),
                "两页数据应累积：3 + 2 = 5");
    }

    @Test
    @DisplayName("loadMore：到达最后一页后不应再请求")
    void loadMore_whenLastPage_shouldNotRequest() {
        // 返回空列表，表示已到最后一页
        when(repository.getNowPlaying(1))
                .thenReturn(Single.just(new ArrayList<>()));

        viewModel.getMoviesLiveData().observeForever(r -> {});
        viewModel.loadMovies();

        assertTrue(viewModel.isLastPage(), "空结果应标记为最后一页");

        // 再次 loadMore 不应发起请求
        viewModel.loadMore();
        // getNowPlaying 只应被调用 1 次（loadMovies 那次）
        verify(repository, times(1)).getNowPlaying(anyInt());
    }

    @Test
    @DisplayName("refreshMovies：应重置分页并重新加载")
    void refreshMovies_shouldResetAndReload() {
        // 第一次加载
        when(repository.getNowPlaying(1))
                .thenReturn(Single.just(TestDataFactory.createMovieList(3)));
        viewModel.getMoviesLiveData().observeForever(r -> {});
        viewModel.loadMovies();

        // 刷新时应重新从第 1 页开始
        List<Movie> freshData = TestDataFactory.createMovieList(2);
        when(repository.getNowPlaying(1)).thenReturn(Single.just(freshData));

        List<Resource<List<Movie>>> afterRefresh = new ArrayList<>();
        viewModel.getMoviesLiveData().observeForever(afterRefresh::add);
        viewModel.refreshMovies();

        Resource<List<Movie>> last = afterRefresh.get(afterRefresh.size() - 1);
        assertTrue(last.isSuccess());
        assertEquals(2, last.getData().size(), "刷新后应只有新数据，旧数据被清空");
    }
}
