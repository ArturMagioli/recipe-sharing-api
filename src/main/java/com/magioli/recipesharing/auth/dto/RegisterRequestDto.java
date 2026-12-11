package com.magioli.recipesharing.auth.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Required data for create a new user")
public record RegisterRequestDto(

        @Schema(description = "Username", example = "magioli.artur")
        @NotBlank(message = "Username must be provided.")
        @Size(min = 3, max = 255, message = "username must have between 3 and 255 letters")
        String username,

        @Schema(description = "A strong password", example = "str0ng45Example$")
        @NotBlank(message = "Password must be provided.")
        @Size(max = 255, message = "password must have between 5 and 255 letters")
        String password,

        @Schema(description = "Email", example = "example@gmail.com")
        @NotBlank(message = "Email must be provided.")
        @Email(message = "Invalid email provided.")
        @Size(max = 255, message = "email must have between 3 and 255 letters")
        String email
) {
}
