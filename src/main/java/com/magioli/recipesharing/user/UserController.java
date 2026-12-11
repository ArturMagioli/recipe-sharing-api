package com.magioli.recipesharing.user;

import com.magioli.recipesharing.auth.dto.LoginResponseDto;
import com.magioli.recipesharing.exception.dto.ExceptionResponseDto;
import com.magioli.recipesharing.user.dto.RecipeSharingUserDto;
import com.magioli.recipesharing.user.dto.RecipeSharingUserResponseDto;
import com.magioli.recipesharing.user.service.RecipeSharingUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Tag(name = "users", description = "User management with retrieve, update and delete operations")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final RecipeSharingUserService userService;

    @Operation(summary = "Find users", description = "If email informed, find user by email. Else retrieve all stored users.")
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "User retrieved successfully",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = RecipeSharingUserResponseDto.class))),
            @ApiResponse(responseCode = "2XX",
                    description = "Users retrieved successfully",
                    content = @Content(mediaType = "application/json",
                        array = @ArraySchema(schema = @Schema(implementation = RecipeSharingUserResponseDto.class)))),
            @ApiResponse(responseCode = "404",
                    description = "No user with provided email was found",
                    content = @Content(mediaType = "application/problem+json",
                        schema = @Schema(implementation = ExceptionResponseDto.class))
            )
    })
    @GetMapping
    public ResponseEntity<?> findUsers(
            @Parameter(description = "user email", example = "example@gmail.com")
            @RequestParam(name = "email", required = false)
            String email) {
        if (email == null) {
            List<RecipeSharingUserResponseDto> users = userService.findAll();
            return ResponseEntity.ok(users);
        }
        RecipeSharingUserResponseDto user = userService.findByEmail(email);
        return ResponseEntity.ok(user);
    }

    @Operation(summary = "Update user", description = "Allows an authenticated users to update their own account")
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "User updated successfully",
                    content = @Content(mediaType = "application/json")),
            @ApiResponse(responseCode = "404",
                description = "User not found with provided email",
                content = @Content(mediaType = "application/problem+json",
                    schema = @Schema(implementation = ExceptionResponseDto.class)))
    })
    @PutMapping
    public ResponseEntity<LoginResponseDto> updateUser(Authentication authentication, @RequestBody @Validated RecipeSharingUserDto updatedUser) {
        RecipeSharingUserDto userAuth = (RecipeSharingUserDto) authentication.getPrincipal();
        LoginResponseDto userDto = userService.updateByEmail(updatedUser, userAuth.email());
        return ResponseEntity.ok(userDto);
    }

    @Operation(summary = "Delete user", description = "Allows an authenticated users to delete their own account")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "user deleted successfully"),
            @ApiResponse(responseCode = "404", description = "user not found with provided email")
    })
    @DeleteMapping
    public ResponseEntity<String> deleteUser(Authentication authentication) {
        RecipeSharingUserDto userAuth = (RecipeSharingUserDto) authentication.getPrincipal();
        boolean isDeleted = userService.deleteByEmail(userAuth.email());

        if (!isDeleted) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("There is no user with email: " + userAuth.email());
        }
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body("User deleted successfully!");
    }
}
