/**
 * Cadastro e ciclo de vida do profissional autônomo.
 * TODO: aprovar/recusar profissional (precisa de auth), além de
 * pedidos, avaliações, cursos e galeria de trabalhos.
 */
@org.springframework.modulith.ApplicationModule(
        // TODO: adicionar "auth" quando o módulo existir
        allowedDependencies = "shared"
)
package com.github.Gregorys2s.profissionais;
