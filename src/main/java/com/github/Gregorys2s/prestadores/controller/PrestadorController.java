package com.github.Gregorys2s.prestadores.controller;

import com.github.Gregorys2s.prestadores.PrestadorApi;
import com.github.Gregorys2s.prestadores.PrestadorRequestDTO;
import com.github.Gregorys2s.prestadores.PrestadorResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/prestadores")
class PrestadorController {

    private final PrestadorApi api;

    PrestadorController(PrestadorApi api) {
        this.api = api;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    PrestadorResponseDTO cadastrar(@RequestBody PrestadorRequestDTO request) {
        return api.cadastrar(request);
    }

    @GetMapping
    List<PrestadorResponseDTO> listar() {
        return api.listar();
    }
}
