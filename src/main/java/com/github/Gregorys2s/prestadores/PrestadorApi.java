package com.github.Gregorys2s.prestadores;

import java.util.List;

/**
 * Porta pública do módulo {@code prestadores}: o que o controller e outros
 * módulos podem chamar. Nunca expõe a entidade JPA.
 */
public interface PrestadorApi {

    PrestadorResponseDTO cadastrar(PrestadorRequestDTO request);

    List<PrestadorResponseDTO> listar();
}
