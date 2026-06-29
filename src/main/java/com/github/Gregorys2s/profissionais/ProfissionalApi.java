package com.github.Gregorys2s.profissionais;

import java.util.List;

/**
 * Porta pública do módulo {@code profissionais}: o que o controller e outros
 * módulos podem chamar. Nunca expõe a entidade JPA.
 */
public interface ProfissionalApi {

    ProfissionalResponseDTO cadastrar(ProfissionalRequestDTO request);

    List<ProfissionalResponseDTO> listar();
}
