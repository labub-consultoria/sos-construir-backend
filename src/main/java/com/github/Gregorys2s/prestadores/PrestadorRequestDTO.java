package com.github.Gregorys2s.prestadores;

import com.github.Gregorys2s.shared.endereco.EnderecoDTO;

import java.time.LocalDate;
import java.util.List;

/**
 * Dados que o frontend envia para cadastrar um prestador (JSON em snake_case).
 * Não tem "cadastrado_por": isso é preenchido pelo backend, nunca pelo cliente.
 */
public record PrestadorRequestDTO(
        String nome,
        String cpf,
        LocalDate dataDeNascimento,
        String telefone,
        String fotoUrl,
        EnderecoDTO endereco,
        List<CategoriaVinculo> categorias
) {
    public record CategoriaVinculo(
            Integer idProfissao,
            boolean destaque,
            Integer ordemExibicao
    ) {
    }
}
