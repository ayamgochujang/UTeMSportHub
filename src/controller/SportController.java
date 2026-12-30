package controller;

import model.*;
import database.SportRepository;
import util.Passwords;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

public final class SportController {
    private final SportRepository repo;
    private final Clock clock;
    public SportController(SportRepository repo){ this(repo,Clock.system(ZoneId.of("Asia/Kuala_Lumpur"))); }
    public SportController(SportRepository repo,Clock clock){ this.repo=repo; this.clock=clock; }
    public LocalDate today(){ return LocalDate.now(clock); }
    private LocalDateTime now(){ return LocalDateTime.now(clock); }
    public List<Facility> facilities(){return repo.facilities();}
    public List<TimeSlot> slots(){return repo.slots();}
    public List<Booking> bookings(){return repo.bookings();}
    public List<Account> students(){return repo.accounts().stream().filter(a->a.role()==Account.Role.STUDENT).toList();}
    public Account account(int id){return repo.accounts().stream().filter(a->a.id()==id).findFirst().orElseThrow(()->new IllegalArgumentException("Account not found."));}
    public Facility facility(int id){return facilities().stream().filter(f->f.id()==id).findFirst().orElseThrow(()->new IllegalArgumentException("Facility not found."));}
    public TimeSlot slot(int id){return slots().stream().filter(s->s.id()==id).findFirst().orElseThrow(()->new IllegalArgumentException("Slot not found."));}
    public Booking booking(int id){return bookings().stream().filter(b->b.id()==id).findFirst().orElseThrow(()->new IllegalArgumentException("Booking not found."));}
    private Account require(Account actor,Account.Role role){
        if(actor==null)throw new IllegalArgumentException("Please sign in.");
        Account current=account(actor.id());
        if(!current.active()||current.role()!=role)throw new IllegalArgumentException("Access denied.");
        return current;
    }
    private String text(String value,String field){
        if(value==null||value.isBlank())throw new IllegalArgumentException(field+" is required.");
        String v=value.trim();
        if(v.length()>100)throw new IllegalArgumentException(field+" is too long.");
        return v;
    }
    public Account login(String login,char[] password){
        return repo.accounts().stream().filter(a->a.login().equalsIgnoreCase(login.trim())&&a.active())
            .filter(a->Passwords.verify(password,a.passwordHash())).findFirst()
            .orElseThrow(()->new IllegalArgumentException("Invalid credentials or inactive account."));
    }
    public Account register(String matric,String name,char[] password){
        String id=text(matric,"Student ID").toUpperCase(Locale.ROOT), n=text(name,"Name");
        if(!id.matches("[A-Z0-9]{5,20}"))throw new IllegalArgumentException("Use 5–20 letters or digits for the student ID.");
        if(password.length<8)throw new IllegalArgumentException("Use at least 8 password characters.");
        if(repo.accounts().stream().anyMatch(a->a.login().equalsIgnoreCase(id)))throw new IllegalArgumentException("Student ID already registered.");
        Account a=new Account(repo.nextAccountId(),id,n,Passwords.hash(password),Account.Role.STUDENT,true);
        repo.saveAccount(a); return a;
    }
    public void updateStudent(Account admin,int id,String name,boolean active){
        require(admin,Account.Role.ADMIN);
        Account a=account(id);
        if(a.role()!=Account.Role.STUDENT)throw new IllegalArgumentException("Student only.");
        if(!active && bookings().stream().anyMatch(b->b.studentId()==id&&isFutureConfirmed(b)))
            throw new IllegalArgumentException("Cancel upcoming bookings before deactivating this student.");
        repo.saveAccount(new Account(id,a.login(),text(name,"Name"),a.passwordHash(),a.role(),active));
    }
    public Facility saveFacility(Account admin,int id,String name,String location,boolean active){
        require(admin,Account.Role.ADMIN);
        String n=text(name,"Facility name"), l=text(location,"Location");
        if(facilities().stream().anyMatch(f->f.id()!=id&&f.name().equalsIgnoreCase(n)&&f.location().equalsIgnoreCase(l)))throw new IllegalArgumentException("Facility already exists.");
        if(id!=0){
            facility(id);
            if(!active&&bookings().stream().anyMatch(b->isFutureConfirmed(b)&&slot(b.slotId()).facilityId()==id))throw new IllegalArgumentException("Cancel upcoming bookings before deactivating.");
        }
        Facility f=new Facility(id==0?repo.nextFacilityId():id,n,l,active);repo.saveFacility(f);return f;
    }
    private boolean overlaps(TimeSlot a,TimeSlot b){return a.startsAt().isBefore(b.endsAt())&&b.startsAt().isBefore(a.endsAt());}
    public TimeSlot saveSlot(Account admin,int id,int facilityId,LocalDate date,LocalTime start,LocalTime end,boolean active){
        require(admin,Account.Role.ADMIN);
        Facility f=facility(facilityId);
        if(!f.active()&&active)throw new IllegalArgumentException("Facility is inactive.");
        if(!end.isAfter(start))throw new IllegalArgumentException("End time must be after start time.");
        TimeSlot candidate=new TimeSlot(id,facilityId,date,start,end,active);
        if(id==0&& !candidate.startsAt().isAfter(now()))throw new IllegalArgumentException("Create future slots only.");
        if(id!=0){
            TimeSlot old=slot(id);
            if(bookings().stream().anyMatch(b->b.slotId()==id&&b.status()==Booking.Status.CONFIRMED)
                && (!active||old.facilityId()!=facilityId||!old.date().equals(date)||!old.start().equals(start)||!old.end().equals(end)))
                throw new IllegalArgumentException("A confirmed booking uses this slot. Cancel future bookings first; preserve completed history.");
            if(!candidate.equals(old)&&active&&!candidate.startsAt().isAfter(now()))throw new IllegalArgumentException("Cannot modify active past slots.");
            if(bookings().stream().anyMatch(b->b.slotId()==id)&&
              (old.facilityId()!=facilityId||!old.date().equals(date)||!old.start().equals(start)||!old.end().equals(end)))
                throw new IllegalArgumentException("Slot history exists. Deactivate this slot and create a replacement.");
        }
        if(active&&slots().stream().anyMatch(s->s.id()!=id&&s.active()&&s.facilityId()==facilityId&&overlaps(s,candidate)))throw new IllegalArgumentException("Overlapping time slot for this facility.");
        TimeSlot result=new TimeSlot(id==0?repo.nextSlotId():id,facilityId,date,start,end,active);repo.saveSlot(result); return result;
    }
    private boolean isFutureConfirmed(Booking b){return b.status()==Booking.Status.CONFIRMED&&slot(b.slotId()).endsAt().isAfter(now());}
    public boolean occupied(int slotId){return bookings().stream().anyMatch(b->b.slotId()==slotId&&b.status()==Booking.Status.CONFIRMED);}
    public String slotStatus(TimeSlot s){
        if(!s.active()||!facility(s.facilityId()).active())return "Inactive";
        if(!s.startsAt().isAfter(now()))return "Past / started";
        return occupied(s.id())?"Booked":"Available";
    }
    public boolean canBook(Account student,TimeSlot s){
        if(!slotStatus(s).equals("Available")||student==null)return false;
        int id=student.id();
        return bookings().stream().noneMatch(b->b.studentId()==id&&b.status()==Booking.Status.CONFIRMED&&overlaps(slot(b.slotId()),s));
    }
    public synchronized Booking book(Account student,int slotId){
        Account a=require(student,Account.Role.STUDENT); TimeSlot s=slot(slotId);
        if(!canBook(a,s))throw new IllegalArgumentException("Slot unavailable or it clashes with another booking.");
        Booking b=new Booking(repo.nextBookingId(),a.id(),slotId,now(),Booking.Status.CONFIRMED);
        repo.saveBooking(b);return b;
    }
    public void cancel(Account actor,int id){
        if(actor==null)throw new IllegalArgumentException("Please sign in.");
        Account current=account(actor.id()); Booking b=booking(id);
        if(!current.active()||(current.role()!=Account.Role.ADMIN&&b.studentId()!=current.id()))throw new IllegalArgumentException("Access denied.");
        if(b.status()!=Booking.Status.CONFIRMED||!slot(b.slotId()).startsAt().isAfter(now()))throw new IllegalArgumentException("Only confirmed future bookings can be cancelled.");
        repo.saveBooking(new Booking(b.id(),b.studentId(),b.slotId(),b.bookedAt(),Booking.Status.CANCELLED));
    }
    public List<TimeSlot> recommend(Account student,int referenceSlotId){
        require(student,Account.Role.STUDENT); TimeSlot ref=slot(referenceSlotId);
        return slots().stream().filter(s->s.id()!=ref.id()&&s.facilityId()==ref.facilityId()&&canBook(student,s))
            .sorted(Comparator.comparingLong((TimeSlot s)->Math.abs(Duration.between(ref.startsAt(),s.startsAt()).toMinutes())).thenComparing(TimeSlot::startsAt))
            .limit(5).toList();
    }
    public List<Booking> myBookings(Account student){require(student,Account.Role.STUDENT);return bookings().stream().filter(b->b.studentId()==student.id()).toList();}
    public record Stats(int totalSlots,int confirmed,int cancelled,double utilisation){}
    public Stats stats(Account admin){
        require(admin,Account.Role.ADMIN);
        int total=slots().size();
        int confirmed=(int)bookings().stream().filter(b->b.status()==Booking.Status.CONFIRMED).count();
        int cancelled=(int)bookings().stream().filter(b->b.status()==Booking.Status.CANCELLED).count();
        return new Stats(total,confirmed,cancelled,total==0?0:100.0*confirmed/total);
    }
    public Map<String,Integer> facilityCounts(Account admin){
        require(admin,Account.Role.ADMIN);
        Map<String,Integer> result=new LinkedHashMap<>();
        for(Facility f:facilities())result.put(f.name()+" (#"+f.id()+")",(int)bookings().stream().filter(b->b.status()==Booking.Status.CONFIRMED&&slot(b.slotId()).facilityId()==f.id()).count());
        return result;
    }
    
    public void ensureUpcomingSlots() {

        Account admin = repo.accounts().stream()
            .filter(a -> a.role() == Account.Role.ADMIN && a.active())
            .findFirst()
            .orElseThrow(() ->
                new IllegalStateException("Active admin account not found.")
            );

        int[] hours = {9, 10, 11, 14, 15, 16};

        for (Facility facility : facilities()) {

            if (!facility.active()) {
                continue;
            }

            for (int day = 0; day < 7; day++) {

                LocalDate date = today().plusDays(day);

                for (int hour : hours) {

                    LocalTime start = LocalTime.of(hour, 0);
                    LocalTime end = LocalTime.of(hour + 1, 0);

                    TimeSlot candidate = new TimeSlot(
                        0, facility.id(), date, start, end, true
                    );

                    if (!candidate.startsAt().isAfter(now())) {
                        continue;
                    }

                    boolean exists = slots().stream().anyMatch(s ->
                        s.facilityId() == facility.id()
                        && s.date().equals(date)
                        && s.start().equals(start)
                        && s.end().equals(end)
                    );

                    if (exists) {
                        continue;
                    }

                    boolean overlap = slots().stream().anyMatch(s ->
                        s.active()
                        && s.facilityId() == facility.id()
                        && overlaps(s, candidate)
                    );

                    if (overlap) {
                        continue;
                    }

                    saveSlot(
                        admin,
                        0,
                        facility.id(),
                        date,
                        start,
                        end,
                        true
                    );
                }
            }
        }
    }
    
    public void seedDemo() {
        if (!repo.accounts().isEmpty()) return;

        Account admin = new Account(
            repo.nextAccountId(),
            "admin",
            "SportHub Admin",
            Passwords.hash("Admin123!".toCharArray()),
            Account.Role.ADMIN,
            true
        );

        repo.saveAccount(admin);

        register(
            "DEMO001",
            "Demo Student",
            "Student123!".toCharArray()
        );

        List<String> facilityNames = List.of(
            // Sepak Takraw
            "Sepak Takraw Court 1",
            "Sepak Takraw Court 2",
            "Sepak Takraw Court 3",

            // Futsal
            "Futsal Court 1",
            "Futsal Court 2",
            "Futsal Court 3",
            "Futsal Court 4",

            // Football
            "Football Field 1",
            "Football Field 2",

            // Badminton
            "Badminton Court 1",
            "Badminton Court 2",
            "Badminton Court 3",
            "Badminton Court 4",
            "Badminton Court 5",
            "Badminton Court 6",

            // Tennis
            "Tennis Court 1",
            "Tennis Court 2",

            // Table Tennis
            "Table Tennis 1",
            "Table Tennis 2",

            // Volleyball
            "Volleyball Court 1",
            "Volleyball Court 2",

            // Pickleball
            "Pickleball Court 1",
            "Pickleball Court 2",

            // Handball
            "Handball Court 1",

            // Basketball
            "Basketball Court 1",

            // Softball
            "Softball Field 1"
        );

        for (String name : facilityNames) {

            Facility f = saveFacility(
                admin,
                0,
                name,
                "UTeM Sports Centre",
                true
            );

            for (int day = 1; day <= 3; day++) {
                for (int hour : new int[]{9, 10, 11, 14, 15, 16}) {

                    saveSlot(
                        admin,
                        0,
                        f.id(),
                        today().plusDays(day),
                        LocalTime.of(hour, 0),
                        LocalTime.of(hour + 1, 0),
                        true
                    );
                }
            }
        }
    }
}