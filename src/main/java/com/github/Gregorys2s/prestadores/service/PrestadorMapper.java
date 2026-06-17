package com.github.Gregorys2s.prestadores.service;

import com.github.Gregorys2s.prestadores.PrestadorResponseDTO;
import com.github.Gregorys2s.prestadores.domain.Prestador;
import com.github.Gregorys2s.shared.endereco.Endereco;
import com.github.Gregorys2s.shared.endereco.EnderecoDTO;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
class PrestadorMapper {

    Endereco paraEndereco(EnderecoDTO dto) {
        return new Endereco(dto.cep(), dto.rua(), dto.numero(), dto.complemento(),
                dto.bairro(), dto.cidade(), dto.estado());
    }

    PrestadorResponseDTO paraResponse(Prestador prestador) {
        List<PrestadorResponseDTO.Categoria> categorias = prestador.getCategorias().stream()
                .map(vinculo -> new PrestadorResponseDTO.Categoria(
                        vinculo.getProfissao().getId(),
                        vinculo.getProfissao().getNome(),
                        vinculo.getProfissao().getSlug(),
                        vinculo.isDestaque(),
                        vinculo.getOrdemExibicao()))
                .toList();

        return new PrestadorResponseDTO(
                prestador.getId(),
                prestador.getNome(),
                prestador.getCpf(),
                prestador.getDataDeNascimento(),
                prestador.getTelefone(),
                prestador.getFotoUrl(),
                prestador.getStatus().name(),
                prestador.getCadastradoPor(),
                prestador.getDataCadastro(),
                EnderecoDTO.from(prestador.getEndereco()),
                categorias);
    }
}
