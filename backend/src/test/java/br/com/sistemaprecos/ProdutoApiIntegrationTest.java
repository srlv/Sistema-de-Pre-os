package br.com.sistemaprecos;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.security.test.context.support.WithMockUser;

import br.com.sistemaprecos.entity.ProdutoEntity;
import br.com.sistemaprecos.repository.ProdutoRepository;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@WithMockUser(username = "test-admin", roles = "ADMIN")
class ProdutoApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ProdutoRepository produtoRepository;

    private long categoriaId;

    @BeforeEach
    void criarCategoria() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Teste " + System.nanoTime() + "\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        categoriaId = response.get("id").asLong();
    }

    @Test
    void criaBuscaFiltraAtualizaEExcluiProduto() throws Exception {
        String body = produtoJson("Café Especial", "12.45");
        MvcResult created = mockMvc.perform(post("/api/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("Café Especial"))
                .andExpect(jsonPath("$.preco").value(12.45))
                .andExpect(jsonPath("$.categoriaId").value(categoriaId))
                .andReturn();

        long productId = objectMapper.readTree(created.getResponse().getContentAsString())
                .get("id").asLong();

        mockMvc.perform(get("/api/produtos")
                        .param("search", "café")
                        .param("categoriaId", String.valueOf(categoriaId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/produtos").param("search", "inexistente"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(put("/api/produtos/{id}", productId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(produtoJson("Café Moído", "15.00")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Café Moído"));

        mockMvc.perform(delete("/api/produtos/{id}", productId))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/produtos/{id}", productId))
                .andExpect(status().isNotFound());
    }

    @Test
    void validaCamposObrigatoriosEImpedeExcluirCategoriaEmUso() throws Exception {
        mockMvc.perform(post("/api/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\" \",\"unidade\":\"UN\",\"categoriaId\":" + categoriaId + "}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.nome").exists())
                .andExpect(jsonPath("$.fieldErrors.preco").exists());

        mockMvc.perform(post("/api/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(produtoJson("Arroz", "7.99")))
                .andExpect(status().isCreated());

        mockMvc.perform(delete("/api/categorias/{id}", categoriaId))
                .andExpect(status().isConflict());
    }

    @Test
    void criaAtualizaEExcluiCategoria() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Mercearia " + System.nanoTime() + "\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        long id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(put("/api/categorias/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Mercearia Atualizada\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Mercearia Atualizada"));

        mockMvc.perform(delete("/api/categorias/{id}", id))
                .andExpect(status().isNoContent());
    }

    @Test
    void preservaCamposCategoriaNulosDeProdutosLegados() throws Exception {
        produtoRepository.save(new ProdutoEntity("Produto legado", new BigDecimal("3.50"), "UN", null));

        mockMvc.perform(get("/api/produtos").param("search", "Produto legado"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].categoriaId").value(nullValue()))
                .andExpect(jsonPath("$[0].categoriaNome").value(nullValue()));
    }

    @Test
    void corsAceitaSomenteOrigemConfigurada() throws Exception {
        mockMvc.perform(options("/api/produtos")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));

        mockMvc.perform(options("/api/produtos")
                        .header("Origin", "https://origem-nao-autorizada.example")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    @Test
    void apiExigeAutenticacaoMasHealthCheckPermanecePublico() throws Exception {
        mockMvc.perform(get("/api/categorias").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.anonymous()))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/actuator/health").with(org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.anonymous()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/categorias").with(httpBasic("test-admin", "test-password")))
                .andExpect(status().isOk());
    }

    @Test
    void normalizaNomeDeCategoriaAntesDeVerificarDuplicidade() throws Exception {
        String name = "Unica " + System.nanoTime();
        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"" + name + "\"}"))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/categorias")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"  " + name + "  \"}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message").value("Já existe uma categoria com esse nome."));
    }

    private String produtoJson(String nome, String preco) {
        return "{\"nome\":\"" + nome + "\",\"preco\":" + preco
                + ",\"unidade\":\"UN\",\"categoriaId\":" + categoriaId + "}";
    }
}
