package com.github.Gregorys2s.shared.profissao;

public record ProfissaoDTO(
        Integer idProfissao,
        String nome,
        String slug,
        String iconeNome
) {
    public static ProfissaoDTO from(Profissao profissao) {
        return new ProfissaoDTO(
                profissao.getId(),
                profissao.getNome(),
                profissao.getSlug(),
                profissao.getIconeNome());
    }
}
