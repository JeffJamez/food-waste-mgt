package com.example.tupataka.models;
import java.io.Serializable;


public class FoodItem implements Serializable  {
    private int id;
    private String foodName;
    private String quantity;
    private String location;
    private String donorEmail;
    private String datePosted;
    private String status; // "available", "requested", "collected"

    public FoodItem() {}

    public FoodItem(String foodName, String quantity, String location,
                    String donorEmail, String datePosted) {
        this.foodName = foodName;
        this.quantity = quantity;
        this.location = location;
        this.donorEmail = donorEmail;
        this.datePosted = datePosted;
        this.status = "available";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFoodName() { return foodName; }
    public void setFoodName(String foodName) { this.foodName = foodName; }

    public String getQuantity() { return quantity; }
    public void setQuantity(String quantity) { this.quantity = quantity; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getDonorEmail() { return donorEmail; }
    public void setDonorEmail(String donorEmail) { this.donorEmail = donorEmail; }

    public String getDatePosted() { return datePosted; }
    public void setDatePosted(String datePosted) { this.datePosted = datePosted; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    @Override
    public String toString() {
        return foodName + " (" + quantity + ") - " + location;
    }
}