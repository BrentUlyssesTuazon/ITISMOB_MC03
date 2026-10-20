package com.group2.mc02;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DataGenerator {

    private static ArrayList<Restaurant> restaurants = null;
    private static Map<String, String> userCredentials = null;
    private static Map<String, String> userFullNames = null;

    public static void initializeData() {
        if (userCredentials == null) {
            userCredentials = new HashMap<>();
            userFullNames = new HashMap<>();

            // Default Admin Account
            userCredentials.put("admin", "1234");
            userCredentials.put("admin@lunchbook.com", "1234");
            userFullNames.put("admin", "Admin User");
            userFullNames.put("admin@lunchbook.com", "Admin User");
        }

        if (restaurants == null) {
            restaurants = new ArrayList<>();

            // 1. Chinese - Wai Ying Fastfood
            List<MenuItem> waiYingMenu = new ArrayList<>();
            waiYingMenu.add(new MenuItem(101, "Chao Fan", "Special fried rice with roasted pork & egg", 350.0, false));
            waiYingMenu.add(new MenuItem(102, "Steamed Siomai", "4pcs pork & shrimp dim sum dumpling", 110.0, true));
            waiYingMenu.add(new MenuItem(103, "Hakao", "4pcs steamed shrimp dumpling", 160.0, false));
            waiYingMenu.add(new MenuItem(104, "Roasted Duck Rice", "Authentic Hong Kong style roasted duck on rice", 280.0, false));
            restaurants.add(new Restaurant(1, "Wai Ying Fastfood", "Chinese", 4.7f, 0.5,
                    true, "OPEN MON - SUN (8am - 10pm)", "₱₱",
                    "Taft Avenue, Malate, Manila", "ic_chinese", waiYingMenu));

            // 2. Chinese - Eng Bee Tin Dimsum
            List<MenuItem> engBeeTinMenu = new ArrayList<>();
            engBeeTinMenu.add(new MenuItem(105, "Pork Xiao Long Bao", "Soup dumplings filled with savory broth", 250.0, false));
            engBeeTinMenu.add(new MenuItem(106, "Ube Hopia", "Famous authentic sweet purple yam pastry", 180.0, false));
            engBeeTinMenu.add(new MenuItem(107, "Kuchay Ah", "Steamed chive dumplings", 140.0, false));
            restaurants.add(new Restaurant(2, "Eng Bee Tin Dimsum", "Chinese", 4.5f, 1.2,
                    true, "OPEN MON - SAT (9am - 9pm)", "₱",
                    "Quintin Paredes St, Binondo, Manila", "ic_chinese", engBeeTinMenu));

            // 3. Desserts - Cara Mia Gelato
            List<MenuItem> caraMiaMenu = new ArrayList<>();
            caraMiaMenu.add(new MenuItem(201, "Ube Cake Slice", "Rich purple yam layered cream cake", 220.0, false));
            caraMiaMenu.add(new MenuItem(202, "Pistachio Gelato", "Artisanal Italian pistachio ice cream", 150.0, false));
            caraMiaMenu.add(new MenuItem(203, "Mango Bene", "Frozen mango meringue cake dessert", 240.0, false));
            restaurants.add(new Restaurant(3, "Cara Mia Gelato", "Desserts", 4.6f, 0.8,
                    true, "OPEN MON - SUN (10am - 9pm)", "₱₱",
                    "Vito Cruz, Malate, Manila", "ic_desserts", caraMiaMenu));

            // 4. Indian - New Bombay Canteen
            List<MenuItem> newBombayMenu = new ArrayList<>();
            newBombayMenu.add(new MenuItem(301, "Chicken Tikka Masala", "Tender chicken cooked in rich spiced tomato curry", 380.0, false));
            newBombayMenu.add(new MenuItem(302, "Garlic Naan", "Freshly baked Indian flatbread with garlic butter", 90.0, false));
            newBombayMenu.add(new MenuItem(303, "Vegetable Samosa", "Crispy fried pastry stuffed with spiced potatoes", 120.0, false));
            restaurants.add(new Restaurant(4, "New Bombay Canteen", "Indian", 4.4f, 1.5,
                    true, "OPEN TUE - SUN (11am - 10pm)", "₱₱",
                    "A. Mabini St, Malate, Manila", "ic_indian", newBombayMenu));

            // 5. Filipino - Manam Comfort Filipino
            List<MenuItem> manamMenu = new ArrayList<>();
            manamMenu.add(new MenuItem(401, "House Crispy Sisig", "Signature sizzling minced pork with crunchy chicharon", 295.0, true));
            manamMenu.add(new MenuItem(402, "Sinigang na Baka sa Watermelon", "Tender beef brisket sour soup with watermelon base", 420.0, false));
            manamMenu.add(new MenuItem(403, "Garlic Fried Rice", "Fragrant Jasmine rice tossed with toasted garlic", 60.0, false));
            restaurants.add(new Restaurant(5, "Manam Comfort Filipino", "Filipino", 4.8f, 0.6,
                    true, "OPEN MON - SUN (10am - 10pm)", "₱₱",
                    "Taft Ave corner Estrada, Manila", "ic_filipino", manamMenu));

            // 6. Japanese - Mendokoro Ramenba
            List<MenuItem> mendokoroMenu = new ArrayList<>();
            mendokoroMenu.add(new MenuItem(501, "Tonkotsu Ramen", "Rich pork bone broth served with thick handmade noodles", 490.0, false));
            mendokoroMenu.add(new MenuItem(502, "Shoyu Ramen", "Soy sauce seasoned pork broth with chashu pork belly", 470.0, false));
            mendokoroMenu.add(new MenuItem(503, "Pan-Fried Gyoza", "5pcs Japanese pan-seared pork dumplings", 240.0, false));
            restaurants.add(new Restaurant(6, "Mendokoro Ramenba", "Japanese", 4.9f, 1.1,
                    true, "OPEN MON - SUN (11am - 11pm)", "₱₱₱",
                    "Pampa St, Ermita, Manila", "ic_japanese", mendokoroMenu));

            // 7. Street Food - Taft Carinderia & Isaw
            List<MenuItem> taftStreetMenu = new ArrayList<>();
            taftStreetMenu.add(new MenuItem(601, "Pork Isaw Stick", "Char-grilled seasoned pork intestine skewer", 25.0, true));
            taftStreetMenu.add(new MenuItem(602, "Kwek-Kwek", "Deep-fried orange batter coated quail eggs with vinegar", 30.0, false));
            taftStreetMenu.add(new MenuItem(603, "Fishballs & Squidballs", "Classic street food fried balls with sweet spicy sauce", 20.0, false));
            restaurants.add(new Restaurant(7, "Taft Carinderia & Isaw", "Street Food", 4.3f, 0.2,
                    true, "OPEN MON - SAT (7am - 8pm)", "₱",
                    "Estrada St, Malate, Manila", "ic_street_food", taftStreetMenu));

            // 8. Korean - Samgyupsal House Taft
            List<MenuItem> samgyupMenu = new ArrayList<>();
            samgyupMenu.add(new MenuItem(701, "Unlimited Pork Samgyeopsal", "All-you-can-eat pork belly with unlimited side dishes", 499.0, false));
            samgyupMenu.add(new MenuItem(702, "Kimchi Stew", "Spicy kimchi soup with pork and tofu", 250.0, false));
            samgyupMenu.add(new MenuItem(703, "Japchae", "Sweet potato glass noodles stir-fried with vegetables", 220.0, false));
            restaurants.add(new Restaurant(8, "Samgyupsal House Taft", "Korean", 4.5f, 0.4,
                    true, "OPEN MON - SUN (11am - 12am)", "₱₱",
                    "F. Agoncillo St, Malate, Manila", "ic_korean", samgyupMenu));

            // 9. Thai - Som's Noodle House
            List<MenuItem> somsMenu = new ArrayList<>();
            somsMenu.add(new MenuItem(801, "Pad Thai", "Traditional Thai stir-fried rice noodles with shrimp & peanuts", 280.0, false));
            somsMenu.add(new MenuItem(802, "Tom Yum Goong", "Hot & sour lemongrass soup with prawns", 320.0, false));
            somsMenu.add(new MenuItem(803, "Thai Green Curry", "Coconut green curry chicken with eggplant", 310.0, false));
            restaurants.add(new Restaurant(9, "Som's Noodle House", "Thai", 4.4f, 1.8,
                    true, "OPEN TUE - SUN (11am - 9pm)", "₱₱",
                    "Remedios St, Malate, Manila", "ic_thai", somsMenu));

            // 10. Mexican - El Chupacabra Taft
            List<MenuItem> elChupaMenu = new ArrayList<>();
            elChupaMenu.add(new MenuItem(901, "Carne Asada Taco", "Grilled steak taco topped with cilantro & salsa", 180.0, false));
            elChupaMenu.add(new MenuItem(902, "Cheese Quesadilla", "Toasted flour tortilla with melted mozzarella & cheddar", 220.0, false));
            elChupaMenu.add(new MenuItem(903, "Nachos Supreme", "Crispy tortilla chips with beef, cheese sauce & jalapenos", 320.0, false));
            restaurants.add(new Restaurant(10, "El Chupacabra Taft", "Mexican", 4.6f, 0.9,
                    false, "CLOSED (Opens MON - SAT 12pm - 11pm)", "₱₱",
                    "Leon Guinto St, Malate, Manila", "ic_mexican", elChupaMenu));
        }
    }

    public static boolean validateUser(String usernameOrEmail, String password) {
        initializeData();
        if (usernameOrEmail == null || password == null) return false;
        String storedPassword = userCredentials.get(usernameOrEmail.trim().toLowerCase());
        return storedPassword != null && storedPassword.equals(password.trim());
    }

    public static void registerUser(String fullName, String birthday, String email, String password) {
        initializeData();
        if (email != null && !email.trim().isEmpty() && password != null) {
            String key = email.trim().toLowerCase();
            userCredentials.put(key, password.trim());
            userFullNames.put(key, fullName);
        }
    }

    public static ArrayList<Restaurant> getRestaurants() {
        initializeData();
        return restaurants;
    }

    public static ArrayList<Restaurant> getRestaurantsByCuisine(String cuisine) {
        initializeData();
        if (cuisine == null || cuisine.trim().isEmpty() || cuisine.equalsIgnoreCase("All")) {
            return restaurants;
        }
        ArrayList<Restaurant> filtered = new ArrayList<>();
        for (Restaurant r : restaurants) {
            if (r.getCuisine().equalsIgnoreCase(cuisine.trim())) {
                filtered.add(r);
            }
        }
        return filtered;
    }

    public static Restaurant getRestaurantById(int id) {
        initializeData();
        for (Restaurant r : restaurants) {
            if (r.getId() == id) {
                return r;
            }
        }
        return null;
    }

    public static ArrayList<Restaurant> searchRestaurants(String query, String cuisine) {
        initializeData();
        ArrayList<Restaurant> baseList = getRestaurantsByCuisine(cuisine);
        if (query == null || query.trim().isEmpty()) {
            return baseList;
        }
        String q = query.trim().toLowerCase();
        ArrayList<Restaurant> result = new ArrayList<>();
        for (Restaurant r : baseList) {
            if (r.getName().toLowerCase().contains(q) ||
                    r.getCuisine().toLowerCase().contains(q) ||
                    r.getLocationAddress().toLowerCase().contains(q)) {
                result.add(r);
            }
        }
        return result;
    }

    public static ArrayList<Restaurant> getFavoriteRestaurants() {
        initializeData();
        ArrayList<Restaurant> favorites = new ArrayList<>();
        for (Restaurant r : restaurants) {
            if (r.isFavorite()) {
                favorites.add(r);
            }
        }
        return favorites;
    }

    public static ArrayList<Restaurant> getRatedRestaurants() {
        initializeData();
        ArrayList<Restaurant> rated = new ArrayList<>();
        for (Restaurant r : restaurants) {
            if (r.isReserved() || r.getUserRating() > 0) {
                rated.add(r);
            }
        }
        return rated;
    }

    public static boolean toggleFavorite(int restaurantId) {
        Restaurant r = getRestaurantById(restaurantId);
        if (r != null) {
            r.setFavorite(!r.isFavorite());
            return r.isFavorite();
        }
        return false;
    }

    public static boolean reserveSeat(int restaurantId) {
        Restaurant r = getRestaurantById(restaurantId);
        if (r != null) {
            r.setReserved(true);
            return true;
        }
        return false;
    }

    public static void rateRestaurant(int restaurantId, float rating) {
        Restaurant r = getRestaurantById(restaurantId);
        if (r != null) {
            r.setUserRating(rating);
        }
    }

    public static void toggleTriedDish(int restaurantId, int menuItemId) {
        Restaurant r = getRestaurantById(restaurantId);
        if (r != null) {
            for (MenuItem item : r.getMenuItems()) {
                if (item.getId() == menuItemId) {
                    item.setTried(!item.isTried());
                    break;
                }
            }
        }
    }
}
