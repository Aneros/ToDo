package cli;

import service.*;
import model.Domain.*;
import java.util.*;
import java.nio.charset.StandardCharsets;

public final class Terminal {
    private final Scanner input = new Scanner(System.in, StandardCharsets.UTF_8);
    private final Access access;
    private final Planner plan;

    public Terminal(Access access, Planner plan) {
        this.access = access;
        this.plan = plan;
    }

    private String ask(String prompt) {
        System.out.println(prompt);
        return input.nextLine();
    }

    private String password() {
        return System.console() == null ? ask("رمز") : new String(System.console().readPassword("رمز "));
    }

    private long id() {
        try { return Long.parseLong(ask("شناسه").strip()); }
        catch (NumberFormatException e) { throw new IllegalArgumentException("مورد یافت نشد"); }
    }

    private void show(Task t) {
        System.out.printf("#%d | %s | %s | %s | %s%n", t.id(), t.title().value(), t.priority(),
            t.due() == null ? "بدون مهلت" : t.due(), t.done() ? "انجام شده" : "انجام نشده");
    }

    private void execute(int command) {
        if (command >= 4 && command <= 12) access.owner();
        switch (command) {
            case 1 -> access.register(ask("نام کاربری"), password());
            case 2 -> access.login(ask("نام کاربری"), password());
            case 3 -> access.logout();
            case 4 -> System.out.println("#" + plan.create(ask("نام فهرست")).id());
            case 5 -> {
                var rows = plan.summary();
                if (rows.isEmpty()) System.out.println("فهرستی ندارید");
                for (var r : rows) System.out.printf("#%d | %s | %d%n",
                    r.board().id(), r.board().name().value(), r.pending());
            }
            case 6 -> plan.drop(id());
            case 7 -> show(plan.add(id(), ask("عنوان"), ask("کم / متوسط / زیاد"), ask("YYYY-MM-DD یا خالی")));
            case 8 -> {
                var rows = plan.items(id());
                if (rows.isEmpty()) System.out.println("فهرست خالی است");
                rows.forEach(this::show);
            }
            case 9 -> {
                long key = id();
                show(plan.task(key));
                System.out.println("برای حفظ مقدار، سطر را خالی بگذارید");
                plan.edit(key, ask("عنوان"), ask("اولویت"), ask("تاریخ یا - برای حذف مهلت"));
            }
            case 10 -> {
                long key = id();
                plan.task(key);
                boolean done = switch (ask("1 انجام شده / 0 انجام نشده").strip()) {
                    case "1", "۱" -> true;
                    case "0", "۰" -> false;
                    default -> throw new IllegalArgumentException("وضعیت نامعتبر است");
                };
                plan.status(key, done);
            }
            case 11 -> {
                long key = id();
                show(plan.task(key));
                String answer = ask("برای حذف، بله یا y وارد کنید").strip();
                boolean yes = answer.equals("بله") || answer.equalsIgnoreCase("y");
                plan.delete(key, yes);
                if (!yes) { System.out.println("لغو شد"); return; }
            }
            case 12 -> {
                var rows = plan.overdue();
                if (rows.isEmpty()) System.out.println("کار عقب‌افتاده ندارید");
                for (var r : rows) {
                    System.out.print(r.board().name().value() + " | ");
                    show(r.task());
                }
            }
            default -> throw new IllegalArgumentException("گزینه نامعتبر است");
        }
        System.out.println("✓");
    }

    public void run() {
        String menu = """
            1 ثبت‌نام | 2 ورود | 3 خروج از حساب | 0 پایان برنامه
            4 ساخت فهرست | 5 فهرست‌ها | 6 حذف فهرست
            7 افزودن کار | 8 کارها | 9 ویرایش | 10 وضعیت | 11 حذف کار | 12 عقب‌افتاده‌ها""";
        while (true) {
            try {
                int choice = Integer.parseInt(ask(menu).strip());
                if (choice == 0) return;
                execute(choice);
            } catch (NoSuchElementException e) { return; }
            catch (NumberFormatException e) { System.out.println("شماره گزینه را وارد کنید"); }
            catch (IllegalArgumentException | IllegalStateException e) { System.out.println(e.getMessage()); }
        }
    }
}
