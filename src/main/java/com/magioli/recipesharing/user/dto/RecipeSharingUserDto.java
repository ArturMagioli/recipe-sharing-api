package com.magioli.recipesharing.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "A user stored in the system and register user")
public record RecipeSharingUserDto (

        @Schema(description = "Username", example = "magioli.artur")
        @NotBlank(message = "Username is required.")
        String username,

        @Schema(description = "Email", example = "example@gmail.com")
        @NotBlank(message = "Email is required.")
        @Email(message = "It must be a valid email.")
        String email
) {
}
