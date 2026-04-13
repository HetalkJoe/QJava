package com.example.qmovie.ui;

import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.example.qmovie.R;
import com.example.qmovie.databinding.ActivityMainBinding;
import com.example.qmovie.ui.favorite.FavoriteFragment;
import com.example.qmovie.ui.home.HomeFragment;
import com.example.qmovie.ui.search.SearchFragment;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private Fragment homeFragment;
    private Fragment searchFragment;
    private Fragment favoriteFragment;
    private Fragment activeFragment;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setSupportActionBar(binding.toolbar);

        if (savedInstanceState == null) {
            homeFragment = HomeFragment.newInstance();
            searchFragment = SearchFragment.newInstance();
            favoriteFragment = FavoriteFragment.newInstance();
            activeFragment = homeFragment;

            getSupportFragmentManager().beginTransaction()
                    .add(R.id.fragment_container, favoriteFragment, "favorite").hide(favoriteFragment)
                    .add(R.id.fragment_container, searchFragment, "search").hide(searchFragment)
                    .add(R.id.fragment_container, homeFragment, "home")
                    .commit();
        }

        binding.bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            Fragment target;
            String title;
            if (id == R.id.nav_home) {
                target = homeFragment;
                title = getString(R.string.app_name);
            } else if (id == R.id.nav_search) {
                target = searchFragment;
                title = getString(R.string.tab_search);
            } else if (id == R.id.nav_favorite) {
                target = favoriteFragment;
                title = getString(R.string.tab_favorite);
            } else {
                return false;
            }
            if (target != null && target != activeFragment) {
                getSupportFragmentManager().beginTransaction()
                        .hide(activeFragment)
                        .show(target)
                        .commit();
                activeFragment = target;
            }
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle(title);
            }
            return true;
        });
    }
}
