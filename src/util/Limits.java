package util;

/**
 * Limits.java - the ONE place that sets how many tickets a show can have.
 * Change the numbers here, then compile, copy and restart Tomcat.
 */
public class Limits {

    public static final int MIN_CAPACITY = 1;        // smallest capacity an admin can enter
    public static final int MAX_CAPACITY = 500;      // largest capacity an admin can enter
    public static final int DEFAULT_CAPACITY = 50;   // value pre-filled in the Add Show form
}
