package com.group2.mc02;

// Firebase calls finish later (not right away like SQLite), so every DAO method
// takes one of these and calls it when the data is ready.
// Both methods run on the main thread, so it's safe to update the UI inside them.
public interface DataCallback<T> {

    void onSuccess(T result);

    // message is already readable, can be shown in a Toast
    void onError(String message);
}
