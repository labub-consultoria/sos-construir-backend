package com.github.Gregorys2s.armazenamento.internal;

import com.github.Gregorys2s.armazenamento.TipoUpload;
import com.github.Gregorys2s.armazenamento.UploadException;
import com.sksamuel.scrimage.ImmutableImage;
import com.sksamuel.scrimage.webp.WebpWriter;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Iterator;
import java.util.Set;

/**
 * A defesa forte contra arquivos maliciosos, pura e sem rede: valida o conteúdo e re-encoda para
 * WebP. O re-encode confirma que é imagem real, mata payload embutido/polyglot e
 * descarta EXIF/metadados, além de redimensionar ao teto do tipo (sem upscale).
 */
@Component
public class ProcessadorDeImagem {

    private static final Set<String> CONTENT_TYPES = Set.of("image/jpeg", "image/png");
    private static final byte[] MAGIC_JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
    private static final byte[] MAGIC_PNG =
            {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
    private static final int MAX_DIMENSAO = 10_000;       // px por lado
    private static final long MAX_AREA = 40_000_000L;     // ~40 MP (anti decompression-bomb)
    private static final int QUALIDADE_LOSSY = 80;

    public byte[] processar(byte[] conteudo, String contentType, TipoUpload tipo) {
        validarContentType(contentType);
        validarMagicBytes(conteudo, contentType);
        validarDimensoes(conteudo);
        return reencodarParaWebp(conteudo, tipo);
    }

    private void validarContentType(String contentType) {
        if (contentType == null || !CONTENT_TYPES.contains(contentType)) {
            throw new UploadException(HttpStatus.UNSUPPORTED_MEDIA_TYPE,
                    "formato não suportado (use JPEG ou PNG)");
        }
    }

    // Não confia só no header: confere os primeiros bytes contra o tipo declarado.
    private void validarMagicBytes(byte[] conteudo, String contentType) {
        byte[] esperado = "image/png".equals(contentType) ? MAGIC_PNG : MAGIC_JPEG;
        if (!comecaCom(conteudo, esperado)) {
            throw new UploadException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "arquivo não é uma imagem válida");
        }
    }

    // Lê só o cabeçalho (sem decodificar o raster) para barrar decompression-bomb.
    private void validarDimensoes(byte[] conteudo) {
        try (ImageInputStream entrada =
                     ImageIO.createImageInputStream(new ByteArrayInputStream(conteudo))) {
            Iterator<ImageReader> leitores = ImageIO.getImageReaders(entrada);
            if (!leitores.hasNext()) {
                throw new UploadException(HttpStatus.UNPROCESSABLE_ENTITY,
                        "arquivo não é uma imagem válida");
            }
            ImageReader leitor = leitores.next();
            try {
                leitor.setInput(entrada, true, true);
                int largura = leitor.getWidth(0);
                int altura = leitor.getHeight(0);
                if (largura > MAX_DIMENSAO || altura > MAX_DIMENSAO
                        || (long) largura * altura > MAX_AREA) {
                    throw new UploadException(HttpStatus.UNPROCESSABLE_ENTITY,
                            "imagem com dimensões inválidas");
                }
            } finally {
                leitor.dispose();
            }
        } catch (IOException e) {
            throw new UploadException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "arquivo não é uma imagem válida");
        }
    }

    private byte[] reencodarParaWebp(byte[] conteudo, TipoUpload tipo) {
        try {
            ImmutableImage imagem = ImmutableImage.loader().fromBytes(conteudo);
            ImmutableImage redimensionada =
                    (imagem.width > tipo.teto() || imagem.height > tipo.teto())
                            ? imagem.bound(tipo.teto(), tipo.teto())  // bound não faz upscale
                            : imagem;
            WebpWriter writer = tipo.lossless()
                    ? WebpWriter.DEFAULT.withLossless()
                    : WebpWriter.DEFAULT.withQ(QUALIDADE_LOSSY);
            return redimensionada.bytes(writer);
        } catch (IOException e) {
            throw new UploadException(HttpStatus.UNPROCESSABLE_ENTITY,
                    "arquivo não é uma imagem válida");
        }
    }

    private static boolean comecaCom(byte[] conteudo, byte[] prefixo) {
        if (conteudo == null || conteudo.length < prefixo.length) {
            return false;
        }
        for (int i = 0; i < prefixo.length; i++) {
            if (conteudo[i] != prefixo[i]) {
                return false;
            }
        }
        return true;
    }
}
