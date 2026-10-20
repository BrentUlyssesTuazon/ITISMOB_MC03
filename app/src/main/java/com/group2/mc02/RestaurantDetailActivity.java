package com.group2.mc02;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.Locale;

public class RestaurantDetailActivity extends AppCompatActivity {

    private ImageButton btnBackHeader;

    private TextView tvDetailName;
    private TextView tvDetailCuisine;
    private TextView tvDetailAddress;
    private TextView tvDetailRating;
    private TextView tvDetailDistance;
    private TextView tvDetailPrice;
    private TextView tvDetailOpenStatus;
    private TextView tvDetailHours;
    private TextView tvReservationStatus;
    private TextView tvUserRatingDisplay;

    private Button btnReserve;
    private Button btnRate;
    private Button btnFavoriteDetail;

    private RecyclerView rvMenuItems;

    private Button navHome;
    private Button navFavorites;
    private Button navRated;

    private Restaurant currentRestaurant;
    private MenuAdapter menuAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_restaurant_detail);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        int restaurantId = getIntent().getIntExtra(CategoryResultsActivity.EXTRA_RESTAURANT_ID, -1);
        currentRestaurant = DataGenerator.getRestaurantById(restaurantId);

        if (currentRestaurant == null) {
            Toast.makeText(this, "Restaurant not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Bind UI Elements
        btnBackHeader = findViewById(R.id.btnBackHeader);
        tvDetailName = findViewById(R.id.tvDetailName);
        tvDetailCuisine = findViewById(R.id.tvDetailCuisine);
        tvDetailAddress = findViewById(R.id.tvDetailAddress);
        tvDetailRating = findViewById(R.id.tvDetailRating);
        tvDetailDistance = findViewById(R.id.tvDetailDistance);
        tvDetailPrice = findViewById(R.id.tvDetailPrice);
        tvDetailOpenStatus = findViewById(R.id.tvDetailOpenStatus);
        tvDetailHours = findViewById(R.id.tvDetailHours);
        tvReservationStatus = findViewById(R.id.tvReservationStatus);
        tvUserRatingDisplay = findViewById(R.id.tvUserRatingDisplay);

        btnReserve = findViewById(R.id.btnReserve);
        btnRate = findViewById(R.id.btnRate);
        btnFavoriteDetail = findViewById(R.id.btnFavoriteDetail);

        rvMenuItems = findViewById(R.id.rvMenuItems);

        navHome = findViewById(R.id.navHome);
        navFavorites = findViewById(R.id.navFavorites);
        navRated = findViewById(R.id.navRated);

        // Header Back
        btnBackHeader.setOnClickListener(v -> finish());

        // Setup Menu RecyclerView
        rvMenuItems.setLayoutManager(new LinearLayoutManager(this));
        menuAdapter = new MenuAdapter(currentRestaurant.getMenuItems(), (item, isChecked) -> {
            DataGenerator.toggleTriedDish(currentRestaurant.getId(), item.getId());
            if (isChecked) {
                Toast.makeText(RestaurantDetailActivity.this, "Marked '" + item.getName() + "' as Tried Dish!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(RestaurantDetailActivity.this, "Unmarked '" + item.getName() + "'.", Toast.LENGTH_SHORT).show();
            }
        });
        rvMenuItems.setAdapter(menuAdapter);

        // Populate Static Details
        tvDetailName.setText(currentRestaurant.getName());
        tvDetailCuisine.setText(currentRestaurant.getCuisine());
        tvDetailAddress.setText("📍 " + currentRestaurant.getLocationAddress());
        tvDetailRating.setText(currentRestaurant.getFormattedRating());
        tvDetailDistance.setText(currentRestaurant.getFormattedDistance());
        tvDetailPrice.setText(currentRestaurant.getPriceLevel());
        tvDetailHours.setText(currentRestaurant.getOperatingHours());

        if (currentRestaurant.isOpen()) {
            tvDetailOpenStatus.setText("OPEN");
            tvDetailOpenStatus.setTextColor(ContextCompat.getColor(this, R.color.status_open));
        } else {
            tvDetailOpenStatus.setText("CLOSED");
            tvDetailOpenStatus.setTextColor(ContextCompat.getColor(this, R.color.status_closed));
        }

        // Action Buttons Setup
        btnReserve.setOnClickListener(v -> {
            DataGenerator.reserveSeat(currentRestaurant.getId());
            Toast.makeText(RestaurantDetailActivity.this, "Seat successfully reserved at " + currentRestaurant.getName() + "!", Toast.LENGTH_SHORT).show();
            updateDynamicUI();
        });

        // RATE Button Logic - STRICT MCO1 REQUIREMENT: Must reserve before rating
        btnRate.setOnClickListener(v -> {
            if (!currentRestaurant.isReserved()) {
                Toast.makeText(RestaurantDetailActivity.this, "You must reserve a seat at this restaurant before rating it!", Toast.LENGTH_LONG).show();
            } else {
                showRatingDialog();
            }
        });

        btnFavoriteDetail.setOnClickListener(v -> {
            boolean isFav = DataGenerator.toggleFavorite(currentRestaurant.getId());
            if (isFav) {
                Toast.makeText(RestaurantDetailActivity.this, "Added to Favorites!", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(RestaurantDetailActivity.this, "Removed from Favorites.", Toast.LENGTH_SHORT).show();
            }
            updateDynamicUI();
        });

        // Bottom Navigation
        navHome.setOnClickListener(v -> {
            Intent intent = new Intent(RestaurantDetailActivity.this, HomeActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });

        navFavorites.setOnClickListener(v -> {
            Intent intent = new Intent(RestaurantDetailActivity.this, FavoritesActivity.class);
            startActivity(intent);
        });

        navRated.setOnClickListener(v -> {
            Intent intent = new Intent(RestaurantDetailActivity.this, RatedActivity.class);
            startActivity(intent);
        });

        updateDynamicUI();
    }

    private void updateDynamicUI() {
        if (currentRestaurant.isReserved()) {
            tvReservationStatus.setText("STATUS: ✅ Seat Reserved!");
            tvReservationStatus.setTextColor(ContextCompat.getColor(this, R.color.status_open));
            btnReserve.setText("RESERVED");
            btnReserve.setEnabled(false);
        } else {
            tvReservationStatus.setText("STATUS: ❌ Not Reserved");
            tvReservationStatus.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            btnReserve.setText("RESERVE");
            btnReserve.setEnabled(true);
        }

        if (currentRestaurant.getUserRating() > 0) {
            tvUserRatingDisplay.setText(String.format(Locale.US, "Your Rating: ★ %.1f Stars", currentRestaurant.getUserRating()));
        } else {
            tvUserRatingDisplay.setText("Your Rating: Not Rated Yet");
        }

        if (currentRestaurant.isFavorite()) {
            btnFavoriteDetail.setText("❤️ FAVORITED");
        } else {
            btnFavoriteDetail.setText("🤍 FAVORITE");
        }
    }

    private void showRatingDialog() {
        String[] ratingOptions = {
                "1 Star (★☆☆☆☆)",
                "2 Stars (★★☆☆☆)",
                "3 Stars (★★★☆☆)",
                "4 Stars (★★★★☆)",
                "5 Stars (★★★★★)"
        };

        new AlertDialog.Builder(this)
                .setTitle("Rate " + currentRestaurant.getName())
                .setItems(ratingOptions, (dialog, which) -> {
                    float rating = which + 1.0f;
                    DataGenerator.rateRestaurant(currentRestaurant.getId(), rating);
                    Toast.makeText(RestaurantDetailActivity.this, "Thank you! Rated " + (which + 1) + " Stars.", Toast.LENGTH_SHORT).show();
                    updateDynamicUI();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
