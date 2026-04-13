package com.example.qmovie.ui.detail;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.bumptech.glide.Glide;
import com.example.qmovie.R;
import com.example.qmovie.databinding.ActivityDetailBinding;
import com.example.qmovie.ui.adapter.CastAdapter;
import com.example.qmovie.ui.adapter.SimilarMovieAdapter;

public class DetailActivity extends AppCompatActivity {

    private static final String EXTRA_MOVIE_ID = "movie_id";

    private ActivityDetailBinding binding;
    private DetailViewModel viewModel;
    private CastAdapter castAdapter;
    private SimilarMovieAdapter similarAdapter;
    private boolean overviewExpanded = false;
    private TextView tvFavorite;

    public static void start(Context context, int movieId) {
        Intent intent = new Intent(context, DetailActivity.class);
        intent.putExtra(EXTRA_MOVIE_ID, movieId);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(DetailViewModel.class);

        setupToolbar();
        setupRecyclerViews();
        observeData();

        int movieId = getIntent().getIntExtra(EXTRA_MOVIE_ID, -1);
        if (movieId != -1 && viewModel.getMovieDetail().getValue() == null) {
            viewModel.loadMovieDetail(movieId);
        }
    }

    private void setupToolbar() {
        setSupportActionBar(binding.toolbarDetail);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.detail_title);
        }
    }

    private void setupRecyclerViews() {
        castAdapter = new CastAdapter();
        binding.rvCast.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        binding.rvCast.setAdapter(castAdapter);

        similarAdapter = new SimilarMovieAdapter();
        similarAdapter.setOnItemClickListener((movie, pos) -> start(this, movie.getId()));
        binding.rvSimilar.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        binding.rvSimilar.setAdapter(similarAdapter);
    }

    private void observeData() {
        // 监听影片详情加载状态，切换 loading / 内容 / 错误视图
        viewModel.getMovieDetail().observe(this, resource -> {
            switch (resource.getStatus()) {
                case LOADING:
                    binding.progressDetail.setVisibility(View.VISIBLE);
                    binding.scrollView.setVisibility(View.GONE);
                    binding.layoutDetailError.setVisibility(View.GONE);
                    break;
                case SUCCESS:
                    binding.progressDetail.setVisibility(View.GONE);
                    binding.scrollView.setVisibility(View.VISIBLE);
                    binding.layoutDetailError.setVisibility(View.GONE);
                    if (resource.getData() != null) {
                        bindMovieData(resource.getData());
                    }
                    break;
                case ERROR:
                    binding.progressDetail.setVisibility(View.GONE);
                    binding.scrollView.setVisibility(View.GONE);
                    binding.layoutDetailError.setVisibility(View.VISIBLE);
                    binding.tvDetailErrorMsg.setText(resource.getMessage());
                    break;
            }
        });

        viewModel.getCastList().observe(this, cast -> castAdapter.submitList(cast));
        viewModel.getSimilarMovies().observe(this, movies -> similarAdapter.submitList(movies));
        viewModel.getCastLoadFailed().observe(this, failed -> binding.tvCastError.setVisibility(failed ? View.VISIBLE : View.GONE));
        viewModel.getSimilarLoadFailed().observe(this, failed -> binding.tvSimilarError.setVisibility(failed ? View.VISIBLE : View.GONE));

        // 收藏状态变化时更新 Toolbar 上的文字按钮
        viewModel.getIsFavorited().observe(this, fav -> updateFavoriteButton(fav));

        // 收藏操作失败时弹出提示
        viewModel.getFavoriteError().observe(this, error -> {
            if (error == null) return;
            if ("LIMIT_REACHED".equals(error)) {
                Toast.makeText(this, R.string.favorite_limit_reached, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });

        binding.tvDetailRetry.setOnClickListener(v -> {
            int movieId = getIntent().getIntExtra(EXTRA_MOVIE_ID, -1);
            if (movieId != -1) viewModel.loadMovieDetail(movieId);
        });

        // 简介展开/收起
        binding.tvExpand.setOnClickListener(v -> {
            overviewExpanded = !overviewExpanded;
            binding.tvOverview.setMaxLines(overviewExpanded ? Integer.MAX_VALUE : 5);
            binding.tvExpand.setText(overviewExpanded ? R.string.collapse : R.string.expand);
        });
    }

    private void updateFavoriteButton(boolean fav) {
        if (tvFavorite == null) return;
        tvFavorite.setText(fav ? "★ 已收藏" : "☆ 收藏");
    }

    private void bindMovieData(com.example.qmovie.data.model.Movie movie) {
        binding.tvDetailTitle.setText(movie.getTitle());
        binding.tvDetailRating.setText(String.format("★ %.1f", movie.getVoteAverage()));
        binding.tvDetailDate.setText(movie.getReleaseDate() != null ? movie.getReleaseDate() : "");
        binding.tvOverview.setText(movie.getOverview());

        // 简介超过5行时显示「展开」按钮
        binding.tvOverview.post(() -> {
            if (binding.tvOverview.getLineCount() > 5) {
                binding.tvExpand.setVisibility(View.VISIBLE);
            }
        });

        Glide.with(this)
                .load(movie.getFullPosterUrl())
                .placeholder(R.color.colorPrimaryLight)
                .error(R.color.colorPrimaryLight)
                .into(binding.ivPosterLarge);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_detail, menu);
        MenuItem item = menu.findItem(R.id.action_favorite);
        View actionView = item.getActionView();
        if (actionView != null) {
            tvFavorite = actionView.findViewById(R.id.tv_action_favorite);
            tvFavorite.setOnClickListener(v -> viewModel.toggleFavorite());
            // 菜单创建时同步当前收藏状态
            Boolean fav = viewModel.getIsFavorited().getValue();
            updateFavoriteButton(fav != null && fav);
        }
        return true;
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
