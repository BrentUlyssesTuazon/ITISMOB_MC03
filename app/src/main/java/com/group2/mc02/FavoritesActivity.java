package com.group2.mc02;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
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

public class FavoritesActivity extends AppCompatActivity
        implements RestaurantAdapter.OnFavoriteChangedListener {

    // Declare UI Widgets
    TextView EmptyTv;
    Button SortBtn, HomeNavBtn, FavoritesNavBtn, RatedNavBtn;
    RecyclerView FavoriteRv;

    ArrayList<Restaurant> favorites;
    RestaurantAdapter adapter;
    boolean sortByDistance = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_favorites);

        // Connect variables to XML views
        EmptyTv = findViewById(R.id.emptyTv);
        SortBtn = findViewById(R.id.sortBtn);
        FavoriteRv = findViewById(R.id.favoriteRv);
        HomeNavBtn = findViewById(R.id.homeNavBtn);
        FavoritesNavBtn = findViewById(R.id.favoritesNavBtn);
        RatedNavBtn = findViewById(R.id.ratedNavBtn);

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

                loadFavorites();
            }
        });

        HomeNavBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(FavoritesActivity.this, HomeActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(i);
                finish();
            }
        });

        RatedNavBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(FavoritesActivity.this, RatedActivity.class);
                startActivity(i);
                finish();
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
        loadFavorites();
    }

    private void loadFavorites() {
        favorites = DataGenerator.getFavoriteRestaurants();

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
