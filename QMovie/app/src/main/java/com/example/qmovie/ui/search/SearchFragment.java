package com.example.qmovie.ui.search;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.qmovie.databinding.FragmentSearchBinding;
import com.example.qmovie.ui.adapter.MovieAdapter;
import com.example.qmovie.ui.detail.DetailActivity;

public class SearchFragment extends Fragment {

    private FragmentSearchBinding binding;
    private SearchViewModel viewModel;
    private MovieAdapter adapter;

    public static SearchFragment newInstance() {
        return new SearchFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSearchBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(SearchViewModel.class);
        setupRecyclerView();
        setupSearch();
        observeData();
    }

    private void setupRecyclerView() {
        adapter = new MovieAdapter();
        adapter.setOnItemClickListener((movie, pos) -> DetailActivity.start(requireContext(), movie.getId()));
        binding.rvSearchResults.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvSearchResults.setAdapter(adapter);
        binding.rvSearchResults.setHasFixedSize(true);
    }

    private void setupSearch() {
        binding.etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.onSearchTextChanged(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void observeData() {
        viewModel.getIsInitialState().observe(getViewLifecycleOwner(), isInitial -> {
            binding.layoutInitial.setVisibility(isInitial ? View.VISIBLE : View.GONE);
        });

        viewModel.getSearchResults().observe(getViewLifecycleOwner(), resource -> {
            if (resource == null) {
                binding.progressSearch.setVisibility(View.GONE);
                binding.layoutNoResults.setVisibility(View.GONE);
                binding.layoutSearchError.setVisibility(View.GONE);
                adapter.submitList(null);
                return;
            }
            switch (resource.getStatus()) {
                case LOADING:
                    binding.progressSearch.setVisibility(View.VISIBLE);
                    binding.layoutNoResults.setVisibility(View.GONE);
                    binding.layoutSearchError.setVisibility(View.GONE);
                    break;
                case SUCCESS:
                    binding.progressSearch.setVisibility(View.GONE);
                    binding.layoutSearchError.setVisibility(View.GONE);
                    if (resource.getData() != null && !resource.getData().isEmpty()) {
                        binding.layoutNoResults.setVisibility(View.GONE);
                        adapter.submitList(resource.getData());
                    } else {
                        binding.layoutNoResults.setVisibility(View.VISIBLE);
                        adapter.submitList(null);
                    }
                    break;
                case ERROR:
                    binding.progressSearch.setVisibility(View.GONE);
                    binding.layoutNoResults.setVisibility(View.GONE);
                    binding.layoutSearchError.setVisibility(View.VISIBLE);
                    binding.tvSearchError.setText(resource.getMessage());
                    break;
            }
        });

        binding.tvSearchRetry.setOnClickListener(v -> {
            String query = binding.etSearch.getText().toString();
            if (!query.trim().isEmpty()) {
                viewModel.onSearchTextChanged(query);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
