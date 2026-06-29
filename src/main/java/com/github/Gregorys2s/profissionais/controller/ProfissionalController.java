package com.github.Gregorys2s.profissionais.controller;

import com.github.Gregorys2s.profissionais.ProfissionalApi;
import com.github.Gregorys2s.profissionais.ProfissionalRequestDTO;
import com.github.Gregorys2s.profissionais.ProfissionalResponseDTO;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/profissionais")
class ProfissionalController {

    private final ProfissionalApi api;

    ProfissionalController(ProfissionalApi api) {
        this.api = api;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ProfissionalResponseDTO cadastrar(@Valid @RequestBody ProfissionalRequestDTO request) {
        return api.cadastrar(request);
    }

    @GetMapping
    List<ProfissionalResponseDTO> listar() {
        return api.listar();
    }
}
