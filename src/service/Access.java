package service;

import model.Domain.*;
import port.Accounts;
import static model.Domain.clean;

public final class Access implements Identity {
    private final Accounts accounts;

    public Access(Accounts accounts) { this.accounts = accounts; }
    private String current;

    private void guest() {
        if (current != null) throw new IllegalStateException("ابتدا خارج شوید");
    }

    public void register(String input, String password) {
        guest();
        String name = clean(input, Integer.MAX_VALUE);
        if (accounts.find(name).isPresent()) throw new IllegalArgumentException("نام کاربری تکراری است");
        accounts.insert(new Account(name, Secret.create(password)));
    }

    public void login(String input, String password) {
        guest();
        Account account = accounts.find(input.strip()).orElse(null);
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
