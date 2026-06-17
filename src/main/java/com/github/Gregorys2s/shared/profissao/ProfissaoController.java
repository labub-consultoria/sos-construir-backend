package com.github.Gregorys2s.shared.profissao;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Leitura das categorias de serviço — alimenta o passo de categorias do
 * formulário do PWA de campo (Sistema B).
 */
@RestController
@RequestMapping("/profissoes")
class ProfissaoController {

    private final ProfissaoRepository repository;

    ProfissaoController(ProfissaoRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    List<ProfissaoDTO> listar() {
        return repository.findByAtivoTrueOrderByNome().stream()
                .map(ProfissaoDTO::from)
                .toList();
    }
}
