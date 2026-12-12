package com.example.demo.booking;

import com.example.demo.booking.api.v1.BookingControllerV1;
import org.springframework.http.MediaType;
import org.springframework.test.json.JsonCompareMode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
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
                .andExpect(content().json("""
                        {"id": 1, "studentName": "Айгерім Сәрсен", "room": "A-101", "status": "CONFIRMED"}
                        """, JsonCompareMode.STRICT))
                .andExpect(header().string("Deprecation", "@1799712000"))
                .andExpect(header().string("Sunset", "Wed, 30 Jun 2027 23:59:59 GMT"))
                .andExpect(header().string("Link",
                        "</api/v2/bookings/1>; rel=\"successor-version\", "
                                + "<https://seatbooking.example/docs/migrate-v2>; rel=\"deprecation\""));
    }

    @Test
    void v1KeepsExistingErrorContract() throws Exception {
        when(service.getById(999L)).thenThrow(new BookingNotFoundException(999L));

        mvc.perform(get("/api/v1/bookings/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.code").value("BOOKING_NOT_FOUND"))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(header().string("Sunset", "Wed, 30 Jun 2027 23:59:59 GMT"));
    }
}
