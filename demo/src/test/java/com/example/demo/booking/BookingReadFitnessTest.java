package com.example.demo.booking;

import com.example.demo.booking.api.v1.BookingControllerV1;
import com.example.demo.booking.api.v2.BookingControllerV2;
import com.example.demo.student.StudentDirectory;
import com.example.demo.student.StudentServiceUnavailableException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.net.ConnectException;
import java.net.SocketTimeoutException;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({BookingControllerV1.class, BookingControllerV2.class})
@Import(BookingService.class)
class BookingReadFitnessTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private StudentDirectory studentDirectory;

    @Test
    void readsKeepTheirContractsDuringDirectoryTimeout() throws Exception {
        assertReadsDuringFailure(new SocketTimeoutException("directory timeout"));
    }

    @Test
    void readsKeepTheirContractsWhenDirectoryCannotBeReached() throws Exception {
        assertReadsDuringFailure(new ConnectException("directory offline"));
    }

    @Test
    void v2ReturnsProblemDetailsForMissingBooking() throws Exception {
        mvc.perform(get("/api/v2/bookings/999"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.code").value("BOOKING_NOT_FOUND"));

        verifyNoInteractions(studentDirectory);
    }

    private void assertReadsDuringFailure(Exception failure) throws Exception {
        when(studentDirectory.findById(anyString()))
                .thenThrow(new StudentServiceUnavailableException(failure));

        mvc.perform(get("/api/v1/bookings/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentName").value("Айгерім Сәрсен"))
                .andExpect(jsonPath("$.timeRange").doesNotExist());

        mvc.perform(get("/api/v2/bookings/1"))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store, private"))
                .andExpect(jsonPath("$.firstName").value("Айгерім"))
                .andExpect(jsonPath("$.lastName").value("Сәрсен"))
                .andExpect(jsonPath("$.timeRange.startDate").value("2026-09-01"))
                .andExpect(jsonPath("$.timeRange.endDate").value("2026-09-01"))
                .andExpect(jsonPath("$.checkInDate").doesNotExist())
                .andExpect(jsonPath("$.studentName").doesNotExist());

        verifyNoInteractions(studentDirectory);
    }
}
