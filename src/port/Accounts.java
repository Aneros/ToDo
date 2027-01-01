package port;

import model.Domain.Account;
import java.util.Optional;

/** All methods throw StorageFailure on I/O failure and leave the store unchanged. */
public interface Accounts {
    /** Look up the exact normalized name. Empty means no account. */
    Optional<Account> find(String name);

    /** Insert a validated account. Reject duplicate names with IllegalArgumentException. */
    void insert(Account account);
}
