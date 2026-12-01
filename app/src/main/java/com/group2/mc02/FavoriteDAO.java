package com.group2.mc02;

import android.content.Context;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

// users/{uid}/favorites/{restaurantId}
// Always for the logged in user, so no userId parameter.
public class FavoriteDAO {

    public static final String FIELD_RESTAURANT_ID = "restaurantId";
    public static final String FIELD_ADDED_AT = "addedAt";

    private final Context ctx;

    public FavoriteDAO(Context ctx) {
        this.ctx = ctx.getApplicationContext();
    }

    // Adds or removes the favorite. Gives true if it is now a favorite.
    public void toggle(final int restaurantId, final DataCallback<Boolean> callback) {
        final DocumentReference doc = favoriteDoc(restaurantId);
        if (doc == null) {
            callback.onError(FirebaseHelper.NOT_LOGGED_IN);
            return;
        }

        doc.get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot snapshot) {
                        if (snapshot.exists()) {
                            remove(doc, callback);
                        } else {
                            add(doc, restaurantId, callback);
                        }
                    }
                })
                .addOnFailureListener(failed(callback));
    }

    public void isFavorite(int restaurantId, final DataCallback<Boolean> callback) {
        DocumentReference doc = favoriteDoc(restaurantId);
        if (doc == null) {
            callback.onError(FirebaseHelper.NOT_LOGGED_IN);
            return;
        }

        doc.get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot snapshot) {
                        callback.onSuccess(snapshot.exists());
                    }
                })
                .addOnFailureListener(failed(callback));
    }

    // The user's favorite restaurants, with isFavorite / isReserved / rating already filled in
    public void getFavorites(final DataCallback<ArrayList<Restaurant>> callback) {
        final RestaurantDAO restaurantDAO = new RestaurantDAO(ctx);
        restaurantDAO.getAll(new DataCallback<ArrayList<Restaurant>>() {
            @Override
            public void onSuccess(ArrayList<Restaurant> all) {
                restaurantDAO.applyUserState(all, new DataCallback<ArrayList<Restaurant>>() {
                    @Override
                    public void onSuccess(ArrayList<Restaurant> withState) {
                        ArrayList<Restaurant> favorites = new ArrayList<Restaurant>();
                        for (int i = 0; i < withState.size(); i++) {
                            if (withState.get(i).isFavorite()) {
                                favorites.add(withState.get(i));
                            }
                        }
                        callback.onSuccess(favorites);
                    }

                    @Override
                    public void onError(String message) {
                        callback.onError(message);
                    }
                });
            }

            @Override
            public void onError(String message) {
                callback.onError(message);
            }
        });
    }

    private void add(DocumentReference doc, int restaurantId, final DataCallback<Boolean> callback) {
        Map<String, Object> data = new HashMap<String, Object>();
        data.put(FIELD_RESTAURANT_ID, restaurantId);
        data.put(FIELD_ADDED_AT, FieldValue.serverTimestamp());

        doc.set(data)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        callback.onSuccess(true);
                    }
                })
                .addOnFailureListener(failed(callback));
    }

    private void remove(DocumentReference doc, final DataCallback<Boolean> callback) {
        doc.delete()
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        callback.onSuccess(false);
                    }
                })
                .addOnFailureListener(failed(callback));
    }

    private DocumentReference favoriteDoc(int restaurantId) {
        CollectionReference favorites = FirebaseHelper.userCollection(FirebaseHelper.COL_FAVORITES);
        if (favorites == null) {
            return null;
        }
        return favorites.document(String.valueOf(restaurantId));
    }

    private static OnFailureListener failed(final DataCallback<?> callback) {
        return new OnFailureListener() {
            @Override
            public void onFailure(@NonNull Exception e) {
                callback.onError(FirebaseHelper.friendlyMessage(e));
            }
        };
    }
}
