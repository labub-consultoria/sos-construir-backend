package com.github.Gregorys2s.armazenamento;

import com.github.Gregorys2s.armazenamento.internal.ArmazenadorDeObjetos;
import com.github.Gregorys2s.armazenamento.internal.ProcessadorDeImagem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Orquestração do {@code POST /upload} e mapeamento de erros. O processador e o
 * armazenador são mockados — o processamento real é coberto pelo
 * {@code ProcessadorDeImagemTest}; aqui o foco é o fluxo e os status do contrato.
 */
class UploadControllerTest {

    private final ProcessadorDeImagem processador = mock(ProcessadorDeImagem.class);
    private final ArmazenadorDeObjetos armazenador = mock(ArmazenadorDeObjetos.class);
    private MockMvc mvc;

    @BeforeEach
    void setup() {
        mvc = MockMvcBuilders
                .standaloneSetup(new UploadController(processador, armazenador))
                .setControllerAdvice(new ArmazenamentoExceptionHandler())
                .build();
    }

    private MockMultipartFile arquivo() {
        return new MockMultipartFile("arquivo", "foto.jpg", "image/jpeg", new byte[]{1, 2, 3});
    }

    // 8 — caminho feliz: devolve a URL do armazenador; o caminho usa o prefixo do tipo.
    @Test
    void uploadValido_201ComUrlECaminhoDoTipo() throws Exception {
        byte[] webp = {'R', 'I', 'F', 'F'};
        when(processador.processar(any(), eq("image/jpeg"), eq(TipoUpload.FOTO_PERFIL))).thenReturn(webp);
        when(armazenador.enviar(any(), anyString())).thenReturn("https://x/public/midia/perfil/abc.webp");

        mvc.perform(multipart("/upload").file(arquivo()).param("tipo", "foto-perfil"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.url").value("https://x/public/midia/perfil/abc.webp"));

        ArgumentCaptor<String> caminho = ArgumentCaptor.forClass(String.class);
        verify(armazenador).enviar(eq(webp), caminho.capture());
        assertThat(caminho.getValue()).startsWith("perfil/").endsWith(".webp");
    }

    // 9 — tipo inválido nem chega ao processamento.
    @Test
    void tipoInvalido_400() throws Exception {
        mvc.perform(multipart("/upload").file(arquivo()).param("tipo", "banana"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());

        verify(processador, never()).processar(any(), any(), any());
    }

    // 10 — arquivo ausente no multipart.
    @Test
    void arquivoAusente_400() throws Exception {
        mvc.perform(multipart("/upload").param("tipo", "foto-perfil"))
                .andExpect(status().isBadRequest());
    }

    // 12 — falha do upstream (Supabase) vira 502, sem vazar stacktrace.
    @Test
    void falhaNoArmazenador_502() throws Exception {
        when(processador.processar(any(), any(), any())).thenReturn(new byte[]{1});
        when(armazenador.enviar(any(), anyString()))
                .thenThrow(new UploadException(HttpStatus.BAD_GATEWAY, "falha ao armazenar o arquivo"));

        mvc.perform(multipart("/upload").file(arquivo()).param("tipo", "portfolio"))
                .andExpect(status().isBadGateway())
                .andExpect(jsonPath("$.erro").value("falha ao armazenar o arquivo"));
    }
}
