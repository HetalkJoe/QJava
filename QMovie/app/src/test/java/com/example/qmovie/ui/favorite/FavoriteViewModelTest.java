package com.example.qmovie.ui.favorite;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import com.example.qmovie.data.local.entity.FavoriteMovie;
import com.example.qmovie.data.repository.MovieRepository;
import com.example.qmovie.testutil.LiveDataTestExtension;
import com.example.qmovie.testutil.RxTestExtension;
import com.example.qmovie.testutil.TestDataFactory;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * 【教学】FavoriteViewModel 单元测试
 *
 * ============================================================
 *  新知识点：Flowable 测试
 *
 *  Flowable 和 Single 的区别：
 *    - Single 只发射 1 个值（或 1 个错误）
 *    - Flowable 可以持续发射多个值（支持背压）
 *
 *  Room 的 @Query 返回 Flowable 时，每当数据库发生变化，
 *  Flowable 就会自动发射一个新的列表。
 *
 *  测试中用 Flowable.just() 模拟"数据库有初始数据"的场景。
 * ============================================================
 */
@ExtendWith({MockitoExtension.class, RxTestExtension.class, LiveDataTestExtension.class})
@DisplayName("FavoriteViewModel 单元测试")
class FavoriteViewModelTest {

    @Mock MovieRepository repository;

    private FavoriteViewModel viewModel;

    @BeforeEach
    void setUp() {
        // 用测试构造函数：不自动加载，由测试手动触发
        viewModel = new FavoriteViewModel(repository);
    }

    @Test
    @DisplayName("loadFavorites：应将 Flowable 发射的列表写入 LiveData")
    void loadFavorites_shouldPopulateLiveData() {
        List<FavoriteMovie> fakeList = Arrays.asList(
                TestDataFactory.createFavoriteMovie(1),
                TestDataFactory.createFavoriteMovie(2),
                TestDataFactory.createFavoriteMovie(3)
        );

        /*
         * Flowable.just(fakeList) 立即发射一个列表然后完成。
         * 在真实应用中，Room 的 Flowable 会在数据库变化时持续推送。
         */
        when(repository.getAllFavorites()).thenReturn(Flowable.just(fakeList));

        viewModel.getFavorites().observeForever(f -> {});
        viewModel.getIsLimitReached().observeForever(b -> {});
        viewModel.loadFavorites();

        assertEquals(3, viewModel.getFavorites().getValue().size());
        assertFalse(viewModel.getIsLimitReached().getValue(),
                "3 条远未达到 500 上限");
    }

    @Test
    @DisplayName("loadFavorites：500 条时应标记为已达上限")
    void loadFavorites_atLimit_shouldSetLimitReached() {
        FavoriteMovie[] arr = new FavoriteMovie[500];
        for (int i = 0; i < 500; i++) {
            arr[i] = TestDataFactory.createFavoriteMovie(i + 1);
        }
        when(repository.getAllFavorites()).thenReturn(Flowable.just(Arrays.asList(arr)));

        viewModel.getFavorites().observeForever(f -> {});
        viewModel.getIsLimitReached().observeForever(b -> {});
        viewModel.loadFavorites();

        assertTrue(viewModel.getIsLimitReached().getValue(),
                "500 条应标记已达上限");
    }

    @Test
    @DisplayName("removeFavorite：应委托给 Repository 执行删除")
    void removeFavorite_shouldDelegateToRepository() {
        when(repository.removeFavorite(42)).thenReturn(Completable.complete());

        viewModel.removeFavorite(42);

        /*
         * verify 验证 mock 方法是否被调用过。
         * 这里只验证"调用了"，不验证结果
         *（因为 Completable 没有返回值，且 ViewModel 中 error 回调为空）。
         */
        verify(repository, times(1)).removeFavorite(42);
    }
}
