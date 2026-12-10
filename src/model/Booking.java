package model;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Booking.java
 * Phase 1 - Core Application Setup and Design
 * Museum Ticket Booking System
 *
 * Represents a booking made by a User for a Museum (and optionally a specific
 * Exhibition), for a chosen date, time slot, ticket type and quantity.
 */
public class Booking {

    public enum Status {
        PENDING, CONFIRMED, CANCELLED
    }

    private int bookingId;
    private User user;
    private Museum museum;
    private Exhibition exhibition;   // can be null if booking general museum entry
    private Ticket ticket;           // ticket category/price used for this booking
    private int numberOfTickets;
    private LocalDate visitDate;
    private String timeSlot;         // e.g. "10:00-11:00"
    private double totalAmount;
    private Status status;

    private static int bookingCount = 0;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // ---------- Constructors ----------

    public Booking() {
        this.bookingId = ++bookingCount;
        this.status = Status.PENDING;
    }

    public Booking(User user, Museum museum, Exhibition exhibition, Ticket ticket,
                    int numberOfTickets, String visitDate, String timeSlot) {
        this.bookingId = ++bookingCount;
        setUser(user);
        setMuseum(museum);
        this.exhibition = exhibition; // optional, no strict validation
        setTicket(ticket);
        setNumberOfTickets(numberOfTickets);
        setVisitDate(visitDate);
        setTimeSlot(timeSlot);
        this.totalAmount = calculateTotalAmount();
        this.status = Status.PENDING;
    }

    // ---------- Getters and Setters (with validation) ----------

    public int getBookingId() {
        return bookingId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        if (user == null) {
            throw new IllegalArgumentException("Booking must be linked to a valid user.");
        }
        this.user = user;
    }

    public Museum getMuseum() {
        return museum;
    }

    public void setMuseum(Museum museum) {
        if (museum == null) {
            throw new IllegalArgumentException("Booking must be linked to a valid museum.");
        }
        this.museum = museum;
    }

    public Exhibition getExhibition() {
        return exhibition;
    }

    public void setExhibition(Exhibition exhibition) {
        this.exhibition = exhibition;
    }

    public Ticket getTicket() {
        return ticket;
    }

    public void setTicket(Ticket ticket) {
        if (ticket == null) {
            throw new IllegalArgumentException("Booking must have a valid ticket type.");
        }
        this.ticket = ticket;
    }

    public int getNumberOfTickets() {
        return numberOfTickets;
    }

    public void setNumberOfTickets(int numberOfTickets) {
        if (numberOfTickets <= 0) {
            throw new IllegalArgumentException("Number of tickets must be greater than zero.");
        }
        this.numberOfTickets = numberOfTickets;
    }

    public LocalDate getVisitDate() {
        return visitDate;
    }

    public void setVisitDate(String visitDate) {
        if (visitDate == null || visitDate.trim().isEmpty()) {
            throw new IllegalArgumentException("Visit date cannot be empty.");
        }
        LocalDate parsedDate;
        try {
            parsedDate = LocalDate.parse(visitDate.trim(), DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid visit date format (expected yyyy-MM-dd).");
        }
        if (parsedDate.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Visit date cannot be in the past.");
        }
        this.visitDate = parsedDate;
    }

    public String getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(String timeSlot) {
        if (timeSlot == null || !timeSlot.matches("^([01]\\d|2[0-3]):[0-5]\\d-([01]\\d|2[0-3]):[0-5]\\d$")) {
            throw new IllegalArgumentException("Invalid time slot format (expected HH:mm-HH:mm).");
        }
        this.timeSlot = timeSlot;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public Status getStatus() {
        return status;
    }

    // ---------- Business Logic ----------

    // Calculates total based on ticket price and number of tickets
    public double calculateTotalAmount() {
        return ticket.getPrice() * numberOfTickets;
    }

    public void confirmBooking() {
        this.status = Status.CONFIRMED;
    }

    public void cancelBooking() {
        this.status = Status.CANCELLED;
    }

    // ---------- Display ----------

    public void displayBookingConfirmation() {
        System.out.println("---- Booking Confirmation ----");
        System.out.println("Booking ID    : " + bookingId);
        System.out.println("Visitor       : " + user.getName());
        System.out.println("Museum        : " + museum.getName());
        System.out.println("Exhibition    : " + (exhibition != null ? exhibition.getName() : "General Entry"));
        System.out.println("Ticket Type   : " + ticket.getCategory());
        System.out.println("No. of Tickets: " + numberOfTickets);
        System.out.println("Visit Date    : " + visitDate);
        System.out.println("Time Slot     : " + timeSlot);
        System.out.println("Total Amount  : Rs. " + totalAmount);
        System.out.println("Status        : " + status);
    }

    @Override
    public String toString() {
        return "Booking{" +
                "bookingId=" + bookingId +
                ", user=" + user.getName() +
                ", museum=" + museum.getName() +
                ", numberOfTickets=" + numberOfTickets +
                ", visitDate=" + visitDate +
                ", totalAmount=" + totalAmount +
                ", status=" + status +
                '}';
    }
}