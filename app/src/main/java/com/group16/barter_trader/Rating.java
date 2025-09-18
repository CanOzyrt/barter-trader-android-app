package com.group16.barter_trader;

public class Rating {
    private final String providerUserId;
    private final float rating;

    public Rating() {
        this.providerUserId = null;
        this.rating = 0.0f;
    }

    public Rating(String providerUserId, float rating) {
        this.providerUserId = providerUserId;
        this.rating = rating;
    }

    public String getProviderUserId() {
        return providerUserId;
    }

    public float getRating() {
        return rating;
    }
}