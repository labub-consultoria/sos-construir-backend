package com.github.Gregorys2s.armazenamento.internal;

import com.github.Gregorys2s.armazenamento.TipoUpload;
import com.github.Gregorys2s.armazenamento.UploadException;
import com.sksamuel.scrimage.ImmutableImage;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * O coração da defesa: validação + re-encode WebP, pura e sem rede. Cada teste
 * diz o porquê do comportamento. Gera as imagens na hora — sem fixtures binárias.
 */
class ProcessadorDeImagemTest {

    private final ProcessadorDeImagem processador = new ProcessadorDeImagem();

    // 1 — caminho feliz: o re-encode realmente produz um WebP.
    @Test
    void jpegValido_viraWebp() {
        byte[] saida = processador.processar(jpeg(400, 400), "image/jpeg", TipoUpload.PORTFOLIO);

        assertThat(assinatura(saida, 0)).isEqualTo("RIFF");
        assertThat(assinatura(saida, 8)).isEqualTo("WEBP");
    }

    // 2 — logo é re-encodado lossless (preserva transparência/bordas) e sem upscale.
    @Test
    void pngComAlpha_logo_viraWebpNoTamanhoOriginal() throws IOException {
        byte[] saida = processador.processar(png(300, 300, true), "image/png", TipoUpload.LOGO_EMPRESA);

        ImmutableImage gerada = ImmutableImage.loader().fromBytes(saida);
        assertThat(gerada.width).isEqualTo(300);
        assertThat(gerada.height).isEqualTo(300);
    }

    // 3 — whitelist de Content-Type.
    @Test
    void contentTypeForaDaWhitelist_415() {
        assertThat(statusDe(() -> processador.processar(jpeg(50, 50), "image/gif", TipoUpload.PORTFOLIO)))
                .isEqualTo(HttpStatus.UNSUPPORTED_MEDIA_TYPE);
    }

    // 4 — magic bytes pegam o disfarce (texto se passando por jpeg).
    @Test
    void bytesNaoSaoImagem_422() {
        byte[] texto = "isto nao e uma imagem".getBytes(StandardCharsets.UTF_8);
        assertThat(statusDe(() -> processador.processar(texto, "image/jpeg", TipoUpload.PORTFOLIO)))
                .isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
    }

    // 6 — anti decompression-bomb: rejeita pela dimensão, sem decodificar o raster.
    @Test
    void dimensaoAcimaDoTeto_422() {
        assertThat(statusDe(() -> processador.processar(png(10_001, 1, false), "image/png", TipoUpload.PORTFOLIO)))
                .isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
    }

    // 7 — não inventa pixel: imagem menor que o teto sai no tamanho original.
    @Test
    void imagemMenorQueOTeto_naoFazUpscale() throws IOException {
        byte[] saida = processador.processar(jpeg(300, 300), "image/jpeg", TipoUpload.PORTFOLIO);

        ImmutableImage gerada = ImmutableImage.loader().fromBytes(saida);
        assertThat(gerada.width).isEqualTo(300);
        assertThat(gerada.height).isEqualTo(300);
    }

    // --- helpers ---

    private static HttpStatus statusDe(org.assertj.core.api.ThrowableAssert.ThrowingCallable acao) {
        try {
            acao.call();
        } catch (UploadException e) {
            return e.status();
        } catch (Throwable t) {
            throw new AssertionError("esperava UploadException, veio " + t, t);
        }
        throw new AssertionError("esperava UploadException, nada foi lançado");
    }

    private static String assinatura(byte[] bytes, int offset) {
        return new String(bytes, offset, 4, StandardCharsets.US_ASCII);
    }

    private static byte[] jpeg(int largura, int altura) {
        return escrever(desenhar(largura, altura, BufferedImage.TYPE_INT_RGB), "jpeg");
    }

    private static byte[] png(int largura, int altura, boolean alpha) {
        int tipo = alpha ? BufferedImage.TYPE_INT_ARGB : BufferedImage.TYPE_INT_RGB;
        return escrever(desenhar(largura, altura, tipo), "png");
    }

    private static BufferedImage desenhar(int largura, int altura, int tipo) {
        BufferedImage img = new BufferedImage(largura, altura, tipo);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.BLUE);
        g.fillRect(0, 0, largura, altura);
        g.dispose();
        return img;
    }

    private static byte[] escrever(BufferedImage img, String formato) {
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ImageIO.write(img, formato, out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }
}
