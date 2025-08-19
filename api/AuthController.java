package com.seuusuario.forumhub.api;

import com.seuusuario.forumhub.api.dto.*;
import com.seuusuario.forumhub.domain.usuario.Usuario;
import com.seuusuario.forumhub.domain.usuario.UsuarioRepository;
import com.seuusuario.forumhub.infra.security.JwtService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

  private final UsuarioRepository repo;
  private final PasswordEncoder encoder;
  private final AuthenticationManager authManager;
  private final JwtService jwtService;

  public AuthController(UsuarioRepository repo, PasswordEncoder encoder,
                        AuthenticationManager authManager, JwtService jwtService) {
    this.repo = repo; this.encoder = encoder; this.authManager = authManager; this.jwtService = jwtService;
  }

  @PostMapping("/register")
  public ResponseEntity<?> register(@RequestBody @Valid RegisterRequest req) {
    if (repo.existsByEmail(req.email())) {
      return ResponseEntity.status(409).body(Map.of("erro","Email já cadastrado"));
    }
    var user = Usuario.builder()
      .nome(req.nome())
      .email(req.email())
      .senhaHash(encoder.encode(req.senha()))
      .role(Usuario.Role.USER)
      .build();
    repo.save(user);
    return ResponseEntity.status(201).build();
  }

  @PostMapping("/login")
  public ResponseEntity<TokenResponse> login(@RequestBody @Valid LoginRequest req) {
    var authentication = authManager.authenticate(
      new UsernamePasswordAuthenticationToken(req.email(), req.senha())
    );
    var user = (Usuario) authentication.getPrincipal();
    String token = jwtService.gerarToken(
      user.getEmail(),
      Map.of("name", user.getNome(), "role", user.getRole().name())
    );
    return ResponseEntity.ok(new TokenResponse(token, "Bearer"));
  }

  @GetMapping("/me")
  public ResponseEntity<?> me(Authentication auth) {
    if (auth == null) return ResponseEntity.status(401).build();
    return ResponseEntity.ok(Map.of("email", auth.getName()));
  }
}
