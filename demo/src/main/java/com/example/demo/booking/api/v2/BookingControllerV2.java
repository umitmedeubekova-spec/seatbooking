package com.example.demo.booking.api.v2;

import com.example.demo.booking.BookingMapper;
import com.example.demo.booking.BookingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * API-дің ағымдағы нұсқасы (v2). v1 сияқты бір {@link BookingService}-ті шақырады.
 *
 * <p>Қателер осы контроллерде ұсталмайды: оларды {@code ApiExceptionHandler}
 * бір форматта (application/problem+json) қайтарады.
 */
@RestController
@RequestMapping("/api/v2/bookings")
@Tag(name = "Bookings v2 (ағымдағы)",
        description = "Жаңа нұсқа: аты мен тегі бөлек өрістерде, брондау күні timeRange нысанында беріледі. "
                + "Қателер application/problem+json форматында қайтады.")
public class BookingControllerV2 {

    private final BookingService service;

    public BookingControllerV2(BookingService service) {
        this.service = service;
    }

    /**
     * Брондауды идентификаторы бойынша v2 форматында қайтарады.
     *
     * @param id брондау идентификаторы
     * @return v2 форматындағы брондау
     * @throws com.example.demo.booking.BookingNotFoundException егер брондау болмаса
     */
    @Operation(summary = "Брондауды id бойынша алу")
    @ApiResponse(responseCode = "200", description = "Брондау табылды",
            headers = @Header(name = HttpHeaders.CACHE_CONTROL,
                    schema = @Schema(type = "string", example = "no-store, private")))
    @ApiResponse(responseCode = "404", description = "Брондау табылмады",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @GetMapping("/{id}")
    public ResponseEntity<BookingResponseV2> get(@PathVariable Long id) {
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore().cachePrivate())
                .body(BookingMapper.toV2(service.getById(id)));
    }

    /**
     * Студентті сыртқы базадан тексеріп, жаңа брондау жасайды.
     *
     * @param request брондау сұранысы
     * @return жасалған брондау, v2 форматында
     * @throws com.example.demo.student.StudentNotFoundException студент сыртқы базада болмаса
     * @throws com.example.demo.student.StudentServiceUnavailableException сыртқы база қолжетімсіз болса
     * @throws com.example.demo.booking.RoomAlreadyTakenException бөлме сол күнге бос болмаса
     */
    @Operation(summary = "Жаңа брондау жасау")
    @ApiResponse(responseCode = "201", description = "Брондау жасалды")
    @ApiResponse(responseCode = "400", description = "Сұраныс өрістері қате (VALIDATION_FAILED)",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "404", description = "Студент табылмады (STUDENT_NOT_FOUND)",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "409", description = "Бөлме сол күнге бос емес (ROOM_ALREADY_TAKEN)",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @ApiResponse(responseCode = "503", description = "Студенттер базасы қолжетімсіз (STUDENT_SERVICE_UNAVAILABLE)",
            content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ProblemDetail.class)))
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponseV2 create(@Valid @RequestBody CreateBookingRequest request) {
        return BookingMapper.toV2(
                service.create(request.studentId(), request.room(), request.checkInDate()));
    }
}
