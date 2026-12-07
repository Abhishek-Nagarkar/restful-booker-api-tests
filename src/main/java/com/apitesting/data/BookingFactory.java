package com.apitesting.data;

import com.apitesting.models.Booking;
import com.apitesting.models.BookingDates;
import net.datafaker.Faker;

import java.time.LocalDate;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Builds fresh, random bookings so tests never depend on data someone else created.
 * (The public API is shared and reset every few minutes, so hard-coded IDs break.)
 *
 * Tests run in parallel, and Faker is not documented as thread-safe,
 * so each thread gets its own instance through ThreadLocal.
 */
public final class BookingFactory {

    private static final ThreadLocal<Faker> FAKER = ThreadLocal.withInitial(Faker::new);
    private static final String[] NEEDS = {"Breakfast", "Late checkout", "Airport pickup", "Extra pillow"};

    private BookingFactory() { }

    public static Booking random() {
        Faker faker = FAKER.get();
        ThreadLocalRandom rnd = ThreadLocalRandom.current();
        LocalDate checkin = LocalDate.now().plusDays(rnd.nextInt(1, 60));
        LocalDate checkout = checkin.plusDays(rnd.nextInt(1, 14));

        return new Booking(
                faker.name().firstName(),
                faker.name().lastName(),
                rnd.nextInt(50, 2000),
                rnd.nextBoolean(),
                new BookingDates(checkin.toString(), checkout.toString()),
                NEEDS[rnd.nextInt(NEEDS.length)]);
    }
}
