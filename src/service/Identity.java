package service;

/** Read-only access to the signed-in identity. */
public interface Identity {
    String owner();
}
