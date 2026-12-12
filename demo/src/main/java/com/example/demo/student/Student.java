package com.example.demo.student;

/**
 * Internal student model. External systems are translated into it by an adapter.
 */
public record Student(String id, String firstName, String lastName, String group) {
}
