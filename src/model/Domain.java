package model;

import java.time.LocalDate;
import java.security.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.util.Base64;

public final class Domain {
    private Domain() {}

    public static String clean(String input, int limit) {
        String value = input.strip();
        int length = value.codePointCount(0, value.length());
        if (length == 0 || length > limit) throw new IllegalArgumentException("طول نام یا عنوان نامعتبر است");
        return value;
    }

    public record Secret(String salt, String digest) {
        private static byte[] derive(String password, byte[] salt) {
            var key = new PBEKeySpec(password.toCharArray(), salt, 600000, 256);
            try {
                return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(key).getEncoded();
            } catch (GeneralSecurityException e) {
                throw new IllegalStateException("خطای پردازش رمز", e);
            } finally {
                key.clearPassword();
            }
        }

        public static Secret create(String password) {
            if (password.isBlank() || password.codePointCount(0, password.length()) < 8)
                throw new IllegalArgumentException("رمز باید دست‌کم ۸ نویسه باشد");
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);
            var encoder = Base64.getEncoder();
            return new Secret(encoder.encodeToString(salt), encoder.encodeToString(derive(password, salt)));
        }

        public boolean matches(String input) {
            var decoder = Base64.getDecoder();
            return MessageDigest.isEqual(decoder.decode(digest), derive(input, decoder.decode(salt)));
        }
    }

    public record Account(String name, Secret secret) {}
    public record BoardName(String value) {
        public BoardName { value = clean(value, 40); }
    }
    public record Board(long id, String owner, BoardName name) {}
    public record Title(String value) {
        public Title { value = clean(value, 80); }
    }
    public enum Priority { LOW, MEDIUM, HIGH }

    public record Task(long id, long board, Title title, Priority priority, LocalDate due, boolean done) {
        public Task status(boolean target) {
            if (done == target) throw new IllegalArgumentException("وضعیت تکراری است");
            return new Task(id, board, title, priority, due, target);
        }

        public boolean overdue(LocalDate today) {
            return !done && due != null && due.isBefore(today);
        }

        public Task revise(Title title, Priority priority, LocalDate due) {
            if (done) throw new IllegalArgumentException("کار انجام شده قابل ویرایش نیست");
            return new Task(id, board, title, priority, due, false);
        }
    }

    public record Summary(Board board, long pending) {}
    public record Late(Board board, Task task) {}
}
