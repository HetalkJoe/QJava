package com.example.qmovie.ui.favorite;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.qmovie.databinding.FragmentFavoriteBinding;
import com.example.qmovie.ui.adapter.FavoriteAdapter;
import com.example.qmovie.ui.detail.DetailActivity;

public class FavoriteFragment extends Fragment {

    private FragmentFavoriteBinding binding;
    private FavoriteViewModel viewModel;
    private FavoriteAdapter adapter;

    public static FavoriteFragment newInstance() {
        return new FavoriteFragment();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentFavoriteBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(FavoriteViewModel.class);
        setupRecyclerView();
        observeData();
    }

    private void setupRecyclerView() {
        adapter = new FavoriteAdapter();
        adapter.setOnItemClickListener((fav, pos) -> DetailActivity.start(requireContext(), fav.getMovieId()));
        binding.rvFavorites.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvFavorites.setAdapter(adapter);
        binding.rvFavorites.setHasFixedSize(true);

        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT) {
            @Override
            public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                var fav = adapter.getCurrentList().get(position);
                viewModel.removeFavorite(fav.getMovieId());
            }

            @Override
            public void onChildDraw(@NonNull Canvas c, @NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder, float dX, float dY, int actionState, boolean isCurrentlyActive) {
                if (dX < 0) {
                    Paint paint = new Paint();
                    paint.setColor(Color.parseColor("#D32F2F"));
                    View itemView = viewHolder.itemView;
                    c.drawRect(itemView.getRight() + dX, itemView.getTop(), itemView.getRight(), itemView.getBottom(), paint);
                }
                super.onChildDraw(c, recyclerView, viewHolder, dX, dY, actionState, isCurrentlyActive);
            }
        }).attachToRecyclerView(binding.rvFavorites);
    }

    private void observeData() {
        viewModel.getFavorites().observe(getViewLifecycleOwner(), favorites -> {
            if (favorites == null || favorites.isEmpty()) {
                binding.layoutEmptyFavorites.setVisibility(View.VISIBLE);
                binding.rvFavorites.setVisibility(View.GONE);
            } else {
                binding.layoutEmptyFavorites.setVisibility(View.GONE);
                binding.rvFavorites.setVisibility(View.VISIBLE);
                adapter.submitList(favorites);
            }
        });

        viewModel.getIsLimitReached().observe(getViewLifecycleOwner(), reached ->
                binding.layoutLimitBanner.setVisibility(reached ? View.VISIBLE : View.GONE));

        binding.tvGoHome.setOnClickListener(v -> {
            if (getActivity() != null) {
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
