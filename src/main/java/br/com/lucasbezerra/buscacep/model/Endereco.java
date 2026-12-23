package br.com.lucasbezerra.buscacep.model;

public record Endereco(
        String cep,
        String logradouro,
        String complemento,
        String bairro,
        String localidade,
        String uf,
        String ddd
) {
}
