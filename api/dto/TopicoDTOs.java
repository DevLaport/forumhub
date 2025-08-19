package com.seuusuario.forumhub.api.dto;

import jakarta.validation.constraints.*;

public record NovoTopicoRequest(
  @NotBlank String titulo,
  @NotBlank String mensagem,
  @NotBlank String curso
) {}

public record AtualizaTopicoRequest(
  @NotBlank String titulo,
  @NotBlank String mensagem
) {}

public record TopicoResponse(
  Long id, String titulo, String mensagem, String status,
  String curso, String autor, String criadoEm
) {}
