package com.seuusuario.forumhub.api.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(
  @NotBlank String nome,
  @Email @NotBlank String email,
  @Size(min=6) String senha
) {}

public record LoginRequest(
  @Email @NotBlank String email,
  @NotBlank String senha
) {}

public record TokenResponse(String token, String tipo) {}
