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
    Button LogoutBtn;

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
        LogoutBtn = findViewById(R.id.logoutBtn);

        // Greet the logged in user
        UserDAO userDAO = new UserDAO(this);
        String fullName = userDAO.getFullName(PrefsHelper.getUserId(this));

        RestaurantDAO restaurantDAO = new RestaurantDAO(this);
        WelcomeTv.setText("Welcome, " + fullName + "! "
                + restaurantDAO.getOpenCount() + " spots near Taft are open now.");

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

        LogoutBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                NavHelper.logout(HomeActivity.this);
            }
        });

        // Bottom navigation
        NavHelper.setupBottomNav(this, HomeActivity.class);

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
