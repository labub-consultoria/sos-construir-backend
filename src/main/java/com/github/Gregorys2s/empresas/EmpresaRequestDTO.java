package com.github.Gregorys2s.empresas;

import com.github.Gregorys2s.shared.endereco.EnderecoDTO;

import java.util.List;

/**
 * Dados que o frontend envia para cadastrar uma empresa (JSON em snake_case).
 * Não tem "cadastrado_por": isso é preenchido pelo backend, nunca pelo cliente.
 */
public record EmpresaRequestDTO(
        String cnpj,
        String razaoSocial,
        String nomeFantasia,
        String logoUrl,
        String siteUrl,
        String telefone,
        String email,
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
