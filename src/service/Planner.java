package service;

import model.Domain.*;
import port.*;
import java.time.*;
import java.time.format.DateTimeParseException;
import java.util.*;

public final class Planner {
    private final Identity access;
    private final Clock clock;
    private final Boards boards;
    private final Tasks tasks;

    public Planner(Identity access, Clock clock, Boards boards, Tasks tasks) {
        this.access = access;
        this.clock = clock;
        this.boards = boards;
        this.tasks = tasks;
    }

    private IllegalArgumentException missing() { return new IllegalArgumentException("مورد یافت نشد"); }

    private Board board(long id) {
        String owner = access.owner();
        Board b = boards.find(id).orElseThrow(this::missing);
        if (!b.owner().equals(owner)) throw missing();
        return b;
    }

    public Task task(long id) {
        access.owner();
        Task t = tasks.find(id).orElseThrow(this::missing);
        board(t.board());
        return t;
    }

    private List<Board> mine() {
        String owner = access.owner();
        return boards.owned(owner);
    }

    public Board create(String input) {
        String owner = access.owner();
        var name = new BoardName(input);
        if (mine().stream().anyMatch(b -> b.name().equals(name)))
            throw new IllegalArgumentException("نام فهرست تکراری است");
        return boards.create(owner, name);
    }

    public List<Summary> summary() {
        return mine().stream().map(b -> new Summary(b,
            items(b.id()).stream().filter(t -> !t.done()).count())).toList();
    }

    public void drop(long id) {
        if (!items(id).isEmpty()) throw new IllegalArgumentException("فهرست خالی نیست");
        boards.remove(id);
    }

    public List<Task> items(long id) {
        board(id);
        return tasks.in(id);
    }

    private Priority priority(String text) {
        return switch (text.strip().toLowerCase(Locale.ROOT)) {
            case "low", "کم" -> Priority.LOW;
            case "medium", "متوسط" -> Priority.MEDIUM;
            case "high", "زیاد" -> Priority.HIGH;
            default -> throw new IllegalArgumentException("اولویت نامعتبر است");
        };
    }

    private LocalDate deadline(String text) {
        if (text.isEmpty() || text.equals("-")) return null;
        try {
            LocalDate date = LocalDate.parse(text.strip());
            if (date.getYear() > 9999 || date.isBefore(LocalDate.now(clock)))
                throw new IllegalArgumentException("مهلت باید از امروز به بعد باشد");
            return date;
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("تاریخ نامعتبر است");
        }
    }

    public Task add(long id, String input, String rank, String date) {
        board(id);
        Title title = new Title(input);
        Priority p = priority(rank);
        LocalDate due = deadline(date);
        return tasks.create(id, title, p, due);
    }

    public void edit(long id, String input, String rank, String date) {
        Task old = task(id);
        Task changed = old.revise(input.isEmpty() ? old.title() : new Title(input),
                rank.isEmpty() ? old.priority() : priority(rank),
                date.isEmpty() ? old.due() : deadline(date));
        tasks.replace(changed);
    }

    public void status(long id, boolean done) {
        tasks.replace(task(id).status(done));
    }

    public void delete(long id, boolean confirmed) {
        task(id);
        if (confirmed) tasks.remove(id);
    }

    public List<Late> overdue() {
        LocalDate today = LocalDate.now(clock);
        return mine().stream().flatMap(b -> items(b.id()).stream()
                .filter(t -> t.overdue(today)).map(t -> new Late(b, t)))
            .sorted(Comparator.comparing((Late l) -> l.task().due()).thenComparingLong(l -> l.task().id()))
            .toList();
    }
}
