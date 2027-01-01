package memory;

import model.Domain.Account;
import port.Accounts;
import java.util.*;

public final class MemoryAccounts implements Accounts {
    private final Map<String, Account> rows = new HashMap<>();

    public Optional<Account> find(String name) { return Optional.ofNullable(rows.get(name)); }

    public void insert(Account account) {
        if (rows.putIfAbsent(account.name(), account) != null)
            throw new IllegalArgumentException("نام کاربری تکراری است");
    }
}
