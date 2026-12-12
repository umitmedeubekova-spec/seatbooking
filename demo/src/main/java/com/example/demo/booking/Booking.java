package com.example.demo.booking;

import java.time.LocalDate;

/**
 * Ішкі домен моделі. Ешбір API нұсқасына да, сыртқы жүйеге де тәуелді емес.
 *
 * <p>Клиентке тікелей қайтарылмайды: әр нұсқа үшін {@code BookingMapper} DTO жасайды.
 */
public record Booking(
        Long id,
        String firstName,
        String lastName,
        String room,
        BookingStatus status,
        LocalDate checkInDate) {
}
