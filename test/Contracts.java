import port.*;
import memory.*;
import model.Domain.*;
import service.Access;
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
        var snapshot = boards.owned("x");
        boards.create("x",new BoardName("a"));
        if (!snapshot.isEmpty()) throw new AssertionError();
        try {
            boards.owned("x").clear();
            throw new AssertionError();
        } catch (UnsupportedOperationException expected) {
            System.out.println("PASS snapshots are immutable and independent");
        }
    }
}
