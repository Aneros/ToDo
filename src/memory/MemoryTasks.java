package memory;

import model.Domain.*;
import port.Tasks;
import java.time.LocalDate;
import java.util.*;

public final class MemoryTasks implements Tasks {
    private final Map<Long, Task> rows = new LinkedHashMap<>();
    private long next = 1;

    public Optional<Task> find(long id) { return Optional.ofNullable(rows.get(id)); }

    public List<Task> in(long board) {
        return rows.values().stream().filter(t -> t.board() == board).toList();
    }

    public Task create(long board, Title title, Priority priority, LocalDate due) {
        Task t = new Task(next++, board, title, priority, due, false);
        rows.put(t.id(), t);
        return t;
    }

    public void replace(Task task) {
        Task old = rows.get(task.id());
        if (old == null || old.board() != task.board()) throw new IllegalArgumentException("مورد یافت نشد");
        rows.put(task.id(), task);
    }

    public void remove(long id) { rows.remove(id); }
}
