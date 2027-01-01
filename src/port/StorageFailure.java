package port;

/** Storage is unavailable. A failed operation must not partially commit. */
public final class StorageFailure extends IllegalStateException {
    public StorageFailure(Throwable cause) { super("خطای دسترسی به داده‌ها", cause); }
}
