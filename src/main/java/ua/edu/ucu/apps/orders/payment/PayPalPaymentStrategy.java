package ua.edu.ucu.apps.orders.payment;

import java.util.regex.Pattern;

/** Pays through PayPal: the account must look like an e-mail address. Counts what was charged. */
public class PayPalPaymentStrategy implements Payment {
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final boolean valid;
    private double charged;

    public PayPalPaymentStrategy(String email) {
        this.valid = email != null && EMAIL.matcher(email).matches();
    }

    @Override
    public boolean pay(double amount) {
        if (!valid || amount <= 0) {
            return false;
        }
        charged += amount;
        return true;
    }

    public double getCharged() {
        return charged;
    }
}
