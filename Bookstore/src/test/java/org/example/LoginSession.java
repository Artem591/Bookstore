package org.example;

public class LoginSession {
    private static Integer customerId;

    public static void setCustomerId(Integer id) {
        customerId = id;
    }

    public static Integer getCustomerId() {
        return customerId;
    }

    public static void clear() {
        customerId = null;
    }
}
