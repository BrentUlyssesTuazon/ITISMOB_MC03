package com.group2.mc02;

public class MenuItem {

    private int id;
    private String name;
    private String description;
    private int price;
    private boolean isTried;

    public MenuItem(int id, String name, String description, int price, boolean isTried) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.price = price;
        this.isTried = isTried;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public int getPrice() {
        return price;
    }

    public boolean isTried() {
        return isTried;
    }

    public void setTried(boolean tried) {
        isTried = tried;
    }
}
