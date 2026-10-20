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

public class HomeActivity extends AppCompatActivity {

    // Declare UI Widgets
    TextView WelcomeTv;
    Button ChineseBtn, DessertsBtn, IndianBtn, FilipinoBtn, JapaneseBtn;
    Button StreetFoodBtn, KoreanBtn, ThaiBtn, MexicanBtn, AllRestaurantsBtn;
    Button HomeNavBtn, FavoritesNavBtn, RatedNavBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        DataGenerator.initializeData();

        // Connect variables to XML views
        WelcomeTv = findViewById(R.id.welcomeTv);
        ChineseBtn = findViewById(R.id.chineseBtn);
        DessertsBtn = findViewById(R.id.dessertsBtn);
        IndianBtn = findViewById(R.id.indianBtn);
        FilipinoBtn = findViewById(R.id.filipinoBtn);
        JapaneseBtn = findViewById(R.id.japaneseBtn);
        StreetFoodBtn = findViewById(R.id.streetFoodBtn);
        KoreanBtn = findViewById(R.id.koreanBtn);
        ThaiBtn = findViewById(R.id.thaiBtn);
        MexicanBtn = findViewById(R.id.mexicanBtn);
        AllRestaurantsBtn = findViewById(R.id.allRestaurantsBtn);
        HomeNavBtn = findViewById(R.id.homeNavBtn);
        FavoritesNavBtn = findViewById(R.id.favoritesNavBtn);
        RatedNavBtn = findViewById(R.id.ratedNavBtn);

        // Show who is logged in
        WelcomeTv.setText("Logged in as " + DataGenerator.getCurrentUserName()
                + "  |  Birthday: " + DataGenerator.getCurrentUserBirthday());

        // Declare Button Clicks for the cuisine categories
        ChineseBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openCategory("Chinese");
            }
        });

        DessertsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openCategory("Desserts");
            }
        });

        IndianBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openCategory("Indian");
            }
        });

        FilipinoBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openCategory("Filipino");
            }
        });

        JapaneseBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openCategory("Japanese");
            }
        });

        StreetFoodBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openCategory("Street Food");
            }
        });

        KoreanBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openCategory("Korean");
            }
        });

        ThaiBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openCategory("Thai");
            }
        });

        MexicanBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openCategory("Mexican");
            }
        });

        AllRestaurantsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openCategory("All");
            }
        });

        // Bottom navigation
        FavoritesNavBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(HomeActivity.this, FavoritesActivity.class);
                startActivity(i);
            }
        });

        RatedNavBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(HomeActivity.this, RatedActivity.class);
                startActivity(i);
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void openCategory(String cuisineName) {
        Intent i = new Intent(HomeActivity.this, CategoryResultsActivity.class);
        i.putExtra(CategoryResultsActivity.CUISINE_KEY, cuisineName);
        startActivity(i);
    }
}
