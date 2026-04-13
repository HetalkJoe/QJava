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
import com.example.qmovie.data.local.entity.FavoriteMovie;

public class FavoriteAdapter extends BaseAdapter<FavoriteMovie, FavoriteAdapter.FavViewHolder> {

    public FavoriteAdapter() {
        super(DIFF_CALLBACK);
    }

    private static final DiffUtil.ItemCallback<FavoriteMovie> DIFF_CALLBACK = new DiffUtil.ItemCallback<FavoriteMovie>() {
        @Override
        public boolean areItemsTheSame(@NonNull FavoriteMovie o, @NonNull FavoriteMovie n) { return o.getMovieId() == n.getMovieId(); }
        @Override
        public boolean areContentsTheSame(@NonNull FavoriteMovie o, @NonNull FavoriteMovie n) { return o.getMovieId() == n.getMovieId() && o.getFavoritedAt() == n.getFavoritedAt(); }
    };

    @NonNull
    @Override
    public FavViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new FavViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_movie, parent, false));
    }

    @Override
    protected void onBind(@NonNull FavViewHolder holder, FavoriteMovie item, int position) {
        holder.tvTitle.setText(item.getTitle());
        holder.tvRating.setText(String.format("★ %.1f", item.getVoteAverage()));
        holder.tvDate.setText("");

        int ratingColor;
        if (item.getVoteAverage() >= 7.0) {
            ratingColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.ratingHigh);
        } else if (item.getVoteAverage() >= 4.0) {
            ratingColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.ratingMedium);
        } else {
            ratingColor = ContextCompat.getColor(holder.itemView.getContext(), R.color.ratingLow);
        }
        holder.tvRating.setTextColor(ratingColor);

        Glide.with(holder.ivPoster.getContext())
                .load(item.getFullPosterUrl())
                .placeholder(R.color.colorPrimaryLight)
                .error(R.color.colorPrimaryLight)
                .into(holder.ivPoster);
    }

    static class FavViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivPoster;
        final TextView tvTitle, tvRating, tvDate;
        FavViewHolder(@NonNull View v) {
            super(v);
            ivPoster = v.findViewById(R.id.iv_poster);
            tvTitle = v.findViewById(R.id.tv_title);
            tvRating = v.findViewById(R.id.tv_rating);
            tvDate = v.findViewById(R.id.tv_date);
        }
    }
}
