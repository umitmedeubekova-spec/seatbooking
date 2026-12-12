package com.example.demo.student;

import java.util.Optional;

/**
 * Port to the student directory. The rest of the service knows only this interface.
 */
public interface StudentDirectory {

    Optional<Student> findById(String studentId);
}
