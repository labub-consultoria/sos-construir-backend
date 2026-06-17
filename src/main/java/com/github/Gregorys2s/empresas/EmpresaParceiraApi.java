package com.github.Gregorys2s.empresas;

import java.util.List;

/**
 * Porta pública do módulo {@code empresas}: o que o controller e outros
 * módulos podem chamar. Nunca expõe a entidade JPA.
 */
public interface EmpresaParceiraApi {

    EmpresaResponseDTO cadastrar(EmpresaRequestDTO request);

    List<EmpresaResponseDTO> listar();
}
