package com.github.Gregorys2s.empresas.service;

import com.github.Gregorys2s.empresas.EmpresaResponseDTO;
import com.github.Gregorys2s.empresas.domain.EmpresaParceira;
import com.github.Gregorys2s.shared.endereco.Endereco;
import com.github.Gregorys2s.shared.endereco.EnderecoDTO;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
class EmpresaMapper {

    Endereco paraEndereco(EnderecoDTO dto) {
        return new Endereco(dto.cep(), dto.rua(), dto.numero(), dto.complemento(),
                dto.bairro(), dto.cidade(), dto.estado());
    }

    EmpresaResponseDTO paraResponse(EmpresaParceira empresa) {
        List<EmpresaResponseDTO.Categoria> categorias = empresa.getCategorias().stream()
                .map(vinculo -> new EmpresaResponseDTO.Categoria(
                        vinculo.getProfissao().getId(),
                        vinculo.getProfissao().getNome(),
                        vinculo.getProfissao().getSlug(),
                        vinculo.isDestaque(),
                        vinculo.getOrdemExibicao()))
                .toList();

        return new EmpresaResponseDTO(
                empresa.getId(),
                empresa.getCnpj(),
                empresa.getRazaoSocial(),
                empresa.getNomeFantasia(),
                empresa.getLogoUrl(),
                empresa.getSiteUrl(),
                empresa.getTelefone(),
                empresa.getEmail(),
                empresa.getStatus().name(),
                empresa.getCadastradoPor(),
                empresa.getDataCadastro(),
                EnderecoDTO.from(empresa.getEndereco()),
                categorias);
    }
}
