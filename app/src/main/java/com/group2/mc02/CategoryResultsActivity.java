package com.group2.mc02;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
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

public class CategoryResultsActivity extends AppCompatActivity {

    public static final String EXTRA_RESTAURANT_ID = "EXTRA_RESTAURANT_ID";

    private TextView tvCategoryTitle;
    private ImageButton btnBackHeader;
    private EditText etSearch;
    private Button btnSort;
    private TextView tvEmptyState;
    private RecyclerView rvCategoryRestaurants;

    private Button navHome;
    private Button navFavorites;
    private Button navRated;

    private String selectedCuisine = "All";
    private List<Restaurant> displayList = new ArrayList<>();
    private RestaurantAdapter adapter;
    private int sortMode = 0; // 0 = Distance, 1 = Rating, 2 = Price

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_category_results);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (getIntent().hasExtra(HomeActivity.EXTRA_CUISINE)) {
            selectedCuisine = getIntent().getStringExtra(HomeActivity.EXTRA_CUISINE);
        }

        // Bind UI Elements
        tvCategoryTitle = findViewById(R.id.tvCategoryTitle);
        btnBackHeader = findViewById(R.id.btnBackHeader);
        etSearch = findViewById(R.id.etSearch);
        btnSort = findViewById(R.id.btnSort);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        rvCategoryRestaurants = findViewById(R.id.rvCategoryRestaurants);

        navHome = findViewById(R.id.navHome);
        navFavorites = findViewById(R.id.navFavorites);
        navRated = findViewById(R.id.navRated);

        // Header Title
        if ("All".equalsIgnoreCase(selectedCuisine)) {
            tvCategoryTitle.setText("ALL RESTAURANTS");
        } else {
            tvCategoryTitle.setText("RESULTS - " + selectedCuisine.toUpperCase());
        }

        // Back Action
        btnBackHeader.setOnClickListener(v -> finish());

        // Setup RecyclerView
        rvCategoryRestaurants.setLayoutManager(new LinearLayoutManager(this));

        adapter = new RestaurantAdapter(displayList, new RestaurantViewHolder.OnRestaurantClickListener() {
            @Override
            public void onItemClick(Restaurant restaurant) {
                Intent intent = new Intent(CategoryResultsActivity.this, RestaurantDetailActivity.class);
                intent.putExtra(EXTRA_RESTAURANT_ID, restaurant.getId());
                startActivity(intent);
            }

            @Override
            public void onFavoriteClick(Restaurant restaurant, int position) {
                boolean isFav = DataGenerator.toggleFavorite(restaurant.getId());
                if (isFav) {
                    Toast.makeText(CategoryResultsActivity.this, "Added to Favorites!", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(CategoryResultsActivity.this, "Removed from Favorites.", Toast.LENGTH_SHORT).show();
                }
                loadAndFilterRestaurants();
            }
        });
        rvCategoryRestaurants.setAdapter(adapter);

        // Search Input Listener
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadAndFilterRestaurants();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Sort Button Listener
        btnSort.setOnClickListener(v -> {
            sortMode = (sortMode + 1) % 3;
            if (sortMode == 0) {
                btnSort.setText("Sort: Distance");
            } else if (sortMode == 1) {
                btnSort.setText("Sort: Rating");
            } else {
                btnSort.setText("Sort: Price");
            }
            loadAndFilterRestaurants();
        });

        // Bottom Navigation
        navHome.setOnClickListener(v -> {
            Intent intent = new Intent(CategoryResultsActivity.this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        navFavorites.setOnClickListener(v -> {
            Intent intent = new Intent(CategoryResultsActivity.this, FavoritesActivity.class);
            startActivity(intent);
        });

        navRated.setOnClickListener(v -> {
            Intent intent = new Intent(CategoryResultsActivity.this, RatedActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAndFilterRestaurants();
    }

    private void loadAndFilterRestaurants() {
        String searchQuery = etSearch.getText().toString().trim();
        displayList = DataGenerator.searchRestaurants(searchQuery, selectedCuisine);

        // Apply Sorting
        if (sortMode == 0) {
            // Distance Ascending
            Collections.sort(displayList, (r1, r2) -> Double.compare(r1.getDistanceKm(), r2.getDistanceKm()));
        } else if (sortMode == 1) {
            // Rating Descending
            Collections.sort(displayList, (r1, r2) -> Float.compare(r2.getRating(), r1.getRating()));
        } else {
            // Price Ascending length of price level ($$, $$$)
            Collections.sort(displayList, (r1, r2) -> Integer.compare(r1.getPriceLevel().length(), r2.getPriceLevel().length()));
        }

        if (displayList.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            rvCategoryRestaurants.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            rvCategoryRestaurants.setVisibility(View.VISIBLE);
        }

        adapter.updateData(displayList);
    }
}
