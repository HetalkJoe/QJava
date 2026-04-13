package com.example.qmovie.data.remote.response;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class MovieResponse {
    @SerializedName("page")
    private int page;

    @SerializedName("total_pages")
    private int totalPages;

    @SerializedName("total_results")
    private int totalResults;

    @SerializedName("results")
    private List<MovieDto> results;

    public int getPage() { return page; }
    public int getTotalPages() { return totalPages; }
    public int getTotalResults() { return totalResults; }
    public List<MovieDto> getResults() { return results; }
}
