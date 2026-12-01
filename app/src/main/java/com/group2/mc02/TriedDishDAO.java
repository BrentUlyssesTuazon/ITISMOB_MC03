package com.group2.mc02;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

// users/{uid}/triedDishes/{menuItemId}
// A document existing means the dish is ticked as tried.
public class TriedDishDAO {

    public static final String FIELD_MENU_ITEM_ID = "menuItemId";
    public static final String FIELD_TRIED_AT = "triedAt";

    public void setTried(int menuItemId, boolean isTried, final DataCallback<Boolean> callback) {
        CollectionReference tried = FirebaseHelper.userCollection(FirebaseHelper.COL_TRIED_DISHES);
        if (tried == null) {
            callback.onError(FirebaseHelper.NOT_LOGGED_IN);
            return;
        }

        DocumentReference doc = tried.document(String.valueOf(menuItemId));
        Task<Void> task;
        if (isTried) {
            Map<String, Object> data = new HashMap<String, Object>();
            data.put(FIELD_MENU_ITEM_ID, menuItemId);
            data.put(FIELD_TRIED_AT, FieldValue.serverTimestamp());
            task = doc.set(data);
        } else {
            task = doc.delete();
        }

        final boolean result = isTried;
        task.addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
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

    public void isTried(int menuItemId, final DataCallback<Boolean> callback) {
        CollectionReference tried = FirebaseHelper.userCollection(FirebaseHelper.COL_TRIED_DISHES);
        if (tried == null) {
            callback.onError(FirebaseHelper.NOT_LOGGED_IN);
            return;
        }

        tried.document(String.valueOf(menuItemId)).get()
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

    // Every dish id the user has tried, handy for ticking a whole menu at once
    public void getTriedIds(final DataCallback<Set<Integer>> callback) {
        CollectionReference tried = FirebaseHelper.userCollection(FirebaseHelper.COL_TRIED_DISHES);
        if (tried == null) {
            callback.onError(FirebaseHelper.NOT_LOGGED_IN);
            return;
        }

        tried.get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot snapshot) {
                        callback.onSuccess(RestaurantDAO.idsOf(snapshot));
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
