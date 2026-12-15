package com.nearmart.nearmart.controller;

import com.nearmart.nearmart.dto.AuthResponseDto;
import com.nearmart.nearmart.dto.LoginRequestDto;
import com.nearmart.nearmart.dto.UserRequestDto;
import com.nearmart.nearmart.dto.UserResponseDto;
import com.nearmart.nearmart.service.AuthService;
import com.nearmart.nearmart.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<UserResponseDto> register(@Valid @RequestBody UserRequestDto dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createUser(dto));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponseDto> login(@Valid @RequestBody LoginRequestDto dto) {
        return ResponseEntity.ok(authService.login(dto));
    }
}