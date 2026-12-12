package com.example.demo.web;

import com.example.demo.booking.BookingService;
import com.example.demo.booking.api.v2.BookingControllerV2;
import com.example.demo.student.StudentServiceUnavailableException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BookingControllerV2.class)
class StudentUnavailableProblemTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private BookingService service;

    @Test
    void returnsProblemDetailWithStableCodeWhenDirectoryIsDown() throws Exception {
        when(service.create(anyString(), anyString(), any()))
                .thenThrow(new StudentServiceUnavailableException(new RuntimeException("timeout")));

        mvc.perform(post("/api/v2/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"studentId": "42", "room": "A-101", "checkInDate": "2027-01-10"}
                                """))
                .andExpect(status().isServiceUnavailable())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(503))
                .andExpect(jsonPath("$.code").value("STUDENT_SERVICE_UNAVAILABLE"))
                .andExpect(jsonPath("$.type").value("https://hostel.example/errors/student-service-unavailable"));
    }
}
