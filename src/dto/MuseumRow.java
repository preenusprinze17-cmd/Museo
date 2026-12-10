package dto;

/** One row of the museums table. */
public class MuseumRow {
    public int id;
    public String name, description, location, openingHours, contact, imageUrl;
    public boolean active = true;
}
