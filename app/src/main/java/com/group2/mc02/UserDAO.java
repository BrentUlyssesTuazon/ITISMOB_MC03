package com.group2.mc02;

import android.content.Context;

public class UserDAO {

    private final DBHelper helper;

    public UserDAO(Context ctx) {
        this.helper = new DBHelper(ctx);
    }

    // TODO brent (#3)
    // Returns the new user's id, or -1 if it failed
    public long register(String fullName, String birthday, String email, String password) {
        return -1;
    }

    // Returns the user's id if email + password match, otherwise -1
    public long login(String email, String password) {
        return -1;
    }

    public boolean isEmailTaken(String email) {
        return false;
    }

    public String getFullName(long userId) {
        return "";
    }
}
