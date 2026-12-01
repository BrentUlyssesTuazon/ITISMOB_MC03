package com.group2.mc02;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;

import java.util.HashMap;
import java.util.Map;

// users/{uid}/ratings/{restaurantId}
// The security rules only accept a rating if the user has a reservation there,
// and only 1 to 5 stars. Rating again replaces the old one.
public class RatingDAO {

    public static final String FIELD_RESTAURANT_ID = "restaurantId";
    public static final String FIELD_STARS = "stars";
    public static final String FIELD_UPDATED_AT = "updatedAt";

    public void rate(int restaurantId, final int stars, final DataCallback<Integer> callback) {
        if (stars < 1 || stars > 5) {
            callback.onError("Rating should be 1 to 5 stars");
            return;
        }

        CollectionReference ratings = FirebaseHelper.userCollection(FirebaseHelper.COL_RATINGS);
        if (ratings == null) {
            callback.onError(FirebaseHelper.NOT_LOGGED_IN);
            return;
        }

        Map<String, Object> data = new HashMap<String, Object>();
        data.put(FIELD_RESTAURANT_ID, restaurantId);
        data.put(FIELD_STARS, stars);
        data.put(FIELD_UPDATED_AT, FieldValue.serverTimestamp());

        ratings.document(String.valueOf(restaurantId)).set(data)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        callback.onSuccess(stars);
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        callback.onError(FirebaseHelper.friendlyMessage(e));
                    }
                });
    }

    // Gives 0 if the user hasn't rated it yet
    public void getRating(int restaurantId, final DataCallback<Integer> callback) {
        CollectionReference ratings = FirebaseHelper.userCollection(FirebaseHelper.COL_RATINGS);
        if (ratings == null) {
            callback.onError(FirebaseHelper.NOT_LOGGED_IN);
            return;
        }

        ratings.document(String.valueOf(restaurantId)).get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot snapshot) {
                        Long value = snapshot.getLong(FIELD_STARS);
                        callback.onSuccess(value == null ? 0 : value.intValue());
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        callback.onError(FirebaseHelper.friendlyMessage(e));
                    }
                });
    }
}
