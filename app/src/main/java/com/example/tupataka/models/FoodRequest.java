package com.example.tupataka.models;

import java.io.Serializable;


public class FoodRequest implements Serializable {
    private int id;
    private int foodItemId;
    private String receiverEmail;
    private String donorEmail;
    private String requestDate;
    private String status; // "pending", "approved", "rejected", "completed"
    private String message;


    public FoodRequest() {}


    public FoodRequest(int foodItemId, String receiverEmail, String donorEmail,
                       String requestDate, String status) {
        this.foodItemId = foodItemId;
        this.receiverEmail = receiverEmail;
        this.donorEmail = donorEmail;
        this.requestDate = requestDate;
        this.status = status;
    }


    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getFoodItemId() { return foodItemId; }
    public void setFoodItemId(int foodItemId) { this.foodItemId = foodItemId; }

    public String getReceiverEmail() { return receiverEmail; }
    public void setReceiverEmail(String receiverEmail) { this.receiverEmail = receiverEmail; }

    public String getDonorEmail() { return donorEmail; }
    public void setDonorEmail(String donorEmail) { this.donorEmail = donorEmail; }

    public String getRequestDate() { return requestDate; }
    public void setRequestDate(String requestDate) { this.requestDate = requestDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
}