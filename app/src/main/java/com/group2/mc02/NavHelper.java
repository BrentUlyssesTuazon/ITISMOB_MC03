package com.group2.mc02;

import android.app.Activity;
import android.content.Intent;
import android.view.View;
import android.widget.Button;

import androidx.core.content.ContextCompat;

public class NavHelper {

    // Connects the three bottom navigation buttons of a screen.
    // currentTab is the tab this screen belongs to (HomeActivity, FavoritesActivity or
    // RatedActivity), or null for screens that are not a tab (category list, details).
    public static void setupBottomNav(final Activity activity, final Class<?> currentTab) {
        Button homeNavBtn = activity.findViewById(R.id.homeNavBtn);
        Button favoritesNavBtn = activity.findViewById(R.id.favoritesNavBtn);
        Button ratedNavBtn = activity.findViewById(R.id.ratedNavBtn);

        connect(activity, homeNavBtn, HomeActivity.class, currentTab);
        connect(activity, favoritesNavBtn, FavoritesActivity.class, currentTab);
        connect(activity, ratedNavBtn, RatedActivity.class, currentTab);
    }

    private static void connect(final Activity activity, Button button,
                                final Class<?> target, Class<?> currentTab) {
        if (target == currentTab) {
            // Highlight the tab the user is on; tapping it does nothing
            button.setTextColor(ContextCompat.getColor(activity, R.color.primary_orange));
            button.setOnClickListener(null);
            return;
        }

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goToTab(activity, target);
            }
        });
    }

    // Every tab sits directly on top of Home, so pressing Back from
    // Favorites or Booked & Rated always returns to Home.
    public static void goToTab(Activity activity, Class<?> target) {
        Intent home = new Intent(activity, HomeActivity.class);
        home.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        if (target == HomeActivity.class) {
            activity.startActivity(home);
        } else {
            Intent tab = new Intent(activity, target);
            activity.startActivities(new Intent[]{home, tab});
        }
    }

    // Clears every screen and returns to the Login screen
    public static void logout(Activity activity) {
        new UserDAO().logout();
        PrefsHelper.clearAll(activity);

        Intent i = new Intent(activity, MainActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        activity.startActivity(i);
        activity.finish();
    }
}
