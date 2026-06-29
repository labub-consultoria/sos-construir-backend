package com.github.Gregorys2s.profissionais;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.Gregorys2s.profissionais.domain.Profissional;
import com.github.Gregorys2s.profissionais.repository.ProfissionalRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Cadastro de profissional ponta-a-ponta (controller → service → repository → banco
 * real). Testcontainers Postgres 17, Flyway aplica a V1, boot com ddl-auto=validate.
 * Cada teste encoda o **porquê** da regra de negócio, não só o comportamento.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@ExtendWith(OutputCaptureExtension.class)
// Liga o @UrlDeNossoStorage: o prefixo é derivado de url + bucket (midia),
// então as URLs do payload usam STORAGE_BASE; uma URL externa é recusada com 422.
// Rate-limit OFF aqui (os muitos POSTs estourariam o limite); CORS fica ligado p/ os testes.
@TestPropertySource(properties = {
        "supabase.url=https://storage.example.com",
        "anti-abuso.enabled=false",
        "anti-abuso.cors.origins=https://app.sos.example"
})
class ProfissionalCadastroIT {

    private static final String STORAGE_BASE =
            "https://storage.example.com/storage/v1/object/public/midia/";

    // Testcontainers 2.x: org.testcontainers.postgresql.PostgreSQLContainer é
    // não-genérico (diferente do legado org.testcontainers.containers).
    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17");

    @Autowired
    MockMvc mvc;

    @Autowired
    ProfissionalRepository profissionais;

    private final ObjectMapper json = new ObjectMapper();

    @BeforeEach
    void limpar() {
        profissionais.deleteAll();
    }

    // id 14 = "Reforma de Telhado" no seed da V1.
    private static final int ID_PROFISSAO_VALIDA = 14;

    private static final String PAYLOAD_VALIDO = """
            {
              "nome": "João da Silva",
              "cpf": "12345678900",
              "data_de_nascimento": "1980-05-20",
              "telefone": "45999998888",
              "email": "joao@email.com",
              "foto_url": "https://storage.example.com/storage/v1/object/public/midia/foto.jpg",
              "endereco": {
                "cep": "85810000", "rua": "Rua X", "numero": "100",
                "complemento": "", "bairro": "Centro", "cidade": "Cascavel", "estado": "PR"
              },
              "categorias": [
                { "id_profissao": 14, "principal": true },
                { "texto": "Aplicador de epóxi", "principal": false }
              ],
              "bio": "Eletricista com mais de 12 anos de experiencia em obras residenciais.",
              "portfolio": ["https://storage.example.com/storage/v1/object/public/midia/a.jpg", "https://storage.example.com/storage/v1/object/public/midia/b.jpg"],
              "cursos": [
                { "nome": "NR-10", "instituicao": "SENAI", "inicio": 2022, "conclusao": 2023 }
              ],
              "consentimento": { "aceite": true, "data": "2026-06-23T12:00:00Z", "versao": "1.0" }
            }
            """;

    private ObjectNode payloadValido() {
        try {
            return (ObjectNode) json.readTree(PAYLOAD_VALIDO);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private ResultActions enviar(JsonNode body) throws Exception {
        return mvc.perform(post("/profissionais")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json.writeValueAsString(body)));
    }

    private ObjectNode categoria(Integer idProfissao, String texto, boolean principal) {
        ObjectNode c = json.createObjectNode();
        if (idProfissao != null) {
            c.put("id_profissao", idProfissao);
        }
        if (texto != null) {
            c.put("texto", texto);
        }
        c.put("principal", principal);
        return c;
    }

    private ArrayNode categorias(ObjectNode... itens) {
        ArrayNode a = json.createArrayNode();
        for (ObjectNode i : itens) {
            a.add(i);
        }
        return a;
    }

    // 1 — contrato feliz ponta-a-ponta
    @Test
    void cadastroCompletoValido_persisteTudoComoPendente() throws Exception {
        enviar(payloadValido())
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDENTE"))
                .andExpect(jsonPath("$.id_profissional").isNumber())
                .andExpect(jsonPath("$.bio").value("Eletricista com mais de 12 anos de experiencia em obras residenciais."))
                .andExpect(jsonPath("$.categorias.length()").value(2))
                .andExpect(jsonPath("$.cursos.length()").value(1))
                .andExpect(jsonPath("$.portfolio.length()").value(2));

        // consentimento LGPD persistido (não vai no response, conferir no banco)
        List<Profissional> todos = profissionais.findAll();
        assertThat(todos).hasSize(1);
        assertThat(todos.getFirst().getVersaoConsentimento()).isEqualTo("1.0");
        assertThat(todos.getFirst().getDataConsentimento()).isNotNull();

        // GET retorna o registro
        mvc.perform(get("/profissionais"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("PENDENTE"));
    }

    // 2 — destrava o bloqueante: categoria só com texto
    @Test
    void categoriaSoComTexto_persisteComoSugestao() throws Exception {
        ObjectNode p = payloadValido();
        p.set("categorias", categorias(categoria(null, "Aplicador de epóxi", true)));

        enviar(p)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.categorias[0].id_profissao").doesNotExist())
                .andExpect(jsonPath("$.categorias[0].texto").value("Aplicador de epóxi"))
                .andExpect(jsonPath("$.categorias[0].principal").value(true));
    }

    // 3 — id_profissao e texto juntos não pode
    @Test
    void categoriaComIdEtexto_retorna422() throws Exception {
        ObjectNode p = payloadValido();
        p.set("categorias", categorias(categoria(ID_PROFISSAO_VALIDA, "Epóxi", true)));

        enviar(p).andExpect(status().isUnprocessableEntity());
    }

    // 4 — item de categoria tem que significar algo
    @Test
    void categoriaSemIdNemTexto_retorna422() throws Exception {
        ObjectNode p = payloadValido();
        p.set("categorias", categorias(categoria(null, null, true)));

        enviar(p).andExpect(status().isUnprocessableEntity());
    }

    // 5 — exatamente uma profissão principal
    @Test
    void zeroPrincipais_retorna422() throws Exception {
        ObjectNode p = payloadValido();
        p.set("categorias", categorias(categoria(ID_PROFISSAO_VALIDA, null, false)));

        enviar(p).andExpect(status().isUnprocessableEntity());
    }

    @Test
    void duasPrincipais_retorna422() throws Exception {
        ObjectNode p = payloadValido();
        p.set("categorias", categorias(
                categoria(ID_PROFISSAO_VALIDA, null, true),
                categoria(null, "Epóxi", true)));

        enviar(p).andExpect(status().isUnprocessableEntity());
    }

    // 6 — bio alimenta a decisão de aceitação do admin
    @Test
    void bioForaDaFaixa_retorna422() throws Exception {
        ObjectNode curta = payloadValido();
        curta.put("bio", "curta demais");
        enviar(curta).andExpect(status().isUnprocessableEntity());

        ObjectNode longa = payloadValido();
        longa.put("bio", "x".repeat(401));
        enviar(longa).andExpect(status().isUnprocessableEntity());
    }

    // 7 — CPF é chave de unicidade
    @Test
    void cpfInvalido_retorna422() throws Exception {
        ObjectNode dezDigitos = payloadValido();
        dezDigitos.put("cpf", "1234567890");
        enviar(dezDigitos).andExpect(status().isUnprocessableEntity());

        ObjectNode comLetra = payloadValido();
        comLetra.put("cpf", "1234567890a");
        enviar(comLetra).andExpect(status().isUnprocessableEntity());
    }

    // 8 — front mapeia erro inline por campo
    @Test
    void camposObrigatoriosFaltando_retorna422ComCampos() throws Exception {
        ObjectNode p = payloadValido();
        p.remove("nome");
        p.remove("telefone");
        p.remove("endereco");

        enviar(p)
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.erros.nome").exists())
                .andExpect(jsonPath("$.erros.telefone").exists())
                .andExpect(jsonPath("$.erros.endereco").exists());
    }

    // 9 — catálogo não pode ter o mesmo profissional 2x
    @Test
    void cpfRepetido_retorna409() throws Exception {
        enviar(payloadValido()).andExpect(status().isCreated());

        ObjectNode outro = payloadValido();
        outro.put("email", "outro@email.com"); // muda email p/ isolar o conflito de CPF
        enviar(outro).andExpect(status().isConflict());
    }

    // 10 — email é canal de notificação único
    @Test
    void emailRepetido_retorna409() throws Exception {
        enviar(payloadValido()).andExpect(status().isCreated());

        ObjectNode outro = payloadValido();
        outro.put("cpf", "99999999999"); // muda CPF p/ isolar o conflito de email
        enviar(outro).andExpect(status().isConflict());
    }

    // 11 — front precisa de erro legível (não 500)
    @Test
    void idProfissaoInexistente_retorna422() throws Exception {
        ObjectNode p = payloadValido();
        p.set("categorias", categorias(categoria(99999, null, true)));

        enviar(p)
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.erros.categorias").exists());
    }

    // 12a — curso sem nome é inválido
    @Test
    void cursoSemNome_retorna422() throws Exception {
        ObjectNode p = payloadValido();
        ObjectNode curso = json.createObjectNode();
        curso.put("instituicao", "SENAI");
        ArrayNode cursos = json.createArrayNode();
        cursos.add(curso);
        p.set("cursos", cursos);

        enviar(p).andExpect(status().isUnprocessableEntity());
    }

    // 12b — conclusao ausente = em andamento (persiste como null)
    @Test
    void cursoSemConclusao_persisteEmAndamento() throws Exception {
        ObjectNode p = payloadValido();
        ObjectNode curso = json.createObjectNode();
        curso.put("nome", "Curso em andamento");
        curso.put("inicio", 2024);
        ArrayNode cursos = json.createArrayNode();
        cursos.add(curso);
        p.set("cursos", cursos);

        enviar(p)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.cursos[0].conclusao").doesNotExist())
                .andExpect(jsonPath("$.cursos[0].inicio").value(2024));
    }

    // 13 — limite de 6 fotos do front
    @Test
    void portfolioAcimaDoLimite_retorna422() throws Exception {
        ObjectNode p = payloadValido();
        ArrayNode urls = json.createArrayNode();
        for (int i = 0; i < 7; i++) {
            urls.add(STORAGE_BASE + i + ".jpg");
        }
        p.set("portfolio", urls);

        enviar(p).andExpect(status().isUnprocessableEntity());
    }

    // 14 — LGPD: sem aceite não cadastra
    @Test
    void semConsentimento_retorna422() throws Exception {
        ObjectNode aceiteFalso = payloadValido();
        ((ObjectNode) aceiteFalso.get("consentimento")).put("aceite", false);
        enviar(aceiteFalso).andExpect(status().isUnprocessableEntity());

        ObjectNode ausente = payloadValido();
        ausente.remove("consentimento");
        enviar(ausente).andExpect(status().isUnprocessableEntity());
    }

    // 15 — foto é opcional na V1
    @Test
    void semFotoUrl_retorna201() throws Exception {
        ObjectNode p = payloadValido();
        p.remove("foto_url");

        enviar(p).andExpect(status().isCreated());
    }

    // 16 — não aceita URL fora do nosso Storage (impede apontar imagem externa)
    @Test
    void fotoUrlForaDoNossoStorage_retorna422() throws Exception {
        ObjectNode p = payloadValido();
        p.put("foto_url", "https://evil.com/x.webp");

        enviar(p).andExpect(status().isUnprocessableEntity());
    }

    // 17 — LGPD: o log de cadastro NÃO pode vazar PII.
    // Encoda a regra como gate de CI: se alguém logar CPF/email/nome, o build quebra.
    @Test
    void cadastroValido_naoVazaPiiNoLog(CapturedOutput saida) throws Exception {
        enviar(payloadValido()).andExpect(status().isCreated());

        assertThat(saida).contains("Profissional cadastrado");   // o evento de negócio saiu
        assertThat(saida).doesNotContain("12345678900");          // cpf
        assertThat(saida).doesNotContain("joao@email.com");       // email
        assertThat(saida).doesNotContain("João da Silva");        // nome
        assertThat(saida).doesNotContain("45999998888");          // telefone
    }

    // 18 — honeypot: campo isca preenchido = bot → 422 e NADA persistido.
    @Test
    void honeypotPreenchido_retorna422EnaoPersiste() throws Exception {
        ObjectNode p = payloadValido();
        p.put("site", "http://spam.com");   // humano nunca preenche; só bot

        enviar(p).andExpect(status().isUnprocessableEntity());
        assertThat(profissionais.count()).isZero();
    }

    // 19 — honeypot vazio (caminho feliz) não é afetado pela isca.
    @Test
    void honeypotVazio_cadastraNormalmente() throws Exception {
        ObjectNode p = payloadValido();
        p.put("site", "");

        enviar(p).andExpect(status().isCreated());
    }

    // 20 — CORS: preflight da origem do front é liberado (topologia browser → Spring direto).
    @Test
    void corsPreflight_origemDoFront_liberado() throws Exception {
        mvc.perform(options("/profissionais")
                        .header("Origin", "https://app.sos.example")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://app.sos.example"));
    }

    // 21 — CORS: origem fora da allowlist é recusada (não é "*").
    @Test
    void corsPreflight_origemEstranha_recusada() throws Exception {
        mvc.perform(options("/profissionais")
                        .header("Origin", "https://evil.example")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden());
    }
}
