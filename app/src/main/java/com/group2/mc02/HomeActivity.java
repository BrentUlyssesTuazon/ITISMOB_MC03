package com.group2.mc02;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.card.MaterialCardView;

public class HomeActivity extends AppCompatActivity {

    public static final String EXTRA_CUISINE = "EXTRA_CUISINE";

    private MaterialCardView cardChinese;
    private MaterialCardView cardDesserts;
    private MaterialCardView cardIndian;
    private MaterialCardView cardFilipino;
    private MaterialCardView cardJapanese;
    private MaterialCardView cardStreetFood;
    private MaterialCardView cardKorean;
    private MaterialCardView cardThai;
    private MaterialCardView cardMexican;
    private MaterialCardView cardAll;

    private Button navHome;
    private Button navFavorites;
    private Button navRated;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Bind Category Cards
        cardChinese = findViewById(R.id.cardChinese);
        cardDesserts = findViewById(R.id.cardDesserts);
        cardIndian = findViewById(R.id.cardIndian);
        cardFilipino = findViewById(R.id.cardFilipino);
        cardJapanese = findViewById(R.id.cardJapanese);
        cardStreetFood = findViewById(R.id.cardStreetFood);
        cardKorean = findViewById(R.id.cardKorean);
        cardThai = findViewById(R.id.cardThai);
        cardMexican = findViewById(R.id.cardMexican);
        cardAll = findViewById(R.id.cardAll);

        // Bind Nav Buttons
        navHome = findViewById(R.id.navHome);
        navFavorites = findViewById(R.id.navFavorites);
        navRated = findViewById(R.id.navRated);

        // Clicks for Categories
        cardChinese.setOnClickListener(v -> openCategory("Chinese"));
        cardDesserts.setOnClickListener(v -> openCategory("Desserts"));
        cardIndian.setOnClickListener(v -> openCategory("Indian"));
        cardFilipino.setOnClickListener(v -> openCategory("Filipino"));
        cardJapanese.setOnClickListener(v -> openCategory("Japanese"));
        cardStreetFood.setOnClickListener(v -> openCategory("Street Food"));
        cardKorean.setOnClickListener(v -> openCategory("Korean"));
        cardThai.setOnClickListener(v -> openCategory("Thai"));
        cardMexican.setOnClickListener(v -> openCategory("Mexican"));
        cardAll.setOnClickListener(v -> openCategory("All"));

        // Bottom Navigation
        navFavorites.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, FavoritesActivity.class);
            startActivity(intent);
        });

        navRated.setOnClickListener(v -> {
            Intent intent = new Intent(HomeActivity.this, RatedActivity.class);
            startActivity(intent);
        });
    }

    private void openCategory(String cuisineName) {
        Intent intent = new Intent(HomeActivity.this, CategoryResultsActivity.class);
        intent.putExtra(EXTRA_CUISINE, cuisineName);
        startActivity(intent);
    }
}
