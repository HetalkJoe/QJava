package com.example.qmovie.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.qmovie.R;
import com.example.qmovie.data.model.Movie;

public class SimilarMovieAdapter extends BaseAdapter<Movie, SimilarMovieAdapter.SimilarViewHolder> {

    public SimilarMovieAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<Movie> DIFF_CALLBACK = new DiffUtil.ItemCallback<Movie>() {
        @Override
        public boolean areItemsTheSame(@NonNull Movie o, @NonNull Movie n) { return o.getId() == n.getId(); }
        @Override
        public boolean areContentsTheSame(@NonNull Movie o, @NonNull Movie n) { return o.equals(n); }
    };

    @NonNull
    @Override
    public SimilarViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new SimilarViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_movie_horizontal, parent, false));
    }

    @Override
    protected void onBind(@NonNull SimilarViewHolder holder, Movie item, int position) {
        holder.tvTitle.setText(item.getTitle());
        Glide.with(holder.ivPoster.getContext())
                .load(item.getFullPosterUrl())
                .placeholder(R.color.colorPrimaryLight)
                .error(R.color.colorPrimaryLight)
                .into(holder.ivPoster);
    }

    static class SimilarViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivPoster;
        final TextView tvTitle;
        SimilarViewHolder(@NonNull View v) {
            super(v);
            ivPoster = v.findViewById(R.id.iv_similar_poster);
            tvTitle = v.findViewById(R.id.tv_similar_title);
        }
    }
}
