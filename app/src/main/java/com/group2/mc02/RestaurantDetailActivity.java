package com.group2.mc02;

import android.Manifest;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.ImageView;
import android.widget.NumberPicker;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class RestaurantDetailActivity extends AppCompatActivity {

    // Key used to pass the restaurant id through the Intent
    public static final String RESTAURANT_ID_KEY = "RESTAURANT_ID_KEY";

    // Biggest group we take a booking for (the Firebase rules also check this)
    public static final int MAX_PARTY_SIZE = 20;

    // Declare UI Widgets
    ImageView DetailImageIv;
    TextView DetailNameTv, DetailCuisineTv, DetailAddressTv, DetailRatingTv;
    TextView DetailDistanceTv, DetailPriceTv, DetailStatusTv, DetailHoursTv;
    TextView ReservationStatusTv, UserRatingTv;
    Button Rate1Btn, Rate2Btn, Rate3Btn, Rate4Btn, Rate5Btn;
    Button ReserveBtn, FavoriteBtn, BackBtn, DirectionsBtn;
    RecyclerView MenuRv;

    Restaurant currentRestaurant;
    MenuAdapter menuAdapter;

    RestaurantDAO restaurantDAO;
    FavoriteDAO favoriteDAO;
    ReservationDAO reservationDAO;
    RatingDAO ratingDAO;

    // true while we wait for Firebase, so buttons can't be tapped twice
    boolean busy = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_restaurant_detail);

        restaurantDAO = new RestaurantDAO(this);
        favoriteDAO = new FavoriteDAO(this);
        reservationDAO = new ReservationDAO(this);
        ratingDAO = new RatingDAO();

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

        // Tell how it arranges the rows
        MenuRv.setLayoutManager(new LinearLayoutManager(this));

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
                pickDate();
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
                toggleFavorite();
            }
        });

        DirectionsBtn = findViewById(R.id.directionsBtn);
        DirectionsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (currentRestaurant == null) {
                    return;
                }
                String url = "https://www.google.com/maps/search/?api=1&query="
                        + Uri.encode(currentRestaurant.getLocationAddress());
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                } catch (Exception e) {
                    Toast.makeText(RestaurantDetailActivity.this,
                            "Couldn't open Google Maps", Toast.LENGTH_SHORT).show();
                }
            }
        });
        // Bottom navigation
        NavHelper.setupBottomNav(this, null);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Read the id sent by RestaurantAdapter, then load the rest from Firebase
        Intent intent = getIntent();
        int restaurantId = intent.getIntExtra(RESTAURANT_ID_KEY, 0);
        setBusy(true);
        loadRestaurant(restaurantId);
    }

    private void loadRestaurant(int restaurantId) {
        restaurantDAO.getById(restaurantId, new DataCallback<Restaurant>() {
            @Override
            public void onSuccess(Restaurant restaurant) {
                if (restaurant == null) {
                    Toast.makeText(RestaurantDetailActivity.this,
                            "Restaurant not found",
                            Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                // Fill in favorite / reserved / rating / tried dishes for this user
                ArrayList<Restaurant> one = new ArrayList<Restaurant>();
                one.add(restaurant);
                restaurantDAO.applyUserState(one, new DataCallback<ArrayList<Restaurant>>() {
                    @Override
                    public void onSuccess(ArrayList<Restaurant> withState) {
                        currentRestaurant = withState.get(0);

                        // Give the Adapter
                        menuAdapter = new MenuAdapter(currentRestaurant.getMenuItems());
                        MenuRv.setAdapter(menuAdapter);

                        setBusy(false);
                        updateScreen();
                    }

                    @Override
                    public void onError(String message) {
                        showErrorAndClose(message);
                    }
                });
            }

            @Override
            public void onError(String message) {
                showErrorAndClose(message);
            }
        });
    }

    private void showErrorAndClose(String message) {
        Toast.makeText(RestaurantDetailActivity.this, message, Toast.LENGTH_SHORT).show();
        finish();
    }

    private void toggleFavorite() {
        setBusy(true);
        favoriteDAO.toggle(currentRestaurant.getId(), new DataCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean isFavorite) {
                currentRestaurant.setFavorite(isFavorite);

                if (isFavorite) {
                    Toast.makeText(RestaurantDetailActivity.this,
                            "Added to Favorites",
                            Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(RestaurantDetailActivity.this,
                            "Removed from Favorites",
                            Toast.LENGTH_SHORT).show();
                }

                setBusy(false);
                updateScreen();
            }

            @Override
            public void onError(String message) {
                setBusy(false);
                Toast.makeText(RestaurantDetailActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Reserving is 3 steps: pick a date, then a time, then how many people
    private void pickDate() {
        Calendar today = Calendar.getInstance();

        DatePickerDialog dialog = new DatePickerDialog(this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int day) {
                        Calendar picked = Calendar.getInstance();
                        picked.set(year, month, day);

                        if (picked.get(Calendar.DAY_OF_WEEK) == currentRestaurant.getClosedDay()) {
                            Toast.makeText(RestaurantDetailActivity.this,
                                    currentRestaurant.getName() + " is closed that day",
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        // month starts at 0 so add 1
                        String date = String.format(Locale.US, "%04d-%02d-%02d", year, month + 1, day);
                        pickTime(picked, date);
                    }
                },
                today.get(Calendar.YEAR), today.get(Calendar.MONTH), today.get(Calendar.DAY_OF_MONTH));

        // Can only book from today up to 30 days ahead
        dialog.getDatePicker().setMinDate(today.getTimeInMillis());
        Calendar latest = Calendar.getInstance();
        latest.add(Calendar.DAY_OF_MONTH, 30);
        dialog.getDatePicker().setMaxDate(latest.getTimeInMillis());
        dialog.show();
    }

    private void pickTime(final Calendar day, final String date) {
        int startHour = currentRestaurant.getOpenHour();

        TimePickerDialog dialog = new TimePickerDialog(this,
                new TimePickerDialog.OnTimeSetListener() {
                    @Override
                    public void onTimeSet(TimePicker view, int hour, int minute) {
                        // Has to be while the restaurant is open
                        if (hour < currentRestaurant.getOpenHour() || hour >= currentRestaurant.getCloseHour()) {
                            Toast.makeText(RestaurantDetailActivity.this,
                                    "Pick a time within " + currentRestaurant.getOperatingHours(),
                                    Toast.LENGTH_LONG).show();
                            return;
                        }

                        // Can't book a time that already passed today
                        Calendar when = (Calendar) day.clone();
                        when.set(Calendar.HOUR_OF_DAY, hour);
                        when.set(Calendar.MINUTE, minute);
                        if (when.before(Calendar.getInstance())) {
                            Toast.makeText(RestaurantDetailActivity.this,
                                    "That time already passed",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        String time = String.format(Locale.US, "%02d:%02d", hour, minute);
                        pickPartySize(date, time);
                    }
                }, startHour, 0, false);
        dialog.show();
    }

    private void pickPartySize(final String date, final String time) {
        final NumberPicker sizePicker = new NumberPicker(this);
        sizePicker.setMinValue(1);
        sizePicker.setMaxValue(MAX_PARTY_SIZE);
        sizePicker.setValue(2);

        new AlertDialog.Builder(this)
                .setTitle("How many people?")
                .setView(sizePicker)
                .setPositiveButton("RESERVE", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        reserve(date, time, sizePicker.getValue());
                    }
                })
                .setNegativeButton("CANCEL", null)
                .show();
    }

    private void reserve(final String date, final String time, final int partySize) {
        setBusy(true);
        reservationDAO.reserve(currentRestaurant.getId(), date, time, partySize,
                new DataCallback<String>() {
                    @Override
                    public void onSuccess(String reservationId) {
                        currentRestaurant.setReserved(true);
                        ReservationReminder.schedule(RestaurantDetailActivity.this,
                                currentRestaurant.getId(), currentRestaurant.getName(), date, time);
                        askNotificationPermission();
                        Toast.makeText(RestaurantDetailActivity.this,
                                "Seat reserved at " + currentRestaurant.getName()
                                        + " on " + date + ", " + time + " for " + partySize,
                                Toast.LENGTH_LONG).show();

                        setBusy(false);
                        updateScreen();
                    }

                    @Override
                    public void onError(String message) {
                        setBusy(false);
                        Toast.makeText(RestaurantDetailActivity.this, message, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void rateRestaurant(final int stars) {
        if (!currentRestaurant.isReserved()) {
            Toast.makeText(RestaurantDetailActivity.this,
                    "Reserve a seat at this restaurant before rating it",
                    Toast.LENGTH_LONG).show();
            return;
        }

        setBusy(true);
        ratingDAO.rate(currentRestaurant.getId(), stars, new DataCallback<Integer>() {
            @Override
            public void onSuccess(Integer saved) {
                currentRestaurant.setUserRating(saved);
                Toast.makeText(RestaurantDetailActivity.this,
                        "Thank you! You rated " + saved + " star(s)",
                        Toast.LENGTH_SHORT).show();

                setBusy(false);
                updateScreen();
            }

            @Override
            public void onError(String message) {
                setBusy(false);
                Toast.makeText(RestaurantDetailActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    // Android 13+ asks the user before an app can show notifications.
    // Asked after the first reservation, since that's when the reminder needs it.
    private void askNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                && ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, 100);
        }
    }

    // Turns the buttons off while Firebase is saving
    private void setBusy(boolean isBusy) {
        busy = isBusy;
        FavoriteBtn.setEnabled(!isBusy);
        Rate1Btn.setEnabled(!isBusy);
        Rate2Btn.setEnabled(!isBusy);
        Rate3Btn.setEnabled(!isBusy);
        Rate4Btn.setEnabled(!isBusy);
        Rate5Btn.setEnabled(!isBusy);

        if (isBusy) {
            ReserveBtn.setEnabled(false);
        } else if (currentRestaurant != null) {
            ReserveBtn.setEnabled(!currentRestaurant.isReserved());
        }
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
            DetailStatusTv.setText("OPEN NOW");
            DetailStatusTv.setTextColor(ContextCompat.getColor(this, R.color.status_open));
        } else {
            DetailStatusTv.setText("CLOSED NOW");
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
            ReserveBtn.setEnabled(!busy);
        }

        // The stars only work after reserving, so fade them out until then
        float starAlpha = currentRestaurant.isReserved() ? 1f : 0.4f;
        Rate1Btn.setAlpha(starAlpha);
        Rate2Btn.setAlpha(starAlpha);
        Rate3Btn.setAlpha(starAlpha);
        Rate4Btn.setAlpha(starAlpha);
        Rate5Btn.setAlpha(starAlpha);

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
