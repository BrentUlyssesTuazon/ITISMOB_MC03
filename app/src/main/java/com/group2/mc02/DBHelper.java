package com.group2.mc02;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.Calendar;

public class DBHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "lunchbook_db.sqlite";
    public static final int DB_VERSION = 2;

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

        // Fill in the restaurants the first time the db is made.
        // Use the db passed here, calling a DAO inside onCreate will crash
        seedRestaurants(db);
        seedDemoUser(db);
    }

    // Demo account so the app can be tried without registering
    // email: admin@lunchbook.com  password: admin123
    private void seedDemoUser(SQLiteDatabase db) {
        ContentValues cv = new ContentValues();
        cv.put(COL_FULL_NAME, "Admin User");
        cv.put(COL_BIRTHDAY, "01/01/2000");
        cv.put(COL_EMAIL, "admin@lunchbook.com");
        cv.put(COL_PASSWORD_HASH, UserDAO.hashPassword("admin123"));
        db.insert(TABLE_USERS, null, cv);
    }

    private void seedRestaurants(SQLiteDatabase db) {
        // 1. Chinese - Wai Ying Fastfood
        addRestaurant(db, 1, "Wai Ying Fastfood", "Chinese", 4.7, 0.5,
                Restaurant.OPEN_DAILY, 8, 22, "₱₱",
                "Taft Avenue, Malate, Manila", "ic_chinese");
        addMenuItem(db, 101, 1, "Chao Fan", "Special fried rice with roasted pork and egg", 350);
        addMenuItem(db, 102, 1, "Steamed Siomai", "4pcs pork and shrimp dim sum dumpling", 110);
        addMenuItem(db, 103, 1, "Hakao", "4pcs steamed shrimp dumpling", 160);
        addMenuItem(db, 104, 1, "Roasted Duck Rice", "Hong Kong style roasted duck on rice", 280);

        // 2. Chinese - Eng Bee Tin Dimsum
        addRestaurant(db, 2, "Eng Bee Tin Dimsum", "Chinese", 4.5, 1.2,
                Calendar.SUNDAY, 9, 21, "₱",
                "Quintin Paredes St, Binondo, Manila", "ic_dimsum");
        addMenuItem(db, 105, 2, "Pork Xiao Long Bao", "Soup dumplings filled with savory broth", 250);
        addMenuItem(db, 106, 2, "Ube Hopia", "Famous sweet purple yam pastry", 180);
        addMenuItem(db, 107, 2, "Kuchay Ah", "Steamed chive dumplings", 140);

        // 3. Desserts - Cara Mia Gelato
        addRestaurant(db, 3, "Cara Mia Gelato", "Desserts", 4.6, 0.8,
                Restaurant.OPEN_DAILY, 10, 21, "₱₱",
                "Vito Cruz, Malate, Manila", "ic_desserts");
        addMenuItem(db, 201, 3, "Ube Cake Slice", "Rich purple yam layered cream cake", 220);
        addMenuItem(db, 202, 3, "Pistachio Gelato", "Artisanal Italian pistachio ice cream", 150);
        addMenuItem(db, 203, 3, "Mango Bene", "Frozen mango meringue cake dessert", 240);

        // 4. Indian - New Bombay Canteen
        addRestaurant(db, 4, "New Bombay Canteen", "Indian", 4.4, 1.5,
                Calendar.MONDAY, 11, 22, "₱₱",
                "A. Mabini St, Malate, Manila", "ic_indian");
        addMenuItem(db, 301, 4, "Chicken Tikka Masala", "Tender chicken in rich spiced tomato curry", 380);
        addMenuItem(db, 302, 4, "Garlic Naan", "Freshly baked Indian flatbread with garlic butter", 90);
        addMenuItem(db, 303, 4, "Vegetable Samosa", "Crispy fried pastry stuffed with spiced potatoes", 120);

        // 5. Filipino - Manam Comfort Filipino
        addRestaurant(db, 5, "Manam Comfort Filipino", "Filipino", 4.8, 0.6,
                Restaurant.OPEN_DAILY, 10, 22, "₱₱",
                "Taft Ave corner Estrada, Manila", "ic_filipino");
        addMenuItem(db, 401, 5, "House Crispy Sisig", "Sizzling minced pork with crunchy chicharon", 295);
        addMenuItem(db, 402, 5, "Sinigang na Baka", "Tender beef brisket sour soup", 420);
        addMenuItem(db, 403, 5, "Garlic Fried Rice", "Jasmine rice tossed with toasted garlic", 60);

        // 6. Japanese - Mendokoro Ramenba
        addRestaurant(db, 6, "Mendokoro Ramenba", "Japanese", 4.9, 1.1,
                Restaurant.OPEN_DAILY, 11, 23, "₱₱₱",
                "Pampa St, Ermita, Manila", "ic_japanese");
        addMenuItem(db, 501, 6, "Tonkotsu Ramen", "Rich pork bone broth with handmade noodles", 490);
        addMenuItem(db, 502, 6, "Shoyu Ramen", "Soy sauce pork broth with chashu pork belly", 470);
        addMenuItem(db, 503, 6, "Pan-Fried Gyoza", "5pcs pan-seared pork dumplings", 240);

        // 7. Street Food - Taft Carinderia and Isaw
        addRestaurant(db, 7, "Taft Carinderia and Isaw", "Street Food", 4.3, 0.2,
                Calendar.SUNDAY, 7, 20, "₱",
                "Estrada St, Malate, Manila", "ic_street_food");
        addMenuItem(db, 601, 7, "Pork Isaw Stick", "Char-grilled seasoned pork intestine skewer", 25);
        addMenuItem(db, 602, 7, "Kwek-Kwek", "Deep-fried quail eggs with vinegar dip", 30);
        addMenuItem(db, 603, 7, "Fishballs and Squidballs", "Street food fried balls with sweet spicy sauce", 20);

        // 8. Korean - Samgyupsal House Taft
        addRestaurant(db, 8, "Samgyupsal House Taft", "Korean", 4.5, 0.4,
                Restaurant.OPEN_DAILY, 11, 24, "₱₱",
                "F. Agoncillo St, Malate, Manila", "ic_korean");
        addMenuItem(db, 701, 8, "Unlimited Pork Samgyeopsal", "All you can eat pork belly with side dishes", 499);
        addMenuItem(db, 702, 8, "Kimchi Stew", "Spicy kimchi soup with pork and tofu", 250);
        addMenuItem(db, 703, 8, "Japchae", "Sweet potato noodles stir-fried with vegetables", 220);

        // 9. Thai - Som's Noodle House
        addRestaurant(db, 9, "Som's Noodle House", "Thai", 4.4, 1.8,
                Calendar.MONDAY, 11, 21, "₱₱",
                "Remedios St, Malate, Manila", "ic_thai");
        addMenuItem(db, 801, 9, "Pad Thai", "Stir-fried rice noodles with shrimp and peanuts", 280);
        addMenuItem(db, 802, 9, "Tom Yum Goong", "Hot and sour lemongrass soup with prawns", 320);
        addMenuItem(db, 803, 9, "Thai Green Curry", "Coconut green curry chicken with eggplant", 310);

        // 10. Mexican - El Chupacabra Taft
        addRestaurant(db, 10, "El Chupacabra Taft", "Mexican", 4.6, 0.9,
                Calendar.SUNDAY, 12, 23, "₱₱",
                "Leon Guinto St, Malate, Manila", "ic_mexican");
        addMenuItem(db, 901, 10, "Carne Asada Taco", "Grilled steak taco with cilantro and salsa", 180);
        addMenuItem(db, 902, 10, "Cheese Quesadilla", "Toasted tortilla with melted cheese", 220);
        addMenuItem(db, 903, 10, "Nachos Supreme", "Tortilla chips with beef, cheese sauce and jalapenos", 320);
    }

    private void addRestaurant(SQLiteDatabase db, int id, String name, String cuisine,
                               double rating, double distanceKm, int closedDay,
                               int openHour, int closeHour, String priceLevel,
                               String address, String imageName) {
        ContentValues cv = new ContentValues();
        cv.put(COL_ID, id);
        cv.put(COL_NAME, name);
        cv.put(COL_CUISINE, cuisine);
        cv.put(COL_RATING, rating);
        cv.put(COL_DISTANCE_KM, distanceKm);
        cv.put(COL_CLOSED_DAY, closedDay);
        cv.put(COL_OPEN_HOUR, openHour);
        cv.put(COL_CLOSE_HOUR, closeHour);
        cv.put(COL_PRICE_LEVEL, priceLevel);
        cv.put(COL_ADDRESS, address);
        cv.put(COL_IMAGE_NAME, imageName);
        db.insert(TABLE_RESTAURANTS, null, cv);
    }

    private void addMenuItem(SQLiteDatabase db, int id, int restaurantId, String name,
                             String description, int price) {
        ContentValues cv = new ContentValues();
        cv.put(COL_ID, id);
        cv.put(COL_RESTAURANT_ID, restaurantId);
        cv.put(COL_NAME, name);
        cv.put(COL_DESCRIPTION, description);
        cv.put(COL_PRICE, price);
        db.insert(TABLE_MENU_ITEMS, null, cv);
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
