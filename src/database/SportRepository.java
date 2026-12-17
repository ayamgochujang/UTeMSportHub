package database;

import model.*;
import java.util.List;

public interface SportRepository {
    List<Account> accounts();
    List<Facility> facilities();
    List<TimeSlot> slots();
    List<Booking> bookings();
    void saveAccount(Account account);
    void saveFacility(Facility facility);
    void saveSlot(TimeSlot slot);
    void saveBooking(Booking booking);
    int nextAccountId();
    int nextFacilityId();
    int nextSlotId();
    int nextBookingId();
}
