package com.group2.mc02;

import android.content.Context;

import java.util.ArrayList;

public class FavoriteDAO {

    private final DBHelper helper;

    public FavoriteDAO(Context ctx) {
        this.helper = new DBHelper(ctx);
    }

    // TODO jonner (#4)
    // Adds or removes the favorite, returns true if it is now a favorite
    public boolean toggle(long userId, int restaurantId) {
        return false;
    }

    public boolean isFavorite(long userId, int restaurantId) {
        return false;
    }

    public ArrayList<Restaurant> getFavorites(long userId) {
        return new ArrayList<Restaurant>();
    }
}
