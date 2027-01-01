package app;

import service.*;
import cli.Terminal;
import java.time.Clock;

public final class Main {
    public static void main(String[] args) {
        Access access = new Access();
        Planner planner = new Planner(access, Clock.systemDefaultZone());
        new Terminal(access, planner).run();
    }
}
