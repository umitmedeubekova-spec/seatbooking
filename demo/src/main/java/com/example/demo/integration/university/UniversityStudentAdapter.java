package com.example.demo.integration.university;

import com.example.demo.student.Student;
import com.example.demo.student.StudentDirectory;
import com.example.demo.student.StudentServiceUnavailableException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.Optional;

/**
 * Anti-corruption layer between the university student database and our domain.
 * The external DTO stays inside this class; callers see only Student.
 */
@Component
public class UniversityStudentAdapter implements StudentDirectory {

    private final RestClient client;

    public UniversityStudentAdapter(@Qualifier("universityClient") RestClient client) {
        this.client = client;
    }

    @Override
    @Retry(name = "university")
    @CircuitBreaker(name = "university", fallbackMethod = "unavailable")
    public Optional<Student> findById(String studentId) {
        try {
            UniversityStudentDto dto = client.get()
                    .uri("/students/{id}", studentId)
                    .retrieve()
                    .body(UniversityStudentDto.class);
            return Optional.ofNullable(dto).map(value -> toDomain(studentId, value));
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode().value() == 404) {
                return Optional.empty(); // "no such student" is a result, not an outage
            }
            throw ex;
        }
    }

    private Student toDomain(String id, UniversityStudentDto dto) {
        String fullName = dto.fullName() == null ? "" : dto.fullName().trim();
        String[] parts = fullName.split("\\s+", 2);
        String firstName = parts.length > 0 ? parts[0] : "";
        String lastName = parts.length > 1 ? parts[1] : "";
        return new Student(id, firstName, lastName, dto.group());
    }

    private Optional<Student> unavailable(String studentId, Throwable cause) {
        throw new StudentServiceUnavailableException(cause);
    }
}
