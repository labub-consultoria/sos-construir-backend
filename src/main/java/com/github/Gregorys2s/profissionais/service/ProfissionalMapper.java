package com.github.Gregorys2s.profissionais.service;

import com.github.Gregorys2s.profissionais.ProfissionalResponseDTO;
import com.github.Gregorys2s.profissionais.domain.Profissional;
import com.github.Gregorys2s.shared.endereco.Endereco;
import com.github.Gregorys2s.shared.endereco.EnderecoDTO;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
class ProfissionalMapper {

    Endereco paraEndereco(EnderecoDTO dto) {
        return new Endereco(dto.cep(), dto.rua(), dto.numero(), dto.complemento(),
                dto.bairro(), dto.cidade(), dto.estado());
    }

    ProfissionalResponseDTO paraResponse(Profissional profissional) {
        List<ProfissionalResponseDTO.Categoria> categorias = profissional.getCategorias().stream()
                .map(vinculo -> {
                    var profissao = vinculo.getProfissao();
                    return new ProfissionalResponseDTO.Categoria(
                            profissao != null ? profissao.getId() : null,
                            vinculo.getTexto(),
                            profissao != null ? profissao.getNome() : null,
                            profissao != null ? profissao.getSlug() : null,
                            vinculo.isPrincipal());
                })
                .toList();

        List<ProfissionalResponseDTO.Curso> cursos = profissional.getCursos().stream()
                .map(curso -> new ProfissionalResponseDTO.Curso(
                        curso.getNome(),
                        curso.getInstituicao(),
                        curso.getInicio() != null ? curso.getInicio().intValue() : null,
                        curso.getConclusao() != null ? curso.getConclusao().intValue() : null))
                .toList();

        List<String> portfolio = profissional.getPortfolio().stream()
                .sorted(Comparator.comparing(p -> p.getOrdem()))
                .map(p -> p.getUrl())
                .toList();

        return new ProfissionalResponseDTO(
                profissional.getId(),
                profissional.getNome(),
                profissional.getCpf(),
                profissional.getDataDeNascimento(),
                profissional.getTelefone(),
                profissional.getEmail(),
                profissional.getFotoUrl(),
                profissional.getBio(),
                profissional.getStatus().name(),
                profissional.getDataCadastro(),
                EnderecoDTO.from(profissional.getEndereco()),
                categorias,
                cursos,
                portfolio);
    }
}
