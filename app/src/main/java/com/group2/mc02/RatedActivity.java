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
    Button HomeNavBtn, FavoritesNavBtn, RatedNavBtn;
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
        HomeNavBtn = findViewById(R.id.homeNavBtn);
        FavoritesNavBtn = findViewById(R.id.favoritesNavBtn);
        RatedNavBtn = findViewById(R.id.ratedNavBtn);

        // Tell how it arranges the rows
        RatedRv.setLayoutManager(new LinearLayoutManager(this));

        // Declare Button Clicks
        HomeNavBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(RatedActivity.this, HomeActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(i);
                finish();
            }
        });

        FavoritesNavBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(RatedActivity.this, FavoritesActivity.class);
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
