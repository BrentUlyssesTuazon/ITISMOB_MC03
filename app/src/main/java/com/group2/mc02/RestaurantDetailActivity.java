package com.group2.mc02;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class RestaurantDetailActivity extends AppCompatActivity {

    // Key used to pass the restaurant id through the Intent
    public static final String RESTAURANT_ID_KEY = "RESTAURANT_ID_KEY";

    // Declare UI Widgets
    ImageView DetailImageIv;
    TextView DetailNameTv, DetailCuisineTv, DetailAddressTv, DetailRatingTv;
    TextView DetailDistanceTv, DetailPriceTv, DetailStatusTv, DetailHoursTv;
    TextView ReservationStatusTv, UserRatingTv;
    Button Rate1Btn, Rate2Btn, Rate3Btn, Rate4Btn, Rate5Btn;
    Button ReserveBtn, FavoriteBtn, BackBtn;
    Button HomeNavBtn, FavoritesNavBtn, RatedNavBtn;
    RecyclerView MenuRv;

    Restaurant currentRestaurant;
    MenuAdapter menuAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_restaurant_detail);

        // Read the data sent by RestaurantAdapter
        Intent intent = getIntent();
        int restaurantId = intent.getIntExtra(RESTAURANT_ID_KEY, 0);
        currentRestaurant = DataGenerator.getRestaurantById(restaurantId);

        if (currentRestaurant == null) {
            Toast.makeText(this, "Restaurant not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Connect variables to XML views
        DetailImageIv = findViewById(R.id.detailImageIv);
        DetailNameTv = findViewById(R.id.detailNameTv);
        DetailCuisineTv = findViewById(R.id.detailCuisineTv);
        DetailAddressTv = findViewById(R.id.detailAddressTv);
        DetailRatingTv = findViewById(R.id.detailRatingTv);
        DetailDistanceTv = findViewById(R.id.detailDistanceTv);
        DetailPriceTv = findViewById(R.id.detailPriceTv);
        DetailStatusTv = findViewById(R.id.detailStatusTv);
        DetailHoursTv = findViewById(R.id.detailHoursTv);
        ReservationStatusTv = findViewById(R.id.reservationStatusTv);
        UserRatingTv = findViewById(R.id.userRatingTv);
        Rate1Btn = findViewById(R.id.rate1Btn);
        Rate2Btn = findViewById(R.id.rate2Btn);
        Rate3Btn = findViewById(R.id.rate3Btn);
        Rate4Btn = findViewById(R.id.rate4Btn);
        Rate5Btn = findViewById(R.id.rate5Btn);
        ReserveBtn = findViewById(R.id.reserveBtn);
        FavoriteBtn = findViewById(R.id.favoriteBtn);
        BackBtn = findViewById(R.id.backBtn);
        MenuRv = findViewById(R.id.menuRv);
        HomeNavBtn = findViewById(R.id.homeNavBtn);
        FavoritesNavBtn = findViewById(R.id.favoritesNavBtn);
        RatedNavBtn = findViewById(R.id.ratedNavBtn);

        // Tell how it arranges the rows
        MenuRv.setLayoutManager(new LinearLayoutManager(this));

        // Give the Adapter
        menuAdapter = new MenuAdapter(currentRestaurant.getMenuItems(), currentRestaurant.getId());
        MenuRv.setAdapter(menuAdapter);

        // Declare Button Clicks
        BackBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        ReserveBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                DataGenerator.reserveSeat(currentRestaurant.getId());
                Toast.makeText(RestaurantDetailActivity.this,
                        "Seat reserved at " + currentRestaurant.getName(),
                        Toast.LENGTH_SHORT).show();
                updateScreen();
            }
        });

        // A restaurant can only be rated after the user reserved a seat
        Rate1Btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                rateRestaurant(1);
            }
        });

        Rate2Btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                rateRestaurant(2);
            }
        });

        Rate3Btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                rateRestaurant(3);
            }
        });

        Rate4Btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                rateRestaurant(4);
            }
        });

        Rate5Btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                rateRestaurant(5);
            }
        });

        FavoriteBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean isFavorite = DataGenerator.toggleFavorite(currentRestaurant.getId());

                if (isFavorite) {
                    Toast.makeText(RestaurantDetailActivity.this,
                            "Added to Favorites",
                            Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(RestaurantDetailActivity.this,
                            "Removed from Favorites",
                            Toast.LENGTH_SHORT).show();
                }

                updateScreen();
            }
        });

        // Bottom navigation
        HomeNavBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(RestaurantDetailActivity.this, HomeActivity.class);
                i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
                startActivity(i);
                finish();
            }
        });

        FavoritesNavBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(RestaurantDetailActivity.this, FavoritesActivity.class);
                startActivity(i);
            }
        });

        RatedNavBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(RestaurantDetailActivity.this, RatedActivity.class);
                startActivity(i);
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        updateScreen();
    }

    private void rateRestaurant(int stars) {
        if (!currentRestaurant.isReserved()) {
            Toast.makeText(RestaurantDetailActivity.this,
                    "Reserve a seat at this restaurant before rating it",
                    Toast.LENGTH_LONG).show();
            return;
        }

        DataGenerator.rateRestaurant(currentRestaurant.getId(), stars);
        Toast.makeText(RestaurantDetailActivity.this,
                "Thank you! You rated " + stars + " star(s)",
                Toast.LENGTH_SHORT).show();

        updateScreen();
    }

    private void updateScreen() {
        DetailImageIv.setImageResource(currentRestaurant.getImageId());
        DetailNameTv.setText(currentRestaurant.getName());
        DetailCuisineTv.setText(currentRestaurant.getCuisine());
        DetailAddressTv.setText(currentRestaurant.getLocationAddress());
        DetailRatingTv.setText("★ " + currentRestaurant.getRating());
        DetailDistanceTv.setText(currentRestaurant.getDistanceKm() + " km");
        DetailPriceTv.setText(currentRestaurant.getPriceLevel());
        DetailHoursTv.setText(currentRestaurant.getOperatingHours());

        if (currentRestaurant.isOpen()) {
            DetailStatusTv.setText("OPEN");
            DetailStatusTv.setTextColor(ContextCompat.getColor(this, R.color.status_open));
        } else {
            DetailStatusTv.setText("CLOSED");
            DetailStatusTv.setTextColor(ContextCompat.getColor(this, R.color.status_closed));
        }

        if (currentRestaurant.isReserved()) {
            ReservationStatusTv.setText("Status: Seat Reserved");
            ReservationStatusTv.setTextColor(ContextCompat.getColor(this, R.color.status_open));
            ReserveBtn.setText("RESERVED");
            ReserveBtn.setEnabled(false);
        } else {
            ReservationStatusTv.setText("Status: Not Reserved");
            ReservationStatusTv.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            ReserveBtn.setText("RESERVE SEAT");
            ReserveBtn.setEnabled(true);
        }

        if (currentRestaurant.getUserRating() > 0) {
            UserRatingTv.setText("Your Rating: " + currentRestaurant.getUserRating() + " star(s)");
        } else {
            UserRatingTv.setText("Your Rating: Not Rated Yet");
        }

        if (currentRestaurant.isFavorite()) {
            FavoriteBtn.setText("REMOVE FROM FAVORITES");
        } else {
            FavoriteBtn.setText("ADD TO FAVORITES");
        }
    }
}
