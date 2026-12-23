package br.com.lucasbezerra.buscacep.dto;

import java.time.Instant;

/** Formato único de todos os erros da API. */
public record ErroResponse(int status, String mensagem, String caminho, Instant momento) {
}
