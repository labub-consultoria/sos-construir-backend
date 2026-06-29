package com.github.Gregorys2s.armazenamento;

import com.github.Gregorys2s.armazenamento.internal.ArmazenadorDeObjetos;
import com.github.Gregorys2s.armazenamento.internal.ProcessadorDeImagem;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.UUID;

/**
 * {@code POST /upload}: bytes → URL. Valida + re-encoda (WebP) e sobe ao Storage.
 * O nome é gerado aqui (UUID) — nunca se confia no filename do cliente.
 */
@RestController
class UploadController {

    private final ProcessadorDeImagem processador;
    private final ArmazenadorDeObjetos armazenador;

    UploadController(ProcessadorDeImagem processador, ArmazenadorDeObjetos armazenador) {
        this.processador = processador;
        this.armazenador = armazenador;
    }

    @PostMapping("/upload")
    @ResponseStatus(HttpStatus.CREATED)
    UploadResponseDTO upload(@RequestParam("arquivo") MultipartFile arquivo,
                             @RequestParam("tipo") String tipo) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new UploadException(HttpStatus.BAD_REQUEST, "arquivo obrigatório");
        }
        TipoUpload tipoUpload = TipoUpload.from(tipo);

        byte[] webp;
        try {
            webp = processador.processar(arquivo.getBytes(), arquivo.getContentType(), tipoUpload);
        } catch (IOException e) {
            throw new UploadException(HttpStatus.UNPROCESSABLE_ENTITY, "arquivo não é uma imagem válida");
        }

        String caminho = tipoUpload.prefixo() + UUID.randomUUID() + ".webp";
        return new UploadResponseDTO(armazenador.enviar(webp, caminho));
    }
}
