package com.example.demo.student;

public class StudentServiceUnavailableException extends RuntimeException {

    public StudentServiceUnavailableException(Throwable cause) {
        super("Студенттер базасы қолжетімсіз, кейінірек қайталаңыз", cause);
    }
}
