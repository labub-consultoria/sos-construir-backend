package com.github.Gregorys2s.profissionais.service;

import com.github.Gregorys2s.profissionais.ConsentimentoDTO;
import com.github.Gregorys2s.profissionais.CursoDTO;
import com.github.Gregorys2s.profissionais.ProfissionalApi;
import com.github.Gregorys2s.profissionais.ProfissionalRequestDTO;
import com.github.Gregorys2s.profissionais.ProfissionalRequestDTO.CategoriaVinculo;
import com.github.Gregorys2s.profissionais.ProfissionalResponseDTO;
import com.github.Gregorys2s.profissionais.domain.Profissional;
import com.github.Gregorys2s.profissionais.repository.ProfissionalRepository;
import com.github.Gregorys2s.shared.profissao.Profissao;
import com.github.Gregorys2s.shared.profissao.ProfissaoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
class ProfissionalService implements ProfissionalApi {

    private static final Logger log = LoggerFactory.getLogger(ProfissionalService.class);

    private final ProfissionalRepository profissionais;
    private final ProfissaoRepository profissoes;
    private final ProfissionalMapper mapper;

    ProfissionalService(ProfissionalRepository profissionais,
                        ProfissaoRepository profissoes,
                        ProfissionalMapper mapper) {
        this.profissionais = profissionais;
        this.profissoes = profissoes;
        this.mapper = mapper;
    }

    @Override
    public ProfissionalResponseDTO cadastrar(ProfissionalRequestDTO request) {
        garantirNaoDuplicado(request);

        ConsentimentoDTO consentimento = request.consentimento();
        Profissional profissional = Profissional.cadastrar(
                request.nome(),
                request.cpf(),
                request.dataDeNascimento(),
                request.telefone(),
                request.email(),
                request.fotoUrl(),
                mapper.paraEndereco(request.endereco()),
                request.bio(),
                consentimento.data(),
                consentimento.versao());

        adicionarCategorias(profissional, request.categorias());
        adicionarCursos(profissional, request.cursos());
        adicionarPortfolio(profissional, request.portfolio());

        Profissional salvo = profissionais.save(profissional);
        // Evento de negócio: SÓ id surrogate + status. Nunca nome/CPF/email/telefone (PII).
        log.info("Profissional cadastrado: id={} status={}", salvo.getId(), salvo.getStatus());
        return mapper.paraResponse(salvo);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProfissionalResponseDTO> listar() {
        return profissionais.findAll().stream()
                .map(mapper::paraResponse)
                .toList();
    }

    private void garantirNaoDuplicado(ProfissionalRequestDTO request) {
        if (profissionais.existsByCpf(request.cpf())) {
            throw new ConflitoCadastroException("cpf");
        }
        if (request.email() != null && !request.email().isBlank()
                && profissionais.existsByEmail(request.email())) {
            throw new ConflitoCadastroException("email");
        }
    }

    private void adicionarCategorias(Profissional profissional, List<CategoriaVinculo> categorias) {
        for (CategoriaVinculo vinculo : categorias) {
            if (vinculo.idProfissao() != null) {
                Profissao profissao = profissoes.findById(vinculo.idProfissao())
                        .orElseThrow(() -> new CampoInvalidoException("categorias",
                                "Profissão não encontrada: id " + vinculo.idProfissao()));
                profissional.adicionarCategoria(profissao, vinculo.principal());
            } else {
                profissional.adicionarCategoriaSugerida(vinculo.texto().trim(), vinculo.principal());
            }
        }
    }

    private void adicionarCursos(Profissional profissional, List<CursoDTO> cursos) {
        if (cursos == null) {
            return;
        }
        for (CursoDTO curso : cursos) {
            profissional.adicionarCurso(curso.nome(), curso.instituicao(),
                    paraShort(curso.inicio()), paraShort(curso.conclusao()));
        }
    }

    private void adicionarPortfolio(Profissional profissional, List<String> portfolio) {
        if (portfolio == null) {
            return;
        }
        short ordem = 0;
        for (String url : portfolio) {
            profissional.adicionarPortfolio(url, ordem++);
        }
    }

    private static Short paraShort(Integer valor) {
        return valor == null ? null : valor.shortValue();
    }
}
