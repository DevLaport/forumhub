package com.seuusuario.forumhub.domain.topico;

import com.seuusuario.forumhub.domain.curso.Curso;
import com.seuusuario.forumhub.domain.usuario.Usuario;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity @Table(name="topicos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Topico {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
  private Long id;

  @Column(nullable=false)
  private String titulo;

  @Column(nullable=false, length=4000)
  private String mensagem;

  @Column(nullable=false)
  private LocalDateTime dataCriacao;

  @Enumerated(EnumType.STRING) @Column(nullable=false)
  private Status status;
  public enum Status { ABERTO, FECHADO }

  @ManyToOne(optional=false) private Usuario autor;
  @ManyToOne(optional=false) private Curso curso;
}
