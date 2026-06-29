package com.github.Gregorys2s.profissionais;

import com.github.Gregorys2s.shared.endereco.EnderecoDTO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record ProfissionalResponseDTO(
        Integer idProfissional,
        String nome,
        String cpf,
        LocalDate dataDeNascimento,
        String telefone,
        String email,
        String fotoUrl,
        String bio,
        String status,
        LocalDateTime dataCadastro,
        EnderecoDTO endereco,
        List<Categoria> categorias,
        List<Curso> cursos,
        List<String> portfolio
) {
    /**
     * Categoria do profissional: ou um vínculo real (com {@code idProfissao}/{@code nome}/{@code slug})
     * ou uma sugestão de texto livre (só {@code texto}). {@code principal} marca a profissão principal.
     */
    public record Categoria(
            Integer idProfissao,
            String texto,
            String nome,
            String slug,
            boolean principal
    ) {
    }

    public record Curso(
            String nome,
            String instituicao,
            Integer inicio,
            Integer conclusao
    ) {
    }
}
