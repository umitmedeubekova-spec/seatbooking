package com.example.demo.booking.api.v2;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * Жаңа брондау жасауға арналған v2 сұранысы.
 *
 * <p>Өрістерді тексеру нәтижесінде қате болса, 400 VALIDATION_FAILED қайтады.
 */
@Schema(name = "CreateBookingRequestV2", description = "Жаңа брондау сұранысы")
public record CreateBookingRequest(
        @Schema(description = "Сыртқы студенттер базасындағы студент идентификаторы",
                example = "42", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "studentId міндетті")
        String studentId,

        @Schema(description = "Бөлме нөмірі, бас әріпке автоматты түрде келтіріледі",
                example = "A-101", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank(message = "room міндетті")
        String room,

        @Schema(description = "Кіру күні, өткен күн болмауы керек",
                example = "2027-01-10", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull(message = "checkInDate міндетті")
        @FutureOrPresent(message = "checkInDate өткен күн болмауы керек")
        LocalDate checkInDate) {
}
