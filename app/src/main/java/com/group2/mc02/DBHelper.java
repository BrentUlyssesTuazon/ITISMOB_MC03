package com.group2.mc02;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "lunchbook_db.sqlite";
    public static final int DB_VERSION = 1;

    // Table names
    public static final String TABLE_USERS = "users";
    public static final String TABLE_RESTAURANTS = "restaurants";
    public static final String TABLE_MENU_ITEMS = "menu_items";
    public static final String TABLE_FAVORITES = "favorites";
    public static final String TABLE_RESERVATIONS = "reservations";
    public static final String TABLE_RATINGS = "ratings";
    public static final String TABLE_TRIED_DISHES = "tried_dishes";

    // Columns used by more than one table
    public static final String COL_ID = "id";
    public static final String COL_USER_ID = "user_id";
    public static final String COL_RESTAURANT_ID = "restaurant_id";
    public static final String COL_MENU_ITEM_ID = "menu_item_id";
    public static final String COL_NAME = "name";

    // users
    public static final String COL_FULL_NAME = "full_name";
    public static final String COL_BIRTHDAY = "birthday";
    public static final String COL_EMAIL = "email";
    public static final String COL_PASSWORD_HASH = "password_hash";

    // restaurants
    public static final String COL_CUISINE = "cuisine";
    public static final String COL_RATING = "rating";
    public static final String COL_DISTANCE_KM = "distance_km";
    public static final String COL_CLOSED_DAY = "closed_day";
    public static final String COL_OPEN_HOUR = "open_hour";
    public static final String COL_CLOSE_HOUR = "close_hour";
    public static final String COL_PRICE_LEVEL = "price_level";
    public static final String COL_ADDRESS = "address";
    public static final String COL_IMAGE_NAME = "image_name";

    // menu_items
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_PRICE = "price";

    // reservations
    public static final String COL_DATE = "date";
    public static final String COL_TIME = "time";
    public static final String COL_PARTY_SIZE = "party_size";

    // ratings
    public static final String COL_STARS = "stars";

    private static final String SQL_CREATE_USERS =
            "CREATE TABLE " + TABLE_USERS + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_FULL_NAME + " TEXT NOT NULL, " +
                    COL_BIRTHDAY + " TEXT, " +
                    COL_EMAIL + " TEXT NOT NULL UNIQUE, " +
                    COL_PASSWORD_HASH + " TEXT NOT NULL" +
                    ");";

    private static final String SQL_CREATE_RESTAURANTS =
            "CREATE TABLE " + TABLE_RESTAURANTS + " (" +
                    COL_ID + " INTEGER PRIMARY KEY, " +
                    COL_NAME + " TEXT NOT NULL, " +
                    COL_CUISINE + " TEXT NOT NULL, " +
                    COL_RATING + " REAL, " +
                    COL_DISTANCE_KM + " REAL, " +
                    COL_CLOSED_DAY + " INTEGER, " +
                    COL_OPEN_HOUR + " INTEGER, " +
                    COL_CLOSE_HOUR + " INTEGER, " +
                    COL_PRICE_LEVEL + " TEXT, " +
                    COL_ADDRESS + " TEXT, " +
                    COL_IMAGE_NAME + " TEXT" +
                    ");";

    private static final String SQL_CREATE_MENU_ITEMS =
            "CREATE TABLE " + TABLE_MENU_ITEMS + " (" +
                    COL_ID + " INTEGER PRIMARY KEY, " +
                    COL_RESTAURANT_ID + " INTEGER NOT NULL, " +
                    COL_NAME + " TEXT NOT NULL, " +
                    COL_DESCRIPTION + " TEXT, " +
                    COL_PRICE + " INTEGER" +
                    ");";

    private static final String SQL_CREATE_FAVORITES =
            "CREATE TABLE " + TABLE_FAVORITES + " (" +
                    COL_USER_ID + " INTEGER NOT NULL, " +
                    COL_RESTAURANT_ID + " INTEGER NOT NULL, " +
                    "PRIMARY KEY (" + COL_USER_ID + ", " + COL_RESTAURANT_ID + ")" +
                    ");";

    private static final String SQL_CREATE_RESERVATIONS =
            "CREATE TABLE " + TABLE_RESERVATIONS + " (" +
                    COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_USER_ID + " INTEGER NOT NULL, " +
                    COL_RESTAURANT_ID + " INTEGER NOT NULL, " +
                    COL_DATE + " TEXT NOT NULL, " +
                    COL_TIME + " TEXT NOT NULL, " +
                    COL_PARTY_SIZE + " INTEGER" +
                    ");";

    private static final String SQL_CREATE_RATINGS =
            "CREATE TABLE " + TABLE_RATINGS + " (" +
                    COL_USER_ID + " INTEGER NOT NULL, " +
                    COL_RESTAURANT_ID + " INTEGER NOT NULL, " +
                    COL_STARS + " INTEGER NOT NULL, " +
                    "PRIMARY KEY (" + COL_USER_ID + ", " + COL_RESTAURANT_ID + ")" +
                    ");";

    private static final String SQL_CREATE_TRIED_DISHES =
            "CREATE TABLE " + TABLE_TRIED_DISHES + " (" +
                    COL_USER_ID + " INTEGER NOT NULL, " +
                    COL_MENU_ITEM_ID + " INTEGER NOT NULL, " +
                    "PRIMARY KEY (" + COL_USER_ID + ", " + COL_MENU_ITEM_ID + ")" +
                    ");";

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(SQL_CREATE_USERS);
        db.execSQL(SQL_CREATE_RESTAURANTS);
        db.execSQL(SQL_CREATE_MENU_ITEMS);
        db.execSQL(SQL_CREATE_FAVORITES);
        db.execSQL(SQL_CREATE_RESERVATIONS);
        db.execSQL(SQL_CREATE_RATINGS);
        db.execSQL(SQL_CREATE_TRIED_DISHES);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Prototype only: drop everything and start over
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RESTAURANTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MENU_ITEMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FAVORITES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RESERVATIONS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RATINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRIED_DISHES);
        onCreate(db);
    }
}
