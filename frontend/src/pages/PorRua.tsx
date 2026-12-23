import { useState } from 'react';
import { Link } from 'react-router-dom';
import Aviso from '../components/Aviso';
import { mensagemDoErro } from '../services/api';
import { buscarPorRua } from '../services/cepService';
import { ESTADOS } from '../services/estados';
import type { Endereco } from '../types';

export default function PorRua() {
  const [form, setForm] = useState({ uf: 'SP', cidade: '', logradouro: '' });
  const [resultados, setResultados] = useState<Endereco[] | null>(null);
  const [erro, setErro] = useState('');
  const [buscando, setBuscando] = useState(false);

  const mudar = (e: React.ChangeEvent<HTMLInputElement | HTMLSelectElement>) =>
    setForm({ ...form, [e.target.name]: e.target.value });

  const buscar = async (e: React.FormEvent) => {
    e.preventDefault();
    setErro('');
    setResultados(null);
    setBuscando(true);
    try {
      setResultados(await buscarPorRua(form.uf, form.cidade, form.logradouro));
    } catch (falha) {
      setErro(mensagemDoErro(falha));
    } finally {
      setBuscando(false);
    }
  };

  return (
    <>
      <h1>Descubra o CEP de uma rua</h1>
      <form className="form-rua" onSubmit={buscar}>
        <div className="campo">
          <label htmlFor="uf">Estado</label>
          <select id="uf" name="uf" value={form.uf} onChange={mudar}>
            {Object.entries(ESTADOS).map(([sigla, nome]) => <option key={sigla} value={sigla}>{nome}</option>)}
          </select>
        </div>
        <div className="campo">
          <label htmlFor="cidade">Cidade</label>
          <input id="cidade" name="cidade" required minLength={3} value={form.cidade} onChange={mudar} />
        </div>
        <div className="campo">
          <label htmlFor="logradouro">Rua ou avenida</label>
          <input id="logradouro" name="logradouro" required minLength={3} value={form.logradouro} onChange={mudar} />
        </div>
        <button className="botao botao-principal" disabled={buscando}>{buscando ? 'Buscando…' : 'Buscar CEP'}</button>
      </form>

      <div className="retorno">
        {erro && <Aviso tipo="erro">{erro}</Aviso>}
        {resultados?.length === 0 && (
          <Aviso>Nenhuma rua encontrada. Confira a cidade ou use só uma parte do nome, como "Paulista".</Aviso>
        )}
      </div>

      {resultados && resultados.length > 0 && (
        <section className="lista-enderecos">
          <div className="titulo-lista">
            <h2>{resultados.length === 1 ? '1 CEP encontrado' : `${resultados.length} CEPs encontrados`}</h2>
          </div>
          <ul>
            {resultados.map((item) => (
              <li key={item.cep}>
                <Link to={`/?cep=${item.cep.replace('-', '')}`}>
                  <strong className="numero">{item.cep}</strong>
                  <span>{item.logradouro}{item.complemento && `, ${item.complemento}`}</span>
                  <span>{item.bairro}</span>
                </Link>
              </li>
            ))}
          </ul>
          {resultados.length === 50 && <p className="limite">O ViaCEP mostra no máximo 50 resultados por busca.</p>}
        </section>
      )}
    </>
  );
}
