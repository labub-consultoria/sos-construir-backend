/**
 * Capacidade "bytes → URL": recebe uma imagem, valida, re-encoda para WebP e a
 * sobe ao Supabase Storage (proxy server-side). Bounded context próprio
 * (não vai em {@code shared}: tem I/O externo + segredo, não é "tipo compartilhado").
 *
 * Não depende de nenhum outro módulo: o acoplamento com os consumidores
 * (profissionais, empresas) é só pela string da URL no contrato HTTP (upload-first).
 */
@org.springframework.modulith.ApplicationModule(
        allowedDependencies = {}
)
package com.github.Gregorys2s.armazenamento;
