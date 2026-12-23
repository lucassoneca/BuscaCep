import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import Aviso from '../components/Aviso';
import CampoCep from '../components/CampoCep';
import Envelope from '../components/Envelope';
import { mensagemDoErro } from '../services/api';
import { buscarPorCep, linkDoArquivo } from '../services/cepService';
import { guardarRecente, lerRecentes, limparRecentes } from '../services/recentes';
import type { Endereco } from '../types';

const emTexto = (e: Endereco) =>
  [e.logradouro, e.bairro, `${e.localidade} - ${e.uf}`, e.cep].filter(Boolean).join(', ');

export default function PorCep() {
  // O CEP completo também vai para o endereço da página, assim dá para compartilhar o link.
  const [params, setParams] = useSearchParams();
  const [cep, setCep] = useState(() => (params.get('cep') ?? '').replace(/\D/g, '').slice(0, 8));

  const [endereco, setEndereco] = useState<Endereco | null>(null);
  const [erro, setErro] = useState('');
  const [copiado, setCopiado] = useState(false);
  const [recentes, setRecentes] = useState(lerRecentes);

  // Busca sozinho assim que o oitavo número é digitado.
  useEffect(() => {
    setEndereco(null);
    setErro('');
    setCopiado(false);
    if (cep.length < 8) return;

    let atual = true;
    buscarPorCep(cep)
      .then((encontrado) => {
        if (!atual) return;
        setEndereco(encontrado);
        setRecentes(guardarRecente(encontrado));
      })
      .catch((e) => atual && setErro(mensagemDoErro(e)));
    return () => {
      atual = false;
    };
  }, [cep]);

  const mudarCep = (valor: string) => {
    setCep(valor);
    setParams(valor.length === 8 ? { cep: valor } : {}, { replace: true });
  };

  const copiar = async () => {
    if (!endereco) return;
    try {
      await navigator.clipboard.writeText(emTexto(endereco));
      setCopiado(true);
    } catch {
      setErro('O navegador não deixou copiar. Selecione o texto do envelope e copie.');
    }
  };

  const buscando = cep.length === 8 && !endereco && !erro;

  return (
    <>
      <h1>Digite o CEP no envelope</h1>
      <Envelope endereco={endereco}>
        <CampoCep valor={cep} onChange={mudarCep} />
      </Envelope>

      <div className="retorno">
        {buscando && <Aviso>Procurando o endereço…</Aviso>}
        {erro && <Aviso tipo="erro">{erro}</Aviso>}
        {endereco && (
          <div className="acoes">
            <button className="botao botao-principal" onClick={copiar}>
              {copiado ? 'Endereço copiado' : 'Copiar endereço'}
            </button>
            <a className="botao" href={linkDoArquivo(endereco.cep)}>Baixar em JSON</a>
            <p>DDD {endereco.ddd}</p>
          </div>
        )}
      </div>

      {recentes.length > 0 && (
        <section className="lista-enderecos">
          <div className="titulo-lista">
            <h2>Suas últimas buscas</h2>
            <button className="botao-texto" onClick={() => setRecentes(limparRecentes())}>Limpar</button>
          </div>
          <ul>
            {recentes.map((item) => (
              <li key={item.cep}>
                <button onClick={() => mudarCep(item.cep.replace('-', ''))}>
                  <strong className="numero">{item.cep}</strong>
                  <span>{item.logradouro || item.localidade}</span>
                  <span>{item.localidade} - {item.uf}</span>
                </button>
              </li>
            ))}
          </ul>
        </section>
      )}
    </>
  );
}
