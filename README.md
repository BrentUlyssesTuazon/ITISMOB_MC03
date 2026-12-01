# ITISMOB_MC03 - LunchBook
Main repository for our ITISMOB MCO submissions (Group 2).

LunchBook is an Android app (Java) for finding food spots around Taft / Manila. You can browse restaurants by cuisine, search by restaurant or dish, filter by price and distance, save favorites, tick dishes you've tried, reserve a table and rate places you've booked.

## How to run
1. Clone the repo and open the `ITISMOB_MC03` folder in Android Studio.
2. Let Gradle sync. `app/google-services.json` is already in the repo, so Firebase is set up for you.
3. Run on an emulator or phone (Android 7.0 / API 24 and up). **It needs internet** since all the data is on Firebase.
4. Register an account on the first screen, then you're in.

## How Firebase works in the app
We use 2 Firebase services (project `lunchbook-4ff25`):

- **Firebase Authentication** (email + password) handles accounts. We never save passwords ourselves. Firebase also remembers the login, so the app skips the login screen until you log out.
- **Cloud Firestore** holds everything else: the restaurant list and each user's own stuff (favorites, tried dishes, reservations, ratings).

Firestore keeps an offline cache, so screens you already opened still load if the internet drops for a bit.

### Where the data is
```
restaurants/{restaurantId}                         the catalog, each one has its menu inside as an array
users/{uid}                                        fullName, birthday, email, createdAt
users/{uid}/favorites/{restaurantId}
users/{uid}/triedDishes/{menuItemId}
users/{uid}/reservations/{autoId}                  restaurantId, date (yyyy-MM-dd), time (HH:mm), partySize
users/{uid}/reservedRestaurants/{restaurantId}     marker saved with a reservation, the rules check it before a rating
users/{uid}/ratings/{restaurantId}                 stars (1 to 5)
```
`{uid}` is the user id Firebase Auth gives each account. Since everything personal is under `users/{uid}`, each account only ever sees its own favorites, reservations and ratings.

### Code
All the Firebase code is in the DAO classes, the Activities don't talk to Firebase directly.

| Class | What it does |
| --- | --- |
| `FirebaseHelper` | collection names, gets the logged in uid, turns Firebase errors into messages we can show |
| `UserDAO` | register, login, logout, get the user's name |
| `RestaurantDAO` | read / search the catalog, `applyUserState` fills in the star, reserved, rating and tried flags for the logged in user |
| `FavoriteDAO`, `TriedDishDAO`, `ReservationDAO`, `RatingDAO` | the user's own lists |
| `CatalogSeeder` | uploads the restaurant list the first time (see below) |
| `PrefsHelper` | only caches the user's name so Home can greet them right away |

Firebase calls are **async**, they don't return the answer right away. Every DAO method takes a `DataCallback` and gives the result in `onSuccess` (or a message in `onError`). Both run on the main thread so you can update the UI inside them:

```java
new FavoriteDAO(this).toggle(restaurant.getId(), new DataCallback<Boolean>() {
    @Override
    public void onSuccess(Boolean isFavorite) {
        // update the star here
    }

    @Override
    public void onError(String message) {
        Toast.makeText(RestaurantDetailActivity.this, message, Toast.LENGTH_SHORT).show();
    }
});
```
There's no userId parameter anywhere, the DAOs use whoever is logged in.

### Security rules
The rules are in [`firestore.rules`](firestore.rules). Firebase checks them on the server, so they still apply even if someone changes the app:

- you have to be logged in to read anything
- the restaurant list is read only (only the admin account can write it)
- you can only read and change your own `users/{uid}` data
- reservations need a proper date, time and a party size of 1 to 20, and can't be edited or deleted
- you can only rate a restaurant you've reserved at

**If you change the rules**, edit `firestore.rules`, then copy the whole file into Firebase console > Firestore Database > Rules and click Publish. Changing the file alone doesn't do anything. It can take about a minute to apply.

### The restaurant list
The 10 restaurants and their menus are already uploaded to Firestore. `CatalogSeeder` has the same data, and in debug builds it uploads it only if the `restaurants` collection is empty. The rules only let the admin account write there, so for everyone else it just does nothing.

To change a restaurant or dish, edit it in the Firebase console (Firestore Database > Data > restaurants). If you want to re-upload from `CatalogSeeder`, delete the `restaurants` collection and open the app while logged in as the admin account (ask Brent for it).

### Firebase console
Ask Brent to add your Google account to the Firebase project if you need to see the data, the users or the rules.

### Common problems
- **Build fails about `google-services.json`**: pull the latest `main`, the file should be in `app/`.
- **"No internet connection" toasts**: check the emulator / phone has internet.
- **"You don't have access to that"**: the rules blocked something. Usually it's writing a field the rules don't allow, a wrong type (ex. a String where it should be a number), or the rules in the console are older than `firestore.rules`.
- **Restaurant list is empty**: the `restaurants` collection is missing in Firestore, see "The restaurant list" above.
