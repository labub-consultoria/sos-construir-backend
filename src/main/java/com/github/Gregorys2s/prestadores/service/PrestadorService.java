package com.github.Gregorys2s.prestadores.service;

import com.github.Gregorys2s.prestadores.PrestadorApi;
import com.github.Gregorys2s.prestadores.PrestadorRequestDTO;
import com.github.Gregorys2s.prestadores.PrestadorResponseDTO;
import com.github.Gregorys2s.prestadores.domain.Prestador;
import com.github.Gregorys2s.prestadores.repository.PrestadorRepository;
import com.github.Gregorys2s.shared.profissao.Profissao;
import com.github.Gregorys2s.shared.profissao.ProfissaoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
class PrestadorService implements PrestadorApi {

    // Quem cadastrou: preenchido pelo backend, nunca pelo frontend.
    // TODO: pegar o usuário logado (auth); por ora é fixo.
    private static final String CADASTRADO_POR_V1 = "MOCK_USER";

    private final PrestadorRepository prestadores;
    private final ProfissaoRepository profissoes;
    private final PrestadorMapper mapper;

    PrestadorService(PrestadorRepository prestadores,
                     ProfissaoRepository profissoes,
                     PrestadorMapper mapper) {
        this.prestadores = prestadores;
        this.profissoes = profissoes;
        this.mapper = mapper;
    }

    @Override
    public PrestadorResponseDTO cadastrar(PrestadorRequestDTO request) {
        Prestador prestador = Prestador.cadastrar(
                request.nome(),
                request.cpf(),
                request.dataDeNascimento(),
                request.telefone(),
                request.fotoUrl(),
                mapper.paraEndereco(request.endereco()),
                CADASTRADO_POR_V1);

        if (request.categorias() != null) {
            for (PrestadorRequestDTO.CategoriaVinculo vinculo : request.categorias()) {
                Profissao profissao = profissoes.findById(vinculo.idProfissao())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                "Profissão não encontrada: id " + vinculo.idProfissao()));
                prestador.adicionarCategoria(profissao, vinculo.destaque(), vinculo.ordemExibicao());
            }
        }

        return mapper.paraResponse(prestadores.save(prestador));
    }

    @Override
    @Transactional(readOnly = true)
    public List<PrestadorResponseDTO> listar() {
        return prestadores.findAll().stream()
                .map(mapper::paraResponse)
                .toList();
    }
}
