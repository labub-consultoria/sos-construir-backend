package com.github.Gregorys2s.empresas.controller;

import com.github.Gregorys2s.empresas.EmpresaParceiraApi;
import com.github.Gregorys2s.empresas.EmpresaRequestDTO;
import com.github.Gregorys2s.empresas.EmpresaResponseDTO;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/empresas")
class EmpresaParceiraController {

    private final EmpresaParceiraApi api;

    EmpresaParceiraController(EmpresaParceiraApi api) {
        this.api = api;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    EmpresaResponseDTO cadastrar(@RequestBody EmpresaRequestDTO request) {
        return api.cadastrar(request);
    }

    @GetMapping
    List<EmpresaResponseDTO> listar() {
        return api.listar();
    }
}
