package br.com.lucasbezerra.buscacep.service;

import br.com.lucasbezerra.buscacep.model.Endereco;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

/** Gera o arquivo .json do endereço para download. */
@Service
public class GeradorDeArquivo {

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public byte[] gerarJson(Endereco endereco) {
        return gson.toJson(endereco).getBytes(StandardCharsets.UTF_8);
    }
}
