package com.group2.mc02;

import java.util.ArrayList;
import java.util.Calendar;

public class DataGenerator {

    // All restaurants of the app (acts as our "database" for the prototype)
    private static ArrayList<Restaurant> restaurants = null;

    // Registered accounts
    private static ArrayList<String> userEmails = new ArrayList<String>();
    private static ArrayList<String> userNames = new ArrayList<String>();
    private static ArrayList<String> userBirthdays = new ArrayList<String>();
    private static ArrayList<String> userPasswords = new ArrayList<String>();

    // The account that is currently logged in
    private static String currentUserEmail = "";

    public static void initializeData() {
        if (restaurants != null) {
            return;
        }

        // Default demo account
        userEmails.add("admin");
        userNames.add("Admin User");
        userBirthdays.add("01/01/2000");
        userPasswords.add("1234");

        userEmails.add("admin@lunchbook.com");
        userNames.add("Admin User");
        userBirthdays.add("01/01/2000");
        userPasswords.add("1234");

        restaurants = new ArrayList<Restaurant>();

        // 1. Chinese - Wai Ying Fastfood
        ArrayList<MenuItem> waiYingMenu = new ArrayList<MenuItem>();
        waiYingMenu.add(new MenuItem(101, "Chao Fan",
                "Special fried rice with roasted pork and egg", 350, false));
        waiYingMenu.add(new MenuItem(102, "Steamed Siomai",
                "4pcs pork and shrimp dim sum dumpling", 110, true));
        waiYingMenu.add(new MenuItem(103, "Hakao",
                "4pcs steamed shrimp dumpling", 160, false));
        waiYingMenu.add(new MenuItem(104, "Roasted Duck Rice",
                "Hong Kong style roasted duck on rice", 280, false));
        restaurants.add(new Restaurant(1, "Wai Ying Fastfood", "Chinese", 4.7f, 0.5,
                Restaurant.OPEN_DAILY, 8, 22, "₱₱",
                "Taft Avenue, Malate, Manila", R.drawable.ic_chinese, waiYingMenu));

        // 2. Chinese - Eng Bee Tin Dimsum
        ArrayList<MenuItem> engBeeTinMenu = new ArrayList<MenuItem>();
        engBeeTinMenu.add(new MenuItem(105, "Pork Xiao Long Bao",
                "Soup dumplings filled with savory broth", 250, false));
        engBeeTinMenu.add(new MenuItem(106, "Ube Hopia",
                "Famous sweet purple yam pastry", 180, false));
        engBeeTinMenu.add(new MenuItem(107, "Kuchay Ah",
                "Steamed chive dumplings", 140, false));
        restaurants.add(new Restaurant(2, "Eng Bee Tin Dimsum", "Chinese", 4.5f, 1.2,
                Calendar.SUNDAY, 9, 21, "₱",
                "Quintin Paredes St, Binondo, Manila", R.drawable.ic_dimsum, engBeeTinMenu));

        // 3. Desserts - Cara Mia Gelato
        ArrayList<MenuItem> caraMiaMenu = new ArrayList<MenuItem>();
        caraMiaMenu.add(new MenuItem(201, "Ube Cake Slice",
                "Rich purple yam layered cream cake", 220, false));
        caraMiaMenu.add(new MenuItem(202, "Pistachio Gelato",
                "Artisanal Italian pistachio ice cream", 150, false));
        caraMiaMenu.add(new MenuItem(203, "Mango Bene",
                "Frozen mango meringue cake dessert", 240, false));
        restaurants.add(new Restaurant(3, "Cara Mia Gelato", "Desserts", 4.6f, 0.8,
                Restaurant.OPEN_DAILY, 10, 21, "₱₱",
                "Vito Cruz, Malate, Manila", R.drawable.ic_desserts, caraMiaMenu));

        // 4. Indian - New Bombay Canteen
        ArrayList<MenuItem> newBombayMenu = new ArrayList<MenuItem>();
        newBombayMenu.add(new MenuItem(301, "Chicken Tikka Masala",
                "Tender chicken in rich spiced tomato curry", 380, false));
        newBombayMenu.add(new MenuItem(302, "Garlic Naan",
                "Freshly baked Indian flatbread with garlic butter", 90, false));
        newBombayMenu.add(new MenuItem(303, "Vegetable Samosa",
                "Crispy fried pastry stuffed with spiced potatoes", 120, false));
        restaurants.add(new Restaurant(4, "New Bombay Canteen", "Indian", 4.4f, 1.5,
                Calendar.MONDAY, 11, 22, "₱₱",
                "A. Mabini St, Malate, Manila", R.drawable.ic_indian, newBombayMenu));

        // 5. Filipino - Manam Comfort Filipino
        ArrayList<MenuItem> manamMenu = new ArrayList<MenuItem>();
        manamMenu.add(new MenuItem(401, "House Crispy Sisig",
                "Sizzling minced pork with crunchy chicharon", 295, true));
        manamMenu.add(new MenuItem(402, "Sinigang na Baka",
                "Tender beef brisket sour soup", 420, false));
        manamMenu.add(new MenuItem(403, "Garlic Fried Rice",
                "Jasmine rice tossed with toasted garlic", 60, false));
        restaurants.add(new Restaurant(5, "Manam Comfort Filipino", "Filipino", 4.8f, 0.6,
                Restaurant.OPEN_DAILY, 10, 22, "₱₱",
                "Taft Ave corner Estrada, Manila", R.drawable.ic_filipino, manamMenu));

        // 6. Japanese - Mendokoro Ramenba
        ArrayList<MenuItem> mendokoroMenu = new ArrayList<MenuItem>();
        mendokoroMenu.add(new MenuItem(501, "Tonkotsu Ramen",
                "Rich pork bone broth with handmade noodles", 490, false));
        mendokoroMenu.add(new MenuItem(502, "Shoyu Ramen",
                "Soy sauce pork broth with chashu pork belly", 470, false));
        mendokoroMenu.add(new MenuItem(503, "Pan-Fried Gyoza",
                "5pcs pan-seared pork dumplings", 240, false));
        restaurants.add(new Restaurant(6, "Mendokoro Ramenba", "Japanese", 4.9f, 1.1,
                Restaurant.OPEN_DAILY, 11, 23, "₱₱₱",
                "Pampa St, Ermita, Manila", R.drawable.ic_japanese, mendokoroMenu));

        // 7. Street Food - Taft Carinderia and Isaw
        ArrayList<MenuItem> taftStreetMenu = new ArrayList<MenuItem>();
        taftStreetMenu.add(new MenuItem(601, "Pork Isaw Stick",
                "Char-grilled seasoned pork intestine skewer", 25, true));
        taftStreetMenu.add(new MenuItem(602, "Kwek-Kwek",
                "Deep-fried quail eggs with vinegar dip", 30, false));
        taftStreetMenu.add(new MenuItem(603, "Fishballs and Squidballs",
                "Street food fried balls with sweet spicy sauce", 20, false));
        restaurants.add(new Restaurant(7, "Taft Carinderia and Isaw", "Street Food", 4.3f, 0.2,
                Calendar.SUNDAY, 7, 20, "₱",
                "Estrada St, Malate, Manila", R.drawable.ic_street_food, taftStreetMenu));

        // 8. Korean - Samgyupsal House Taft
        ArrayList<MenuItem> samgyupMenu = new ArrayList<MenuItem>();
        samgyupMenu.add(new MenuItem(701, "Unlimited Pork Samgyeopsal",
                "All you can eat pork belly with side dishes", 499, false));
        samgyupMenu.add(new MenuItem(702, "Kimchi Stew",
                "Spicy kimchi soup with pork and tofu", 250, false));
        samgyupMenu.add(new MenuItem(703, "Japchae",
                "Sweet potato noodles stir-fried with vegetables", 220, false));
        restaurants.add(new Restaurant(8, "Samgyupsal House Taft", "Korean", 4.5f, 0.4,
                Restaurant.OPEN_DAILY, 11, 24, "₱₱",
                "F. Agoncillo St, Malate, Manila", R.drawable.ic_korean, samgyupMenu));

        // 9. Thai - Som's Noodle House
        ArrayList<MenuItem> somsMenu = new ArrayList<MenuItem>();
        somsMenu.add(new MenuItem(801, "Pad Thai",
                "Stir-fried rice noodles with shrimp and peanuts", 280, false));
        somsMenu.add(new MenuItem(802, "Tom Yum Goong",
                "Hot and sour lemongrass soup with prawns", 320, false));
        somsMenu.add(new MenuItem(803, "Thai Green Curry",
                "Coconut green curry chicken with eggplant", 310, false));
        restaurants.add(new Restaurant(9, "Som's Noodle House", "Thai", 4.4f, 1.8,
                Calendar.MONDAY, 11, 21, "₱₱",
                "Remedios St, Malate, Manila", R.drawable.ic_thai, somsMenu));

        // 10. Mexican - El Chupacabra Taft
        ArrayList<MenuItem> elChupaMenu = new ArrayList<MenuItem>();
        elChupaMenu.add(new MenuItem(901, "Carne Asada Taco",
                "Grilled steak taco with cilantro and salsa", 180, false));
        elChupaMenu.add(new MenuItem(902, "Cheese Quesadilla",
                "Toasted tortilla with melted cheese", 220, false));
        elChupaMenu.add(new MenuItem(903, "Nachos Supreme",
                "Tortilla chips with beef, cheese sauce and jalapenos", 320, false));
        restaurants.add(new Restaurant(10, "El Chupacabra Taft", "Mexican", 4.6f, 0.9,
                Calendar.SUNDAY, 12, 23, "₱₱",
                "Leon Guinto St, Malate, Manila", R.drawable.ic_mexican, elChupaMenu));
    }

    public static ArrayList<Restaurant> getRestaurantsByCuisine(String cuisine) {
        initializeData();

        if (cuisine == null || cuisine.equals("All")) {
            return restaurants;
        }

        ArrayList<Restaurant> tempList = new ArrayList<Restaurant>();
        for (int i = 0; i < restaurants.size(); i++) {
            Restaurant restaurant = restaurants.get(i);
            if (restaurant.getCuisine().equalsIgnoreCase(cuisine)) {
                tempList.add(restaurant);
            }
        }
        return tempList;
    }

    public static ArrayList<Restaurant> searchRestaurants(String keyword, String cuisine) {
        initializeData();

        ArrayList<Restaurant> baseList = getRestaurantsByCuisine(cuisine);
        if (keyword == null || keyword.trim().isEmpty()) {
            return baseList;
        }

        String search = keyword.trim().toLowerCase();
        ArrayList<Restaurant> tempList = new ArrayList<Restaurant>();
        for (int i = 0; i < baseList.size(); i++) {
            Restaurant restaurant = baseList.get(i);
            // Match the restaurant itself or any dish on its menu
            if (restaurant.getName().toLowerCase().contains(search)
                    || restaurant.getCuisine().toLowerCase().contains(search)
                    || restaurant.getLocationAddress().toLowerCase().contains(search)
                    || restaurant.hasDishMatching(search)) {
                tempList.add(restaurant);
            }
        }
        return tempList;
    }

    public static Restaurant getRestaurantById(int id) {
        initializeData();

        for (int i = 0; i < restaurants.size(); i++) {
            if (restaurants.get(i).getId() == id) {
                return restaurants.get(i);
            }
        }
        return null;
    }

    public static ArrayList<Restaurant> getFavoriteRestaurants() {
        initializeData();

        ArrayList<Restaurant> tempList = new ArrayList<Restaurant>();
        for (int i = 0; i < restaurants.size(); i++) {
            if (restaurants.get(i).isFavorite()) {
                tempList.add(restaurants.get(i));
            }
        }
        return tempList;
    }

    public static ArrayList<Restaurant> getRatedRestaurants() {
        initializeData();

        ArrayList<Restaurant> tempList = new ArrayList<Restaurant>();
        for (int i = 0; i < restaurants.size(); i++) {
            Restaurant restaurant = restaurants.get(i);
            if (restaurant.isReserved() || restaurant.getUserRating() > 0) {
                tempList.add(restaurant);
            }
        }
        return tempList;
    }

    public static int getOpenRestaurantCount() {
        initializeData();

        int count = 0;
        for (int i = 0; i < restaurants.size(); i++) {
            if (restaurants.get(i).isOpen()) {
                count++;
            }
        }
        return count;
    }

    public static boolean toggleFavorite(int restaurantId) {
        Restaurant restaurant = getRestaurantById(restaurantId);
        if (restaurant == null) {
            return false;
        }

        restaurant.setFavorite(!restaurant.isFavorite());
        return restaurant.isFavorite();
    }

    public static void reserveSeat(int restaurantId) {
        Restaurant restaurant = getRestaurantById(restaurantId);
        if (restaurant != null) {
            restaurant.setReserved(true);
        }
    }

    public static void rateRestaurant(int restaurantId, int rating) {
        Restaurant restaurant = getRestaurantById(restaurantId);
        if (restaurant != null) {
            restaurant.setUserRating(rating);
        }
    }

    public static void setTriedDish(int restaurantId, int menuItemId, boolean isTried) {
        Restaurant restaurant = getRestaurantById(restaurantId);
        if (restaurant == null) {
            return;
        }

        ArrayList<MenuItem> menuItems = restaurant.getMenuItems();
        for (int i = 0; i < menuItems.size(); i++) {
            if (menuItems.get(i).getId() == menuItemId) {
                menuItems.get(i).setTried(isTried);
                return;
            }
        }
    }

    // Login and registration
    public static boolean validateUser(String userNameOrEmail, String password) {
        initializeData();

        for (int i = 0; i < userEmails.size(); i++) {
            if (userEmails.get(i).equalsIgnoreCase(userNameOrEmail.trim())
                    && userPasswords.get(i).equals(password.trim())) {
                currentUserEmail = userEmails.get(i);
                return true;
            }
        }
        return false;
    }

    public static boolean isEmailTaken(String email) {
        initializeData();

        for (int i = 0; i < userEmails.size(); i++) {
            if (userEmails.get(i).equalsIgnoreCase(email.trim())) {
                return true;
            }
        }
        return false;
    }

    public static void registerUser(String fullName, String birthday, String email, String password) {
        initializeData();

        userEmails.add(email.trim().toLowerCase());
        userNames.add(fullName.trim());
        userBirthdays.add(birthday.trim());
        userPasswords.add(password.trim());

        currentUserEmail = email.trim().toLowerCase();
    }

    public static String getCurrentUserName() {
        initializeData();

        for (int i = 0; i < userEmails.size(); i++) {
            if (userEmails.get(i).equalsIgnoreCase(currentUserEmail)) {
                return userNames.get(i);
            }
        }
        return "Guest";
    }

    public static void logout() {
        currentUserEmail = "";
    }

    public static String getCurrentUserBirthday() {
        initializeData();

        for (int i = 0; i < userEmails.size(); i++) {
            if (userEmails.get(i).equalsIgnoreCase(currentUserEmail)) {
                return userBirthdays.get(i);
            }
        }
        return "";
    }
}
