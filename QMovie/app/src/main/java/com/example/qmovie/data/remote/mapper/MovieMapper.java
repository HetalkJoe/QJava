package com.example.qmovie.data.remote.mapper;

import com.example.qmovie.data.model.Movie;
import com.example.qmovie.data.remote.response.MovieDto;
import java.util.ArrayList;
import java.util.List;

public class MovieMapper {

    public static Movie toDomain(MovieDto dto) {
        return new Movie(
            dto.getId(),
            dto.getTitle(),
            dto.getOverview(),
            dto.getPosterPath(),
            dto.getVoteAverage(),
            dto.getReleaseDate()
        );
    }

    public static List<Movie> toDomainList(List<MovieDto> dtos) {
        if (dtos == null) return new ArrayList<>();
        List<Movie> movies = new ArrayList<>(dtos.size());
        for (MovieDto dto : dtos) {
            movies.add(toDomain(dto));
        }
        return movies;
    }
}
