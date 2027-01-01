package port;

import model.Domain.*;
import java.time.LocalDate;
import java.util.*;

/** Each call is atomic. Access failures throw StorageFailure, never an empty result. */
public interface Tasks {
    /** Return the task for a global ID, or empty if absent. Caller checks its board. */
    Optional<Task> find(long id);

    /** Immutable snapshot for one board in creation order, empty when no matches exist. */
    List<Task> in(long board);

    /** Create a pending task in an authorized board with validated values, a nullable
     * deadline and a fresh positive ID. Equal titles are allowed. */
    Task create(long board, Title title, Priority priority, LocalDate due);

    /** Replace a validated existing task on its original board or throw IllegalArgumentException. */
    void replace(Task task);

    /** Remove an authorized, confirmed task. Absent IDs are ignored. */
    void remove(long id);
}
