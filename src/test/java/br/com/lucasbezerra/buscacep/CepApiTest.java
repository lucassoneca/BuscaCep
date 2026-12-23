package br.com.lucasbezerra.buscacep;

import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Testa a API inteira com um ViaCEP de mentira, sem depender da internet. */
@SpringBootTest
@AutoConfigureMockMvc
class CepApiTest {

    private static final String PAULISTA = """
            {"cep":"01310-100","logradouro":"Avenida Paulista","complemento":"de 612 a 1510 - lado par",
             "bairro":"Bela Vista","localidade":"São Paulo","uf":"SP","ddd":"11"}""";

    private static final List<String> pedidos = new CopyOnWriteArrayList<>();
    private static HttpServer viaCep;

    @Autowired
    private MockMvc mvc;

    @DynamicPropertySource
    static void apontarParaViaCepFalso(DynamicPropertyRegistry registry) throws IOException {
        viaCep = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        viaCep.createContext("/", troca -> {
            String caminho = troca.getRequestURI().getPath();
            pedidos.add(caminho);
            int status = caminho.contains("50000000") ? 500 : 200;
            String corpo = caminho.contains("99999999") ? "{\"erro\":\"true\"}"
                    : caminho.contains("Paulista") ? "[" + PAULISTA + "]" : PAULISTA;
            byte[] bytes = corpo.getBytes(StandardCharsets.UTF_8);
            troca.sendResponseHeaders(status, bytes.length);
            troca.getResponseBody().write(bytes);
            troca.close();
        });
        viaCep.start();
        registry.add("viacep.url", () -> "http://localhost:" + viaCep.getAddress().getPort());
    }

    @AfterAll
    static void desligar() {
        viaCep.stop(0);
    }

    @Test
    void devolveOEnderecoDoCep() throws Exception {
        mvc.perform(get("/api/ceps/01310-100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.logradouro").value("Avenida Paulista"))
                .andExpect(jsonPath("$.bairro").value("Bela Vista"));
    }

    @Test
    void consultaOViaCepUmaVezSoParaOMesmoCep() throws Exception {
        mvc.perform(get("/api/ceps/70040-010")).andExpect(status().isOk());
        mvc.perform(get("/api/ceps/70040010")).andExpect(status().isOk());
        assertThat(pedidos).filteredOn(p -> p.contains("70040010")).hasSize(1);
    }

    @Test
    void cepInexistenteDevolve404() throws Exception {
        mvc.perform(get("/api/ceps/99999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value(containsString("99999999")));
    }

    @Test
    void cepMalFormadoNaoChegaNoViaCep() throws Exception {
        mvc.perform(get("/api/ceps/abc")).andExpect(status().isUnprocessableEntity());
        assertThat(pedidos).noneMatch(p -> p.contains("abc"));
    }

    @Test
    void falhaDoViaCepDevolve502() throws Exception {
        mvc.perform(get("/api/ceps/50000000")).andExpect(status().isBadGateway());
    }

    @Test
    void buscaPelaRua() throws Exception {
        mvc.perform(get("/api/ceps").param("uf", "SP").param("cidade", "São Paulo").param("logradouro", "Paulista"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].cep").value("01310-100"));
    }

    @Test
    void buscaPelaRuaValidaEstadoETamanho() throws Exception {
        mvc.perform(get("/api/ceps").param("uf", "XX").param("cidade", "São Paulo").param("logradouro", "Paulista"))
                .andExpect(status().isUnprocessableEntity());
        mvc.perform(get("/api/ceps").param("uf", "SP").param("cidade", "SP").param("logradouro", "Paulista"))
                .andExpect(status().isUnprocessableEntity());
        mvc.perform(get("/api/ceps")).andExpect(status().isBadRequest());
    }

    @Test
    void baixaOArquivoJson() throws Exception {
        mvc.perform(get("/api/ceps/01310100/arquivo"))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", containsString("01310-100.json")));
    }

    @Test
    void documentacaoERotaInexistente() throws Exception {
        mvc.perform(get("/api/openapi")).andExpect(status().isOk());
        mvc.perform(get("/api/nada")).andExpect(status().isNotFound());
    }
}
