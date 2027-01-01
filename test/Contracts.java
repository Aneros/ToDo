import port.*;
import memory.*;
import model.Domain.*;
import service.Access;
import service.Planner;
import java.time.*;
import java.util.*;

public class Contracts {
    public static void main(String[] args) {
        Accounts memory = new MemoryAccounts();
        if (memory.find("x").isPresent()) throw new AssertionError();
        Accounts unavailable = new Accounts() {
            public Optional<Account> find(String name) { throw new StorageFailure(new Exception()); }
            public void insert(Account value) { throw new AssertionError(); }
        };
        try {
            new Access(unavailable).login("x","password");
            throw new AssertionError();
        } catch (StorageFailure expected) {
            System.out.println("PASS missing account differs from storage failure");
        }
        Boards boards = new MemoryBoards();
        Tasks tasks = new MemoryTasks();
        if (boards.find(1).isPresent() || tasks.find(1).isPresent()) throw new AssertionError();
        Tasks unreadable = new Tasks() {
            public List<Task> in(long board) { throw new StorageFailure(new Exception()); }
            public Optional<Task> find(long id) { throw new AssertionError(); }
            public Task create(long board, Title title, Priority priority, LocalDate due) {
                throw new AssertionError();
            }
            public void replace(Task task) { throw new AssertionError(); }
            public void remove(long id) { throw new AssertionError(); }
        };
        var snapshot = boards.owned("x");
        boards.create("x",new BoardName("a"));
        var planner = new Planner(() -> "x", Clock.systemUTC(), boards, unreadable);
        try {
            planner.drop(1);
            throw new AssertionError("A failed read must prevent removal");
        } catch (StorageFailure expected) {
            if (boards.find(1).isEmpty()) throw new AssertionError();
            System.out.println("PASS unreadable tasks prevent board removal");
        }
        if (!snapshot.isEmpty()) throw new AssertionError();
        try {
            boards.owned("x").clear();
            throw new AssertionError();
        } catch (UnsupportedOperationException expected) {
            System.out.println("PASS snapshots are immutable and independent");
        }
    }
}
