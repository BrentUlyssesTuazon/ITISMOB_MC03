package com.group2.mc02;

import android.content.Context;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.WriteBatch;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

// users/{uid}/reservations/{autoId}         one document per booking
// users/{uid}/reservedRestaurants/{id}      marker so the security rules can check
//                                           "has this user booked here?" before a rating
public class ReservationDAO {

    public static final String FIELD_RESTAURANT_ID = "restaurantId";
    public static final String FIELD_DATE = "date";
    public static final String FIELD_TIME = "time";
    public static final String FIELD_PARTY_SIZE = "partySize";
    public static final String FIELD_CREATED_AT = "createdAt";
    public static final String FIELD_RESERVATION_ID = "reservationId";

    private final Context ctx;

    public ReservationDAO(Context ctx) {
        this.ctx = ctx.getApplicationContext();
    }

    // date is "yyyy-MM-dd", time is "HH:mm". Gives back the new reservation's id.
    public void reserve(int restaurantId, String date, String time, int partySize,
                        final DataCallback<String> callback) {
        CollectionReference reservations = FirebaseHelper.userCollection(FirebaseHelper.COL_RESERVATIONS);
        CollectionReference reserved = FirebaseHelper.userCollection(FirebaseHelper.COL_RESERVED_RESTAURANTS);
        if (reservations == null) {
            callback.onError(FirebaseHelper.NOT_LOGGED_IN);
            return;
        }

        final DocumentReference newReservation = reservations.document();

        Map<String, Object> data = new HashMap<String, Object>();
        data.put(FIELD_RESTAURANT_ID, restaurantId);
        data.put(FIELD_DATE, date);
        data.put(FIELD_TIME, time);
        data.put(FIELD_PARTY_SIZE, partySize);
        data.put(FIELD_CREATED_AT, FieldValue.serverTimestamp());

        Map<String, Object> marker = new HashMap<String, Object>();
        marker.put(FIELD_RESTAURANT_ID, restaurantId);
        marker.put(FIELD_RESERVATION_ID, newReservation.getId());

        // Both writes happen together or not at all
        WriteBatch batch = FirebaseHelper.db().batch();
        batch.set(newReservation, data);
        batch.set(reserved.document(String.valueOf(restaurantId)), marker);

        batch.commit()
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        callback.onSuccess(newReservation.getId());
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        callback.onError(FirebaseHelper.friendlyMessage(e));
                    }
                });
    }

    public void hasReservation(int restaurantId, final DataCallback<Boolean> callback) {
        CollectionReference reserved = FirebaseHelper.userCollection(FirebaseHelper.COL_RESERVED_RESTAURANTS);
        if (reserved == null) {
            callback.onError(FirebaseHelper.NOT_LOGGED_IN);
            return;
        }

        reserved.document(String.valueOf(restaurantId)).get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot snapshot) {
                        callback.onSuccess(snapshot.exists());
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        callback.onError(FirebaseHelper.friendlyMessage(e));
                    }
                });
    }

    // Restaurants this user has booked, with favorite / rating already filled in
    public void getReservations(final DataCallback<ArrayList<Restaurant>> callback) {
        final RestaurantDAO restaurantDAO = new RestaurantDAO(ctx);
        restaurantDAO.getAll(new DataCallback<ArrayList<Restaurant>>() {
            @Override
            public void onSuccess(ArrayList<Restaurant> all) {
                restaurantDAO.applyUserState(all, new DataCallback<ArrayList<Restaurant>>() {
                    @Override
                    public void onSuccess(ArrayList<Restaurant> withState) {
                        ArrayList<Restaurant> booked = new ArrayList<Restaurant>();
                        for (int i = 0; i < withState.size(); i++) {
                            if (withState.get(i).isReserved()) {
                                booked.add(withState.get(i));
                            }
                        }
                        callback.onSuccess(booked);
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
}
