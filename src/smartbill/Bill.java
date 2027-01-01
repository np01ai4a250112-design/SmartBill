package smartbill;

import java.time.LocalDate;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** Immutable record: meter readings are stored instead of manually entered totals. */
public final class Bill {
    public final String id, customer;
    public final LocalDate date;
    public final int previous, current;
    public final BigDecimal rate;
    public final boolean paid;

    public Bill(String id, String customer, LocalDate date, int previous, int current,
                BigDecimal rate, boolean paid) {
        if (id == null || !id.matches("[A-Za-z0-9-]{1,20}"))
            throw new IllegalArgumentException("Enter a bill ID using letters, numbers or hyphens.");
        if (customer == null || customer.trim().isEmpty() || customer.length() > 80)
            throw new IllegalArgumentException("Enter a customer name (1–80 characters).");
        if (date == null || date.isBefore(LocalDate.of(2000, 1, 1)) || date.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("Date must be between 2000-01-01 and today.");
        if (previous < 0 || current < previous)
            throw new IllegalArgumentException("Readings must be non-negative and current must be at least previous.");
        if (rate == null || rate.signum() <= 0 || rate.compareTo(new BigDecimal("10000")) > 0 || rate.scale() > 2)
            throw new IllegalArgumentException("Enter a positive rate up to 10000 with at most two decimal places.");
        this.id = id.toUpperCase(java.util.Locale.ROOT); this.customer = customer.trim();
        this.date = date; this.previous = previous; this.current = current;
        this.rate = rate; this.paid = paid;
    }
    public int units() { return current - previous; }
    public BigDecimal amount() { return rate.multiply(BigDecimal.valueOf(units())).setScale(2, RoundingMode.HALF_UP); }
}
