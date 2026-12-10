package model;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Exhibition.java
 * Phase 1
 * Museum Ticket Booking System
 */

public class Exhibition {

    private int exhibitionId;
    private String name;
    private String description;
    private Museum museum;        // the museum this exhibition belongs to
    private LocalDate startDate;
    private LocalDate endDate;

    private static int exhibitionCount = 0;
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    // ---------- Constructors ----------

    public Exhibition() {
        this.exhibitionId = ++exhibitionCount;
    }

    public Exhibition(String name, String description, Museum museum,
                       String startDate, String endDate) {
        this.exhibitionId = ++exhibitionCount;
        setName(name);
        setDescription(description);
        setMuseum(museum);
        setStartDate(startDate);
        setEndDate(endDate);
        validateDateRange();
    }

    // ---------- Getters and Setters (with validation) ----------

    public int getExhibitionId() {
        return exhibitionId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Exhibition name cannot be empty.");
        }
        this.name = name.trim();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = (description == null) ? "" : description.trim();
    }

    public Museum getMuseum() {
        return museum;
    }

    public void setMuseum(Museum museum) {
        if (museum == null) {
            throw new IllegalArgumentException("Exhibition must belong to a valid museum.");
        }
        this.museum = museum;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = parseDate(startDate, "start date");
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = parseDate(endDate, "end date");
    }

    // ---------- Validation Helpers ----------

    private LocalDate parseDate(String dateStr, String fieldLabel) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldLabel + " cannot be empty.");
        }
        try {
            return LocalDate.parse(dateStr.trim(), DATE_FORMAT);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid " + fieldLabel + " format (expected yyyy-MM-dd).");
        }
    }

    private void validateDateRange() {
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date.");
        }
    }

    // Checks whether a given date falls within this exhibition's active period
    public boolean isActiveOn(LocalDate date) {
        return (date.isEqual(startDate) || date.isAfter(startDate))
                && (date.isEqual(endDate) || date.isBefore(endDate));
    }

    // ---------- Display ----------

    public void displayExhibitionInfo() {
        System.out.println("Exhibition ID : " + exhibitionId);
        System.out.println("Name          : " + name);
        System.out.println("Museum        : " + (museum != null ? museum.getName() : "N/A"));
        System.out.println("Duration      : " + startDate + " to " + endDate);
    }

    @Override
    public String toString() {
        return "Exhibition{" +
                "exhibitionId=" + exhibitionId +
                ", name='" + name + '\'' +
                ", museum=" + (museum != null ? museum.getName() : "N/A") +
                ", startDate=" + startDate +
                ", endDate=" + endDate +
                '}';
    }
}