package dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** One booking joined with its user, show and museum. */
public class BookingRow {
    public int id, userId, showId;
    public int adultQty, childQty, seniorQty, studentQty, totalQty;
    public String customerName, customerEmail, museumName, showName;
    public String bookingStatus, paymentStatus, paymentMethod, createdAt;
    public LocalDate showDate;
    public LocalTime startTime, endTime;
    public BigDecimal totalAmount;

    public String dateText() {
        return showDate == null ? "" : showDate.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy"));
    }

    public String timeText() {
        return startTime + " - " + endTime;
    }
}
