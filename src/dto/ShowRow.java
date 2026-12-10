package dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import model.Ticket;
import util.Pricing;

/** One row of the shows table (joined with its museum name). */
public class ShowRow {
    public int id, museumId, capacity, booked;
    public String museumName, name, description, status, imageUrl;
    public boolean museumActive = true;
    public LocalDate showDate;
    public LocalTime startTime, endTime;
    public BigDecimal priceAdult;

    public int available() {
        return capacity - booked;
    }

    /** True only if tickets can still be bought for this show. */
    public boolean bookable() {
        return "ACTIVE".equals(status) && museumActive && available() > 0
                && showDate != null && !showDate.isBefore(LocalDate.now());
    }

    public BigDecimal price(Ticket.Category c) {
        return Pricing.price(c, priceAdult);
    }

    public String dateText() {
        return showDate == null ? "" : showDate.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy"));
    }

    public String timeText() {
        return startTime + " - " + endTime;
    }
}
