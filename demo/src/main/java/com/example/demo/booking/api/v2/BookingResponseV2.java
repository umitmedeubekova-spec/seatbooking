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
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED) BookingTimeRange timeRange) {

    @Schema(description = "Брондау күні ISO 8601 пішімінде, басталу және аяқталу күндері аралыққа кіреді")
    public record BookingTimeRange(
            @Schema(requiredMode = Schema.RequiredMode.REQUIRED) LocalDate startDate,
            @Schema(requiredMode = Schema.RequiredMode.REQUIRED) LocalDate endDate) {
    }
}
