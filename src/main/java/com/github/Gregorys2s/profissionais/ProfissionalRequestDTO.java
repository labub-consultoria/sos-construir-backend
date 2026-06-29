package com.github.Gregorys2s.profissionais;

import com.github.Gregorys2s.profissionais.validation.CategoriaItemValida;
import com.github.Gregorys2s.profissionais.validation.UmaPrincipal;
import com.github.Gregorys2s.shared.endereco.EnderecoDTO;
import com.github.Gregorys2s.shared.validation.Honeypot;
import com.github.Gregorys2s.shared.validation.UrlDeNossoStorage;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.List;

/**
 * Dados que o frontend envia para cadastrar um profissional (JSON em snake_case).
 * Não tem "status"/"id": isso é preenchido pelo backend, nunca pelo cliente.
 * As regras de validação estão nas anotações de cada campo.
 */
public record ProfissionalRequestDTO(
        @NotBlank @Size(min = 2, max = 100) String nome,
        @NotBlank @Pattern(regexp = "\\d{11}", message = "CPF deve ter exatamente 11 dígitos") String cpf,
        @NotNull @Past LocalDate dataDeNascimento,
        @NotBlank @Pattern(regexp = "\\d{10,15}", message = "telefone deve ter de 10 a 15 dígitos") String telefone,
        @Email String email,
        @UrlDeNossoStorage String fotoUrl,
        @NotNull @Valid EnderecoDTO endereco,
        @NotEmpty @UmaPrincipal List<@Valid CategoriaVinculo> categorias,
        @NotBlank @Size(min = 20, max = 400) String bio,
        @Size(max = 6, message = "máximo de 6 fotos no portfólio") List<@NotBlank @UrlDeNossoStorage String> portfolio,
        @Size(max = 10, message = "máximo de 10 cursos") List<@Valid CursoDTO> cursos,
        @NotNull @Valid ConsentimentoDTO consentimento,
        @Honeypot String site
) {
    @CategoriaItemValida
    public record CategoriaVinculo(
            Integer idProfissao,
            String texto,
            boolean principal
    ) {
    }
}
