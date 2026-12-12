package com.example.demo.booking;

public class RoomAlreadyTakenException extends RuntimeException {

    public RoomAlreadyTakenException(String room) {
        super("Бөлме " + room + " осы күнге басқа студентке брондалған");
    }
}
