package com.eventreg.model;

/**
 * Class representing an Event.
 * Follows encapsulation with private members and public getters/setters.
 */
public class Event {
    private int id;
    private String name;
    private String description;
    private String date; // Store as ISO String (e.g. YYYY-MM-DD) or any text representation
    private int capacity;
    private double fee;

    public Event(int id, String name, String description, String date, int capacity, double fee) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.date = date;
        this.capacity = capacity;
        this.fee = fee;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public double getFee() {
        return fee;
    }

    public void setFee(double fee) {
        this.fee = fee;
    }
}
