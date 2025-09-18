package com.group16.barter_trader;

import junit.framework.TestCase;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class GoodTest extends TestCase {
    private Good good;

    private String detail = "Sample detail";
    private String availabilityDate = "2024-01-01";
    private FirebaseLatLng location = new FirebaseLatLng(0, 0);
    private float approxValue = 100.0f;
    private String id = "123";
    private String userId = "user123";
    private String goodCategory = "boat";
    private List<String> exchangePreferences = Arrays.asList("boat", "sports");
    private String status = "AVAILABLE";

    @Before
    public void setUp() {
        good = new Good();
    }

    @Test
    public void testDefaultConstructor() {
        assertNotNull(good);
    }

    @Test
    public void testParameterizedConstructor() {
        good = new Good(detail, availabilityDate, location, approxValue, id, userId, goodCategory, exchangePreferences,status);

        assertEquals(detail, good.getDetail());
        assertEquals(availabilityDate, good.getAvailabilityDate());
        assertEquals(location, good.getLocation());
        assertEquals(approxValue, good.getApproxValue(), 0.01);
        assertEquals(id, good.getId());
        assertEquals(userId, good.getUserId());
        assertEquals(goodCategory, good.getGoodCategory());
        assertEquals(exchangePreferences, good.getExchangePreferences());
        assertEquals(status, good.getStatus());
    }

    public void testGetDetail() {
        good = new Good(detail, availabilityDate, location, approxValue, id, userId, goodCategory, exchangePreferences,status);
        assertEquals(detail, good.getDetail());
    }

    public void testSetDetail() {
        good = new Good(detail, availabilityDate, location, approxValue, id, userId, goodCategory, exchangePreferences,status);
        good.setDetail("Updated detail");
        assertEquals("Updated detail", good.getDetail());
    }

    public void testGetAvailabilityDate() {
        good = new Good(detail, availabilityDate, location, approxValue, id, userId, goodCategory, exchangePreferences,status);
        assertEquals(availabilityDate, good.getAvailabilityDate());
    }

    public void testSetAvailabilityDate() {
        good = new Good(detail, availabilityDate, location, approxValue, id, userId, goodCategory, exchangePreferences,status);
        good.setAvailabilityDate("2023-02-01");
        assertEquals("2023-02-01", good.getAvailabilityDate());
    }

    public void testGetLocation() {
        good = new Good(detail, availabilityDate, location, approxValue, id, userId, goodCategory, exchangePreferences,status);
        assertEquals(location, good.getLocation());
    }

    public void testSetLocation() {
        good = new Good(detail, availabilityDate, location, approxValue, id, userId, goodCategory, exchangePreferences,status);
        FirebaseLatLng newLocation = new FirebaseLatLng(1, 1);
        good.setLocation(newLocation);
        assertEquals(newLocation, good.getLocation());
    }

    public void testGetApproxValue() {
        good = new Good(detail, availabilityDate, location, approxValue, id, userId, goodCategory, exchangePreferences,status);
        assertEquals(approxValue, good.getApproxValue());
    }

    public void testSetApproxValue() {
        good = new Good(detail, availabilityDate, location, approxValue, id, userId, goodCategory, exchangePreferences,status);
        good.setApproxValue(200.0f);
        assertEquals(200.0f, good.getApproxValue(), 0.01);
    }

    public void testGetUserId() {
        good = new Good(detail, availabilityDate, location, approxValue, id, userId, goodCategory, exchangePreferences,status);
        assertEquals(userId, good.getUserId());
    }

    public void testSetUserId() {
        good = new Good(detail, availabilityDate, location, approxValue, id, userId, goodCategory, exchangePreferences,status);
        good.setUserId("user456");
        assertEquals("user456", good.getUserId());
    }

    public void testGetId() {
        good = new Good(detail, availabilityDate, location, approxValue, id, userId, goodCategory, exchangePreferences,status);
        assertEquals(id, good.getId());
    }

    public void testSetId() {
        good = new Good(detail, availabilityDate, location, approxValue, id, userId, goodCategory, exchangePreferences,status);
        good.setId("456");
        assertEquals("456", good.getId());
    }

    public void testGetGoodCategory() {
        good = new Good(detail, availabilityDate, location, approxValue, id, userId, goodCategory, exchangePreferences,status);
        assertEquals(goodCategory, good.getGoodCategory());
    }

    public void testSetGoodCategory() {
        good = new Good(detail, availabilityDate, location, approxValue, id, userId, goodCategory, exchangePreferences,status);
        good.setGoodCategory("Furniture");
        assertEquals("Furniture", good.getGoodCategory());
    }

    public void testGetExchangePreferences() {
        good = new Good(detail, availabilityDate, location, approxValue, id, userId, goodCategory, exchangePreferences,status);
        assertEquals(exchangePreferences, good.getExchangePreferences());
    }

    public void testSetExchangePreferences() {
        good = new Good(detail, availabilityDate, location, approxValue, id, userId, goodCategory, exchangePreferences,status);
        List<String> newExchangePreferences = Arrays.asList("NewPreference1", "NewPreference2");
        good.setExchangePreferences(newExchangePreferences);
        assertEquals(newExchangePreferences, good.getExchangePreferences());
    }
}