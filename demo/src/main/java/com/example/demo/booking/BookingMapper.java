package com.example.demo.booking;

import com.example.demo.booking.api.v1.BookingResponseV1;
import com.example.demo.booking.api.v2.BookingResponseV2;

/**
 * Translates the single internal model into versioned API representations.
 */
public final class BookingMapper {

    private BookingMapper() {
    }

    public static BookingResponseV1 toV1(Booking booking) {
        return new BookingResponseV1(
                booking.id(),
                booking.firstName() + " " + booking.lastName(),
                booking.room(),
                booking.status().name());
    }

    public static BookingResponseV2 toV2(Booking booking) {
        return new BookingResponseV2(
                booking.id(),
                booking.firstName(),
                booking.lastName(),
                booking.room(),
                booking.status(),
                new BookingResponseV2.BookingTimeRange(
                        booking.checkInDate(), booking.checkInDate()));
    }
}
