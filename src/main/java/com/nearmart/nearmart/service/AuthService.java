package com.nearmart.nearmart.service;

import com.nearmart.nearmart.dto.AuthResponseDto;
import com.nearmart.nearmart.dto.LoginRequestDto;
import com.nearmart.nearmart.exception.InvalidCredentialsException;
import com.nearmart.nearmart.model.User;
import com.nearmart.nearmart.repository.UserRepository;
import com.nearmart.nearmart.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthResponseDto login(LoginRequestDto dto) {
        User user = userRepository.findByEmail(dto.getEmail())
                .filter(u -> passwordEncoder.matches(dto.getPassword(), u.getPassword()))
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        return new AuthResponseDto(jwtService.generateToken(user), user.getId());
    }
}