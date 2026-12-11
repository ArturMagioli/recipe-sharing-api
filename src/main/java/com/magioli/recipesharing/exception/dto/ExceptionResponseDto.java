package com.magioli.recipesharing.exception.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.http.HttpStatusCode;

import java.util.List;

@Schema(description = "Data of error response")
public record ExceptionResponseDto(
        @Schema(description = "Response status code", example = "404", accessMode = Schema.AccessMode.READ_ONLY)
        HttpStatusCode status,

        @Schema(description = "Collection of error messages", example = "{message error 1, message error 2}",
        accessMode = Schema.AccessMode.READ_ONLY)
        List<String> messages) {
}
