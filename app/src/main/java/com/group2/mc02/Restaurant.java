package com.group2.mc02;

import java.util.ArrayList;
import java.util.Calendar;

public class Restaurant {

    // Used for restaurants that are open every day
    public static final int OPEN_DAILY = 0;

    private int id;
    private String name;
    private String cuisine;
    private float rating;
    private double distanceKm;
    private int closedDay;   // Calendar.SUNDAY, Calendar.MONDAY ... or OPEN_DAILY
    private int openHour;    // 24-hour clock, e.g. 10 = 10am
    private int closeHour;   // 24-hour clock, 24 = midnight
    private String priceLevel;
    private String locationAddress;
    private int imageId;
    private ArrayList<MenuItem> menuItems;

    private boolean isFavorite;
    private boolean isReserved;
    private int userRating;

    public Restaurant(int id, String name, String cuisine, float rating, double distanceKm,
                      int closedDay, int openHour, int closeHour, String priceLevel,
                      String locationAddress, int imageId, ArrayList<MenuItem> menuItems) {
        this.id = id;
        this.name = name;
        this.cuisine = cuisine;
        this.rating = rating;
        this.distanceKm = distanceKm;
        this.closedDay = closedDay;
        this.openHour = openHour;
        this.closeHour = closeHour;
        this.priceLevel = priceLevel;
        this.locationAddress = locationAddress;
        this.imageId = imageId;
        this.menuItems = menuItems;
        this.isFavorite = false;
        this.isReserved = false;
        this.userRating = 0;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCuisine() {
        return cuisine;
    }

    public float getRating() {
        return rating;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public int getClosedDay() {
        return closedDay;
    }

    public int getOpenHour() {
        return openHour;
    }

    public int getCloseHour() {
        return closeHour;
    }

    // Checks the phone's current day and time against the operating hours
    public boolean isOpen() {
        Calendar now = Calendar.getInstance();
        int today = now.get(Calendar.DAY_OF_WEEK);
        int hour = now.get(Calendar.HOUR_OF_DAY);

        if (today == closedDay) {
            return false;
        }
        return hour >= openHour && hour < closeHour;
    }

    // e.g. "MON - SAT, 9am - 9pm"
    public String getOperatingHours() {
        String days;
        if (closedDay == Calendar.SUNDAY) {
            days = "MON - SAT";
        } else if (closedDay == Calendar.MONDAY) {
            days = "TUE - SUN";
        } else {
            days = "MON - SUN";
        }
        return days + ", " + formatHour(openHour) + " - " + formatHour(closeHour);
    }

    private String formatHour(int hour) {
        if (hour == 0 || hour == 24) {
            return "12am";
        } else if (hour == 12) {
            return "12pm";
        } else if (hour < 12) {
            return hour + "am";
        } else {
            return (hour - 12) + "pm";
        }
    }

    public String getPriceLevel() {
        return priceLevel;
    }

    public String getLocationAddress() {
        return locationAddress;
    }

    public int getImageId() {
        return imageId;
    }

    public ArrayList<MenuItem> getMenuItems() {
        return menuItems;
    }

    // True if any dish on the menu contains the keyword
    public boolean hasDishMatching(String keyword) {
        for (int i = 0; i < menuItems.size(); i++) {
            MenuItem item = menuItems.get(i);
            if (item.getName().toLowerCase().contains(keyword)
                    || item.getDescription().toLowerCase().contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    public boolean isFavorite() {
        return isFavorite;
    }

    public void setFavorite(boolean favorite) {
        isFavorite = favorite;
    }

    public boolean isReserved() {
        return isReserved;
    }

    public void setReserved(boolean reserved) {
        isReserved = reserved;
    }

    public int getUserRating() {
        return userRating;
    }

    public void setUserRating(int userRating) {
        this.userRating = userRating;
    }
}
