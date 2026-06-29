package com.github.Gregorys2s.shared.endereco;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

/**
 * Endereço em snake_case. As constraints só disparam quando o DTO é validado com
 * {@code @Valid} no controller (ex.: cadastro de profissional). {@code numero} e
 * {@code complemento} são opcionais (podem vir vazios).
 */
public record EnderecoDTO(
        @NotBlank @Pattern(regexp = "\\d{8}", message = "CEP deve ter 8 dígitos") String cep,
        @NotBlank String rua,
        String numero,
        String complemento,
        @NotBlank String bairro,
        @NotBlank String cidade,
        @NotBlank @Pattern(regexp = "[A-Za-z]{2}", message = "estado deve ser a sigla de 2 letras") String estado
) {
    public static EnderecoDTO from(Endereco endereco) {
        return new EnderecoDTO(
                endereco.getCep(),
                endereco.getRua(),
                endereco.getNumero(),
                endereco.getComplemento(),
                endereco.getBairro(),
                endereco.getCidade(),
                endereco.getEstado());
    }
}
