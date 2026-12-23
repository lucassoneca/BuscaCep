package br.com.lucasbezerra.buscacep.service;

import br.com.lucasbezerra.buscacep.client.ConsultaCep;
import br.com.lucasbezerra.buscacep.exception.RecursoNaoEncontradoException;
import br.com.lucasbezerra.buscacep.exception.RegraDeNegocioException;
import br.com.lucasbezerra.buscacep.model.Endereco;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;

@Service
public class CepService {

    private static final Set<String> UFS = Set.of(
            "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO", "MA", "MT", "MS", "MG", "PA",
            "PB", "PR", "PE", "PI", "RJ", "RN", "RS", "RO", "RR", "SC", "SP", "SE", "TO");

    private final ConsultaCep consultaCep;

    public CepService(ConsultaCep consultaCep) {
        this.consultaCep = consultaCep;
    }

    /** Aceita o CEP com ou sem traço. */
    public Endereco buscarPorCep(String cep) {
        if (!cep.matches("\\d{5}-?\\d{3}")) {
            throw new RegraDeNegocioException("O CEP precisa ter 8 números.");
        }
        return consultaCep.buscaEndereco(cep.replace("-", ""))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Nenhum endereço usa o CEP " + cep + "."));
    }

    public List<Endereco> buscarPorEndereco(String uf, String cidade, String logradouro) {
        if (!UFS.contains(uf)) {
            throw new RegraDeNegocioException("Escolha um estado válido.");
        }
        // Limite do próprio ViaCEP
        if (cidade.trim().length() < 3 || logradouro.trim().length() < 3) {
            throw new RegraDeNegocioException("Cidade e rua precisam ter pelo menos 3 letras.");
        }
        return consultaCep.buscaPorLogradouro(uf, cidade.trim(), logradouro.trim());
    }
}
