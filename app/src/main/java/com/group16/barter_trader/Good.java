package com.group16.barter_trader;

import java.io.Serializable;
import java.util.List;

/**
 * Represents a good or item in the barter trading system.
 */
public class Good implements Serializable {


    private String detail;
    private String availabilityDate;
    private FirebaseLatLng location;
    private float approxValue;
    private String userId;
    private String id;
    private String goodCategory;
    private List<String> exchangePreferences;

    private String goodStatus;






    /**
     * Default constructor.
     */
    public Good() {
    }

    /**
     * Constructs a new Good with the given details.
     *
     * @param detail the detail of the good
     * @param availabilityDate the availability date of the good
     * @param location the location of the good
     * @param approxValue the approximate value of the good
     * @param id the id of the good
     * @param userId the user id of the owner of the good
     */
    public Good(String detail, String availabilityDate, FirebaseLatLng location, float approxValue, String id, String userId, String goodCategory, List<String> exchangePreferences, String goodStatus) {
        this.detail = detail;
        this.availabilityDate = availabilityDate;
        this.location = location;
        this.approxValue = approxValue;
        this.id = id;
        this.userId = userId;
        this.goodCategory = goodCategory;
        this.exchangePreferences = exchangePreferences;
        this.goodStatus = goodStatus;
    }

    public String getDetail() {
        return detail;
    }

    public void setDetail(String detail) {
        this.detail = detail;
    }

    public String getAvailabilityDate() {
        return availabilityDate;
    }

    public void setAvailabilityDate(String availabilityDate) {
        this.availabilityDate = availabilityDate;
    }

    public FirebaseLatLng getLocation() {
        return location;
    }
    public void setLocation(FirebaseLatLng location) {
        this.location = location;
    }

    public float getApproxValue() {
        return approxValue;
    }

    public void setApproxValue(float approxValue) {
        this.approxValue = approxValue;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public void setGoodCategory(String goodCategory) { this.goodCategory = goodCategory; }

    public String getGoodCategory() { return goodCategory; }

    public List<String> getExchangePreferences() { return exchangePreferences; }

    public void setExchangePreferences(List<String> exchangePreferences) { this.exchangePreferences = exchangePreferences; }

    public String getStatus() {return goodStatus; }

    public void setStatus(String status) { this.goodStatus = status; }

    public boolean isAvailable(){
        return goodStatus.equals("AVAILABLE");
    }

}