package com.example.sachincem;

import java.io.Serializable;

public class Event implements Serializable {
    public String eventId, name, date, time, venue, description, imageUrl, amount, endDateTime;

    // Default constructor required for Firebase
    public Event() {}

    // Constructor with 6 parameters (without imageUrl, amount, and endDateTime)
    public Event(String eventId, String name, String date, String time, String venue, String description) {
        this.eventId = eventId;
        this.name = name;
        this.date = date;
        this.time = time;
        this.venue = venue;
        this.description = description;
    }

    // Constructor with 7 parameters (including imageUrl)
    public Event(String eventId, String name, String date, String time, String venue, String description, String imageUrl) {
        this.eventId = eventId;
        this.name = name;
        this.date = date;
        this.time = time;
        this.venue = venue;
        this.description = description;
        this.imageUrl = imageUrl;
    }

    // Constructor with 8 parameters (including amount, but not endDateTime)
    public Event(String eventId, String name, String date, String time, String venue, String description, String imageUrl, String amount) {
        this.eventId = eventId;
        this.name = name;
        this.date = date;
        this.time = time;
        this.venue = venue;
        this.description = description;
        this.imageUrl = imageUrl;
        this.amount = amount;
    }

    // Constructor with 9 parameters (including endDateTime)
    public Event(String eventId, String name, String date, String time, String venue, String description, String imageUrl, String amount, String endDateTime) {
        this.eventId = eventId;
        this.name = name;
        this.date = date;
        this.time = time;
        this.venue = venue;
        this.description = description;
        this.imageUrl = imageUrl;
        this.amount = amount;
        this.endDateTime = endDateTime;
    }
}