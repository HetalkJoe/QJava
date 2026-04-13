package com.example.qmovie.data.local.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.example.qmovie.data.local.entity.FavoriteMovie;
import io.reactivex.rxjava3.core.Completable;
import io.reactivex.rxjava3.core.Flowable;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import java.util.List;

@Dao
public interface FavoriteMovieDao {

    @Query("SELECT * FROM favorite_movies ORDER BY favorited_at DESC")
    Flowable<List<FavoriteMovie>> getAllFavorites();

    @Query("SELECT * FROM favorite_movies WHERE movie_id = :movieId")
    Maybe<FavoriteMovie> getFavoriteById(int movieId);

    @Query("SELECT COUNT(*) FROM favorite_movies")
    Single<Integer> getCount();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    Completable insert(FavoriteMovie movie);

    @Query("DELETE FROM favorite_movies WHERE movie_id = :movieId")
    Completable deleteByMovieId(int movieId);
}
