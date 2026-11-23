package com.example.test;

import com.example.test.domain.Restaurant;

public class Review implements Describable {
    private Restaurant restaurant;
    private String content;
    private final double rating;

    @Override
    public String describe() {
        String storeName = restaurant.getStoreName();
        return storeName + " / " + this.content;
    }

    public Review(Restaurant restaurant, String content, double rating) {
        this.restaurant = restaurant;
        this.content = content;
        this.rating = rating;
    }

    public Restaurant getRestaurant() {
        return this.restaurant;
    }

    public String getContent() {
        return this.content;
    }

    public double getRating() {
        return this.rating;
    }
}