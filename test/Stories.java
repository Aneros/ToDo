import java.time.*;
import java.util.*;
import service.*;
import memory.*;
import model.Domain.*;

public class Stories {
    static class Day extends Clock {
        Instant now = Instant.parse("2032-02-28T12:00:00Z");
        public Instant instant() { return now; }
        public ZoneId getZone() { return ZoneOffset.UTC; }
        public Clock withZone(ZoneId zone) { return Clock.fixed(now, zone); }
    }

    static int checks;
    static void check(boolean ok) {
        checks++;
        if (!ok) throw new AssertionError("Check " + checks);
    }

    static void reject(Runnable op, String reason) {
        try { op.run(); }
        catch (IllegalStateException | IllegalArgumentException e) {
            check(e.getMessage().contains(reason));
            return;
        }
        throw new AssertionError("Expected " + reason);
    }

    static void pass(int n, String result) {
        System.out.printf("%02d PASS %s%n", n, result);
    }

    public static void main(String[] args) {
        Day day = new Day();
        Access a = new Access(new MemoryAccounts());
        Planner p = new Planner(a, day, new MemoryBoards(), new MemoryTasks());
        String pw = "test0001";
        reject(() -> a.register(" ", pw), "طول");
        reject(() -> a.register("n", "1234567"), "رمز");
        a.register(" n ", pw);
        reject(() -> a.register("n", pw), "تکراری");
        a.register("z", pw);
        pass(1,"trim, duplicate, length");
        reject(() -> a.login("n", "incorrect"), "اشتباه");
        reject(p::summary,"وارد");
        a.login("n", pw);
        check(a.owner().equals("n"));
        pass(2,"guest after failure, login");
        a.logout();
        for (Runnable op : List.<Runnable>of(() -> p.create("a"), p::summary, () -> p.drop(1),
            () -> p.add(1,"a","low",""), () -> p.items(1), () -> p.edit(1,"","",""),
            () -> p.status(1,true), () -> p.delete(1,true), p::overdue)) reject(op,"وارد");
        pass(3,"9 protected operations");
        a.login("n", pw);
        check(p.summary().isEmpty());
        reject(() -> p.create(" "), "طول");
        reject(() -> p.create("a".repeat(41)), "طول");
        check(p.create(" Lab ").id() == 1);
        reject(() -> p.create("Lab"), "تکراری");
        p.create("a".repeat(40));
        pass(4,"1..40, unique per owner");
        check(p.summary().size()==2 && p.summary().get(0).pending()==0);
        pass(5,"empty summaries, zero count");
        p.drop(2);
        reject(() -> p.items(2), "مورد یافت نشد");
        p.create("Trip");
        reject(() -> p.add(1," ","low",""),"طول");
        reject(() -> p.add(1,"a".repeat(81),"low",""),"طول");
        reject(() -> p.add(1,"x","other",""),"اولویت");
        reject(() -> p.add(1,"x","low","2032-02-27"),"امروز");
        reject(() -> p.add(1,"x","low","2032-02-30"),"تاریخ");
        Task one = p.add(1," x ","زیاد","2032-02-29");
        Task two = p.add(3,"x","low","2032-02-28");
        Task three = p.add(1,"x","medium","2032-02-28");
        Task four = p.add(1,"a".repeat(80),"low","");
        check(one.id()==1 && !one.done() && one.title().value().equals("x") && four.due()==null);
        pass(7,"duplicate titles, priorities, leap date, limits");
        check(p.items(1).equals(List.of(one,three,four)));
        pass(8,"board scope and full records");
        reject(() -> p.edit(1,"new","low","2032-03-32"),"تاریخ");
        check(p.task(1).equals(one));
        p.edit(4,"y","high","2032-03-02");
        check(p.task(4).priority()==Priority.HIGH && p.task(4).due()!=null);
        p.edit(4,"","","-");
        check(p.task(4).due()==null && p.task(4).title().value().equals("y"));
        p.status(2,true);
        reject(() -> p.edit(2,"y","",""),"انجام");
        pass(9,"atomic edit, clear date, block completed");
        reject(() -> p.drop(3),"خالی نیست");
        check(p.items(3).size()==1);
        pass(6,"remove empty, retain completed-only board");
        reject(() -> p.status(2,true),"تکراری");
        check(p.summary().get(1).pending()==0);
        p.status(2,false);
        check(p.summary().get(1).pending()==1);
        pass(10,"reject repeat, reopen, recount");
        p.delete(4,false);
        check(p.items(1).size()==3);
        p.delete(4,true);
        p.status(p.add(1,"remove","low","").id(),true);
        p.delete(5,true);
        check(p.items(1).size()==2);
        pass(11,"cancel and remove in either state");
        check(p.overdue().isEmpty());
        p.add(1,"undated","low","");
        p.add(1,"today","low","2032-03-01");
        p.add(1,"closed","low","2032-02-28");
        p.status(8,true);
        day.now=day.now.plusSeconds(172800);
        var late = p.overdue();
        check(late.stream().map(Late::task).toList().equals(List.of(two,three,one)));
        check(late.get(0).board().name().value().equals("Trip"));
        pass(12,"2032-03-01 Trip#2 Lab#3 Lab#1");
        a.logout();
        a.login("z",pw);
        p.create("Lab");
        check(p.summary().size()==1 && p.overdue().isEmpty());
        for (long id : new long[]{1,999}) {
            for (Runnable op : List.<Runnable>of(() -> p.items(id), () -> p.drop(id),
                () -> p.add(id,"x","low",""), () -> p.edit(id,"x","",""),
                () -> p.status(id,true), () -> p.delete(id,true))) reject(op,"مورد یافت نشد");
        }
        a.logout();
        a.login("n",pw);
        check(p.overdue().equals(late));
        System.out.println("PASS isolation and unchanged records | checks=" + checks);
    }
}
