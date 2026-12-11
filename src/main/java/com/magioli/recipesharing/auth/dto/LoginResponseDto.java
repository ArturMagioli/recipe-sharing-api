package com.magioli.recipesharing.auth.dto;

import com.magioli.recipesharing.user.dto.RecipeSharingUserDto;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Data returned after successfully login")
public record LoginResponseDto(
        RecipeSharingUserDto userDto,

        @Schema(description = "Authentication bearer JWT token",
                example = "eyJhbGciOiJIUzI1NiJ9.eyJpc3MiOiJSZWNpcGUgU2hhcmluZyBBUEkiLCJzdWIiOiJKV1QgVG9rZW4iLCJ1c2VybmFtZSI6IkFydHVyTWFnaW9saSIsImVtYWlsIjoiYXJ0dXJkZXBhdWxhMDBAZ21haWwuY29tIiwiaWF0IjoxNzk2MjI5NjgxLCJleHAiOjc2MjAyOTE5Mjc1MjAzODd9.AxNLUuKmktE0l-o6H0hdclDDrarM75VbdPFahc1xIOw")
        String token) {
}
