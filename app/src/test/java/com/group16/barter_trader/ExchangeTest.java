package com.group16.barter_trader;

import junit.framework.TestCase;

import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class ExchangeTest extends TestCase {
    // Good variables
    private String detail = "Sample detail";
    private String availabilityDate = "2024-01-01";
    private FirebaseLatLng location = new FirebaseLatLng(0, 0);
    private float approxValue = 100.0f;
    private String id = "123";
    private String userId = "user123";
    private String goodCategory = "boat";
    private List<String> exchangePreferences = Arrays.asList("boat", "sports");
    private String status = "AVAILABLE";


    @Test
    public void testDefaultConstructor() {
        Exchange exchange = new Exchange();
        assertNotNull(exchange);
        assertNull(exchange.getProviderId());
        assertNull(exchange.getReceiverId());
        assertNull(exchange.getProviderGood());
        assertNull(exchange.getReceiverGood());
        assertNull(exchange.getDateOfExchange());
        assertNull(exchange.getStatus());
        assertNull(exchange.getProviderGoodId());
        assertNull(exchange.getReceiverGoodId());
        assertNull(exchange.getId());
    }

    @Test
    public void testParameterizedConstructor() {
        String providerId = "123";
        Good providerGood = new Good(detail, availabilityDate, location, approxValue, id, userId, goodCategory, exchangePreferences,status);
        Good receiverGood = new Good(detail, availabilityDate, location, approxValue, id, userId, goodCategory, exchangePreferences,status);
        String providerGoodId = "p1";
        String receiverGoodId = "r1";
        String id = "exchange1";
        String receiverID = "receiverID";

        Exchange exchange = new Exchange(providerId, providerGood, receiverGood, providerGoodId, receiverGoodId, id, receiverID);

        assertEquals(providerId, exchange.getProviderId());
        assertEquals(receiverGood, exchange.getReceiverGood());
        assertEquals(providerGood, exchange.getProviderGood());
        assertNotNull(exchange.getDateOfExchange());
        assertEquals(id, exchange.getId());
        assertEquals(providerGoodId, exchange.getProviderGoodId());
        assertEquals(receiverGoodId, exchange.getReceiverGoodId());
        assertEquals("Offered", exchange.getStatus());
    }

    @Test
    public void testGetProviderId() {
        Exchange exchange = new Exchange();
        assertNull(exchange.getProviderId());

        exchange.setProviderId("123");
        assertEquals("123", exchange.getProviderId());
    }

    @Test
    public void testSetAndGetReceiverId() {
        Exchange exchange = new Exchange();
        assertNull(exchange.getReceiverId());

        exchange.setReceiverId("456");
        assertEquals("456", exchange.getReceiverId());
    }

    @Test
    public void testSetAndGetProviderGoodId() {
        Exchange exchange = new Exchange();
        assertNull(exchange.getProviderGoodId());

        exchange.setProviderGoodId("p1");
        assertEquals("p1", exchange.getProviderGoodId());
    }

    @Test
    public void testSetAndGetReceiverGoodId() {
        Exchange exchange = new Exchange();
        assertNull(exchange.getReceiverGoodId());

        exchange.setReceiverGoodId("r1");
        assertEquals("r1", exchange.getReceiverGoodId());
    }

    @Test
    public void testSetAndGetProviderGood() {
        Exchange exchange = new Exchange();
        assertNull(exchange.getProviderGood());

        Good providerGood = new Good(detail, availabilityDate, location, approxValue, id, userId, goodCategory, exchangePreferences,status);
        exchange.setProviderGood(providerGood);
        assertEquals(providerGood, exchange.getProviderGood());
    }

    @Test
    public void testSetAndGetReceiverGood() {
        Exchange exchange = new Exchange();
        assertNull(exchange.getReceiverGood());

        Good receiverGood = new Good(detail, availabilityDate, location, approxValue, id, userId, goodCategory, exchangePreferences,status);
        exchange.setReceiverGood(receiverGood);
        assertEquals(receiverGood, exchange.getReceiverGood());
    }

    @Test
    public void testSetAndGetDateOfExchange() {
        Exchange exchange = new Exchange();
        assertNull(exchange.getDateOfExchange());

        Date date = new Date();
        exchange.setDateOfExchange(date);
        assertEquals(date, exchange.getDateOfExchange());
    }

    @Test
    public void testSetAndGetStatus() {
        Exchange exchange = new Exchange();
        assertNull(exchange.getStatus());

        exchange.setStatus("Accepted");
        assertEquals("Accepted", exchange.getStatus());
    }

    @Test
    public void testSetAndGetId() {
        Exchange exchange = new Exchange();
        assertNull(exchange.getId());

        exchange.setId("exchange1");
        assertEquals("exchange1", exchange.getId());
    }
}