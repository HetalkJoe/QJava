package com.example.qmovie.data.remote.response;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class CreditResponse {
    @SerializedName("id")
    private int movieId;

    @SerializedName("cast")
    private List<CastDto> cast;

    public int getMovieId() { return movieId; }
    public List<CastDto> getCast() { return cast; }
}
