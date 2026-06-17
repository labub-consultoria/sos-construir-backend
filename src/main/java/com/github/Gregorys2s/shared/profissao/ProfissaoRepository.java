package com.github.Gregorys2s.shared.profissao;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProfissaoRepository extends JpaRepository<Profissao, Integer> {

    List<Profissao> findByAtivoTrueOrderByNome();
}
