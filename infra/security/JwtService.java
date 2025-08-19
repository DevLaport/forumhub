package com.seuusuario.forumhub.infra.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.time.Instant;
import java.util.Date;
import java.util.Map;

@Service
public class JwtService {
  private final Key key;
  private final String issuer;
  private final long expirationMinutes;

  public JwtService(
    @Value("${api.security.token-secret}") String secret,
    @Value("${api.security.issuer}") String issuer,
    @Value("${api.security.expiration-minutes}") long expirationMinutes
  ) {
    this.key = Keys.hmacShaKeyFor(secret.getBytes());
    this.issuer = issuer;
    this.expirationMinutes = expirationMinutes;
  }

  public String gerarToken(String subject, Map<String,Object> claims) {
    Instant now = Instant.now();
    Instant exp = now.plusSeconds(expirationMinutes * 60);
    return Jwts.builder()
      .setIssuer(issuer)
      .setSubject(subject)
      .addClaims(claims)
      .setIssuedAt(Date.from(now))
      .setExpiration(Date.from(exp))
      .signWith(key, SignatureAlgorithm.HS256
