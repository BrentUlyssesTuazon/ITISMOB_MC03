package com.group2.mc02;

import java.util.Locale;

public class MenuItem {
    private int id;
    private String name;
    private String description;
    private double price;
    private boolean isTried;

    public MenuItem(int id, String name, String description, double price, boolean isTried) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.isTried = isTried;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public boolean isTried() {
        return isTried;
    }

    public void setTried(boolean tried) {
        isTried = tried;
    }

    public String getFormattedPrice() {
        return String.format(Locale.US, "₱%.2f", price);
    }
}
