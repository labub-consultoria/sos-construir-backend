package com.github.Gregorys2s.armazenamento.internal;

import com.github.Gregorys2s.armazenamento.UploadException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

/**
 * Pina o contrato da chamada ao Supabase Storage sem rede real (MockRestServiceServer
 * — zero dep extra). Verifica método/URL/headers e a montagem da URL pública.
 */
class SupabaseStorageTest {

    private static final SupabaseProperties PROPS = new SupabaseProperties(
            "https://proj.supabase.co",
            new SupabaseProperties.Storage("KEY", "midia"));

    @Test
    void enviaComContratoCorretoEDevolveUrlPublica() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        SupabaseStorage storage = new SupabaseStorage(builder.build(), PROPS);

        server.expect(requestTo("https://proj.supabase.co/storage/v1/object/midia/perfil/x.webp"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("apikey", "KEY"))
                .andExpect(header("x-upsert", "false"))
                .andExpect(header("Content-Type", "image/webp"))
                .andRespond(withSuccess());

        String url = storage.enviar(new byte[]{1, 2, 3}, "perfil/x.webp");

        assertThat(url).isEqualTo("https://proj.supabase.co/storage/v1/object/public/midia/perfil/x.webp");
        server.verify();
    }

    @Test
    void erroDoUpstream_viraUploadException502() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer server = MockRestServiceServer.bindTo(builder).build();
        SupabaseStorage storage = new SupabaseStorage(builder.build(), PROPS);

        server.expect(requestTo("https://proj.supabase.co/storage/v1/object/midia/perfil/x.webp"))
                .andRespond(withServerError());

        assertThatThrownBy(() -> storage.enviar(new byte[]{1}, "perfil/x.webp"))
                .isInstanceOf(UploadException.class)
                .extracting(e -> ((UploadException) e).status())
                .isEqualTo(org.springframework.http.HttpStatus.BAD_GATEWAY);
    }
}
