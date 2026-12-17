package model;

public record Facility(int id, String name, String location, boolean active) {
    @Override public String toString() { return name + " - " + location; }
}
