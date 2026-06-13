package com.smartshop.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuthResponse {

    private String token;
    private String refreshToken;
    private String type;
    private UserDTO user;

    public static AuthResponse of(String token, String refreshToken, UserDTO user) {
        return AuthResponse.builder()
                .token(token)
                .refreshToken(refreshToken)
                .type("Bearer")
                .user(user)
                .build();
    }
}