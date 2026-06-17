package com.github.Gregorys2s.empresas.service;

import com.github.Gregorys2s.empresas.EmpresaParceiraApi;
import com.github.Gregorys2s.empresas.EmpresaRequestDTO;
import com.github.Gregorys2s.empresas.EmpresaResponseDTO;
import com.github.Gregorys2s.empresas.domain.EmpresaParceira;
import com.github.Gregorys2s.empresas.repository.EmpresaParceiraRepository;
import com.github.Gregorys2s.shared.profissao.Profissao;
import com.github.Gregorys2s.shared.profissao.ProfissaoRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@Transactional
class EmpresaParceiraService implements EmpresaParceiraApi {

    // Quem cadastrou: preenchido pelo backend, nunca pelo frontend.
    // TODO: pegar o usuário logado (auth); por ora é fixo.
    private static final String CADASTRADO_POR_V1 = "MOCK_USER";

    private final EmpresaParceiraRepository empresas;
    private final ProfissaoRepository profissoes;
    private final EmpresaMapper mapper;

    EmpresaParceiraService(EmpresaParceiraRepository empresas,
                           ProfissaoRepository profissoes,
                           EmpresaMapper mapper) {
        this.empresas = empresas;
        this.profissoes = profissoes;
        this.mapper = mapper;
    }

    @Override
    public EmpresaResponseDTO cadastrar(EmpresaRequestDTO request) {
        EmpresaParceira empresa = EmpresaParceira.cadastrar(
                request.cnpj(),
                request.razaoSocial(),
                request.nomeFantasia(),
                request.logoUrl(),
                request.siteUrl(),
                request.telefone(),
                request.email(),
                mapper.paraEndereco(request.endereco()),
                CADASTRADO_POR_V1);

        if (request.categorias() != null) {
            for (EmpresaRequestDTO.CategoriaVinculo vinculo : request.categorias()) {
                Profissao profissao = profissoes.findById(vinculo.idProfissao())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST,
                                "Profissão não encontrada: id " + vinculo.idProfissao()));
                empresa.adicionarCategoria(profissao, vinculo.destaque(), vinculo.ordemExibicao());
            }
        }

        return mapper.paraResponse(empresas.save(empresa));
    }

    @Override
    @Transactional(readOnly = true)
    public List<EmpresaResponseDTO> listar() {
        return empresas.findAll().stream()
                .map(mapper::paraResponse)
                .toList();
    }
}
