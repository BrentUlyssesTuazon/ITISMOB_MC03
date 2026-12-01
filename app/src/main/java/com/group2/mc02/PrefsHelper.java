package com.group2.mc02;

import android.content.Context;
import android.content.SharedPreferences;

// Small things we want right away without waiting for Firebase.
// The login itself is handled by Firebase Auth, this only caches the user's name
// so Home can greet them instantly (even offline).
public class PrefsHelper {

    public static final String PREF_FILE = "lunchbook_prefs";

    public static final String KEY_FULL_NAME = "KEY_FULL_NAME";

    private static SharedPreferences prefs(Context ctx) {
        return ctx.getSharedPreferences(PREF_FILE, Context.MODE_PRIVATE);
    }

    public static void saveFullName(Context ctx, String fullName) {
        prefs(ctx).edit().putString(KEY_FULL_NAME, fullName).apply();
    }

    // "" if not saved yet
    public static String getFullName(Context ctx) {
        return prefs(ctx).getString(KEY_FULL_NAME, "");
    }

    // Used on logout
    public static void clearAll(Context ctx) {
        prefs(ctx).edit().clear().apply();
    }
}
