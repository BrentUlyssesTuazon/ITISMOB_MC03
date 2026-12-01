package com.group2.mc02;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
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
import java.util.Comparator;

public class CategoryResultsActivity extends AppCompatActivity {

    // Key used to pass the cuisine from HomeActivity through the Intent
    public static final String CUISINE_KEY = "CUISINE_KEY";

    // Declare UI Widgets
    TextView CategoryTitleTv, LocationTv, EmptyTv;
    EditText SearchEt;
    Button SearchBtn, SortBtn, BackBtn, PriceFilterBtn, DistanceFilterBtn;
    RecyclerView RestaurantRv;

    ArrayList<Restaurant> restaurants;
    RestaurantAdapter adapter;
    RestaurantDAO restaurantDAO;
    String cuisine = "All";
    int sortMode = 0;

    // Goes up every time we ask Firebase for a new list, so an older slow
    // answer can't replace a newer one (ex. typing a search quickly)
    int requestNumber = 0;

    // Filters: 0 = Any. priceFilter 1-3 matches the number of ₱ signs.
    int priceFilter = 0;
    int distanceFilter = 0;

    // Max distance in km for each distanceFilter step (index 0 = Any)
    double[] distanceLimits = {0, 0.5, 1.0, 2.0};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_category_results);

        restaurantDAO = new RestaurantDAO(this);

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
        PriceFilterBtn = findViewById(R.id.priceFilterBtn);
        DistanceFilterBtn = findViewById(R.id.distanceFilterBtn);
        RestaurantRv = findViewById(R.id.restaurantRv);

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

        PriceFilterBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                priceFilter = (priceFilter + 1) % 4;

                if (priceFilter == 0) {
                    PriceFilterBtn.setText("Price: Any");
                } else if (priceFilter == 1) {
                    PriceFilterBtn.setText("Price: ₱");
                } else if (priceFilter == 2) {
                    PriceFilterBtn.setText("Price: ₱₱");
                } else {
                    PriceFilterBtn.setText("Price: ₱₱₱");
                }

                loadRestaurants();
            }
        });

        DistanceFilterBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                distanceFilter = (distanceFilter + 1) % distanceLimits.length;

                if (distanceFilter == 0) {
                    DistanceFilterBtn.setText("Within: Any");
                } else {
                    DistanceFilterBtn.setText("Within: " + distanceLimits[distanceFilter] + " km");
                }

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
        NavHelper.setupBottomNav(this, null);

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
        final int thisRequest = ++requestNumber;
        LocationTv.setText("Loading places near Taft / Manila...");

        restaurantDAO.search(SearchEt.getText().toString(), cuisine,
                new DataCallback<ArrayList<Restaurant>>() {
                    @Override
                    public void onSuccess(ArrayList<Restaurant> found) {
                        // Fill in the star, reserved and rated badges for this user
                        restaurantDAO.applyUserState(found, new DataCallback<ArrayList<Restaurant>>() {
                            @Override
                            public void onSuccess(ArrayList<Restaurant> withState) {
                                if (thisRequest == requestNumber) {
                                    showRestaurants(withState);
                                }
                            }

                            @Override
                            public void onError(String message) {
                                showError(thisRequest, message);
                            }
                        });
                    }

                    @Override
                    public void onError(String message) {
                        showError(thisRequest, message);
                    }
                });
    }

    private void showError(int request, String message) {
        if (request != requestNumber) {
            return;
        }
        LocationTv.setText("Couldn't load places");
        Toast.makeText(CategoryResultsActivity.this, message, Toast.LENGTH_SHORT).show();
    }

    private void showRestaurants(ArrayList<Restaurant> found) {
        restaurants = found;

        // Apply filters (keep only the restaurants that match)
        ArrayList<Restaurant> filtered = new ArrayList<Restaurant>();
        for (int i = 0; i < restaurants.size(); i++) {
            Restaurant r = restaurants.get(i);

            if (priceFilter != 0 && r.getPriceLevel().length() != priceFilter) {
                continue;
            }
            if (distanceFilter != 0 && r.getDistanceKm() > distanceLimits[distanceFilter]) {
                continue;
            }
            filtered.add(r);
        }
        restaurants = filtered;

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

        // Show how many places match
        if (restaurants.size() == 1) {
            LocationTv.setText("1 place near Taft / Manila");
        } else {
            LocationTv.setText(restaurants.size() + " places near Taft / Manila");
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