package com.github.Gregorys2s.armazenamento;

/** Resposta do {@code POST /upload}: a URL pública e direta do nosso Storage. */
public record UploadResponseDTO(String url) {
}
