package database;

import model.*;
import java.util.*;

public final class MemoryRepository implements SportRepository {
    private final Map<Integer, Account> accounts = new LinkedHashMap<>();
    private final Map<Integer, Facility> facilities = new LinkedHashMap<>();
    private final Map<Integer, TimeSlot> slots = new LinkedHashMap<>();
    private final Map<Integer, Booking> bookings = new LinkedHashMap<>();
    private int accountId=1, facilityId=1, slotId=1, bookingId=1;
    public List<Account> accounts(){ return List.copyOf(accounts.values()); }
    public List<Facility> facilities(){ return List.copyOf(facilities.values()); }
    public List<TimeSlot> slots(){ return List.copyOf(slots.values()); }
    public List<Booking> bookings(){ return List.copyOf(bookings.values()); }
    public void saveAccount(Account a){ accounts.put(a.id(),a); }
    public void saveFacility(Facility f){ facilities.put(f.id(),f); }
    public void saveSlot(TimeSlot s){ slots.put(s.id(),s); }
    public void saveBooking(Booking b){ bookings.put(b.id(),b); }
    public int nextAccountId(){ return accountId++; }
    public int nextFacilityId(){ return facilityId++; }
    public int nextSlotId(){ return slotId++; }
    public int nextBookingId(){ return bookingId++; }
}
