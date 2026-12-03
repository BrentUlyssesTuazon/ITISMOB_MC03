# LunchBook - Developer Docs (3.2 + 3.3)

## 3.2 Codebase Overview

LunchBook is a single Android module written in Java (package `com.group2.mc02`). The code is split into screens (Activities), list display (Adapters and ViewHolders), a data layer (one DAO per kind of data, plus `FirebaseHelper`), and Firebase itself: **Firebase Authentication** for accounts and **Cloud Firestore** for the data. Activities never call Firebase directly. They only call DAO methods, so every read and write lives in one place.

```
Activities (screens)  ->  DAOs + FirebaseHelper  ->  Firebase Auth / Cloud Firestore
        |                        |
Adapters + ViewHolders  <-  Restaurant, MenuItem objects
```

The DAOs return `Restaurant` and `MenuItem` objects, and the adapters turn those into list rows.

| Part | Files | What it does |
| --- | --- | --- |
| Login and sign up | `MainActivity`, `RegisterActivity` | Login with email and password, register a new account with a date picker for the birthday. Firebase Auth remembers the login, so if someone is already logged in `MainActivity` skips straight to Home. "Forgot password?" has Firebase email a reset link to the address typed in the email box. |
| Home | `HomeActivity` | Greets the logged-in user by name, shows today's weather at Taft with a food tip, shows how many restaurants are open right now, and has the 10 cuisine buttons. |
| Restaurant list | `CategoryResultsActivity` | Lists restaurants for one cuisine (or all). Has search, price and distance filters, and sorting by distance, rating or price. |
| Restaurant details | `RestaurantDetailActivity` | Shows one restaurant and its menu, with the favorite star, tried-dish checkboxes, reserving a table (date, time and party size), rating, and a Get Directions button that opens the address in Google Maps. A reminder is scheduled after each reservation. |
| Saved lists | `FavoritesActivity`, `RatedActivity` | The Favorites tab and the Booked & Rated tab of the bottom navigation. |
| Navigation | `NavHelper` | Connects the 3 bottom navigation buttons on every screen and handles logout. |
| Models | `Restaurant`, `MenuItem` | Plain Java classes with private fields and getters, filled from Firestore documents by `RestaurantDAO`. `Restaurant.isOpen()` checks the current day and hour against its schedule. |
| Lists | `RestaurantAdapter` + `RestaurantViewHolder`, `MenuAdapter` + `MenuViewHolder` | RecyclerView adapters. Each ViewHolder has a `bindData()` method that fills one row. |
| Firebase setup | `FirebaseHelper`, `CatalogSeeder` | `FirebaseHelper` has the collection names, gets the logged-in user's uid, and turns Firebase errors into messages we can show. `CatalogSeeder` uploads the 10 restaurants and 32 dishes if the `restaurants` collection is empty (debug builds only, and only the admin account is allowed to write). |
| DAOs | `UserDAO`, `RestaurantDAO`, `FavoriteDAO`, `TriedDishDAO`, `ReservationDAO`, `RatingDAO` | One class per kind of data. They read and write Firestore and give the result back through a `DataCallback`. |
| Callback | `DataCallback` | Interface with `onSuccess(result)` and `onError(message)`. Firebase calls are async, so this is how a DAO hands the answer back to the screen. Both run on the main thread. |
| Session | `PrefsHelper` | Only caches the user's name in SharedPreferences (`lunchbook_prefs`) so Home can greet them right away. Cleared on logout. The login itself is kept by Firebase Auth. |
| Weather API | `WeatherFetcher` | Calls the open-meteo API (free, no key needed) for the current weather at Taft. It runs on a background thread with `HttpURLConnection`, reads the JSON reply, and gives back an icon, the temperature, a description and a food tip on the main thread. Without internet, Home shows "Weather unavailable" instead. |
| Reminders | `ReservationReminder`, `ReminderReceiver` | `ReservationReminder` makes the notification channel and sets an `AlarmManager` alarm 60 minutes before the reservation (or about 10 seconds later if that time already passed). On Android 12 and up, if the phone doesn't allow exact alarms, Android can deliver it up to 10 minutes late. When the alarm goes off, `ReminderReceiver` shows the notification, and tapping it opens that restaurant. On Android 13 and up the app asks for notification permission first. |

Some rules the whole codebase follows:

- **Passing data between screens:** through Intent extras with `public static final String` keys on the screen being opened (`CategoryResultsActivity.CUISINE_KEY`, `RestaurantDetailActivity.RESTAURANT_ID_KEY`). Only the id is passed, and the next screen loads the rest from its DAO.
- **Passwords:** our code never stores them. `UserDAO` passes the email and password to Firebase Authentication (`createUserWithEmailAndPassword` and `signInWithEmailAndPassword`), and Firebase keeps and checks them.
- **Per-user data:** favorites, tried dishes, reservations and ratings are saved under `users/{uid}`, where the uid is the id Firebase Auth gives the account. The DAOs always use the logged-in uid (there's no userId parameter), so two accounts never see each other's lists. The Firestore security rules check this on the server too.
- **Async results:** the DAOs answer later, not right away. Screens that reload a list (`CategoryResultsActivity`, `FavoritesActivity`, `RatedActivity`) keep a `requestNumber` and ignore an answer that comes back after a newer request, so a slow reply can't replace newer results. Buttons that save something are disabled until the save finishes.
- **Images:** Firestore stores the drawable's name (for example `ic_chinese`) and `RestaurantDAO` turns it into an `R.drawable` id when it loads a restaurant.

Permissions in `AndroidManifest.xml`: `INTERNET` and `ACCESS_NETWORK_STATE` for Firebase and the weather API, and `POST_NOTIFICATIONS` for the reservation reminders.

## 3.3 Data Structure (Cloud Firestore)

All of the app's data is in Cloud Firestore (project `lunchbook-4ff25`, region asia-southeast1). Firestore has no tables. Data is saved as **documents** inside **collections**, and a document can have its own **subcollections**. LunchBook has 2 top-level collections: `restaurants`, the catalog that's the same for everyone, and `users`, one document per account. Each user document has 5 subcollections that hold only that user's data. Accounts and passwords are not in Firestore at all. They are in Firebase Authentication, which gives each account a `uid`.

```
restaurants/{restaurantId}                         the catalog, menu inside as an array
users/{uid}                                        profile
users/{uid}/favorites/{restaurantId}
users/{uid}/triedDishes/{menuItemId}
users/{uid}/reservations/{autoId}
users/{uid}/reservedRestaurants/{restaurantId}
users/{uid}/ratings/{restaurantId}
```

The document ids do part of the work a primary key did in SQL. A favorite is saved as `favorites/5` for restaurant 5, so the same restaurant can't be favorited twice, and rating it again just overwrites `ratings/5`. There are no foreign keys in Firestore. The DAOs and the security rules keep the ids consistent instead.

Types below are Firestore types: **string**, **number** (whole numbers are saved as 64-bit integers), **timestamp**, **array** and **map**. Every timestamp is set by the server with `FieldValue.serverTimestamp()`, not by the phone's clock.

### restaurants/{restaurantId}

The 10 food spots near Taft. The document id is the restaurant id as text ("1" to "10"). Any logged-in user can read it, and only the admin account can write it (used once by `CatalogSeeder`).

| Field | Type | Rules / constraint | Description |
| --- | --- | --- | --- |
| id | number | Same as the document id | Restaurant id (1 to 10). |
| name | string |  | Restaurant name. Matched by the search bar. |
| cuisine | string |  | Category used by the Home buttons, e.g. Chinese, Filipino, Street Food. The cuisine list is a Firestore query on this field. |
| rating | number |  | Average rating out of 5 shown on the list, e.g. 4.7. |
| distanceKm | number |  | Distance from Taft in kilometers, used for the distance filter and sorting. |
| closedDay | number |  | Day of the week it is closed, using Java `Calendar` values (1 = Sunday to 7 = Saturday). 0 means open daily. |
| openHour | number |  | Opening hour, 24-hour clock (8 = 8am). |
| closeHour | number |  | Closing hour, 24-hour clock (22 = 10pm, 24 = midnight). |
| priceLevel | string |  | ₱, ₱₱ or ₱₱₱. The number of signs is used by the price filter. |
| address | string |  | Street address shown on the details screen. |
| imageName | string |  | Name of the drawable resource, e.g. `ic_chinese`. |
| menu | array of maps |  | The restaurant's dishes, see below. Keeping the menu inside the restaurant means one read gets everything. |

### menu (inside each restaurant)

Each entry in a restaurant's `menu` array is a map with these fields. There are 32 dishes across the 10 restaurants.

| Field | Type | Rules / constraint | Description |
| --- | --- | --- | --- |
| id | number | Unique across all restaurants | Dish id, fixed in the seed data (e.g. 101). Used as the document id in `triedDishes`. |
| name | string |  | Dish name. Also matched by the search bar. |
| description | string |  | Short description. Also matched by the search bar. |
| price | number |  | Price in pesos. |

### users/{uid}

One document per registered account, made right after Firebase Auth creates the account. The document id is the account's uid. Only that user can read or write it, and it can't be deleted from the app.

| Field | Type | Rules / constraint | Description |
| --- | --- | --- | --- |
| fullName | string | Required, 1 to 100 characters | Name shown on the Home screen greeting. |
| birthday | string | At most 20 characters | Picked with the date picker, saved as `MM/DD/YYYY`. |
| email | string | Must match the logged-in account's email | Copy of the login email. Firebase Auth already stops the same email from registering twice. |
| createdAt | timestamp | Set by the server | When the account was made. |

No other fields are allowed in this document. There is no password field.

### users/{uid}/favorites/{restaurantId}

Restaurants the user starred. Removing the star deletes the document.

| Field | Type | Rules / constraint | Description |
| --- | --- | --- | --- |
| restaurantId | number | Must equal the document id | Restaurant that was saved. |
| addedAt | timestamp | Set by the server | When it was starred. |

### users/{uid}/triedDishes/{menuItemId}

Dishes the user ticked as tried on the menu. Unticking deletes the document.

| Field | Type | Rules / constraint | Description |
| --- | --- | --- | --- |
| menuItemId | number | Must equal the document id | Dish that was tried. |
| triedAt | timestamp | Set by the server | When it was ticked. |

### users/{uid}/reservations/{autoId}

Bookings the user made. Firestore makes the document id, so one user can have many reservations, even at the same restaurant. Reservations can't be edited or deleted.

| Field | Type | Rules / constraint | Description |
| --- | --- | --- | --- |
| restaurantId | number | Required | Restaurant booked. |
| date | string | Has to look like `yyyy-MM-dd` | Reservation date. The app only allows today up to 30 days ahead, and not the restaurant's closed day. |
| time | string | Has to look like `HH:mm` | Reservation time (24-hour). The app only allows times within opening hours, and not a time that already passed. |
| partySize | number | 1 to 20 | Number of people. |
| createdAt | timestamp | Set by the server | When the booking was made. |

### users/{uid}/reservedRestaurants/{restaurantId}

A small marker saying the user has booked this restaurant at least once. `ReservationDAO` saves it in the same batch as the reservation, so both are saved or neither is. The ratings rule checks for this document.

| Field | Type | Rules / constraint | Description |
| --- | --- | --- | --- |
| restaurantId | number | Must equal the document id | Restaurant booked. |
| reservationId | string | Must point to a real reservation at this restaurant | Id of the reservation saved with it. |

### users/{uid}/ratings/{restaurantId}

The user's own star rating of a restaurant. Rating again replaces the old one.

| Field | Type | Rules / constraint | Description |
| --- | --- | --- | --- |
| restaurantId | number | Must equal the document id | Restaurant rated. |
| stars | number | 1 to 5, only if `reservedRestaurants/{restaurantId}` exists | 1 to 5 stars. You can only rate a place you've reserved at. |
| updatedAt | timestamp | Set by the server | When it was last rated. |

### Security rules

Firebase checks these on the server for every read and write, so they apply even if someone changes the app. They're in `firestore.rules` in the repo and published in the Firebase console.

| Path | Read | Create / update | Delete |
| --- | --- | --- | --- |
| `restaurants` | Any logged-in user | Admin account only | Admin account only |
| `users/{uid}` | Owner | Owner, only the 4 profile fields | No |
| `favorites`, `triedDishes` | Owner | Owner, id has to match | Owner |
| `reservations` | Owner | Owner, valid date, time and party size | No (and no edits) |
| `reservedRestaurants` | Owner | Owner, has to match a real reservation | No |
| `ratings` | Owner | Owner, 1 to 5 stars, needs a reservation | Owner |

"Owner" means the logged-in uid is the same as the `{uid}` in the path. Anyone not logged in can't read or write anything.

## AI Usage

AI skills and orchestration were used to build the project. We used them for planning, writing and debugging code, testing the app on the emulator, and drafting the documentation and diagrams. The group reviewed, tested and integrated all of the output, and we are responsible for the final application.
