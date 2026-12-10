package model;
/**
 * Ticket.java
 * Phase 1 - Core Application Setup and Design
 * Museum Ticket Booking System
 *
 * Represents a ticket category (e.g., Adult, Child, Senior) with its price.
 * A Booking will reference one or more Tickets to calculate the total amount.
 */
public class Ticket {

    public enum Category {
        ADULT, CHILD, SENIOR, STUDENT
    }

    private int ticketId;
    private Category category;
    private double price;

    private static int ticketCount = 0;

    // ---------- Constructors ----------

    public Ticket() {
        this.ticketId = ++ticketCount;
    }

    public Ticket(Category category, double price) {
        this.ticketId = ++ticketCount;
        setCategory(category);
        setPrice(price);
    }

    // ---------- Getters and Setters (with validation) ----------

    public int getTicketId() {
        return ticketId;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        if (category == null) {
            throw new IllegalArgumentException("Ticket category cannot be null.");
        }
        this.category = category;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        if (price < 0) {
            throw new IllegalArgumentException("Ticket price cannot be negative.");
        }
        this.price = price;
    }

    // ---------- Display ----------

    public void displayTicketInfo() {
        System.out.println("Ticket ID : " + ticketId);
        System.out.println("Category  : " + category);
        System.out.println("Price     : Rs. " + price);
    }

    @Override
    public String toString() {
        return "Ticket{" +
                "ticketId=" + ticketId +
                ", category=" + category +
                ", price=" + price +
                '}';
    }
}