package com.example.sachincem;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class StudentRegistration {
    private String key;
    private String userId;
    private String eventId;
    private String eventName;
    private String studentName;
    private String email;
    private String phone;
    private String branch;
    private String studentClass;
    private String paymentMode;
    private String imageUrl;
    private String timestamp;
    private String activationStatus;
    private String eventEndTime;

    public StudentRegistration() {
    }

    public StudentRegistration(String eventId, String eventName, String studentName, String email, String phone, String branch, String studentClass, String paymentMode, String imageUrl, String timestamp, String activationStatus, String eventEndTime) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.studentName = studentName;
        this.email = email;
        this.phone = phone;
        this.branch = branch;
        this.studentClass = studentClass;
        this.paymentMode = paymentMode;
        this.imageUrl = imageUrl;
        this.timestamp = timestamp;
        this.activationStatus = activationStatus != null ? activationStatus : "Pending";
        this.eventEndTime = eventEndTime;
    }

    // Fetch event details from Firebase
    public void fetchEventDetails(ValueEventListener listener) {
        DatabaseReference eventRef = FirebaseDatabase.getInstance().getReference("events").child(eventId);
        eventRef.addListenerForSingleValueEvent(listener);
    }

    // Getters and Setters
    public String getKey() { return key; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public void setKey(String key) { this.key = key; }
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    public String getEventName() { return eventName; }
    public void setEventName(String eventName) { this.eventName = eventName; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }
    public String getStudentClass() { return studentClass; }
    public void setStudentClass(String studentClass) { this.studentClass = studentClass; }
    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
    public String getActivationStatus() { return activationStatus; }
    public void setActivationStatus(String activationStatus) { this.activationStatus = activationStatus; }
    public String getEventEndTime() { return eventEndTime; }
    public void setEventEndTime(String eventEndTime) { this.eventEndTime = eventEndTime; }
}