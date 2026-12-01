package com.group2.mc02;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class UserDAO {

    private final DBHelper helper;

    public UserDAO(Context ctx) {
        this.helper = new DBHelper(ctx);
    }

    // Returns the new user's id, or -1 if it failed
    public long register(String fullName, String birthday, String email, String password) {
        SQLiteDatabase db = helper.getWritableDatabase();
        try {
            ContentValues cv = new ContentValues();
            cv.put(DBHelper.COL_FULL_NAME, fullName);
            cv.put(DBHelper.COL_BIRTHDAY, birthday);
            cv.put(DBHelper.COL_EMAIL, email.trim().toLowerCase());
            cv.put(DBHelper.COL_PASSWORD_HASH, hashPassword(password));

            // insert returns -1 if it fails (ex. email already exists since it's UNIQUE)
            return db.insert(DBHelper.TABLE_USERS, null, cv);
        } finally {
            db.close();
        }
    }

    // Returns the user's id if email + password match, otherwise -1
    public long login(String email, String password) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = null;
        try {
            c = db.query(DBHelper.TABLE_USERS,
                    new String[]{DBHelper.COL_ID},
                    DBHelper.COL_EMAIL + " = ? AND " + DBHelper.COL_PASSWORD_HASH + " = ?",
                    new String[]{email.trim().toLowerCase(), hashPassword(password)},
                    null, null, null);

            if (c.moveToFirst()) {
                return c.getLong(0);
            }
            return -1;
        } finally {
            if (c != null) c.close();
            db.close();
        }
    }

    public boolean isEmailTaken(String email) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = null;
        try {
            c = db.query(DBHelper.TABLE_USERS,
                    new String[]{DBHelper.COL_ID},
                    DBHelper.COL_EMAIL + " = ?",
                    new String[]{email.trim().toLowerCase()},
                    null, null, null);

            return c.moveToFirst();
        } finally {
            if (c != null) c.close();
            db.close();
        }
    }

    // Returns "" if the user doesn't exist
    public String getFullName(long userId) {
        SQLiteDatabase db = helper.getReadableDatabase();
        Cursor c = null;
        try {
            c = db.query(DBHelper.TABLE_USERS,
                    new String[]{DBHelper.COL_FULL_NAME},
                    DBHelper.COL_ID + " = ?",
                    new String[]{String.valueOf(userId)},
                    null, null, null);

            if (c.moveToFirst()) {
                return c.getString(0);
            }
            return "";
        } finally {
            if (c != null) c.close();
            db.close();
        }
    }

    // We don't save the actual password, only its SHA-256 hash (as hex)
    public static String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(password.getBytes(StandardCharsets.UTF_8));

            StringBuilder hex = new StringBuilder();
            for (int i = 0; i < bytes.length; i++) {
                hex.append(String.format("%02x", bytes[i]));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException e) {
            // Every Android phone has SHA-256 so this shouldn't happen
            throw new RuntimeException(e);
        }
    }
}
