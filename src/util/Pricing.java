package util;

import java.math.BigDecimal;
import java.math.RoundingMode;

import model.Ticket;

/**
 * Ticket categories and prices, like most museum websites:
 * the admin sets the ADULT price, the other categories are a percentage of it.
 * (Uses the Ticket.Category list from your existing Ticket class.)
 */
public class Pricing {

    public static final Ticket.Category[] CATEGORIES = {
        Ticket.Category.ADULT, Ticket.Category.CHILD,
        Ticket.Category.STUDENT, Ticket.Category.SENIOR
    };

    public static int percent(Ticket.Category c) {
        switch (c) {
            case CHILD:   return 50;
            case STUDENT: return 75;
            case SENIOR:  return 75;
            default:      return 100;   // ADULT
        }
    }

    public static String label(Ticket.Category c) {
        switch (c) {
            case CHILD:   return "Child (under 12)";
            case STUDENT: return "Student (with ID)";
            case SENIOR:  return "Senior (60+)";
            default:      return "Adult";
        }
    }

    public static BigDecimal price(Ticket.Category c, BigDecimal adultPrice) {
        return adultPrice.multiply(BigDecimal.valueOf(percent(c)))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public static BigDecimal total(BigDecimal adultPrice, int adult, int child, int senior, int student) {
        return price(Ticket.Category.ADULT, adultPrice).multiply(BigDecimal.valueOf(adult))
                .add(price(Ticket.Category.CHILD, adultPrice).multiply(BigDecimal.valueOf(child)))
                .add(price(Ticket.Category.SENIOR, adultPrice).multiply(BigDecimal.valueOf(senior)))
                .add(price(Ticket.Category.STUDENT, adultPrice).multiply(BigDecimal.valueOf(student)));
    }
}
