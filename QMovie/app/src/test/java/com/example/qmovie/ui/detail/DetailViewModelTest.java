package com.example.qmovie.ui.detail;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.qmovie.data.model.CastMember;
import com.example.qmovie.data.model.Movie;
import com.example.qmovie.data.repository.MovieRepository;
import com.example.qmovie.testutil.LiveDataTestExtension;
import com.example.qmovie.testutil.RxTestExtension;
import com.example.qmovie.testutil.TestDataFactory;
import com.example.qmovie.util.Resource;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Single;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * 【教学】DetailViewModel 单元测试
 *
 * ============================================================
 *  这是最复杂的一个 ViewModel 测试，覆盖三个核心逻辑：
 *
 *  1. Single.zip() 并行请求
 *     - 三个请求都成功 → 正常展示
 *     - 演员/相似影片失败 → 降级为空列表（onErrorReturnItem）
 *     - 主详情失败 → 整体错误
 *
 *  2. 收藏切换（toggleFavorite）
 *     - 已收藏 → 取消收藏
 *     - 未收藏 → 添加收藏
 *     - 达到上限 → 错误提示
 *
 *  3. 收藏状态查询（checkFavoriteStatus）
 *
 *  新知识点：@Nested 嵌套类
 *    把相关测试分组，结构更清晰。JUnit5 独有功能。
 * ============================================================
 */
@ExtendWith({MockitoExtension.class, RxTestExtension.class, LiveDataTestExtension.class})
@DisplayName("DetailViewModel 单元测试")
class DetailViewModelTest {

    @Mock MovieRepository repository;

    private DetailViewModel viewModel;

    @BeforeEach
    void setUp() {
        viewModel = new DetailViewModel(repository);
    }

    // ────────────────────────────────────────────
    //  【第一组】Single.zip 并行请求
    // ────────────────────────────────────────────

    @Nested
    @DisplayName("loadMovieDetail - zip 并行请求")
    class LoadMovieDetailTests {

        @Test
        @DisplayName("三个请求都成功时，应同时更新详情、演员、相似影片")
        void allSuccess_shouldUpdateAllLiveData() {
            Movie movie = TestDataFactory.createMovie(1);
            List<CastMember> cast = TestDataFactory.createCastList(3);
            List<Movie> similar = TestDataFactory.createMovieList(2);

            when(repository.getMovieDetail(1)).thenReturn(Single.just(movie));
            when(repository.getMovieCredits(1)).thenReturn(Single.just(cast));
            when(repository.getSimilarMovies(1)).thenReturn(Single.just(similar));
            when(repository.isFavorited(1)).thenReturn(Single.just(false));

            /*
             * 收集 movieDetail 的所有状态变化。
             * 因为 zip 是并行的，三个请求全部完成后才会一次性更新所有 LiveData。
             */
            List<Resource<Movie>> detailEmitted = new ArrayList<>();
            viewModel.getMovieDetail().observeForever(detailEmitted::add);
            viewModel.loadMovieDetail(1);

            // movieDetail：LOADING → SUCCESS
            assertEquals(2, detailEmitted.size());
            assertTrue(detailEmitted.get(1).isSuccess());
            assertEquals("Movie 1", detailEmitted.get(1).getData().getTitle());

            // 演员和相似影片也应有值
            assertEquals(3, viewModel.getCastList().getValue().size());
            assertEquals(2, viewModel.getSimilarMovies().getValue().size());
            assertFalse(viewModel.getCastLoadFailed().getValue());
            assertFalse(viewModel.getSimilarLoadFailed().getValue());
        }

        @Test
        @DisplayName("演员请求失败时，应降级为空列表，不影响主详情")
        void castFails_shouldDegradeGracefully() {
            /*
             * 【重点】onErrorReturnItem 的作用：
             * castSingle 设了 .onErrorReturnItem(new ArrayList<>())，
             * 所以即使演员接口报错，zip 仍能正常完成，只是演员列表为空。
             * 这就是"优雅降级"（graceful degradation）。
             */
            Movie movie = TestDataFactory.createMovie(1);
            when(repository.getMovieDetail(1)).thenReturn(Single.just(movie));
            when(repository.getMovieCredits(1))
                    .thenReturn(Single.error(new RuntimeException("403 Forbidden")));
            when(repository.getSimilarMovies(1))
                    .thenReturn(Single.just(TestDataFactory.createMovieList(2)));
            when(repository.isFavorited(1)).thenReturn(Single.just(false));

            viewModel.getMovieDetail().observeForever(r -> {});
            viewModel.loadMovieDetail(1);

            // 主详情应成功
            assertTrue(viewModel.getMovieDetail().getValue().isSuccess());
            // 演员列表为空（降级），标记加载失败
            assertTrue(viewModel.getCastList().getValue().isEmpty());
            assertTrue(viewModel.getCastLoadFailed().getValue());
            // 相似影片不受影响
            assertEquals(2, viewModel.getSimilarMovies().getValue().size());
        }

        @Test
        @DisplayName("主详情请求失败时，整体应报错")
        void detailFails_shouldEmitError() {
            when(repository.getMovieDetail(1))
                    .thenReturn(Single.error(new RuntimeException("404 Not Found")));
            when(repository.getMovieCredits(1))
                    .thenReturn(Single.just(TestDataFactory.createCastList(1)));
            when(repository.getSimilarMovies(1))
                    .thenReturn(Single.just(TestDataFactory.createMovieList(1)));
            when(repository.isFavorited(1)).thenReturn(Single.just(false));

            viewModel.getMovieDetail().observeForever(r -> {});
            viewModel.loadMovieDetail(1);

            assertTrue(viewModel.getMovieDetail().getValue().isError(),
                    "主详情失败时整体应为 ERROR");
        }
    }

    // ────────────────────────────────────────────
    //  【第二组】收藏切换 toggleFavorite
    // ────────────────────────────────────────────

    @Nested
    @DisplayName("toggleFavorite - 收藏切换")
    class ToggleFavoriteTests {

        /**
         * 辅助方法：先加载详情，让 viewModel 内部的 currentMovie 有值。
         * toggleFavorite 依赖 currentMovie != null 才能执行。
         */
        private void loadMovieFirst() {
            Movie movie = TestDataFactory.createMovie(42);
            when(repository.getMovieDetail(42)).thenReturn(Single.just(movie));
            when(repository.getMovieCredits(42)).thenReturn(Single.just(new ArrayList<>()));
            when(repository.getSimilarMovies(42)).thenReturn(Single.just(new ArrayList<>()));
            when(repository.isFavorited(42)).thenReturn(Single.just(false));

            viewModel.getMovieDetail().observeForever(r -> {});
            viewModel.getIsFavorited().observeForever(f -> {});
            viewModel.loadMovieDetail(42);
        }

        @Test
        @DisplayName("未收藏状态下点击，应添加收藏并更新状态为 true")
        void notFavorited_shouldAddAndSetTrue() {
            loadMovieFirst();
            assertFalse(viewModel.getIsFavorited().getValue());

            when(repository.addFavorite(any())).thenReturn(Completable.complete());

            viewModel.toggleFavorite();

            assertTrue(viewModel.getIsFavorited().getValue(),
                    "添加收藏后状态应变为 true");
        }

        @Test
        @DisplayName("已收藏状态下点击，应取消收藏并更新状态为 false")
        void favorited_shouldRemoveAndSetFalse() {
            loadMovieFirst();
            // 先设为已收藏
            when(repository.addFavorite(any())).thenReturn(Completable.complete());
            viewModel.toggleFavorite();
            assertTrue(viewModel.getIsFavorited().getValue());

            // 再次点击应取消收藏
            when(repository.removeFavorite(42)).thenReturn(Completable.complete());
            viewModel.toggleFavorite();

            assertFalse(viewModel.getIsFavorited().getValue(),
                    "取消收藏后状态应变为 false");
        }

        @Test
        @DisplayName("达到收藏上限时，应通过 favoriteError 通知 LIMIT_REACHED")
        void atLimit_shouldEmitLimitReachedError() {
            loadMovieFirst();

            when(repository.addFavorite(any()))
                    .thenReturn(Completable.error(new MovieRepository.FavoriteLimitReachedException()));

            viewModel.getFavoriteError().observeForever(e -> {});
            viewModel.toggleFavorite();

            assertEquals("LIMIT_REACHED", viewModel.getFavoriteError().getValue(),
                    "收藏上限时应发出 LIMIT_REACHED 错误");
        }

        @Test
        @DisplayName("currentMovie 为空时，toggleFavorite 不应执行任何操作")
        void noCurrentMovie_shouldDoNothing() {
            // 不调用 loadMovieFirst，currentMovie 为 null
            viewModel.toggleFavorite();

            // 不应调用任何 repository 方法
            verify(repository, never()).addFavorite(any());
            verify(repository, never()).removeFavorite(anyInt());
        }
    }
}
