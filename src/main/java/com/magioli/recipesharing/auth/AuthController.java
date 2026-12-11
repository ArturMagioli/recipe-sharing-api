package com.magioli.recipesharing.auth;

import com.magioli.recipesharing.auth.dto.LoginRequestDto;
import com.magioli.recipesharing.auth.dto.LoginResponseDto;
import com.magioli.recipesharing.auth.dto.RegisterRequestDto;
import com.magioli.recipesharing.entities.RecipeSharingUser;
import com.magioli.recipesharing.exception.dto.ExceptionResponseDto;
import com.magioli.recipesharing.security.util.JwtUtil;
import com.magioli.recipesharing.user.dto.RecipeSharingUserDto;
import com.magioli.recipesharing.user.service.RecipeSharingUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "auth", description = "Login and register users")
public class AuthController {

    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final RecipeSharingUserService userService;

    @Operation(summary = "User login", description = "logins user, returning authentication JWT bearer token")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "login successfully"),
            @ApiResponse(responseCode = "404", description = "Incorrect username or password",
                content = @Content(mediaType = "application/problem+json", schema = @Schema(implementation = ExceptionResponseDto.class)))
    })
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDto> login(@RequestBody @Validated LoginRequestDto loginRequestDto) {
        Authentication authentication = convertDtoToAuthentication(loginRequestDto);
        authentication = authenticationManager.authenticate(authentication);
        RecipeSharingUser user = (RecipeSharingUser) authentication.getPrincipal();
        String token = jwtUtil.generateToken(authentication);
        LoginResponseDto response = new LoginResponseDto(
                new RecipeSharingUserDto(user.getUsername(), user.getEmail()),
                token);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "register user", description = "registers a new user")
    @PostMapping("/register")
    public ResponseEntity<RecipeSharingUserDto> register(@RequestBody @Validated RegisterRequestDto userDto) {
        RecipeSharingUserDto createdUser = userService.create(userDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }
    private Authentication convertDtoToAuthentication(LoginRequestDto loginRequestDto) {
        return new UsernamePasswordAuthenticationToken(loginRequestDto.email(), loginRequestDto.password());
    }
}
