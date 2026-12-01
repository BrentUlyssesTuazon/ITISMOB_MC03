package com.group2.mc02;

import android.content.Context;

import java.util.ArrayList;

public class RestaurantDAO {

    private final DBHelper helper;

    public RestaurantDAO(Context ctx) {
        this.helper = new DBHelper(ctx);
    }

    // TODO brent (#2)
    public ArrayList<Restaurant> getAll() {
        return new ArrayList<Restaurant>();
    }

    // "All" or null returns every restaurant
    public ArrayList<Restaurant> getByCuisine(String cuisine) {
        return new ArrayList<Restaurant>();
    }

    // Matches restaurant name, cuisine, address or any dish on the menu
    public ArrayList<Restaurant> search(String keyword, String cuisine) {
        return new ArrayList<Restaurant>();
    }

    // Returns null if not found
    public Restaurant getById(int restaurantId) {
        return null;
    }

    public ArrayList<MenuItem> getMenu(int restaurantId) {
        return new ArrayList<MenuItem>();
    }

    public int getOpenCount() {
        return 0;
    }
}
