package com.example.demo.booking.api.v2;

import com.example.demo.booking.BookingStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(name = "BookingResponseV2", description = "Booking representation of API v2")
public record BookingResponseV2(
        Long id,
        String firstName,
        String lastName,
        String room,
        BookingStatus status,
        LocalDate checkInDate) {
}
