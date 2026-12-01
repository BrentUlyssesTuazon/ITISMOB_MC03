package com.group2.mc02;

import android.content.Context;
import android.content.SharedPreferences;

public class PrefsHelper {

    public static final String PREF_FILE = "lunchbook_prefs";

    public static final String KEY_USER_ID = "KEY_USER_ID";

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
    }

    // Save the id of the user who just logged in
    public static void saveUserId(Context ctx, long userId) {
        prefs(ctx).edit().putLong(KEY_USER_ID, userId).apply();
    }

    // Returns -1 if nobody is logged in
    public static long getUserId(Context ctx) {
        return prefs(ctx).getLong(KEY_USER_ID, -1);
    }

    public static boolean isLoggedIn(Context ctx) {
        return getUserId(ctx) != -1;
    }

    // Used on logout
    public static void clearAll(Context ctx) {
        prefs(ctx).edit().clear().apply();
    }
}
