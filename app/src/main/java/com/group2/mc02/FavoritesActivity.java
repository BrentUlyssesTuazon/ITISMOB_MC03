package com.group2.mc02;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FavoritesActivity extends AppCompatActivity {

    private Button btnFavSortToggle;
    private TextView tvEmptyFavorites;
    private RecyclerView rvFavoriteRestaurants;

    private Button navHome;
    private Button navFavorites;
    private Button navRated;

    private List<Restaurant> favList = new ArrayList<>();
    private RestaurantAdapter adapter;
    private boolean sortByDistance = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_favorites);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Bind UI Elements
        btnFavSortToggle = findViewById(R.id.btnFavSortToggle);
        tvEmptyFavorites = findViewById(R.id.tvEmptyFavorites);
        rvFavoriteRestaurants = findViewById(R.id.rvFavoriteRestaurants);

        navHome = findViewById(R.id.navHome);
        navFavorites = findViewById(R.id.navFavorites);
        navRated = findViewById(R.id.navRated);

        // RecyclerView Setup
        rvFavoriteRestaurants.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RestaurantAdapter(favList, new RestaurantViewHolder.OnRestaurantClickListener() {
            @Override
            public void onItemClick(Restaurant restaurant) {
                Intent intent = new Intent(FavoritesActivity.this, RestaurantDetailActivity.class);
                intent.putExtra(CategoryResultsActivity.EXTRA_RESTAURANT_ID, restaurant.getId());
                startActivity(intent);
            }

            @Override
            public void onFavoriteClick(Restaurant restaurant, int position) {
                DataGenerator.toggleFavorite(restaurant.getId());
                Toast.makeText(FavoritesActivity.this, "Removed from Favorites.", Toast.LENGTH_SHORT).show();
                loadFavoriteRestaurants();
            }
        });
        rvFavoriteRestaurants.setAdapter(adapter);

        // Sort Toggle (Distance vs Open Status)
        btnFavSortToggle.setOnClickListener(v -> {
            sortByDistance = !sortByDistance;
            if (sortByDistance) {
                btnFavSortToggle.setText("Sort: Distance");
            } else {
                btnFavSortToggle.setText("Sort: Open Now");
            }
            loadFavoriteRestaurants();
        });

        // Bottom Navigation
        navHome.setOnClickListener(v -> {
            Intent intent = new Intent(FavoritesActivity.this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        navRated.setOnClickListener(v -> {
            Intent intent = new Intent(FavoritesActivity.this, RatedActivity.class);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFavoriteRestaurants();
    }

    private void loadFavoriteRestaurants() {
        favList = DataGenerator.getFavoriteRestaurants();

        if (sortByDistance) {
            Collections.sort(favList, (r1, r2) -> Double.compare(r1.getDistanceKm(), r2.getDistanceKm()));
        } else {
            Collections.sort(favList, (r1, r2) -> Boolean.compare(r2.isOpen(), r1.isOpen()));
        }

        if (favList.isEmpty()) {
            tvEmptyFavorites.setVisibility(View.VISIBLE);
            rvFavoriteRestaurants.setVisibility(View.GONE);
        } else {
            tvEmptyFavorites.setVisibility(View.GONE);
            rvFavoriteRestaurants.setVisibility(View.VISIBLE);
        }

        adapter.updateData(favList);
    }
}
