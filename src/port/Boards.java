package port;

import model.Domain.*;
import java.util.*;

/** All methods throw StorageFailure on access failure without changing any record. */
public interface Boards {
    /** Find by global ID. Empty means absent. The caller must enforce ownership. */
    Optional<Board> find(long id);

    /** Immutable snapshot in creation order, empty when this owner has no boards. */
    List<Board> owned(String owner);

    /** Insert a validated unique name for this owner and assign a fresh positive ID.
     * Duplicate names throw IllegalArgumentException. */
    Board create(String owner, BoardName name);

    /** Remove an existing empty board after service authorization. Absent IDs are ignored. */
    void remove(long id);
}
