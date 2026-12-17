import model.*;
import controller.SportController;
import database.MemoryRepository;
import java.time.*;

public class SmokeTest {
    static int tests;
    static void check(boolean ok,String label){if(!ok)throw new AssertionError(label);tests++;System.out.println("PASS "+label);}
    static void rejects(Runnable action,String label){
        try{action.run();throw new AssertionError("Expected rejection: "+label);}catch(IllegalArgumentException expected){tests++;System.out.println("PASS "+label);}
    }
    public static void main(String[] args){
        Clock clock=Clock.fixed(Instant.parse("2026-12-17T02:00:00Z"),ZoneId.of("Asia/Kuala_Lumpur"));
        var c=new SportController(new MemoryRepository(),clock);
        c.seedDemo();
        Account admin=c.login("admin","Admin123!".toCharArray());
        Account student=c.login("DEMO001","Student123!".toCharArray());
        check(admin.role()==Account.Role.ADMIN,"admin login");
        check(student.role()==Account.Role.STUDENT,"student login");
        rejects(()->c.login("admin","wrong".toCharArray()),"wrong password rejected");
        Account second=c.register("B032510175","Test Student","GoodPass123!".toCharArray());
        rejects(()->c.register("DEMO001","Duplicate","GoodPass123!".toCharArray()),"duplicate ID rejected");
        Facility f=c.facilities().get(0),other=c.facilities().get(1);
        TimeSlot s=c.slots().get(0), clash=c.slots().stream().filter(t->t.facilityId()==other.id()&&t.startsAt().equals(s.startsAt())).findFirst().orElseThrow();
        Booking b=c.book(student,s.id());
        check(c.occupied(s.id()),"booking occupies slot");
        check(c.myBookings(student).size()==1,"booking visible to owner");
        check(c.myBookings(second).isEmpty(),"student history separated");
        rejects(()->c.book(second,s.id()),"double booking rejected");
        rejects(()->c.book(student,clash.id()),"student schedule clash rejected");
        rejects(()->c.cancel(second,b.id()),"other student's cancellation rejected");
        rejects(()->c.saveFacility(student,0,"Unauthorized","Centre",true),"student cannot manage facility");
        var alternatives=c.recommend(student,s.id());
        check(!alternatives.isEmpty()&&alternatives.stream().allMatch(t->t.facilityId()==f.id()&&c.canBook(student,t)),"recommendation clash-free same facility");
        rejects(()->c.saveSlot(admin,0,f.id(),s.date(),s.start().plusMinutes(15),s.end(),true),"overlapping slot rejected");
        rejects(()->c.saveSlot(admin,s.id(),f.id(),s.date(),s.start(),s.end(),false),"booked slot cannot deactivate");
        rejects(()->c.updateStudent(admin,student.id(),student.name(),false),"student with upcoming booking cannot deactivate");
        check(c.stats(admin).confirmed()==1,"confirmed booking analytics");
        check(s.durationMinutes()==60,"duration calculation");
        c.cancel(student,b.id());
        check(!c.occupied(s.id())&&c.booking(b.id()).status()==Booking.Status.CANCELLED,"cancel frees slot and retains history");
        check(c.stats(admin).cancelled()==1,"cancellation analytics");
        c.book(second,s.id());
        check(c.stats(admin).confirmed()==1,"cancelled slot can be booked again");
        c.updateStudent(admin,student.id(),student.name(),false);
        rejects(()->c.login("DEMO001","Student123!".toCharArray()),"soft-deleted student cannot log in");
        c.updateStudent(admin,student.id(),"Updated Student",true);
        check(c.login("DEMO001","Student123!".toCharArray()).name().equals("Updated Student"),"restore and edit student");
        Facility test=c.saveFacility(admin,0,"Test Court","Test Location",true);
        c.saveFacility(admin,test.id(),test.name(),test.location(),false);
        check(!c.facility(test.id()).active(),"facility soft delete preserves row");
        System.out.println("TOTAL: "+tests+" tests passed");
    }
}
