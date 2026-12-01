package com.group2.mc02;

import android.content.Context;

import java.util.ArrayList;

public class ReservationDAO {

    private final DBHelper helper;

    public ReservationDAO(Context ctx) {
        this.helper = new DBHelper(ctx);
    }

    // TODO jonner (#5)
    // date is "yyyy-MM-dd", time is "HH:mm". Returns the new reservation id, or -1
    public long reserve(long userId, int restaurantId, String date, String time, int partySize) {
        return -1;
    }

    public boolean hasReservation(long userId, int restaurantId) {
        return false;
    }

    // Restaurants this user has reserved at
    public ArrayList<Restaurant> getReservations(long userId) {
        return new ArrayList<Restaurant>();
    }
}
