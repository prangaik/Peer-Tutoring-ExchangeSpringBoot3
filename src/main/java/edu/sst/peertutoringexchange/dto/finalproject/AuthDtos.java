package edu.sst.peertutoringexchange.dto.finalproject;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class AuthDtos {
    public record RegisterRequest(@Email @NotBlank String email,@NotBlank String password,@NotBlank String role,String name,String bio){}
    public record LoginRequest(@Email @NotBlank String email,@NotBlank String password){}
    public record AuthResponse(String token,String email,String role){}
}
