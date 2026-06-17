package com.github.Gregorys2s.prestadores;

import com.github.Gregorys2s.shared.endereco.EnderecoDTO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record PrestadorResponseDTO(
        Integer idPrestador,
        String nome,
        String cpf,
        LocalDate dataDeNascimento,
        String telefone,
        String fotoUrl,
        String status,
        String cadastradoPor,
        LocalDateTime dataCadastro,
        EnderecoDTO endereco,
        List<Categoria> categorias
) {
    public record Categoria(
            Integer idProfissao,
            String nome,
            String slug,
            boolean destaque,
            Integer ordemExibicao
    ) {
    }
}
