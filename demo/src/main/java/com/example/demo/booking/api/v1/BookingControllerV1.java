package com.example.demo.booking.api.v1;

import com.example.demo.booking.BookingMapper;
import com.example.demo.booking.BookingService;
import com.example.demo.web.ApiDeprecationFilter;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * v1 contract. It stays frozen: only the mapper translates the internal model.
 * Deprecation, Sunset and Link headers are added by ApiDeprecationFilter for
 * every /api/v1/** request, not repeated in each handler.
 */
@RestController
@RequestMapping("/api/v1/bookings")
@Tag(name = "Bookings v1 (deprecated)")
public class BookingControllerV1 {

    private final BookingService service;

    public BookingControllerV1(BookingService service) {
        this.service = service;
    }

    @Operation(summary = "Брондауды id бойынша алу", deprecated = true)
    @ApiResponse(responseCode = "200", description = "Брондау табылды", headers = {
            @Header(name = "Deprecation", description = "Ескіру басталған уақыт (RFC 9745 timestamp)",
                    schema = @Schema(type = "string", example = ApiDeprecationFilter.DEPRECATED_SINCE)),
            @Header(name = "Sunset", description = "v1 өшірілетін күн",
                    schema = @Schema(type = "string", example = ApiDeprecationFilter.SUNSET)),
            @Header(name = "Link", description = "Жаңа нұсқа және көшу нұсқаулығы",
                    schema = @Schema(type = "string", example = "</api/v2/bookings/1>; rel=\"successor-version\", " + ApiDeprecationFilter.MIGRATION_LINK))
    })
    @ApiResponse(responseCode = "404", description = "Брондау табылмады",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping("/{id}")
    public BookingResponseV1 get(@PathVariable Long id) {
        return BookingMapper.toV1(service.getById(id));
    }
}
