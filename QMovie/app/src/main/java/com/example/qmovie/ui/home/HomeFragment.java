package com.example.qmovie.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.qmovie.databinding.FragmentHomeBinding;
import com.example.qmovie.ui.adapter.MovieAdapter;
import com.example.qmovie.ui.detail.DetailActivity;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private HomeViewModel viewModel;
    private MovieAdapter adapter;

    public static HomeFragment newInstance() {
        return new HomeFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);
        setupRecyclerView();
        setupSwipeRefresh();
        observeData();
        if (viewModel.getMoviesLiveData().getValue() == null) {
            viewModel.loadMovies();
        }
    }

    private void setupRecyclerView() {
        adapter = new MovieAdapter();
        adapter.setOnItemClickListener((movie, pos) -> DetailActivity.start(requireContext(), movie.getId()));
        LinearLayoutManager layoutManager = new LinearLayoutManager(requireContext());
        binding.rvMovies.setLayoutManager(layoutManager);
        binding.rvMovies.setAdapter(adapter);
        binding.rvMovies.setHasFixedSize(true);
        binding.rvMovies.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                if (dy > 0) {
                    int total = layoutManager.getItemCount();
                    int lastVisible = layoutManager.findLastVisibleItemPosition();
                    if (lastVisible >= total - 3 && !viewModel.isLastPage()) {
                        viewModel.loadMore();
                    }
                }
            }
        });
    }

    private void setupSwipeRefresh() {
        binding.swipeRefresh.setColorSchemeResources(com.example.qmovie.R.color.colorAccent);
        binding.swipeRefresh.setOnRefreshListener(() -> viewModel.refreshMovies());
    }

    private void observeData() {
        viewModel.getMoviesLiveData().observe(getViewLifecycleOwner(), resource -> {
            binding.swipeRefresh.setRefreshing(false);
            switch (resource.getStatus()) {
                case LOADING:
                    binding.progressLoading.setVisibility(View.VISIBLE);
                    binding.layoutError.setVisibility(View.GONE);
                    binding.layoutEmpty.setVisibility(View.GONE);
                    break;
                case SUCCESS:
                    binding.progressLoading.setVisibility(View.GONE);
                    binding.layoutError.setVisibility(View.GONE);
                    if (resource.getData() != null && !resource.getData().isEmpty()) {
                        binding.layoutEmpty.setVisibility(View.GONE);
                        adapter.submitList(resource.getData());
                    } else {
                        binding.layoutEmpty.setVisibility(View.VISIBLE);
                    }
                    break;
                case ERROR:
                    binding.progressLoading.setVisibility(View.GONE);
                    if (resource.getData() != null && !resource.getData().isEmpty()) {
                        adapter.submitList(resource.getData());
                        binding.layoutError.setVisibility(View.GONE);
                    } else {
                        binding.layoutError.setVisibility(View.VISIBLE);
                        binding.tvErrorMessage.setText(resource.getMessage());
                    }
                    break;
            }
        });

        viewModel.getLoadingMore().observe(getViewLifecycleOwner(), isLoading -> {
        });

        binding.tvRetry.setOnClickListener(v -> viewModel.loadMovies());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
