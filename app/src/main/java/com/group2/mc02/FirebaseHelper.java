package com.group2.mc02;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseAuthWeakPasswordException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;

// Collection names and small helpers shared by all the DAOs.
//
// Firestore layout:
//   restaurants/{restaurantId}                    catalog, menu is an array inside
//   users/{uid}                                   fullName, birthday, email
//   users/{uid}/favorites/{restaurantId}
//   users/{uid}/triedDishes/{menuItemId}
//   users/{uid}/reservations/{autoId}
//   users/{uid}/reservedRestaurants/{restaurantId}   marker, lets the rules check before a rating
//   users/{uid}/ratings/{restaurantId}
public class FirebaseHelper {

    public static final String COL_RESTAURANTS = "restaurants";
    public static final String COL_USERS = "users";
    public static final String COL_FAVORITES = "favorites";
    public static final String COL_TRIED_DISHES = "triedDishes";
    public static final String COL_RESERVATIONS = "reservations";
    public static final String COL_RESERVED_RESTAURANTS = "reservedRestaurants";
    public static final String COL_RATINGS = "ratings";

    public static FirebaseAuth auth() {
        return FirebaseAuth.getInstance();
    }

    public static FirebaseFirestore db() {
        return FirebaseFirestore.getInstance();
    }

    // null if nobody is logged in
    public static String currentUid() {
        FirebaseUser user = auth().getCurrentUser();
        if (user == null) {
            return null;
        }
        return user.getUid();
    }

    public static DocumentReference userDoc(String uid) {
        return db().collection(COL_USERS).document(uid);
    }

    // ex. userCollection(COL_FAVORITES) -> users/{current uid}/favorites
    // Returns null if nobody is logged in, DAOs check this first
    public static CollectionReference userCollection(String name) {
        String uid = currentUid();
        if (uid == null) {
            return null;
        }
        return userDoc(uid).collection(name);
    }

    public static final String NOT_LOGGED_IN = "Please log in again";

    // Turns a Firebase exception into something we can show the user
    public static String friendlyMessage(Exception e) {
        if (e instanceof FirebaseNetworkException) {
            return "No internet connection. Please try again.";
        }
        if (e instanceof FirebaseAuthUserCollisionException) {
            return "That email is already registered. Please log in instead.";
        }
        if (e instanceof FirebaseAuthWeakPasswordException) {
            return "Password should be at least 6 characters";
        }
        if (e instanceof FirebaseAuthInvalidUserException
                || e instanceof FirebaseAuthInvalidCredentialsException) {
            return "Wrong email or password";
        }
        if (e instanceof FirebaseFirestoreException) {
            FirebaseFirestoreException.Code code = ((FirebaseFirestoreException) e).getCode();
            if (code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                return "You don't have access to that";
            }
            if (code == FirebaseFirestoreException.Code.UNAVAILABLE) {
                return "No internet connection. Please try again.";
            }
        }
        return "Something went wrong, please try again";
    }
}
