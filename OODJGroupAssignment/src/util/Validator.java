package util;

/** Input validation. Every method returns null if valid, otherwise an error message. */
public final class Validator {
    private Validator() { }

    public static String required(String label, String v) {
        if (v == null || v.trim().isEmpty()) return label + " must not be empty.";
        return noPipe(label, v);
    }
    public static String noPipe(String label, String v) {
        return (v != null && v.contains("|")) ? label + " must not contain the '|' character." : null;
    }
    public static String minLength(String label, String v, int min) {
        return (v == null || v.length() < min) ? label + " must be at least " + min + " characters." : null;
    }
    /** Returns the first non-null error, or null if all are valid. */
    public static String first(String... errors) {
        for (String e : errors) if (e != null) return e;
        return null;
    }
}