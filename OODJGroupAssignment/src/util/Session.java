package util;

import model.User;

/** Holds the user that is currently logged in. */
public final class Session {
    private static User current;
    private Session() { }
    public static User getUser() { return current; }
    public static void login(User u) { current = u; }
    public static void logout() { current = null; }
}
