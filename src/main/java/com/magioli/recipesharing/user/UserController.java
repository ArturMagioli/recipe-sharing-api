package com.magioli.recipesharing.user;

import com.magioli.recipesharing.auth.dto.LoginResponseDto;
import com.magioli.recipesharing.user.dto.RecipeSharingUserDto;
import com.magioli.recipesharing.user.dto.RecipeSharingUserResponseDto;
import com.magioli.recipesharing.user.service.RecipeSharingUserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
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
public class UserController {

    private final RecipeSharingUserService userService;

    @GetMapping
    public ResponseEntity<?> findUsers(@RequestParam(name = "email", required = false) String email) {
        if (email == null) {
            List<RecipeSharingUserResponseDto> users = userService.findAll();
            return ResponseEntity.ok(users);
        }
        RecipeSharingUserResponseDto user = userService.findByEmail(email);
        return ResponseEntity.ok(user);
    }

    @PutMapping
    public ResponseEntity<LoginResponseDto> updateUser(Authentication authentication, @RequestBody @Validated RecipeSharingUserDto updatedUser) {
        RecipeSharingUserDto userAuth = (RecipeSharingUserDto) authentication.getPrincipal();
        LoginResponseDto userDto = userService.updateByEmail(updatedUser, userAuth.email());
        return ResponseEntity.ok(userDto);
    }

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
