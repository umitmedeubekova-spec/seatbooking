package com.example.demo.student;

public class StudentNotFoundException extends RuntimeException {

    public StudentNotFoundException(String studentId) {
        super("Студент " + studentId + " студенттер базасында табылмады");
    }
}
