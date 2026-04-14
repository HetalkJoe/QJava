package com.example.qmovie.ui.search;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import com.example.qmovie.data.model.Movie;
import com.example.qmovie.data.repository.MovieRepository;
import com.example.qmovie.testutil.LiveDataTestExtension;
import com.example.qmovie.testutil.RxTestExtension;
import com.example.qmovie.testutil.TestDataFactory;
import com.example.qmovie.util.Resource;
import io.reactivex.rxjava3.core.Single;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * 【教学】SearchViewModel 单元测试
 *
 * ============================================================
 *  难点说明：SearchViewModel 的搜索管道使用了：
 *    debounce(300ms)       → 需要时间流逝才触发
 *    filter(非空)          → 过滤空字符串
 *    distinctUntilChanged  → 相同内容不重复搜索
 *    switchMapSingle       → 取消旧请求
 *    Handler.post(...)     → JVM 中不可用
 *
 *  测试策略：
 *    RxTestExtension 把所有调度器换成 trampoline：
 *    - debounce 的时间参数在 trampoline 上会立即触发（因为 trampoline 同步执行）
 *    - 但 Handler.post() 在 JVM 中无法工作（没有 Looper），
 *      所以 filter 里通过 Handler 更新 LiveData 的逻辑在测试中不会执行。
 *
 *    这意味着测试中 searchResults 和 isInitialState 不会被 filter 内部的 Handler 更新，
 *    但 switchMapSingle 成功后的 subscribe 回调会正常执行。
 *    这是一种折中——完整测试 Handler 逻辑需要 Android Instrumented Test。
 *
 *  我们聚焦测试的是：
 *    ① 非空搜索词是否能触发网络请求并获得结果
 *    ② distinctUntilChanged 是否避免重复请求
 * ============================================================
 */
@ExtendWith({MockitoExtension.class, RxTestExtension.class, LiveDataTestExtension.class})
@DisplayName("SearchViewModel 单元测试")
class SearchViewModelTest {

    @Mock MovieRepository repository;

    private SearchViewModel viewModel;

    @BeforeEach
    void setUp() {
        viewModel = new SearchViewModel(repository);
    }

    @Test
    @DisplayName("输入有效关键词后，应触发搜索并将结果写入 LiveData")
    void validInput_shouldTriggerSearchAndEmitResult() {
        List<Movie> fakeResults = TestDataFactory.createMovieList(5);
        when(repository.searchMovies(eq("哪吒"), eq(1)))
                .thenReturn(Single.just(fakeResults));

        /*
         * observeForever 必须在 onSearchTextChanged 之前调用，
         * 否则 LiveData 的值变化不会被捕获。
         */
        viewModel.getSearchResults().observeForever(r -> {});

        // 模拟用户输入"哪吒"
        viewModel.onSearchTextChanged("哪吒");

        /*
         * 因为 trampoline 调度器，debounce 立即通过，
         * switchMapSingle 同步执行网络请求，
         * subscribe 回调同步写入 LiveData。
         */
        Resource<List<Movie>> result = viewModel.getSearchResults().getValue();
        assertNotNull(result, "搜索结果不应为空");
        assertTrue(result.isSuccess());
        assertEquals(5, result.getData().size());
    }

    @Test
    @DisplayName("连续输入相同内容，distinctUntilChanged 应只触发一次请求")
    void sameInput_shouldNotTriggerDuplicateSearch() {
        when(repository.searchMovies(eq("哪吒"), eq(1)))
                .thenReturn(Single.just(TestDataFactory.createMovieList(3)));

        viewModel.getSearchResults().observeForever(r -> {});

        // 连续输入 3 次相同的"哪吒"
        viewModel.onSearchTextChanged("哪吒");
        viewModel.onSearchTextChanged("哪吒");
        viewModel.onSearchTextChanged("哪吒");

        /*
         * distinctUntilChanged 会过滤掉连续相同的值，
         * 所以 searchMovies 只应被调用 1 次。
         */
        verify(repository, times(1)).searchMovies(eq("哪吒"), eq(1));
    }

    @Test
    @DisplayName("输入不同关键词，应分别触发搜索")
    void differentInputs_shouldTriggerSeparateSearches() {
        when(repository.searchMovies(eq("哪吒"), eq(1)))
                .thenReturn(Single.just(TestDataFactory.createMovieList(3)));
        when(repository.searchMovies(eq("流浪"), eq(1)))
                .thenReturn(Single.just(TestDataFactory.createMovieList(2)));

        viewModel.getSearchResults().observeForever(r -> {});

        viewModel.onSearchTextChanged("哪吒");
        viewModel.onSearchTextChanged("流浪");

        // 两个不同关键词各触发一次
        verify(repository, times(1)).searchMovies(eq("哪吒"), eq(1));
        verify(repository, times(1)).searchMovies(eq("流浪"), eq(1));

        // 最终结果应是最后一个搜索的结果（switchMap 特性）
        assertEquals(2, viewModel.getSearchResults().getValue().getData().size());
    }

    @Test
    @DisplayName("clearSearch：应重置状态")
    void clearSearch_shouldResetState() {
        viewModel.getIsInitialState().observeForever(b -> {});
        viewModel.getSearchResults().observeForever(r -> {});

        viewModel.clearSearch();

        assertTrue(viewModel.getIsInitialState().getValue());
        assertNull(viewModel.getSearchResults().getValue());
    }

    @Test
    @DisplayName("搜索失败时，应返回 ERROR 状态")
    void searchFails_shouldEmitError() {
        when(repository.searchMovies(eq("test"), eq(1)))
                .thenReturn(Single.error(new RuntimeException("网络超时")));

        viewModel.getSearchResults().observeForever(r -> {});
        viewModel.onSearchTextChanged("test");

        Resource<List<Movie>> result = viewModel.getSearchResults().getValue();
        assertNotNull(result);
        assertTrue(result.isError());
        assertEquals("网络超时", result.getMessage());
    }
}
