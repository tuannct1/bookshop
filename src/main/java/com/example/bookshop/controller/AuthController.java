package com.example.bookshop.controller;

import com.example.bookshop.dto.request.LoginRequest;
import com.example.bookshop.dto.request.RefreshTokenRequest;
import com.example.bookshop.dto.request.RegisterRequest;
import com.example.bookshop.dto.request.VerifyOtpRequest;
import com.example.bookshop.dto.response.ApiResponse;
import com.example.bookshop.dto.response.LoginResponse;
import com.example.bookshop.service.AuthService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import java.text.ParseException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;


    @PostMapping("/register")
    public ResponseEntity<ApiResponse<Void>> register(@Valid @RequestBody RegisterRequest registerRequest) {
        try {
            String responseMessage = authService.register(registerRequest);
            
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponse.success(responseMessage, null));
            
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.error(e.getMessage()));
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.error("Đã xảy ra lỗi hệ thống: " + e.getMessage()));
        }
    }
    @PostMapping("/verify-email")
    public ResponseEntity<ApiResponse<Void>> verifyEmail(@RequestBody VerifyOtpRequest request) {
        String response = authService.verifyEmail(request);
        return ResponseEntity.ok(ApiResponse.success(response, null));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@RequestBody LoginRequest loginRequest) {  
        return ResponseEntity.ok(ApiResponse.success("Đăng nhập thành công", authService.login(loginRequest)));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(@RequestHeader("Authorization") String authHeader) throws ParseException {
        String token = authHeader.replace("Bearer ", "");
        authService.logout(token);
        return ResponseEntity.ok(ApiResponse.success("Đăng xuất thành công", null));
    }   
    
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<LoginResponse>> refresh(@RequestBody RefreshTokenRequest request) throws Exception {
        LoginResponse response = authService.refreshToken(request.getRefreshToken());
        return ResponseEntity.ok(ApiResponse.success("Làm mới token thành công", response));
    } 
}