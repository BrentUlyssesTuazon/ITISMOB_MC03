package com.group2.mc02;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;

import java.util.HashMap;
import java.util.Map;

// Accounts use Firebase Auth (email + password), so the password is never stored by us.
// The profile (name, birthday) is saved in Firestore under users/{uid}.
public class UserDAO {

    public static final String FIELD_FULL_NAME = "fullName";
    public static final String FIELD_BIRTHDAY = "birthday";
    public static final String FIELD_EMAIL = "email";
    public static final String FIELD_CREATED_AT = "createdAt";

    // Creates the account and its profile. Returns the new user's uid.
    public void register(final String fullName, final String birthday, String email,
                         String password, final DataCallback<String> callback) {
        FirebaseHelper.auth().createUserWithEmailAndPassword(email.trim(), password)
                .addOnSuccessListener(new OnSuccessListener<AuthResult>() {
                    @Override
                    public void onSuccess(AuthResult result) {
                        saveProfile(result.getUser(), fullName, birthday, callback);
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        callback.onError(FirebaseHelper.friendlyMessage(e));
                    }
                });
    }

    private void saveProfile(final FirebaseUser user, String fullName, String birthday,
                             final DataCallback<String> callback) {
        Map<String, Object> profile = new HashMap<String, Object>();
        profile.put(FIELD_FULL_NAME, fullName);
        profile.put(FIELD_BIRTHDAY, birthday);
        // Use the email Firebase saved, the rules check it against the login token
        profile.put(FIELD_EMAIL, user.getEmail());
        profile.put(FIELD_CREATED_AT, FieldValue.serverTimestamp());

        FirebaseHelper.userDoc(user.getUid()).set(profile)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        callback.onSuccess(user.getUid());
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        // Don't leave an account with no profile behind, delete it so they can retry
                        user.delete();
                        callback.onError(FirebaseHelper.friendlyMessage(e));
                    }
                });
    }

    // Returns the uid if email + password are correct
    public void login(String email, String password, final DataCallback<String> callback) {
        FirebaseHelper.auth().signInWithEmailAndPassword(email.trim(), password)
                .addOnSuccessListener(new OnSuccessListener<AuthResult>() {
                    @Override
                    public void onSuccess(AuthResult result) {
                        callback.onSuccess(result.getUser().getUid());
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        callback.onError(FirebaseHelper.friendlyMessage(e));
                    }
                });
    }

    // Firebase remembers the login even after the app is closed
    public boolean isLoggedIn() {
        return FirebaseHelper.currentUid() != null;
    }

    public void logout() {
        FirebaseHelper.auth().signOut();
    }

    // Firebase emails a link where the user can set a new password.
    // Firebase doesn't say if the email has no account (so nobody can check who's registered).
    public void sendPasswordReset(String email, final DataCallback<Void> callback) {
        FirebaseHelper.auth().sendPasswordResetEmail(email.trim())
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        callback.onSuccess(null);
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        callback.onError(FirebaseHelper.friendlyMessage(e));
                    }
                });
    }

    // Name of the logged in user, "" if the profile is missing
    public void getFullName(final DataCallback<String> callback) {
        String uid = FirebaseHelper.currentUid();
        if (uid == null) {
            callback.onError(FirebaseHelper.NOT_LOGGED_IN);
            return;
        }

        FirebaseHelper.userDoc(uid).get()
                .addOnSuccessListener(new OnSuccessListener<DocumentSnapshot>() {
                    @Override
                    public void onSuccess(DocumentSnapshot doc) {
                        String name = doc.getString(FIELD_FULL_NAME);
                        if (name == null) {
                            name = "";
                        }
                        callback.onSuccess(name);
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
