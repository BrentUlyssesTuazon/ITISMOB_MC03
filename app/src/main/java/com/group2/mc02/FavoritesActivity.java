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
import java.util.Comparator;

public class FavoritesActivity extends AppCompatActivity
        implements RestaurantAdapter.OnFavoriteChangedListener {

    // Declare UI Widgets
    TextView EmptyTv;
    Button SortBtn;
    RecyclerView FavoriteRv;

    ArrayList<Restaurant> favorites;
    RestaurantAdapter adapter;
    FavoriteDAO favoriteDAO;
    boolean sortByDistance = true;

    // Same idea as CategoryResultsActivity, only the newest load gets shown
    int requestNumber = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_favorites);

        favoriteDAO = new FavoriteDAO(this);

        // Connect variables to XML views
        EmptyTv = findViewById(R.id.emptyTv);
        SortBtn = findViewById(R.id.sortBtn);
        FavoriteRv = findViewById(R.id.favoriteRv);

        // Tell how it arranges the rows
        FavoriteRv.setLayoutManager(new LinearLayoutManager(this));

        // Declare Button Clicks
        SortBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sortByDistance = !sortByDistance;

                if (sortByDistance) {
                    SortBtn.setText("Sort: Distance");
                } else {
                    SortBtn.setText("Sort: Open Now");
                }

                showFavorites();
            }
        });

        // Bottom navigation
        NavHelper.setupBottomNav(this, FavoritesActivity.class);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadFavorites();
    }

    private void loadFavorites() {
        final int thisRequest = ++requestNumber;

        favoriteDAO.getFavorites(new DataCallback<ArrayList<Restaurant>>() {
            @Override
            public void onSuccess(ArrayList<Restaurant> result) {
                if (thisRequest != requestNumber) {
                    return;
                }
                favorites = result;
                showFavorites();
            }

            @Override
            public void onError(String message) {
                if (thisRequest == requestNumber) {
                    Toast.makeText(FavoritesActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void showFavorites() {
        // Still loading
        if (favorites == null) {
            return;
        }

        if (sortByDistance) {
            // Distance, nearest first
            Collections.sort(favorites, new Comparator<Restaurant>() {
                @Override
                public int compare(Restaurant r1, Restaurant r2) {
                    return Double.compare(r1.getDistanceKm(), r2.getDistanceKm());
                }
            });
        } else {
            // Open restaurants first
            Collections.sort(favorites, new Comparator<Restaurant>() {
                @Override
                public int compare(Restaurant r1, Restaurant r2) {
                    return Boolean.compare(r2.isOpen(), r1.isOpen());
                }
            });
        }

        // Empty state
        if (favorites.isEmpty()) {
            EmptyTv.setVisibility(View.VISIBLE);
            FavoriteRv.setVisibility(View.GONE);
        } else {
            EmptyTv.setVisibility(View.GONE);
            FavoriteRv.setVisibility(View.VISIBLE);
        }

        // Give the Adapter
        adapter = new RestaurantAdapter(favorites, this);
        FavoriteRv.setAdapter(adapter);
    }

    @Override
    public void onFavoriteChanged() {
        // Rebuild the list so an un-favorited restaurant disappears
        loadFavorites();
    }
}
