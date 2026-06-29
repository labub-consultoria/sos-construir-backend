package com.github.Gregorys2s.profissionais.repository;

import com.github.Gregorys2s.profissionais.domain.Profissional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProfissionalRepository extends JpaRepository<Profissional, Integer> {

    // Duplicidade: CPF é único por unidade (V1 = unidade 1); email é único global.
    boolean existsByCpf(String cpf);

    boolean existsByEmail(String email);
}
