package com.github.Gregorys2s.armazenamento.internal;

import com.github.Gregorys2s.armazenamento.UploadException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

/**
 * Impl da porta via Supabase Storage REST (proxy server-side). Sobe num
 * bucket público e devolve a URL pública direta. Falha do upstream → {@code 502}.
 */
@Component
class SupabaseStorage implements ArmazenadorDeObjetos {

    private static final Logger log = LoggerFactory.getLogger(SupabaseStorage.class);
    private static final MediaType WEBP = MediaType.valueOf("image/webp");

    private final RestClient client;
    private final SupabaseProperties props;

    // Boot 4 não auto-configura um bean RestClient.Builder; criamos o nosso.
    @Autowired
    SupabaseStorage(SupabaseProperties props) {
        this(RestClient.create(), props);
    }

    // Visível para teste: injeta um RestClient ligado ao MockRestServiceServer.
    SupabaseStorage(RestClient client, SupabaseProperties props) {
        this.client = client;
        this.props = props;
    }

    @Override
    public String enviar(byte[] conteudoWebp, String caminho) {
        String destino = props.url() + "/storage/v1/object/"
                + props.storage().bucket() + "/" + caminho;
        try {
            client.post()
                    .uri(destino)
                    // Chave nova (sb_secret_) é token opaco: vai no header `apikey`,
                    // não como Bearer JWT (senão o storage-api dá "Invalid Compact JWS").
                    .header("apikey", props.storage().secretKey())
                    .header("x-upsert", "false")
                    .contentType(WEBP)
                    .body(conteudoWebp)
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException e) {
            // Supabase respondeu não-2xx: status + corpo trazem a causa real
            // (ex.: bucket inexistente, JWT inválido, violação de RLS).
            log.warn("Upload ao Supabase recusado [{}] em {} — {}",
                    e.getStatusCode(), destino, e.getResponseBodyAsString());
            throw new UploadException(HttpStatus.BAD_GATEWAY, "falha ao armazenar o arquivo");
        } catch (RestClientException e) {
            // Não conseguiu falar com o Supabase (DNS, timeout, conexão).
            log.warn("Supabase inalcançável em {}", destino, e);
            throw new UploadException(HttpStatus.BAD_GATEWAY, "falha ao armazenar o arquivo");
        }
        log.debug("Upload OK em {}", caminho);
        return props.publicBase() + caminho;
    }
}
