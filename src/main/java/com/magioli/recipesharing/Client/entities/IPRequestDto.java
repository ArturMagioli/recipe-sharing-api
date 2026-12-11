package com.magioli.recipesharing.Client.entities;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "User ip for discover his location")
public record IPRequestDto(

        @Schema(description = "User ip", example = "186.221.44.11")
        @NotBlank(message = "Ip is required")
        String userIp) {
}
