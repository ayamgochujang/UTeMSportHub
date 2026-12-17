package model;

public record Account(int id, String login, String name, String passwordHash, Role role, boolean active) {
    public enum Role { STUDENT, ADMIN }
    @Override public String toString() { return name + " (" + login + ")"; }
}
