package com.group2.mc02;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class CategoryResultsActivity extends AppCompatActivity {

    // Key used to pass the cuisine from HomeActivity through the Intent
    public static final String CUISINE_KEY = "CUISINE_KEY";

    // Declare UI Widgets
    TextView CategoryTitleTv, LocationTv, EmptyTv;
    EditText SearchEt;
    Button SearchBtn, SortBtn, BackBtn;
    Button HomeNavBtn, FavoritesNavBtn, RatedNavBtn;
    RecyclerView RestaurantRv;

    ArrayList<Restaurant> restaurants;
    RestaurantAdapter adapter;
    String cuisine = "All";
    int sortMode = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_category_results);

        // Read the cuisine sent by HomeActivity
        String selectedCuisine = getIntent().getStringExtra(CUISINE_KEY);
        if (selectedCuisine != null) {
            cuisine = selectedCuisine;
        }

        // Connect variables to XML views
        CategoryTitleTv = findViewById(R.id.categoryTitleTv);
        LocationTv = findViewById(R.id.locationTv);
        EmptyTv = findViewById(R.id.emptyTv);
        SearchEt = findViewById(R.id.searchEt);
        SearchBtn = findViewById(R.id.searchBtn);
        SortBtn = findViewById(R.id.sortBtn);
        BackBtn = findViewById(R.id.backBtn);
        RestaurantRv = findViewById(R.id.restaurantRv);
        HomeNavBtn = findViewById(R.id.homeNavBtn);
        FavoritesNavBtn = findViewById(R.id.favoritesNavBtn);
        RatedNavBtn = findViewById(R.id.ratedNavBtn);

        // View title
        if (cuisine.equals("All")) {
            CategoryTitleTv.setText("All Restaurants");
        } else {
            CategoryTitleTv.setText(cuisine + " Restaurants");
        }

        // Tell how it arranges the rows
        RestaurantRv.setLayoutManager(new LinearLayoutManager(this));

        // Declare Button Clicks
        BackBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        SearchBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadRestaurants();
            }
        });

        SortBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sortMode = (sortMode + 1) % 3;

                if (sortMode == 0) {
                    SortBtn.setText("Sort: Distance");
                } else if (sortMode == 1) {
                    SortBtn.setText("Sort: Rating");
                } else {
                    SortBtn.setText("Sort: Price");
                }

                loadRestaurants();
            }
        });

        // Bottom navigation
        HomeNavBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(CategoryResultsActivity.this, HomeActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(i);
                finish();
            }
        });

        FavoritesNavBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(CategoryResultsActivity.this, FavoritesActivity.class);
                startActivity(i);
            }
        });

        RatedNavBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(CategoryResultsActivity.this, RatedActivity.class);
                startActivity(i);
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRestaurants();
    }

    private void loadRestaurants() {
        restaurants = DataGenerator.searchRestaurants(SearchEt.getText().toString(), cuisine);

        // Apply sorting
        if (sortMode == 0) {
            // Distance, nearest first
            Collections.sort(restaurants, new Comparator<Restaurant>() {
                @Override
                public int compare(Restaurant r1, Restaurant r2) {
                    return Double.compare(r1.getDistanceKm(), r2.getDistanceKm());
                }
            });
        } else if (sortMode == 1) {
            // Rating, highest first
            Collections.sort(restaurants, new Comparator<Restaurant>() {
                @Override
                public int compare(Restaurant r1, Restaurant r2) {
                    return Float.compare(r2.getRating(), r1.getRating());
                }
            });
        } else {
            // Price level, cheapest first
            Collections.sort(restaurants, new Comparator<Restaurant>() {
                @Override
                public int compare(Restaurant r1, Restaurant r2) {
                    return Integer.compare(r1.getPriceLevel().length(), r2.getPriceLevel().length());
                }
            });
        }

        // Empty state
        if (restaurants.isEmpty()) {
            EmptyTv.setVisibility(View.VISIBLE);
            RestaurantRv.setVisibility(View.GONE);
        } else {
            EmptyTv.setVisibility(View.GONE);
            RestaurantRv.setVisibility(View.VISIBLE);
        }

        // Give the Adapter
        adapter = new RestaurantAdapter(restaurants, null);
        RestaurantRv.setAdapter(adapter);
    }
}
