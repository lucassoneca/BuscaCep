package br.com.lucasbezerra.buscacep.controller;

import br.com.lucasbezerra.buscacep.model.Endereco;
import br.com.lucasbezerra.buscacep.service.CepService;
import br.com.lucasbezerra.buscacep.service.GeradorDeArquivo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Tag(name = "CEPs")
@RestController
@RequestMapping("/api/ceps")
public class CepController {

    private final CepService service;
    private final GeradorDeArquivo geradorDeArquivo;

    public CepController(CepService service, GeradorDeArquivo geradorDeArquivo) {
        this.service = service;
        this.geradorDeArquivo = geradorDeArquivo;
    }

    @Operation(summary = "Buscar o endereço de um CEP")
    @GetMapping("/{cep}")
    public ResponseEntity<Endereco> buscarPorCep(@PathVariable String cep) {
        return ResponseEntity.ok(service.buscarPorCep(cep));
    }

    @Operation(summary = "Buscar CEPs pelo nome da rua")
    @GetMapping
    public ResponseEntity<List<Endereco>> buscarPorEndereco(
            @RequestParam String uf, @RequestParam String cidade, @RequestParam String logradouro) {
        return ResponseEntity.ok(service.buscarPorEndereco(uf, cidade, logradouro));
    }

    @Operation(summary = "Baixar o endereço em um arquivo JSON")
    @GetMapping("/{cep}/arquivo")
    public ResponseEntity<byte[]> baixarArquivo(@PathVariable String cep) {
        Endereco endereco = service.buscarPorCep(cep);
        String anexo = ContentDisposition.attachment().filename(endereco.cep() + ".json").build().toString();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, anexo)
                .contentType(MediaType.APPLICATION_JSON)
                .body(geradorDeArquivo.gerarJson(endereco));
    }
}
