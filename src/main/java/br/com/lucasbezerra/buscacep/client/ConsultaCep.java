package br.com.lucasbezerra.buscacep.client;

import br.com.lucasbezerra.buscacep.exception.ServicoExternoException;
import br.com.lucasbezerra.buscacep.model.Endereco;
import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

/** Conversa com a API ViaCEP. É a única classe que conhece o formato dela. */
@Component
public class ConsultaCep {

    private final String enderecoBase;
    private final Duration tempoLimite;
    private final HttpClient http;
    private final Gson gson = new Gson();

    public ConsultaCep(@Value("${viacep.url}") String enderecoBase,
                       @Value("${viacep.tempo-limite}") Duration tempoLimite) {
        this.enderecoBase = enderecoBase;
        this.tempoLimite = tempoLimite;
        this.http = HttpClient.newBuilder().connectTimeout(tempoLimite).build();
    }

    /** Vazio quando o CEP tem formato certo, mas não existe. */
    @Cacheable("ceps")
    public Optional<Endereco> buscaEndereco(String cep) {
        JsonObject resposta = consultar(JsonObject.class, cep, "json");
        // Para CEP inexistente o ViaCEP responde 200 com {"erro": "true"}
        if (resposta == null || resposta.has("erro")) return Optional.empty();
        return Optional.of(gson.fromJson(resposta, Endereco.class));
    }

    @Cacheable("logradouros")
    public List<Endereco> buscaPorLogradouro(String uf, String cidade, String logradouro) {
        Endereco[] enderecos = consultar(Endereco[].class, uf, cidade, logradouro, "json");
        return enderecos == null ? List.of() : List.of(enderecos);
    }

    private <T> T consultar(Class<T> tipo, String... partes) {
        URI uri = UriComponentsBuilder.fromUriString(enderecoBase)
                .pathSegment(partes).encode().build().toUri();
        HttpRequest request = HttpRequest.newBuilder(uri).timeout(tempoLimite).build();
        try {
            HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new IOException("ViaCEP respondeu com status " + response.statusCode());
            }
            return gson.fromJson(response.body(), tipo);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw falha(e);
        } catch (IOException | JsonParseException e) {
            throw falha(e);
        }
    }

    private ServicoExternoException falha(Exception causa) {
        return new ServicoExternoException("O ViaCEP não respondeu. Tente de novo em instantes.", causa);
    }
}
