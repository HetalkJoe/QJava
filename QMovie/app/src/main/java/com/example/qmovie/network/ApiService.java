package com.example.qmovie.network;

import com.example.qmovie.data.remote.response.CreditResponse;
import com.example.qmovie.data.remote.response.MovieDto;
import com.example.qmovie.data.remote.response.MovieResponse;
import io.reactivex.rxjava3.core.Single;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    @GET("movie/now_playing")
    Single<MovieResponse> getNowPlaying(@Query("page") int page);

    @GET("search/movie")
    Single<MovieResponse> searchMovies(@Query("query") String query, @Query("page") int page);

    @GET("movie/{movie_id}")
    Single<MovieDto> getMovieDetail(@Path("movie_id") int movieId);

    @GET("movie/{movie_id}/credits")
    Single<CreditResponse> getMovieCredits(@Path("movie_id") int movieId);

    @GET("movie/{movie_id}/similar")
    Single<MovieResponse> getSimilarMovies(@Path("movie_id") int movieId);
}
