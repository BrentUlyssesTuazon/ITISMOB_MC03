# LunchBook
ITISMOB MCO3 - Group 2

Android app (Java) for finding food spots around Taft. You can browse by cuisine, search restaurants or dishes, filter by price and distance, save favorites, mark dishes you've tried, reserve a seat and rate places you booked. Home also shows the weather at Taft, and you get a reminder before your reservation.

## Running it
- open the ITISMOB_MC03 folder in Android Studio and let gradle sync
- run on an emulator or phone, Android 7 (API 24) or newer
- needs internet since everything is on Firebase
- make an account on the register screen and log in

google-services.json is already in the repo so you don't need to set up Firebase yourself.

## Firebase
We use Firebase Auth for login (email + password) and Firestore for the data. Firebase also keeps you logged in until you press logout.

How the data is saved in Firestore:
```
restaurants/{id}                       the 10 restaurants, menu is inside each one
users/{uid}                            name, birthday, email
users/{uid}/favorites/{restaurantId}
users/{uid}/triedDishes/{dishId}
users/{uid}/reservations/{autoId}      restaurantId, date, time, partySize
users/{uid}/reservedRestaurants/{restaurantId}
users/{uid}/ratings/{restaurantId}     stars
```
Each user's stuff is under their own uid so accounts don't see each other's favorites/reservations. reservedRestaurants is saved together with a reservation, it's what the rules check before letting you rate.

All the Firebase code is in the DAO classes (UserDAO, RestaurantDAO, FavoriteDAO, TriedDishDAO, ReservationDAO, RatingDAO). The activities just call those. Firebase is async so the DAO methods take a DataCallback, put your UI code inside onSuccess:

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
No need to pass a user id, the DAOs use whoever is logged in.

## Other stuff
- WeatherFetcher gets the weather from open-meteo (free, no API key)
- Get Directions opens the restaurant address in Google Maps
- ReservationReminder + ReminderReceiver set an alarm and show a notification about an hour before the reservation

## Rules
The Firestore rules are in firestore.rules. Basically you have to be logged in, you can only touch your own data, the restaurant list is read only, and you can only rate a place you reserved.

If you change firestore.rules you also have to paste it in the Firebase console (Firestore > Rules) and publish, editing the file alone doesn't do anything.

## Restaurant list
The restaurants are already in Firestore. CatalogSeeder has the same data and only uploads it if the restaurants collection is empty, and only the admin account can do that (ask Brent). To change a restaurant just edit it in the Firebase console.

## If something's wrong
- "No internet connection" - check the emulator has internet
- "You don't have access to that" - the rules blocked it, check firestore.rules matches what's published in the console
- empty restaurant list - the restaurants collection is missing in Firestore
- "open now" looks wrong on the emulator - set the emulator's timezone to Manila

The full dev docs (code overview, Firestore structure, rules) are in docs/DEVELOPER_DOCS.md.
