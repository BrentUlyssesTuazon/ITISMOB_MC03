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

public class RatedActivity extends AppCompatActivity {

    // Declare UI Widgets
    TextView EmptyTv;
    RecyclerView RatedRv;

    ArrayList<Restaurant> ratedRestaurants;
    RestaurantAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_rated);

        // Connect variables to XML views
        EmptyTv = findViewById(R.id.emptyTv);
        RatedRv = findViewById(R.id.ratedRv);

        // Tell how it arranges the rows
        RatedRv.setLayoutManager(new LinearLayoutManager(this));

        // Declare Button Clicks
        // Bottom navigation
        NavHelper.setupBottomNav(this, RatedActivity.class);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadRatedRestaurants();
    }

    private void loadRatedRestaurants() {
        ratedRestaurants = DataGenerator.getRatedRestaurants();

        // Empty state
        if (ratedRestaurants.isEmpty()) {
            EmptyTv.setVisibility(View.VISIBLE);
            RatedRv.setVisibility(View.GONE);
        } else {
            EmptyTv.setVisibility(View.GONE);
            RatedRv.setVisibility(View.VISIBLE);
        }

        // Give the Adapter
        adapter = new RestaurantAdapter(ratedRestaurants, null);
        RatedRv.setAdapter(adapter);
    }
}
