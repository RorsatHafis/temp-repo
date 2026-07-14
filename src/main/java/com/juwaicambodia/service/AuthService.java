package com.juwaicambodia.service;

import com.juwaicambodia.dto.request.auth.LoginRequest;
import com.juwaicambodia.dto.request.auth.RegisterRequest;
import com.juwaicambodia.dto.response.auth.AuthResponse;

public interface AuthService {

    AuthResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);
    
}
