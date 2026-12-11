package com.magioli.recipesharing.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "A user stored in the system")
public record RecipeSharingUserResponseDto(
        @Schema(description = "User id", example = "54", accessMode = Schema.AccessMode.READ_ONLY)
        Long id,

        @Schema(description = "Username", example = "magioli.id")
        String username,

        @Schema(description = "User email", example = "userexample@gmail.com")
        String email,

        @Schema(description = "Id list of recipes created by user")
        List<Long> recipes) {
}
