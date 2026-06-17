package com.github.Gregorys2s.empresas;

import com.github.Gregorys2s.shared.endereco.EnderecoDTO;

import java.time.LocalDateTime;
import java.util.List;

public record EmpresaResponseDTO(
        Integer idEmpresa,
        String cnpj,
        String razaoSocial,
        String nomeFantasia,
        String logoUrl,
        String siteUrl,
        String telefone,
        String email,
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
