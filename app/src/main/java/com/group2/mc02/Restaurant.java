package com.group2.mc02;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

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
    private String imageResName;
    private List<MenuItem> menuItems;
    private boolean isFavorite;
    private boolean isReserved;
    private float userRating;

    public Restaurant(int id, String name, String cuisine, float rating, double distanceKm,
                      boolean isOpen, String operatingHours, String priceLevel,
                      String locationAddress, String imageResName, List<MenuItem> menuItems) {
        this.id = id;
        this.name = name;
        this.cuisine = cuisine;
        this.rating = rating;
        this.distanceKm = distanceKm;
        this.isOpen = isOpen;
        this.operatingHours = operatingHours;
        this.priceLevel = priceLevel;
        this.locationAddress = locationAddress;
        this.imageResName = imageResName;
        this.menuItems = menuItems != null ? menuItems : new ArrayList<>();
        this.isFavorite = false;
        this.isReserved = false;
        this.userRating = 0.0f;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCuisine() {
        return cuisine;
    }

    public void setCuisine(String cuisine) {
        this.cuisine = cuisine;
    }

    public float getRating() {
        return rating;
    }

    public void setRating(float rating) {
        this.rating = rating;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(double distanceKm) {
        this.distanceKm = distanceKm;
    }

    public boolean isOpen() {
        return isOpen;
    }

    public void setOpen(boolean open) {
        isOpen = open;
    }

    public String getOperatingHours() {
        return operatingHours;
    }

    public void setOperatingHours(String operatingHours) {
        this.operatingHours = operatingHours;
    }

    public String getPriceLevel() {
        return priceLevel;
    }

    public void setPriceLevel(String priceLevel) {
        this.priceLevel = priceLevel;
    }

    public String getLocationAddress() {
        return locationAddress;
    }

    public void setLocationAddress(String locationAddress) {
        this.locationAddress = locationAddress;
    }

    public String getImageResName() {
        return imageResName;
    }

    public void setImageResName(String imageResName) {
        this.imageResName = imageResName;
    }

    public List<MenuItem> getMenuItems() {
        return menuItems;
    }

    public void setMenuItems(List<MenuItem> menuItems) {
        this.menuItems = menuItems;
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

    public float getUserRating() {
        return userRating;
    }

    public void setUserRating(float userRating) {
        this.userRating = userRating;
    }

    public String getFormattedDistance() {
        return String.format(Locale.US, "%.1f km", distanceKm);
    }

    public String getFormattedRating() {
        return String.format(Locale.US, "★ %.1f", rating);
    }
}
