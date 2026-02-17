package com.example.mesaplay.mesaplay_backend.auth;

import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ForgotPasswordResponse {

    private String message;
    private String resetTokenPreview;
}
