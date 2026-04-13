package com.example.qmovie.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import com.example.qmovie.R;
import com.example.qmovie.data.model.Movie;

public class MovieAdapter extends BaseAdapter<Movie, MovieAdapter.MovieViewHolder> {

    public MovieAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<Movie> DIFF_CALLBACK = new DiffUtil.ItemCallback<Movie>() {
        @Override
        public boolean areItemsTheSame(@NonNull Movie oldItem, @NonNull Movie newItem) {
            return oldItem.getId() == newItem.getId();
        }

        @Override
        public boolean areContentsTheSame(@NonNull Movie oldItem, @NonNull Movie newItem) {
            return oldItem.equals(newItem);
        }
    };

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_movie, parent, false);
        return new MovieViewHolder(view);
    }

    @Override
    protected void onBind(@NonNull MovieViewHolder holder, Movie item, int position) {
        holder.tvTitle.setText(item.getTitle());
        holder.tvDate.setText(item.getReleaseDate() != null ? item.getReleaseDate() : "");
        holder.tvRating.setText(String.format("★ %.1f", item.getVoteAverage()));

        int ratingColor;
        if (item.getVoteAverage() >= 7.0) {
            ratingColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.ratingHigh);
        } else if (item.getVoteAverage() >= 4.0) {
            ratingColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.ratingMedium);
        } else {
            ratingColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.ratingLow);
        }
        holder.tvRating.setTextColor(ratingColor);

        String posterUrl = item.getFullPosterUrl();
        if (posterUrl != null) {
            Glide.with(holder.ivPoster.getContext())
                    .load(posterUrl)
                    .placeholder(R.color.colorPrimaryLight)
                    .error(R.color.colorPrimaryLight)
                    .into(holder.ivPoster);
        } else {
            holder.ivPoster.setImageResource(0);
            holder.ivPoster.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), R.color.colorPrimaryLight));
        }
    }

    static class MovieViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivPoster;
        final TextView tvTitle;
        final TextView tvRating;
        final TextView tvDate;

        MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            ivPoster = itemView.findViewById(R.id.iv_poster);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvRating = itemView.findViewById(R.id.tv_rating);
            tvDate = itemView.findViewById(R.id.tv_date);
        }
    }
}
