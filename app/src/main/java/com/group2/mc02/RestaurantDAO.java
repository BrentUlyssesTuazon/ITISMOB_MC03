package com.group2.mc02;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.util.ArrayList;

public class RestaurantDAO {

    private final DBHelper helper;
    private final Context ctx;

    // Same order as the Restaurant constructor
    private static final String[] RESTAURANT_COLUMNS = {
            DBHelper.COL_ID,
            DBHelper.COL_NAME,
            DBHelper.COL_CUISINE,
            DBHelper.COL_RATING,
            DBHelper.COL_DISTANCE_KM,
            DBHelper.COL_CLOSED_DAY,
            DBHelper.COL_OPEN_HOUR,
            DBHelper.COL_CLOSE_HOUR,
            DBHelper.COL_PRICE_LEVEL,
            DBHelper.COL_ADDRESS,
            DBHelper.COL_IMAGE_NAME
    };

    public RestaurantDAO(Context ctx) {
        this.ctx = ctx.getApplicationContext();
        this.helper = new DBHelper(ctx);
    }

    public ArrayList<Restaurant> getAll() {
        return queryRestaurants(null, null);
    }

    // "All" or null returns every restaurant
    public ArrayList<Restaurant> getByCuisine(String cuisine) {
        if (cuisine == null || cuisine.equals("All")) {
            return getAll();
        }
        return queryRestaurants(DBHelper.COL_CUISINE + " = ?", new String[]{cuisine});
    }

    // Matches restaurant name, cuisine, address or any dish on the menu
    public ArrayList<Restaurant> search(String keyword, String cuisine) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getByCuisine(cuisine);
        }

        String like = "%" + keyword.trim() + "%";

        String selection = "(" + DBHelper.COL_NAME + " LIKE ?"
                + " OR " + DBHelper.COL_CUISINE + " LIKE ?"
                + " OR " + DBHelper.COL_ADDRESS + " LIKE ?"
                + " OR " + DBHelper.COL_ID + " IN (SELECT " + DBHelper.COL_RESTAURANT_ID
                + " FROM " + DBHelper.TABLE_MENU_ITEMS
                + " WHERE " + DBHelper.COL_NAME + " LIKE ?"
                + " OR " + DBHelper.COL_DESCRIPTION + " LIKE ?))";

        ArrayList<String> args = new ArrayList<String>();
        for (int i = 0; i < 5; i++) {
            args.add(like);
        }

        if (cuisine != null && !cuisine.equals("All")) {
            selection += " AND " + DBHelper.COL_CUISINE + " = ?";
            args.add(cuisine);
        }

        return queryRestaurants(selection, args.toArray(new String[0]));
    }

    // Returns null if not found
    public Restaurant getById(int restaurantId) {
        ArrayList<Restaurant> result = queryRestaurants(DBHelper.COL_ID + " = ?",
                new String[]{String.valueOf(restaurantId)});

        if (result.isEmpty()) {
            return null;
        }
        return result.get(0);
    }

    public ArrayList<MenuItem> getMenu(int restaurantId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        try {
            return readMenu(db, restaurantId);
        } finally {
            db.close();
        }
    }

    public int getOpenCount() {
        ArrayList<Restaurant> all = getAll();

        int count = 0;
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).isOpen()) {
                count++;
            }
        }
        return count;
    }

    private ArrayList<Restaurant> queryRestaurants(String selection, String[] selectionArgs) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = null;
        ArrayList<Restaurant> result = new ArrayList<Restaurant>();

        try {
            c = db.query(DBHelper.TABLE_RESTAURANTS, RESTAURANT_COLUMNS,
                    selection, selectionArgs, null, null,
                    DBHelper.COL_ID + " ASC");

            while (c.moveToNext()) {
                int id = c.getInt(0);
                String name = c.getString(1);
                String cuisine = c.getString(2);
                float rating = c.getFloat(3);
                double distanceKm = c.getDouble(4);
                int closedDay = c.getInt(5);
                int openHour = c.getInt(6);
                int closeHour = c.getInt(7);
                String priceLevel = c.getString(8);
                String address = c.getString(9);
                String imageName = c.getString(10);

                result.add(new Restaurant(id, name, cuisine, rating, distanceKm,
                        closedDay, openHour, closeHour, priceLevel, address,
                        getImageId(imageName), readMenu(db, id)));
            }
            return result;
        } finally {
            if (c != null) c.close();
            db.close();
        }
    }

    // Uses the db that is already open so we don't open it twice
    private ArrayList<MenuItem> readMenu(SQLiteDatabase db, int restaurantId) {
        Cursor c = null;
        ArrayList<MenuItem> menu = new ArrayList<MenuItem>();

        try {
            c = db.query(DBHelper.TABLE_MENU_ITEMS,
                    new String[]{DBHelper.COL_ID,
                            DBHelper.COL_NAME,
                            DBHelper.COL_DESCRIPTION,
                            DBHelper.COL_PRICE},
                    DBHelper.COL_RESTAURANT_ID + " = ?",
                    new String[]{String.valueOf(restaurantId)},
                    null, null,
                    DBHelper.COL_ID + " ASC");

            while (c.moveToNext()) {
                int id = c.getInt(0);
                String name = c.getString(1);
                String description = c.getString(2);
                int price = c.getInt(3);

                // Tried status is per user, that comes from TriedDishDAO
                menu.add(new MenuItem(id, name, description, price, false));
            }
            return menu;
        } finally {
            if (c != null) c.close();
        }
    }

    // The db stores the drawable name (e.g. "ic_chinese"), turn it into R.drawable id
    private int getImageId(String imageName) {
        int id = ctx.getResources().getIdentifier(imageName, "drawable", ctx.getPackageName());
        if (id == 0) {
            return R.drawable.ic_logo;
        }
        return id;
    }
}
