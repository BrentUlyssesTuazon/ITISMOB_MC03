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
import java.util.List;

public class RatedActivity extends AppCompatActivity {

    private TextView tvEmptyRated;
    private RecyclerView rvRatedRestaurants;

    private Button navHome;
    private Button navFavorites;
    private Button navRated;

    private List<Restaurant> ratedList = new ArrayList<>();
    private RestaurantAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_rated);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Bind UI Elements
        tvEmptyRated = findViewById(R.id.tvEmptyRated);
        rvRatedRestaurants = findViewById(R.id.rvRatedRestaurants);

        navHome = findViewById(R.id.navHome);
        navFavorites = findViewById(R.id.navFavorites);
        navRated = findViewById(R.id.navRated);

        // RecyclerView Setup
        rvRatedRestaurants.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RestaurantAdapter(ratedList, new RestaurantViewHolder.OnRestaurantClickListener() {
            @Override
            public void onItemClick(Restaurant restaurant) {
                Intent intent = new Intent(RatedActivity.this, RestaurantDetailActivity.class);
                intent.putExtra(CategoryResultsActivity.EXTRA_RESTAURANT_ID, restaurant.getId());
                startActivity(intent);
            }

            @Override
            public void onFavoriteClick(Restaurant restaurant, int position) {
                DataGenerator.toggleFavorite(restaurant.getId());
                Toast.makeText(RatedActivity.this, "Updated Favorites.", Toast.LENGTH_SHORT).show();
                loadRatedRestaurants();
            }
        });
        rvRatedRestaurants.setAdapter(adapter);

        // Bottom Navigation
        navHome.setOnClickListener(v -> {
            Intent intent = new Intent(RatedActivity.this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        navFavorites.setOnClickListener(v -> {
            Intent intent = new Intent(RatedActivity.this, FavoritesActivity.class);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRatedRestaurants();
    }

    private void loadRatedRestaurants() {
        ratedList = DataGenerator.getRatedRestaurants();

        if (ratedList.isEmpty()) {
            tvEmptyRated.setVisibility(View.VISIBLE);
            rvRatedRestaurants.setVisibility(View.GONE);
        } else {
            tvEmptyRated.setVisibility(View.GONE);
            rvRatedRestaurants.setVisibility(View.VISIBLE);
        }

        adapter.updateData(ratedList);
    }
}
