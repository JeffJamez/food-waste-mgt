package com.example.tupataka.models;

import java.io.Serializable;



public class Notification implements Serializable {
    private int id;
    private String title;
    private String message;
    private String timestamp;
    private String status; // "read", "unread"
    private String type; // "request", "approved", "completed", "new_food", "reminder"

    public Notification() {}

    public Notification(String title, String message, String timestamp, String status, String type) {
        this.title = title;
        this.message = message;
        this.timestamp = timestamp;
        this.status = status;
        this.type = type;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }


    public boolean isUnread() {
        return "unread".equals(status);
    }


    public String getIcon() {
        switch (type) {
            case "request": return "📋";
            case "approved": return "✅";
            case "completed": return "🎉";
            case "new_food": return "🍽️";
            case "reminder": return "⏰";
            default: return "📢";
        }
    }
}