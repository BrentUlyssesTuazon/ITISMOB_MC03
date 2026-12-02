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

public class HomeActivity extends AppCompatActivity {

    // Declare UI Widgets
    TextView WelcomeTv, WeatherIconTv, WeatherTempTv, WeatherDescTv, WeatherTipTv;
    Button ChineseBtn, DessertsBtn, IndianBtn, FilipinoBtn, JapaneseBtn;
    Button StreetFoodBtn, KoreanBtn, ThaiBtn, MexicanBtn, AllRestaurantsBtn;
    Button LogoutBtn;

    // -1 until the catalog has loaded
    int openNow = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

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

        // Upload the restaurant catalog if Firestore is still empty (debug builds only,
        // and the rules only allow the admin account to do it)
        if (BuildConfig.DEBUG) {
            CatalogSeeder.seedIfEmpty();
        }

        // Greet the logged in user. Show the saved name right away, onResume refreshes it from Firebase.
        showWelcome(PrefsHelper.getFullName(this));

        WeatherIconTv = findViewById(R.id.weatherIconTv);
        WeatherTempTv = findViewById(R.id.weatherTempTv);
        WeatherDescTv = findViewById(R.id.weatherDescTv);
        WeatherTipTv = findViewById(R.id.weatherTipTv);
        // The weather itself is loaded in onResume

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

    private void loadWelcome() {
        new UserDAO().getFullName(new DataCallback<String>() {
            @Override
            public void onSuccess(String fullName) {
                PrefsHelper.saveFullName(HomeActivity.this, fullName);
                showWelcome(fullName);
            }

            @Override
            public void onError(String message) {
                // Keep showing the saved name
            }
        });

        new RestaurantDAO(this).getOpenCount(new DataCallback<Integer>() {
            @Override
            public void onSuccess(Integer openCount) {
                openNow = openCount;
                showWelcome(PrefsHelper.getFullName(HomeActivity.this));
            }

            @Override
            public void onError(String message) {
                Toast.makeText(HomeActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showWelcome(String fullName) {
        String greeting = fullName.isEmpty() ? "Welcome!" : "Welcome, " + fullName + "!";
        if (openNow == 1) {
            greeting += " 1 spot near Taft is open now.";
        } else if (openNow >= 0) {
            greeting += " " + openNow + " spots near Taft are open now.";
        }
        WelcomeTv.setText(greeting);
    }

    // Runs every time Home is shown, so the open count and weather stay up to date
    // (ex. after the internet comes back)
    @Override
    protected void onResume() {
        super.onResume();
        loadWelcome();
        loadWeather();
    }

    private void loadWeather() {
        WeatherFetcher.fetch(new WeatherFetcher.Listener() {
            @Override
            public void onResult(String icon, String temp, String description, String tip) {
                WeatherIconTv.setText(icon);
                WeatherTempTv.setText(temp);
                WeatherDescTv.setText(description);
                WeatherTipTv.setText(tip);
            }

            @Override
            public void onFailure() {
                WeatherIconTv.setText("📡");
                WeatherTempTv.setText("Weather unavailable");
                WeatherDescTv.setText("Check your internet connection");
                WeatherTipTv.setText("You can still browse every restaurant");
            }
        });
    }

    private void openCategory(String cuisineName) {
        Intent i = new Intent(HomeActivity.this, CategoryResultsActivity.class);
        i.putExtra(CategoryResultsActivity.CUISINE_KEY, cuisineName);
        startActivity(i);
    }
}
