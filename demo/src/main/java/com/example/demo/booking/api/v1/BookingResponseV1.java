package com.example.demo.booking.api.v1;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "BookingResponseV1", description = "Booking representation of API v1 (deprecated)")
public record BookingResponseV1(
        Long id,
        String studentName,
        String room,
        String status) {
}
