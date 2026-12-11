package com.magioli.recipesharing.user.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(name = "A user stored in the system")
public record RecipeSharingUserResponseDto(
        @Schema(name = "User id", example = "54", accessMode = Schema.AccessMode.READ_ONLY)
        Long id,

        @Schema(name = "Username", example = "magioli.id")
        String username,

        @Schema(name = "User email", example = "userexample@gmail.com")
        String email,

        @Schema(name = "user recipes", description = "Id list of recipes created by user")
        List<Long> recipes) {
}
