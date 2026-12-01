package com.group2.mc02;

import android.content.Context;

public class RatingDAO {

    private final DBHelper helper;

    public RatingDAO(Context ctx) {
        this.helper = new DBHelper(ctx);
    }

    // TODO jonner (#5)
    // Saves or replaces the user's rating (1-5)
    public void rate(long userId, int restaurantId, int stars) {
    }

    // Returns 0 if the user hasn't rated it yet
    public int getRating(long userId, int restaurantId) {
        return 0;
    }
}
