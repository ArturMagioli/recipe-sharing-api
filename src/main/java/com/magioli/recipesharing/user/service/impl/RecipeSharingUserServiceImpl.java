package com.magioli.recipesharing.user.service.impl;

import com.magioli.recipesharing.auth.dto.LoginResponseDto;
import com.magioli.recipesharing.auth.dto.RegisterRequestDto;
import com.magioli.recipesharing.entities.RecipeSharingUser;
import com.magioli.recipesharing.exception.custom.ResourceNotFoundException;
import com.magioli.recipesharing.repositories.RecipeSharingUserRepository;
import com.magioli.recipesharing.security.util.JwtUtil;
import com.magioli.recipesharing.user.dto.RecipeSharingUserDto;
import com.magioli.recipesharing.user.dto.RecipeSharingUserResponseDto;
import com.magioli.recipesharing.user.service.RecipeSharingUserService;
import com.magioli.recipesharing.util.ClassConverter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.password.CompromisedPasswordDecision;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.authentication.password.HaveIBeenPwnedRestApiPasswordChecker;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class RecipeSharingUserServiceImpl implements RecipeSharingUserService {

    private final HaveIBeenPwnedRestApiPasswordChecker passwordChecker;
    private final PasswordEncoder passwordEncoder;
    private final RecipeSharingUserRepository userRepository;
    private final ClassConverter converter;
    private final JwtUtil jwtUtil;

    @Override
    public List<RecipeSharingUserResponseDto> findAll() {
        List<RecipeSharingUser> users = userRepository.findAll();
        return users.stream().map(this::convertUserToResponseDto).toList();
    }

    @Override
    public RecipeSharingUserResponseDto findByEmail(String email) {
        RecipeSharingUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        return convertUserToResponseDto(user);
    }

    @Transactional
    @Override
    public RecipeSharingUserDto create(RegisterRequestDto userDto) {
        String password = userDto.password();
        CompromisedPasswordDecision decision = passwordChecker.check(password);
        if (decision.isCompromised()) {
            throw new BadCredentialsException("Password is too weak. A good password must have capital and special chars.");
        }
        String email = userDto.email();
        Optional<RecipeSharingUser> user = userRepository.findByEmail(email);
        if (user.isPresent()) {
            throw new BadCredentialsException("Email is already used");
        }
        String encodedPassword = passwordEncoder.encode(password);
        RecipeSharingUser newUser = new RecipeSharingUser(userDto.username(), encodedPassword, email);
        userRepository.save(newUser);
        return converter.convertUserToDto(newUser);
    }

    @Transactional
    @Override
    public LoginResponseDto updateByEmail(RecipeSharingUserDto userDto, String email) {
        RecipeSharingUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        BeanUtils.copyProperties(userDto, user);

        RecipeSharingUserDto updatedUserDto = converter.convertUserToDto(user);

        Authentication userAuth = UsernamePasswordAuthenticationToken.authenticated(user, null, Collections.emptyList());
        String token = jwtUtil.generateToken(userAuth);

        return new LoginResponseDto(updatedUserDto, token);
    }

    @Transactional
    @Override
    public boolean deleteByEmail(String email) {
        int affectedRows = userRepository.deleteByEmail(email);
        return affectedRows > 0;
    }

    private RecipeSharingUserResponseDto convertUserToResponseDto(RecipeSharingUser user) {
        List<Long> recipeIds = user.getRecipes().stream().map(recipe -> recipe.getId()).toList();
        return new RecipeSharingUserResponseDto(user.getId(), user.getUsername(), user.getEmail(), recipeIds);
    }
}
