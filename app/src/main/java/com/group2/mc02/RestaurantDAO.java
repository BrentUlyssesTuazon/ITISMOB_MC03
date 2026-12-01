package com.group2.mc02;

import android.content.Context;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.gms.tasks.Tasks;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// Reads the restaurant catalog from Firestore (restaurants/{id}).
// Each restaurant document has its menu inside as an array, so one read gets everything.
public class RestaurantDAO {

    public static final String FIELD_ID = "id";
    public static final String FIELD_NAME = "name";
    public static final String FIELD_CUISINE = "cuisine";
    public static final String FIELD_RATING = "rating";
    public static final String FIELD_DISTANCE_KM = "distanceKm";
    public static final String FIELD_CLOSED_DAY = "closedDay";
    public static final String FIELD_OPEN_HOUR = "openHour";
    public static final String FIELD_CLOSE_HOUR = "closeHour";
    public static final String FIELD_PRICE_LEVEL = "priceLevel";
    public static final String FIELD_ADDRESS = "address";
    public static final String FIELD_IMAGE_NAME = "imageName";
    public static final String FIELD_MENU = "menu";

    // inside each menu entry
    public static final String FIELD_DESCRIPTION = "description";
    public static final String FIELD_PRICE = "price";

    private final Context ctx;

    public RestaurantDAO(Context ctx) {
        this.ctx = ctx.getApplicationContext();
    }

    public void getAll(DataCallback<ArrayList<Restaurant>> callback) {
        runQuery(catalog(), callback);
    }

    // "All" or null returns every restaurant
    public void getByCuisine(String cuisine, DataCallback<ArrayList<Restaurant>> callback) {
        if (cuisine == null || cuisine.equals("All")) {
            getAll(callback);
            return;
        }
        runQuery(catalog().whereEqualTo(FIELD_CUISINE, cuisine), callback);
    }

    // Matches restaurant name, cuisine, address or any dish on the menu.
    // Firestore can't do "LIKE" searches, so we filter here. Fine for a catalog this size.
    public void search(final String keyword, String cuisine,
                       final DataCallback<ArrayList<Restaurant>> callback) {
        if (keyword == null || keyword.trim().isEmpty()) {
            getByCuisine(cuisine, callback);
            return;
        }

        getByCuisine(cuisine, new DataCallback<ArrayList<Restaurant>>() {
            @Override
            public void onSuccess(ArrayList<Restaurant> restaurants) {
                String word = keyword.trim().toLowerCase();
                ArrayList<Restaurant> matches = new ArrayList<Restaurant>();

                for (int i = 0; i < restaurants.size(); i++) {
                    Restaurant r = restaurants.get(i);
                    if (r.getName().toLowerCase().contains(word)
                            || r.getCuisine().toLowerCase().contains(word)
                            || r.getLocationAddress().toLowerCase().contains(word)
                            || r.hasDishMatching(word)) {
                        matches.add(r);
                    }
                }
                callback.onSuccess(matches);
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    // Gives null if the restaurant doesn't exist
    public void getById(int restaurantId, final DataCallback<Restaurant> callback) {
        catalog().document(String.valueOf(restaurantId)).get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot doc) {
                        if (!doc.exists()) {
                            callback.onSuccess(null);
                            return;
                        }
                        callback.onSuccess(toRestaurant(doc));
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        callback.onError(FirebaseHelper.friendlyMessage(e));
                    }
                });
    }

    public void getOpenCount(final DataCallback<Integer> callback) {
        getAll(new DataCallback<ArrayList<Restaurant>>() {
            @Override
            public void onSuccess(ArrayList<Restaurant> restaurants) {
                int count = 0;
                for (int i = 0; i < restaurants.size(); i++) {
                    if (restaurants.get(i).isOpen()) {
                        count++;
                    }
                }
                callback.onSuccess(count);
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    // Fills in isFavorite, isReserved, userRating and each dish's isTried for the logged in user.
    // Loads the 4 lists at the same time, then calls back once with the same restaurants.
    public void applyUserState(final ArrayList<Restaurant> restaurants,
                               final DataCallback<ArrayList<Restaurant>> callback) {
        final CollectionReference favorites = FirebaseHelper.userCollection(FirebaseHelper.COL_FAVORITES);
        final CollectionReference reserved = FirebaseHelper.userCollection(FirebaseHelper.COL_RESERVED_RESTAURANTS);
        final CollectionReference ratings = FirebaseHelper.userCollection(FirebaseHelper.COL_RATINGS);
        final CollectionReference tried = FirebaseHelper.userCollection(FirebaseHelper.COL_TRIED_DISHES);

        if (favorites == null) {
            callback.onError(FirebaseHelper.NOT_LOGGED_IN);
            return;
        }

        final Task<QuerySnapshot> favTask = favorites.get();
        final Task<QuerySnapshot> resTask = reserved.get();
        final Task<QuerySnapshot> rateTask = ratings.get();
        final Task<QuerySnapshot> triedTask = tried.get();

        Tasks.whenAllSuccess(favTask, resTask, rateTask, triedTask)
                .addOnSuccessListener(new OnSuccessListener<List<Object>>() {
                    @Override
                    public void onSuccess(List<Object> unused) {
                        Set<Integer> favoriteIds = idsOf(favTask.getResult());
                        Set<Integer> triedIds = idsOf(triedTask.getResult());
                        Set<Integer> reservedIds = idsOf(resTask.getResult());

                        Map<Integer, Integer> stars = new HashMap<Integer, Integer>();
                        for (QueryDocumentSnapshot doc : rateTask.getResult()) {
                            Long restaurantId = doc.getLong(RatingDAO.FIELD_RESTAURANT_ID);
                            Long value = doc.getLong(RatingDAO.FIELD_STARS);
                            if (restaurantId != null && value != null) {
                                stars.put(restaurantId.intValue(), value.intValue());
                            }
                        }

                        for (int i = 0; i < restaurants.size(); i++) {
                            Restaurant r = restaurants.get(i);
                            r.setFavorite(favoriteIds.contains(r.getId()));
                            r.setReserved(reservedIds.contains(r.getId()));

                            Integer userStars = stars.get(r.getId());
                            r.setUserRating(userStars == null ? 0 : userStars);

                            ArrayList<MenuItem> menu = r.getMenuItems();
                            for (int j = 0; j < menu.size(); j++) {
                                menu.get(j).setTried(triedIds.contains(menu.get(j).getId()));
                            }
                        }
                        callback.onSuccess(restaurants);
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        callback.onError(FirebaseHelper.friendlyMessage(e));
                    }
                });
    }

    // Document ids in the user's lists are the restaurant / dish ids
    static Set<Integer> idsOf(QuerySnapshot snapshot) {
        Set<Integer> ids = new HashSet<Integer>();
        for (QueryDocumentSnapshot doc : snapshot) {
            try {
                ids.add(Integer.parseInt(doc.getId()));
            } catch (NumberFormatException ignored) {
                // not one of ours, skip it
            }
        }
        return ids;
    }

    private CollectionReference catalog() {
        return FirebaseHelper.db().collection(FirebaseHelper.COL_RESTAURANTS);
    }

    private void runQuery(Query query, final DataCallback<ArrayList<Restaurant>> callback) {
        query.get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot snapshot) {
                        ArrayList<Restaurant> result = new ArrayList<Restaurant>();
                        for (QueryDocumentSnapshot doc : snapshot) {
                            result.add(toRestaurant(doc));
                        }

                        // Keep the same order as the catalog ids
                        Collections.sort(result, new Comparator<Restaurant>() {
                            @Override
                            public int compare(Restaurant r1, Restaurant r2) {
                                return Integer.compare(r1.getId(), r2.getId());
                            }
                        });
                        callback.onSuccess(result);
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        callback.onError(FirebaseHelper.friendlyMessage(e));
                    }
                });
    }

    private Restaurant toRestaurant(DocumentSnapshot doc) {
        ArrayList<MenuItem> menu = new ArrayList<MenuItem>();

        Object rawMenu = doc.get(FIELD_MENU);
        if (rawMenu instanceof List) {
            for (Object entry : (List<?>) rawMenu) {
                if (!(entry instanceof Map)) {
                    continue;
                }
                Map<?, ?> dish = (Map<?, ?>) entry;
                menu.add(new MenuItem(
                        toInt(dish.get(FIELD_ID)),
                        String.valueOf(dish.get(FIELD_NAME)),
                        String.valueOf(dish.get(FIELD_DESCRIPTION)),
                        toInt(dish.get(FIELD_PRICE)),
                        false));
            }
        }

        return new Restaurant(
                toInt(doc.get(FIELD_ID)),
                text(doc, FIELD_NAME),
                text(doc, FIELD_CUISINE),
                (float) toDouble(doc.get(FIELD_RATING)),
                toDouble(doc.get(FIELD_DISTANCE_KM)),
                toInt(doc.get(FIELD_CLOSED_DAY)),
                toInt(doc.get(FIELD_OPEN_HOUR)),
                toInt(doc.get(FIELD_CLOSE_HOUR)),
                text(doc, FIELD_PRICE_LEVEL),
                text(doc, FIELD_ADDRESS),
                getImageId(text(doc, FIELD_IMAGE_NAME)),
                menu);
    }

    // Firestore gives numbers back as Long or Double, these make it safe either way
    private static int toInt(Object value) {
        if (value instanceof Number) {
            return ((Number) value).intValue();
        }
        return 0;
    }

    private static double toDouble(Object value) {
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        return 0;
    }

    private static String text(DocumentSnapshot doc, String field) {
        String value = doc.getString(field);
        if (value == null) {
            return "";
        }
        return value;
    }

    // Firestore stores the drawable name (e.g. "ic_chinese"), turn it into R.drawable id
    private int getImageId(String imageName) {
        int id = ctx.getResources().getIdentifier(imageName, "drawable", ctx.getPackageName());
        if (id == 0) {
            return R.drawable.ic_logo;
        }
        return id;
    }
}
