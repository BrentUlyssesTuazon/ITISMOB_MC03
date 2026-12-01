package com.group2.mc02;

import android.content.Context;

public class TriedDishDAO {

    private final DBHelper helper;

    public TriedDishDAO(Context ctx) {
        this.helper = new DBHelper(ctx);
    }

    // TODO jonner (#4)
    public void setTried(long userId, int menuItemId, boolean isTried) {
    }

    public boolean isTried(long userId, int menuItemId) {
        return false;
    }
}
