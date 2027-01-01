package memory;

import model.Domain.*;
import port.Boards;
import java.util.*;

public final class MemoryBoards implements Boards {
    private final Map<Long, Board> rows = new LinkedHashMap<>();
    private long next = 1;

    public Optional<Board> find(long id) { return Optional.ofNullable(rows.get(id)); }

    public List<Board> owned(String owner) {
        return rows.values().stream().filter(b -> b.owner().equals(owner)).toList();
    }

    public Board create(String owner, BoardName name) {
        if (owned(owner).stream().anyMatch(b -> b.name().equals(name)))
            throw new IllegalArgumentException("نام فهرست تکراری است");
        Board b = new Board(next++, owner, name);
        rows.put(b.id(), b);
        return b;
    }

    public void remove(long id) { rows.remove(id); }
}
