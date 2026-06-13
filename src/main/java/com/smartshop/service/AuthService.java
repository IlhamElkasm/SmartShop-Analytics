package com.smartshop.service;

import com.smartshop.dto.AuthRequest;
import com.smartshop.dto.AuthResponse;
import com.smartshop.dto.RegisterRequest;
import com.smartshop.dto.UserDTO;

public interface AuthService {
    AuthResponse register(RegisterRequest request);
    AuthResponse login(AuthRequest request);
    UserDTO getCurrentUser();
}
