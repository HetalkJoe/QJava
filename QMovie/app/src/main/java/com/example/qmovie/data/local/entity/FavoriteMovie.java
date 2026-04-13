package com.example.qmovie.data.local.entity;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "favorite_movies")
public class FavoriteMovie {

    @PrimaryKey
    @ColumnInfo(name = "movie_id")
    private final int movieId;

    @ColumnInfo(name = "title")
    private final String title;

    @ColumnInfo(name = "poster_path")
    private final String posterPath;

    @ColumnInfo(name = "vote_average")
    private final double voteAverage;

    @ColumnInfo(name = "favorited_at")
    private final long favoritedAt;

    public FavoriteMovie(int movieId, String title, String posterPath, double voteAverage, long favoritedAt) {
        this.movieId = movieId;
        this.title = title;
        this.posterPath = posterPath;
        this.voteAverage = voteAverage;
        this.favoritedAt = favoritedAt;
    }

    public int getMovieId() { return movieId; }
    public String getTitle() { return title; }
    public String getPosterPath() { return posterPath; }
    public double getVoteAverage() { return voteAverage; }
    public long getFavoritedAt() { return favoritedAt; }

    public String getFullPosterUrl() {
        if (posterPath == null || posterPath.isEmpty()) return null;
        return "https://image.tmdb.org/t/p/w500" + posterPath;
    }
}
