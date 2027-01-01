package service;

import model.Domain.*;
import java.util.*;
import static model.Domain.clean;

public final class Access {
    private final Map<String, Account> accounts = new HashMap<>();
    private String current;

    private void guest() {
        if (current != null) throw new IllegalStateException("ابتدا خارج شوید");
    }

    public void register(String input, String password) {
        guest();
        String name = clean(input, Integer.MAX_VALUE);
        if (accounts.containsKey(name)) throw new IllegalArgumentException("نام کاربری تکراری است");
        accounts.put(name, new Account(name, Secret.create(password)));
    }

    public void login(String input, String password) {
        guest();
        Account account = accounts.get(input.strip());
        if (account == null || !account.secret().matches(password))
            throw new IllegalArgumentException("نام کاربری یا رمز اشتباه است");
        current = account.name();
    }

    public String owner() {
        if (current == null) throw new IllegalStateException("ابتدا وارد شوید");
        return current;
    }

    public void logout() {
        owner();
        current = null;
    }
}
