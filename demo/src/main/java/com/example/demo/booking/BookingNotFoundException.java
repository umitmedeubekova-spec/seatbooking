package com.example.demo.booking;

public class BookingNotFoundException extends RuntimeException {

    public BookingNotFoundException(Long id) {
        super("Брондау " + id + " табылмады");
    }
}
