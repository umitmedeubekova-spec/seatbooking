package com.example.demo.web;

import com.example.demo.booking.BookingNotFoundException;
import com.example.demo.booking.RoomAlreadyTakenException;
import com.example.demo.student.StudentNotFoundException;
import com.example.demo.student.StudentServiceUnavailableException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.util.List;
import java.util.Map;

/**
 * One error format for the whole service: RFC 9457 application/problem+json.
 * The "code" property is stable and machine-readable; title/detail may change.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);
    private static final String TYPE_BASE = "https://hostel.example/errors/";

    @ExceptionHandler(BookingNotFoundException.class)
    public ProblemDetail handleNotFound(BookingNotFoundException ex, HttpServletRequest request) {
        return problem(HttpStatus.NOT_FOUND, "BOOKING_NOT_FOUND",
                "Брондау табылмады", ex.getMessage(), request);
    }

    @ExceptionHandler(RoomAlreadyTakenException.class)
    public ProblemDetail handleRoomTaken(RoomAlreadyTakenException ex, HttpServletRequest request) {
        return problem(HttpStatus.CONFLICT, "ROOM_ALREADY_TAKEN",
                "Бөлме бос емес", ex.getMessage(), request);
    }

    @ExceptionHandler(StudentNotFoundException.class)
    public ProblemDetail handleStudentNotFound(StudentNotFoundException ex, HttpServletRequest request) {
        return problem(HttpStatus.NOT_FOUND, "STUDENT_NOT_FOUND",
                "Студент табылмады", ex.getMessage(), request);
    }

    @ExceptionHandler(StudentServiceUnavailableException.class)
    public ProblemDetail handleStudentServiceUnavailable(StudentServiceUnavailableException ex,
                                                         HttpServletRequest request) {
        return problem(HttpStatus.SERVICE_UNAVAILABLE, "STUDENT_SERVICE_UNAVAILABLE",
                "Студенттер базасы қолжетімсіз", ex.getMessage(), request);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex, HttpServletRequest request) {
        List<Map<String, String>> errors = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> Map.of(
                        "field", error.getField(),
                        "message", error.getDefaultMessage() == null ? "қате" : error.getDefaultMessage()))
                .toList();
        ProblemDetail pd = problem(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED",
                "Сұраныс өрістері қате", "Сұраныс өрістерін тексеріңіз", request);
        pd.setProperty("errors", errors);
        return pd;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail handleUnreadableBody(HttpMessageNotReadableException ex, HttpServletRequest request) {
        return problem(HttpStatus.BAD_REQUEST, "VALIDATION_FAILED",
                "Сұраныс өрістері қате", "JSON денесін оқу мүмкін болмады", request);
    }

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Unhandled exception for {}", request.getRequestURI(), ex);
        return problem(HttpStatus.INTERNAL_SERVER_ERROR, "INTERNAL_ERROR",
                "Ішкі қате", "Қызмет күтпеген қате қайтарды", request);
    }

    private ProblemDetail problem(HttpStatus status, String code, String title,
                                  String detail, HttpServletRequest request) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detail);
        pd.setTitle(title);
        pd.setType(URI.create(TYPE_BASE + code.toLowerCase().replace('_', '-')));
        pd.setInstance(URI.create(request.getRequestURI()));
        pd.setProperty("code", code);
        return pd;
    }
}
