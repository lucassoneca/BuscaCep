package br.com.lucasbezerra.buscacep.exception;

/** Uma API de terceiros falhou ou demorou demais. Vira resposta 502. */
public class ServicoExternoException extends RuntimeException {
    public ServicoExternoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
