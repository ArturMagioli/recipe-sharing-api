package com.magioli.recipesharing.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Data needed for user login")
public record LoginRequestDto(

        @Schema(description = "Email of the user", example = "johndoe@gmail.com")
        @NotBlank(message = "Email is required for login.")
        @Email(message = "It must be a valid email.")
        String email,

        @Schema(description = "Password of the user", example = "passwordExample45#")
        @NotBlank(message = "Password is required for login.")
        String password) {
}
