package com.example.qmovie.testutil;

import com.example.qmovie.data.local.entity.FavoriteMovie;
import com.example.qmovie.data.model.CastMember;
import com.example.qmovie.data.model.Movie;
import java.util.Arrays;
import java.util.List;

/**
 * 【教学】测试数据工厂：集中创建测试所需的假数据。
 *
 * 为什么需要这个？
 *   - 避免每个测试方法都重复 new Movie(1, "xxx", ...)
 *   - 修改 Movie 构造函数时只改这一个地方
 *   - 测试数据有明确的语义名称，提高测试可读性
 */
public class TestDataFactory {

    public static Movie createMovie(int id) {
        return new Movie(id, "Movie " + id, "Overview " + id, "/poster" + id + ".jpg", 7.5, "2024-01-01");
    }

    public static List<Movie> createMovieList(int count) {
        Movie[] movies = new Movie[count];
        for (int i = 0; i < count; i++) {
            movies[i] = createMovie(i + 1);
        }
        return Arrays.asList(movies);
    }

    public static CastMember createCast(int id) {
        return new CastMember(id, "Actor " + id, "Character " + id, "/profile" + id + ".jpg");
    }

    public static List<CastMember> createCastList(int count) {
        CastMember[] list = new CastMember[count];
        for (int i = 0; i < count; i++) {
            list[i] = createCast(i + 1);
        }
        return Arrays.asList(list);
    }

    public static FavoriteMovie createFavoriteMovie(int movieId) {
        return new FavoriteMovie(movieId, "Movie " + movieId, "/poster" + movieId + ".jpg", 8.0, System.currentTimeMillis());
    }
}
