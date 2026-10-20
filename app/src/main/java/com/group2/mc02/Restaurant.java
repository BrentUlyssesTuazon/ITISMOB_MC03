package com.group2.mc02;

import java.util.ArrayList;

public class Restaurant {

    private int id;
    private String name;
    private String cuisine;
    private float rating;
    private double distanceKm;
    private boolean isOpen;
    private String operatingHours;
    private String priceLevel;
    private String locationAddress;
    private int imageId;
    private ArrayList<MenuItem> menuItems;

    private boolean isFavorite;
    private boolean isReserved;
    private int userRating;

    public Restaurant(int id, String name, String cuisine, float rating, double distanceKm,
                      boolean isOpen, String operatingHours, String priceLevel,
                      String locationAddress, int imageId, ArrayList<MenuItem> menuItems) {
        this.id = id;
        this.name = name;
        this.cuisine = cuisine;
        this.rating = rating;
        this.distanceKm = distanceKm;
        this.isOpen = isOpen;
        this.operatingHours = operatingHours;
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

    public boolean isOpen() {
        return isOpen;
    }

    public String getOperatingHours() {
        return operatingHours;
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
