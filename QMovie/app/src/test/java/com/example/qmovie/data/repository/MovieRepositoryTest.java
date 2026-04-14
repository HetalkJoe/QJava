package com.example.qmovie.data.repository;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.qmovie.data.local.db.FavoriteMovieDao;
import com.example.qmovie.data.local.entity.FavoriteMovie;
import com.example.qmovie.data.model.Movie;
import com.example.qmovie.data.remote.response.MovieDto;
import com.example.qmovie.data.remote.response.MovieResponse;
import com.example.qmovie.network.ApiService;
import com.example.qmovie.testutil.TestDataFactory;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * 【教学】MovieRepository 单元测试
 *
 * ============================================================
 *  测试思路：Repository 是"中间人"，它从 ApiService 拿网络数据、
 *  从 FavoriteMovieDao 拿本地数据，然后做转换和组合。
 *
 *  测试策略：
 *    - 把 ApiService 和 FavoriteMovieDao 都 mock 掉（假的）
 *    - 只验证 Repository 自身的逻辑是否正确（数据转换、上限判断等）
 *    - 不发真实网络请求，不操作真实数据库
 *
 *  核心注解说明：
 *    @ExtendWith(MockitoExtension.class)  → 自动初始化 @Mock 字段
 *    @Mock                                → 创建一个假对象（mock），默认所有方法返回 null/0/false
 *    when(...).thenReturn(...)             → 指定 mock 在被调用时返回什么
 *    verify(...)                           → 验证 mock 是否被调用过
 * ============================================================
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("MovieRepository 单元测试")
class MovieRepositoryTest {

    /*
     * @Mock 注解让 Mockito 自动创建这两个接口的假实现。
     * 所有方法调用默认返回 null（引用类型）或 0/false（基本类型），
     * 需要用 when().thenReturn() 手动指定返回值。
     */
    @Mock ApiService apiService;
    @Mock FavoriteMovieDao favoriteDao;

    // 被测对象：用上面的 mock 构造，而非真实的网络/数据库
    private MovieRepository repository;

    /*
     * @BeforeEach：每个 @Test 方法执行前都会跑一次。
     * 确保每个测试的 repository 是全新的，互不影响。
     */
    @BeforeEach
    void setUp() {
        repository = new MovieRepository(apiService, favoriteDao);
    }

    // ────────────────────────────────────────────
    //  【第一组】网络数据获取 + DTO→Domain 转换
    // ────────────────────────────────────────────

    @Nested
    @DisplayName("网络数据获取")
    class NetworkTests {

        @Test
        @DisplayName("getNowPlaying：应将 MovieDto 列表转换为 Movie 领域模型列表")
        void getNowPlaying_shouldMapDtoToDomain() {
            /*
             * 【Arrange 准备阶段】
             * 构造 mock 的返回值：ApiService.getNowPlaying(1) 被调用时，
             * 返回一个包含 2 个 MovieDto 的 MovieResponse。
             *
             * 这里用反射手动设置 MovieDto 的字段（因为 Dto 没有公开构造函数），
             * 实际项目中常用 Builder 或 Gson 反序列化来构造测试数据。
             */
            MovieResponse mockResponse = mock(MovieResponse.class);
            MovieDto dto1 = mock(MovieDto.class);
            when(dto1.getId()).thenReturn(1);
            when(dto1.getTitle()).thenReturn("流浪地球");
            when(dto1.getOverview()).thenReturn("太阳即将毁灭");
            when(dto1.getPosterPath()).thenReturn("/poster1.jpg");
            when(dto1.getVoteAverage()).thenReturn(8.5);
            when(dto1.getReleaseDate()).thenReturn("2019-02-05");

            MovieDto dto2 = mock(MovieDto.class);
            when(dto2.getId()).thenReturn(2);
            when(dto2.getTitle()).thenReturn("哪吒");
            when(dto2.getOverview()).thenReturn("我命由我不由天");
            when(dto2.getPosterPath()).thenReturn("/poster2.jpg");
            when(dto2.getVoteAverage()).thenReturn(9.0);
            when(dto2.getReleaseDate()).thenReturn("2019-07-26");

            when(mockResponse.getResults()).thenReturn(Arrays.asList(dto1, dto2));
            when(apiService.getNowPlaying(1)).thenReturn(Single.just(mockResponse));

            /*
             * 【Act + Assert 执行并断言】
             * .test() 返回一个 TestObserver，可以链式验证：
             *   - assertComplete()：流正常完成，没有错误
             *   - assertValueCount(1)：只发射了一个值（Single 就是只发一个）
             *   - assertValue(predicate)：验证发射的值是否符合预期
             */
            repository.getNowPlaying(1)
                    .test()
                    .assertComplete()
                    .assertValueCount(1)
                    .assertValue(movies -> {
                        assertEquals(2, movies.size(), "应返回 2 部电影");
                        assertEquals("流浪地球", movies.get(0).getTitle());
                        assertEquals(8.5, movies.get(0).getVoteAverage());
                        assertEquals("哪吒", movies.get(1).getTitle());
                        return true;
                    });

            // verify：验证 apiService 确实被调用了一次
            verify(apiService, times(1)).getNowPlaying(1);
        }

        @Test
        @DisplayName("getNowPlaying：网络异常时应传播错误给订阅者")
        void getNowPlaying_shouldPropagateError() {
            /*
             * 模拟网络异常：让 mock 返回一个 error 的 Single。
             * Repository 不应吞掉错误，而是传播给上层（ViewModel）处理。
             */
            RuntimeException networkError = new RuntimeException("连接超时");
            when(apiService.getNowPlaying(1)).thenReturn(Single.error(networkError));

            repository.getNowPlaying(1)
                    .test()
                    .assertNotComplete()    // 不应正常完成
                    .assertError(error -> {
                        assertEquals("连接超时", error.getMessage());
                        return true;
                    });
        }
    }

    // ────────────────────────────────────────────
    //  【第二组】收藏功能（本地数据库操作）
    // ────────────────────────────────────────────

    @Nested
    @DisplayName("收藏功能")
    class FavoriteTests {

        @Test
        @DisplayName("addFavorite：未达上限时应成功插入")
        void addFavorite_underLimit_shouldInsert() {
            Movie movie = TestDataFactory.createMovie(42);

            // mock 当前收藏数量为 10（远未达到 500 上限）
            when(favoriteDao.getCount()).thenReturn(Single.just(10));
            // mock 插入操作成功
            when(favoriteDao.insert(any())).thenReturn(Completable.complete());

            /*
             * Completable 没有返回值，只有完成/错误两种结果。
             * assertComplete() 表示操作成功完成。
             */
            repository.addFavorite(movie)
                    .test()
                    .assertComplete();

            // verify：确认 insert 被调用了一次（any() 匹配任意参数）
            verify(favoriteDao, times(1)).insert(any(FavoriteMovie.class));
        }

        @Test
        @DisplayName("addFavorite：达到 500 上限时应返回错误")
        void addFavorite_atLimit_shouldReturnError() {
            Movie movie = TestDataFactory.createMovie(1);

            // mock 当前已有 500 条收藏
            when(favoriteDao.getCount()).thenReturn(Single.just(500));

            repository.addFavorite(movie)
                    .test()
                    .assertNotComplete()
                    .assertError(MovieRepository.FavoriteLimitReachedException.class);

            // verify：不应该执行 insert（因为已达上限）
            verify(favoriteDao, never()).insert(any());
        }

        @Test
        @DisplayName("isFavorited：已收藏的影片应返回 true")
        void isFavorited_exists_shouldReturnTrue() {
            FavoriteMovie fav = TestDataFactory.createFavoriteMovie(42);

            /*
             * Maybe 有三种结果：有值、空、错误。
             * Maybe.just(fav) 表示数据库找到了这条记录。
             * Repository 中 .map(fav -> true).defaultIfEmpty(false) 会转为 Single<Boolean>。
             */
            when(favoriteDao.getFavoriteById(42)).thenReturn(Maybe.just(fav));

            repository.isFavorited(42)
                    .test()
                    .assertValue(true);
        }

        @Test
        @DisplayName("isFavorited：未收藏的影片应返回 false")
        void isFavorited_notExists_shouldReturnFalse() {
            /*
             * Maybe.empty() 表示数据库没找到记录。
             * .defaultIfEmpty(false) 在 Maybe 为空时兜底返回 false。
             */
            when(favoriteDao.getFavoriteById(99)).thenReturn(Maybe.empty());

            repository.isFavorited(99)
                    .test()
                    .assertValue(false);
        }

        @Test
        @DisplayName("removeFavorite：应委托给 Dao 执行删除")
        void removeFavorite_shouldDelegateToDao() {
            when(favoriteDao.deleteByMovieId(42)).thenReturn(Completable.complete());

            repository.removeFavorite(42)
                    .test()
                    .assertComplete();

            verify(favoriteDao, times(1)).deleteByMovieId(42);
        }
    }
}
