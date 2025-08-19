package com.seuusuario.forumhub.api;

import com.seuusuario.forumhub.api.dto.*;
import com.seuusuario.forumhub.domain.curso.Curso;
import com.seuusuario.forumhub.domain.curso.CursoRepository;
import com.seuusuario.forumhub.domain.topico.Topico;
import com.seuusuario.forumhub.domain.topico.TopicoRepository;
import com.seuusuario.forumhub.domain.usuario.Usuario;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/topicos")
public class TopicoController {

  private final TopicoRepository topicos;
  private final CursoRepository cursos;

  public TopicoController(TopicoRepository topicos, CursoRepository cursos) {
    this.topicos = topicos; this.cursos = cursos;
  }

  @GetMapping
  public List<TopicoResponse> listar() {
    return topicos.findAll().stream().map(this::toResponse).toList();
  }

  @GetMapping("/{id}")
  public ResponseEntity<TopicoResponse> buscar(@PathVariable Long id) {
    return topicos.findById(id).map(t -> ResponseEntity.ok(toResponse(t)))
      .orElse(ResponseEntity.notFound().build());
  }

  @PostMapping
  public ResponseEntity<?> criar(@RequestBody @Valid NovoTopicoRequest req, Authentication auth) {
    if (auth == null) return ResponseEntity.status(401).build();
    var usuario = (Usuario) auth.getPrincipal();

    var curso = cursos.findByNomeIgnoreCase(req.curso())
      .orElseGet(() -> cursos.save(Curso.builder().nome(req.curso()).build()));

    var topico = Topico.builder()
      .titulo(req.titulo())
      .mensagem(req.mensagem())
      .curso(curso)
      .autor(usuario)
      .status(Topico.Status.ABERTO)
      .dataCriacao(LocalDateTime.now())
      .build();

    topico = topicos.save(topico);
    return ResponseEntity.status(201).body(toResponse(topico));
  }

  @PutMapping("/{id}")
  public ResponseEntity<?> atualizar(@PathVariable Long id, @RequestBody @Valid AtualizaTopicoRequest req, Authentication auth) {
    if (auth == null) return ResponseEntity.status(401).build();
    var usuario = (Usuario) auth.getPrincipal();

    var opt = topicos.findById(id);
    if (opt.isEmpty()) return ResponseEntity.notFound().build();
    var t = opt.get();

    boolean isAutor = t.getAutor().getId().equals(usuario.getId());
    boolean isAdmin = usuario.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    if (!isAutor && !isAdmin) return ResponseEntity.status(403).body("Sem permissão");

    t.setTitulo(req.titulo());
    t.setMensagem(req.mensagem());
    topicos.save(t);
    return ResponseEntity.ok(toResponse(t));
  }

  @DeleteMapping("/{id}")
  public ResponseEntity<?> deletar(@PathVariable Long id, Authentication auth) {
    if (auth == null) return ResponseEntity.status(401).build();
    var usuario = (Usuario) auth.getPrincipal();

    var opt = topicos.findById(id);
    if (opt.isEmpty()) return ResponseEntity.notFound().build();
    var t = opt.get();

    boolean isAutor = t.getAutor().getId().equals(usuario.getId());
    boolean isAdmin = usuario.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    if (!isAutor && !isAdmin) return ResponseEntity.status(403).body("Sem permissão");

    topicos.deleteById(id);
    return ResponseEntity.ok().build();
  }

  private TopicoResponse toResponse(Topico t) {
    return new TopicoResponse(
      t.getId(),
      t.getTitulo(),
      t.getMensagem(),
      t.getStatus().name(),
      t.getCurso().getNome(),
      t.getAutor().getNome(),
      t.getDataCriacao().toString()
    );
  }
}
