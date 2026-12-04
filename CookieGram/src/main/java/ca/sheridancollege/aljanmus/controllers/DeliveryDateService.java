package ca.sheridancollege.aljanmus.controllers;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Component;

/**
 * Decides which dates CookieGram can deliver (or have pickup ready) on.
 * <p>
 * The store is open every day, including holidays.
 * <p>
 * Rules:
 * <ul>
 *   <li>Orders placed before 6 p.m. can be delivered the same day.</li>
 *   <li>Orders placed after 6 p.m. get next-day delivery, so the
 *       earliest date is tomorrow.</li>
 *   <li>Customers can book up to {@value #MAX_DAYS_AHEAD} days ahead.</li>
 * </ul>
 *
 * @author Mohamed Hamed
 */
@Component
public class DeliveryDateService {

    /** Time zone of the bakery. */
    private static final ZoneId BAKERY_ZONE = ZoneId.of("America/Toronto");

    /** Orders placed after this time cannot be delivered the same day. */
    private static final LocalTime ORDER_CUTOFF = LocalTime.of(18, 0);

    /** How many days ahead a customer can book. */
    public static final int MAX_DAYS_AHEAD = 14;

    /** Format shown to customers, e.g. "Friday, December 4". */
    private static final DateTimeFormatter LABEL_FORMAT =
            DateTimeFormatter.ofPattern("EEEE, MMMM d", Locale.CANADA);

    private final Clock clock;

    /**
     * Creates the service using the real current time in the bakery's
     * time zone. Spring uses this constructor.
     */
    public DeliveryDateService() {
        this(Clock.system(BAKERY_ZONE));
    }

    /**
     * Creates the service with a fixed clock. Used in tests so the
     * "current" date and time can be controlled.
     *
     * @param clock the clock to read the current date and time from
     */
    public DeliveryDateService(Clock clock) {
        this.clock = clock;
    }

    /**
     * Returns the first date an order placed now can be delivered.
     * <p>
     * Orders placed before the cutoff time (6 p.m.) can be delivered
     * the same day. Orders placed after the cutoff get next-day
     * delivery, so the earliest date is tomorrow.
     *
     * @return the earliest delivery date
     */
    public LocalDate getEarliestDate() {
        LocalDateTime now = LocalDateTime.now(clock);
        int daysToAdd = now.toLocalTime().isBefore(ORDER_CUTOFF) ? 0 : 1;
        return now.toLocalDate().plusDays(daysToAdd);
    }

    /**
     * @return the last date a customer can book
     */
    public LocalDate getLatestDate() {
        return LocalDate.now(clock).plusDays(MAX_DAYS_AHEAD);
    }

    /**
     * Checks a date chosen by the customer against all the rules.
     *
     * @param date the chosen date (may be null)
     * @return an error message for the customer, or {@code null}
     *         if the date is valid
     */
    public String checkDate(LocalDate date) {

        if (date == null) {
            return "Please choose a delivery date.";
        }

        if (date.isBefore(getEarliestDate())) {
            return "The earliest date we can deliver is "
                    + format(getEarliestDate()) + ".";
        }

        if (date.isAfter(getLatestDate())) {
            return "You can only choose a date up to "
                    + MAX_DAYS_AHEAD + " days ahead.";
        }

        return null;
    }

    /**
     * Builds the list of every date the customer can choose,
     * from the earliest date to the latest date.
     *
     * @return the available dates, in order
     */
    public List<DateOption> getAvailableDates() {

        List<DateOption> dates = new ArrayList<>();

        for (LocalDate date = getEarliestDate();
                !date.isAfter(getLatestDate());
                date = date.plusDays(1)) {

            dates.add(new DateOption(date.toString(), format(date)));
        }

        return dates;
    }

    /**
     * Formats a date for customers, e.g. "Friday, December 4".
     *
     * @param date the date to format
     * @return the formatted date
     */
    public String format(LocalDate date) {
        return date.format(LABEL_FORMAT);
    }

    /**
     * One choice in the date dropdown.
     */
    public static class DateOption {

        private final String value;
        private final String label;

        /**
         * @param value the date in ISO format (e.g. "2026-12-04"), sent by the form
         * @param label the date shown to the customer (e.g. "Friday, December 4")
         */
        public DateOption(String value, String label) {
            this.value = value;
            this.label = label;
        }

        /**
         * @return the date in ISO format, e.g. "2026-12-04"
         */
        public String getValue() {
            return value;
        }

        /**
         * @return the date shown to the customer, e.g. "Friday, December 4"
         */
        public String getLabel() {
            return label;
        }
    }
}