package com.group16.barter_trader;

import java.util.Date;

public class Exchange {

    private String providerId;
    private String receiverId;
    private Good providerGood;
    private Good receiverGood;
    private Date dateOfExchange;
    private String status;
    private String providerGoodId;
    private String receiverGoodId;
    private String id;
    private float ratingGivenByReceiver;

    public Exchange() {
    }
    public Exchange(String providerId, Good providerGood, Good receiverGood, String providerGoodId, String receiverGoodId, String id, String receiverId) {
        this.providerId = providerId;
        this.providerGood = providerGood;
        this.receiverGood = receiverGood;
        this.receiverId = receiverId;
        this.dateOfExchange = new Date();
        this.id = id;
        this.providerGoodId = providerGoodId;
        this.receiverGoodId = receiverGoodId;
        this.status = "Offered";
    }

    public String getProviderId() {
        return providerId;
    }

    public void setProviderId(String providerId) {
        this.providerId = providerId;
    }

    public String getReceiverId() {
        return receiverId;
    }

    public String getId(){
        return id;
    }

    public void setId(String id){
        this.id = id;
    }
    public void setReceiverId(String receiverId) {
        this.receiverId = receiverId;
    }

    public void setProviderGoodId(String providerGoodId) {
        this.providerGoodId = providerGoodId;
    }

    public void setReceiverGoodId(String receiverGoodId) {
        this.receiverGoodId = receiverGoodId;
    }

    public String getProviderGoodId() {
        return providerGoodId;
    }

    public String getReceiverGoodId() {
        return receiverGoodId;
    }

    public Good getProviderGood() {
        return providerGood;
    }

    public void setProviderGood(Good providerGood) {
        this.providerGood = providerGood;
    }

    public Good getReceiverGood() {
        return receiverGood;
    }

    public void setReceiverGood(Good receiverGood) {
        this.receiverGood = receiverGood;
    }

    public Date getDateOfExchange() {
        return dateOfExchange;
    }

    public void setDateOfExchange(Date dateOfExchange) {
        this.dateOfExchange = dateOfExchange;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }


    public boolean isDone(){
        return status.equals("Done");
    }

    public float getRatingGivenByReceiver() {
        return ratingGivenByReceiver;
    }

    public void setRatingGivenByReceiver(float ratingGivenByReceiver) {
        this.ratingGivenByReceiver = ratingGivenByReceiver;
    }


}