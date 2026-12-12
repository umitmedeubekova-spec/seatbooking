package com.example.demo.booking;

import com.example.demo.booking.api.v1.BookingControllerV1;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Protects the v1 contract: if studentName disappears or the deprecation
 * headers vanish, v1 clients break and this test fails.
 */
@WebMvcTest(BookingControllerV1.class)
class BookingV1ContractTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private BookingService service;

    @Test
    void v1KeepsStudentNameFieldAndDeprecationHeaders() throws Exception {
        when(service.getById(1L)).thenReturn(new Booking(1L, "Айгерім", "Сәрсен",
                "A-101", BookingStatus.CONFIRMED, LocalDate.of(2026, 9, 1)));

        mvc.perform(get("/api/v1/bookings/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.studentName").value("Айгерім Сәрсен"))
                .andExpect(jsonPath("$.status").value("CONFIRMED"))
                .andExpect(jsonPath("$.firstName").doesNotExist())
                .andExpect(header().string("Deprecation", "@1796601600"))
                .andExpect(header().string("Sunset", "Mon, 07 Jun 2027 00:00:00 GMT"))
                .andExpect(header().string("Link",
                        "</api/v2/bookings/1>; rel=\"successor-version\""));
    }
}
