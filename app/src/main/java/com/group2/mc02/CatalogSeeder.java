package com.group2.mc02;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.Source;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Uploads the restaurant catalog to Firestore the first time.
// Only runs in debug builds, and the security rules only let the admin account
// write to restaurants, so a normal user running this just gets "permission denied".
// To change the catalog later, edit it here (or in the Firebase console).
public class CatalogSeeder {

    private static final String TAG = "CatalogSeeder";

    // restaurant id -> restaurant data, in order
    private final Map<Integer, Map<String, Object>> restaurants = new LinkedHashMap<Integer, Map<String, Object>>();

    public static void seedIfEmpty() {
        final CollectionReference catalog = FirebaseHelper.db().collection(FirebaseHelper.COL_RESTAURANTS);

        // limit(1) so we don't download everything just to check.
        // Ask the server, not the offline cache, or an empty cache would look like an empty catalog.
        catalog.limit(1).get(Source.SERVER)
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot snapshot) {
                        if (snapshot.isEmpty()) {
                            new CatalogSeeder().upload(catalog);
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        Log.w(TAG, "Couldn't check the catalog", e);
                    }
                });
    }

    private void upload(CollectionReference catalog) {
        buildCatalog();

        WriteBatch batch = FirebaseHelper.db().batch();
        for (Map.Entry<Integer, Map<String, Object>> entry : restaurants.entrySet()) {
            batch.set(catalog.document(String.valueOf(entry.getKey())), entry.getValue());
        }

        batch.commit()
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        Log.i(TAG, "Uploaded " + restaurants.size() + " restaurants");
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        // Expected for anyone who isn't the admin account
                        Log.w(TAG, "Catalog upload failed", e);
                    }
                });
    }

    private void buildCatalog() {
        // 1. Chinese - Wai Ying Fastfood
        addRestaurant(1, "Wai Ying Fastfood", "Chinese", 4.7, 0.5,
                Restaurant.OPEN_DAILY, 8, 22, "₱₱",
                "Taft Avenue, Malate, Manila", "ic_chinese");
        addMenuItem(101, 1, "Chao Fan", "Special fried rice with roasted pork and egg", 350);
        addMenuItem(102, 1, "Steamed Siomai", "4pcs pork and shrimp dim sum dumpling", 110);
        addMenuItem(103, 1, "Hakao", "4pcs steamed shrimp dumpling", 160);
        addMenuItem(104, 1, "Roasted Duck Rice", "Hong Kong style roasted duck on rice", 280);

        // 2. Chinese - Eng Bee Tin Dimsum
        addRestaurant(2, "Eng Bee Tin Dimsum", "Chinese", 4.5, 1.2,
                Calendar.SUNDAY, 9, 21, "₱",
                "Quintin Paredes St, Binondo, Manila", "ic_dimsum");
        addMenuItem(105, 2, "Pork Xiao Long Bao", "Soup dumplings filled with savory broth", 250);
        addMenuItem(106, 2, "Ube Hopia", "Famous sweet purple yam pastry", 180);
        addMenuItem(107, 2, "Kuchay Ah", "Steamed chive dumplings", 140);

        // 3. Desserts - Cara Mia Gelato
        addRestaurant(3, "Cara Mia Gelato", "Desserts", 4.6, 0.8,
                Restaurant.OPEN_DAILY, 10, 21, "₱₱",
                "Vito Cruz, Malate, Manila", "ic_desserts");
        addMenuItem(201, 3, "Ube Cake Slice", "Rich purple yam layered cream cake", 220);
        addMenuItem(202, 3, "Pistachio Gelato", "Artisanal Italian pistachio ice cream", 150);
        addMenuItem(203, 3, "Mango Bene", "Frozen mango meringue cake dessert", 240);

        // 4. Indian - New Bombay Canteen
        addRestaurant(4, "New Bombay Canteen", "Indian", 4.4, 1.5,
                Calendar.MONDAY, 11, 22, "₱₱",
                "A. Mabini St, Malate, Manila", "ic_indian");
        addMenuItem(301, 4, "Chicken Tikka Masala", "Tender chicken in rich spiced tomato curry", 380);
        addMenuItem(302, 4, "Garlic Naan", "Freshly baked Indian flatbread with garlic butter", 90);
        addMenuItem(303, 4, "Vegetable Samosa", "Crispy fried pastry stuffed with spiced potatoes", 120);

        // 5. Filipino - Manam Comfort Filipino
        addRestaurant(5, "Manam Comfort Filipino", "Filipino", 4.8, 0.6,
                Restaurant.OPEN_DAILY, 10, 22, "₱₱",
                "Taft Ave corner Estrada, Manila", "ic_filipino");
        addMenuItem(401, 5, "House Crispy Sisig", "Sizzling minced pork with crunchy chicharon", 295);
        addMenuItem(402, 5, "Sinigang na Baka", "Tender beef brisket sour soup", 420);
        addMenuItem(403, 5, "Garlic Fried Rice", "Jasmine rice tossed with toasted garlic", 60);

        // 6. Japanese - Mendokoro Ramenba
        addRestaurant(6, "Mendokoro Ramenba", "Japanese", 4.9, 1.1,
                Restaurant.OPEN_DAILY, 11, 23, "₱₱₱",
                "Pampa St, Ermita, Manila", "ic_japanese");
        addMenuItem(501, 6, "Tonkotsu Ramen", "Rich pork bone broth with handmade noodles", 490);
        addMenuItem(502, 6, "Shoyu Ramen", "Soy sauce pork broth with chashu pork belly", 470);
        addMenuItem(503, 6, "Pan-Fried Gyoza", "5pcs pan-seared pork dumplings", 240);

        // 7. Street Food - Taft Carinderia and Isaw
        addRestaurant(7, "Taft Carinderia and Isaw", "Street Food", 4.3, 0.2,
                Calendar.SUNDAY, 7, 20, "₱",
                "Estrada St, Malate, Manila", "ic_street_food");
        addMenuItem(601, 7, "Pork Isaw Stick", "Char-grilled seasoned pork intestine skewer", 25);
        addMenuItem(602, 7, "Kwek-Kwek", "Deep-fried quail eggs with vinegar dip", 30);
        addMenuItem(603, 7, "Fishballs and Squidballs", "Street food fried balls with sweet spicy sauce", 20);

        // 8. Korean - Samgyupsal House Taft
        addRestaurant(8, "Samgyupsal House Taft", "Korean", 4.5, 0.4,
                Restaurant.OPEN_DAILY, 11, 24, "₱₱",
                "F. Agoncillo St, Malate, Manila", "ic_korean");
        addMenuItem(701, 8, "Unlimited Pork Samgyeopsal", "All you can eat pork belly with side dishes", 499);
        addMenuItem(702, 8, "Kimchi Stew", "Spicy kimchi soup with pork and tofu", 250);
        addMenuItem(703, 8, "Japchae", "Sweet potato noodles stir-fried with vegetables", 220);

        // 9. Thai - Som's Noodle House
        addRestaurant(9, "Som's Noodle House", "Thai", 4.4, 1.8,
                Calendar.MONDAY, 11, 21, "₱₱",
                "Remedios St, Malate, Manila", "ic_thai");
        addMenuItem(801, 9, "Pad Thai", "Stir-fried rice noodles with shrimp and peanuts", 280);
        addMenuItem(802, 9, "Tom Yum Goong", "Hot and sour lemongrass soup with prawns", 320);
        addMenuItem(803, 9, "Thai Green Curry", "Coconut green curry chicken with eggplant", 310);

        // 10. Mexican - El Chupacabra Taft
        addRestaurant(10, "El Chupacabra Taft", "Mexican", 4.6, 0.9,
                Calendar.SUNDAY, 12, 23, "₱₱",
                "Leon Guinto St, Malate, Manila", "ic_mexican");
        addMenuItem(901, 10, "Carne Asada Taco", "Grilled steak taco with cilantro and salsa", 180);
        addMenuItem(902, 10, "Cheese Quesadilla", "Toasted tortilla with melted cheese", 220);
        addMenuItem(903, 10, "Nachos Supreme", "Tortilla chips with beef, cheese sauce and jalapenos", 320);
    }

    private void addRestaurant(int id, String name, String cuisine, double rating,
                               double distanceKm, int closedDay, int openHour, int closeHour,
                               String priceLevel, String address, String imageName) {
        Map<String, Object> r = new HashMap<String, Object>();
        r.put(RestaurantDAO.FIELD_ID, id);
        r.put(RestaurantDAO.FIELD_NAME, name);
        r.put(RestaurantDAO.FIELD_CUISINE, cuisine);
        r.put(RestaurantDAO.FIELD_RATING, rating);
        r.put(RestaurantDAO.FIELD_DISTANCE_KM, distanceKm);
        r.put(RestaurantDAO.FIELD_CLOSED_DAY, closedDay);
        r.put(RestaurantDAO.FIELD_OPEN_HOUR, openHour);
        r.put(RestaurantDAO.FIELD_CLOSE_HOUR, closeHour);
        r.put(RestaurantDAO.FIELD_PRICE_LEVEL, priceLevel);
        r.put(RestaurantDAO.FIELD_ADDRESS, address);
        r.put(RestaurantDAO.FIELD_IMAGE_NAME, imageName);
        r.put(RestaurantDAO.FIELD_MENU, new ArrayList<Map<String, Object>>());
        restaurants.put(id, r);
    }

    @SuppressWarnings("unchecked")
    private void addMenuItem(int id, int restaurantId, String name, String description, int price) {
        Map<String, Object> dish = new HashMap<String, Object>();
        dish.put(RestaurantDAO.FIELD_ID, id);
        dish.put(RestaurantDAO.FIELD_NAME, name);
        dish.put(RestaurantDAO.FIELD_DESCRIPTION, description);
        dish.put(RestaurantDAO.FIELD_PRICE, price);

        List<Map<String, Object>> menu =
                (List<Map<String, Object>>) restaurants.get(restaurantId).get(RestaurantDAO.FIELD_MENU);
        menu.add(dish);
    }
}
