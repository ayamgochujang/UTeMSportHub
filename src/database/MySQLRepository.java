package database;

import model.Account;
import model.Booking;
import model.Facility;
import model.TimeSlot;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * JDBC implementation for one running desktop application.
 * Reads are cached for the controller; successful writes are persisted first.
 */
public final class MySQLRepository implements SportRepository, AutoCloseable {

    private final Connection connection;
    private final Map<Integer, Account> accounts = new LinkedHashMap<>();
    private final Map<Integer, Facility> facilities = new LinkedHashMap<>();
    private final Map<Integer, TimeSlot> slots = new LinkedHashMap<>();
    private final Map<Integer, Booking> bookings = new LinkedHashMap<>();

    public MySQLRepository() throws SQLException {
        connection = DBConnection.getConnection();
        try {
            load();
        } catch (SQLException | RuntimeException e) {
            try { connection.close(); } catch (SQLException closeError) {
                e.addSuppressed(closeError);
            }
            throw e;
        }
    }

    private void load() throws SQLException {
        accounts.clear();
        facilities.clear();
        slots.clear();
        bookings.clear();

        try (Statement st = connection.createStatement()) {
            try (ResultSet rs = st.executeQuery(
                "SELECT admin_id, username, name, password_hash, is_active FROM ADMIN ORDER BY admin_id")) {
                while (rs.next()) {
                    Account a = new Account(rs.getInt("admin_id"),
                        rs.getString("username"), rs.getString("name"),
                        rs.getString("password_hash"), Account.Role.ADMIN,
                        rs.getBoolean("is_active"));
                    putAccount(a);
                }
            }
            try (ResultSet rs = st.executeQuery(
                "SELECT student_id, matric_no, name, password_hash, is_active FROM STUDENT ORDER BY student_id")) {
                while (rs.next()) {
                    Account a = new Account(rs.getInt("student_id"),
                        rs.getString("matric_no"), rs.getString("name"),
                        rs.getString("password_hash"), Account.Role.STUDENT,
                        rs.getBoolean("is_active"));
                    putAccount(a);
                }
            }
            try (ResultSet rs = st.executeQuery(
                "SELECT facility_id, facility_name, location, is_active FROM FACILITY ORDER BY facility_id")) {
                while (rs.next()) {
                    Facility f = new Facility(rs.getInt("facility_id"),
                        rs.getString("facility_name"), rs.getString("location"),
                        rs.getBoolean("is_active"));
                    facilities.put(f.id(), f);
                }
            }
            try (ResultSet rs = st.executeQuery(
                "SELECT slot_id, facility_id, slot_date, start_time, end_time, is_active FROM TIME_SLOT ORDER BY slot_id")) {
                while (rs.next()) {
                    TimeSlot s = new TimeSlot(rs.getInt("slot_id"),
                        rs.getInt("facility_id"), rs.getObject("slot_date", LocalDate.class),
                        rs.getObject("start_time", LocalTime.class),
                        rs.getObject("end_time", LocalTime.class),
                        rs.getBoolean("is_active"));
                    slots.put(s.id(), s);
                }
            }
            try (ResultSet rs = st.executeQuery(
                "SELECT booking_id, student_id, slot_id, booked_at, status FROM BOOKING ORDER BY booking_id")) {
                while (rs.next()) {
                    Booking b = new Booking(rs.getInt("booking_id"),
                        rs.getInt("student_id"), rs.getInt("slot_id"),
                        rs.getObject("booked_at", LocalDateTime.class),
                        Booking.Status.valueOf(rs.getString("status")));
                    bookings.put(b.id(), b);
                }
            }
        }
    }

    private void putAccount(Account a) {
        if (accounts.putIfAbsent(a.id(), a) != null) {
            throw new IllegalStateException(
                "Duplicate numeric account ID between ADMIN and STUDENT.");
        }
    }

    /**
     * Run the existing seedDemo once, as a transaction, for an empty database.
     * If seeding fails, roll back all inserts rather than leaving partial data.
     */
	
	public void initialize(Runnable seedDemo) throws SQLException {
        if (!accounts.isEmpty()) return;
        if (!facilities.isEmpty() || !slots.isEmpty() || !bookings.isEmpty()) {
            throw new IllegalStateException(
                "Database contains facilities or bookings but no accounts. Check existing data before seeding.");
        }
        connection.setAutoCommit(false);
        try {
            seedDemo.run();
            connection.commit();
        } catch (SQLException | RuntimeException e) {
            try {
                connection.rollback();
                load();
            } catch (SQLException | RuntimeException rollbackError) {
                e.addSuppressed(rollbackError);
                try { connection.close(); } catch (SQLException closeError) {
                    e.addSuppressed(closeError);
                }
            }
            throw e;
        } finally {
            if (!connection.isClosed()) connection.setAutoCommit(true);
        }
    }

    private void execute(String sql, Object... values) {
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) {
                ps.setObject(i + 1, values[i]);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Database operation failed: " + e.getMessage(), e);
        }
    }

    @Override public List<Account> accounts() {
        return List.copyOf(accounts.values());
    }

    @Override public List<Facility> facilities() {
        return List.copyOf(facilities.values());
    }

    @Override public List<TimeSlot> slots() {
        return List.copyOf(slots.values());
    }

    @Override public List<Booking> bookings() {
        return List.copyOf(bookings.values());
    }

    @Override public void saveAccount(Account a) {
        Account existing = accounts.get(a.id());
        if (existing != null && existing.role() != a.role()) {
            throw new IllegalArgumentException("Account role cannot be changed.");
        }
        if (a.role() == Account.Role.ADMIN) {
            if (existing == null) {
                execute("INSERT INTO ADMIN (admin_id, username, name, password_hash, is_active) VALUES (?, ?, ?, ?, ?)",
                    a.id(), a.login(), a.name(), a.passwordHash(), a.active());
            } else {
                execute("UPDATE ADMIN SET username=?, name=?, password_hash=?, is_active=? WHERE admin_id=?",
                    a.login(), a.name(), a.passwordHash(), a.active(), a.id());
            }
        } else {
            if (existing == null) {
                execute("INSERT INTO STUDENT (student_id, matric_no, name, password_hash, is_active) VALUES (?, ?, ?, ?, ?)",
                    a.id(), a.login(), a.name(), a.passwordHash(), a.active());
            } else {
                execute("UPDATE STUDENT SET matric_no=?, name=?, password_hash=?, is_active=? WHERE student_id=?",
                    a.login(), a.name(), a.passwordHash(), a.active(), a.id());
            }
        }
        accounts.put(a.id(), a);
    }

    @Override public void saveFacility(Facility f) {
        if (facilities.containsKey(f.id())) {
            execute("UPDATE FACILITY SET facility_name=?, location=?, is_active=? WHERE facility_id=?",
                f.name(), f.location(), f.active(), f.id());
        } else {
            execute("INSERT INTO FACILITY (facility_id, facility_name, location, is_active) VALUES (?, ?, ?, ?)",
                f.id(), f.name(), f.location(), f.active());
        }
        facilities.put(f.id(), f);
    }

	@Override public void saveSlot(TimeSlot s) {
        if (slots.containsKey(s.id())) {
            execute("UPDATE TIME_SLOT SET facility_id=?, slot_date=?, start_time=?, end_time=?, is_active=? WHERE slot_id=?",
                s.facilityId(), s.date(), s.start(), s.end(), s.active(), s.id());
        } else {
            execute("INSERT INTO TIME_SLOT (slot_id, facility_id, slot_date, start_time, end_time, is_active) VALUES (?, ?, ?, ?, ?, ?)",
                s.id(), s.facilityId(), s.date(), s.start(), s.end(), s.active());
        }
        slots.put(s.id(), s);
    }

    @Override public void saveBooking(Booking b) {
        if (bookings.containsKey(b.id())) {
            execute("UPDATE BOOKING SET status=? WHERE booking_id=?",
                b.status().name(), b.id());
        } else {
            execute("INSERT INTO BOOKING (booking_id, student_id, slot_id, booked_at, status) VALUES (?, ?, ?, ?, ?)",
                b.id(), b.studentId(), b.slotId(), b.bookedAt(), b.status().name());
        }
        bookings.put(b.id(), b);
    }

    private int nextId(Map<Integer, ?> records) {
        return records.keySet().stream().mapToInt(Integer::intValue)
            .max().orElse(0) + 1;
    }

    @Override public int nextAccountId() { return nextId(accounts); }
    @Override public int nextFacilityId() { return nextId(facilities); }
    @Override public int nextSlotId() { return nextId(slots); }
    @Override public int nextBookingId() { return nextId(bookings); }

    @Override public void close() throws SQLException {
        connection.close();
    }
}