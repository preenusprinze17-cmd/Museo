package model;
/**
 * Museum.java
 * Phase 1 - Core Application Setup and Design
 * Museum Ticket Booking System
 */

public class Museum {

    private int museumId;
    private String name;
    private String location;
    private String description;
    private String openingTime;   // e.g. "09:00"
    private String closingTime;   // e.g. "18:00"

    private static int museumCount = 0;

    // ---------- Constructors ----------

    public Museum() {
        this.museumId = ++museumCount;
    }

    public Museum(String name, String location, String description,
                  String openingTime, String closingTime) {
        this.museumId = ++museumCount;
        setName(name);
        setLocation(location);
        setDescription(description);
        setOpeningTime(openingTime);
        setClosingTime(closingTime);
    }

    // ---------- Getters and Setters (with validation) ----------

    public int getMuseumId() {
        return museumId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Museum name cannot be empty.");
        }
        this.name = name.trim();
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        if (location == null || location.trim().isEmpty()) {
            throw new IllegalArgumentException("Location cannot be empty.");
        }
        this.location = location.trim();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = (description == null) ? "" : description.trim();
    }

    public String getOpeningTime() {
        return openingTime;
    }

    public void setOpeningTime(String openingTime) {
        if (!isValidTime(openingTime)) {
            throw new IllegalArgumentException("Invalid opening time format (expected HH:mm).");
        }
        this.openingTime = openingTime;
    }

    public String getClosingTime() {
        return closingTime;
    }

    public void setClosingTime(String closingTime) {
        if (!isValidTime(closingTime)) {
            throw new IllegalArgumentException("Invalid closing time format (expected HH:mm).");
        }
        this.closingTime = closingTime;
    }

    // ---------- Validation Helper ----------

    private boolean isValidTime(String time) {
        return time != null && time.matches("^([01]\\d|2[0-3]):([0-5]\\d)$");
    }

    // ---------- Display ----------

    public void displayMuseumInfo() {
        System.out.println("Museum ID   : " + museumId);
        System.out.println("Name        : " + name);
        System.out.println("Location    : " + location);
        System.out.println("Timings     : " + openingTime + " - " + closingTime);
    }

    @Override
    public String toString() {
        return "Museum{" +
                "museumId=" + museumId +
                ", name='" + name + '\'' +
                ", location='" + location + '\'' +
                '}';
    }
}