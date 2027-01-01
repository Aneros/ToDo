package app;

import service.*;
import memory.*;
import cli.Terminal;
import java.time.Clock;

public final class Main {
    public static void main(String[] args) {
        Access access = new Access(new MemoryAccounts());
        Planner planner = new Planner(access, Clock.systemDefaultZone(), new MemoryBoards(), new MemoryTasks());
        new Terminal(access, planner).run();
    }
}
