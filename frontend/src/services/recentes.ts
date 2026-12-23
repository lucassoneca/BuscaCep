import type { Endereco } from '../types';

// As últimas consultas ficam só no navegador da pessoa, nunca no servidor.
const CHAVE = 'buscacep_recentes';
const LIMITE = 6;

export function lerRecentes(): Endereco[] {
  try {
    return JSON.parse(localStorage.getItem(CHAVE) || '[]');
  } catch {
    return [];
  }
}

export function guardarRecente(endereco: Endereco): Endereco[] {
  const lista = [endereco, ...lerRecentes().filter((item) => item.cep !== endereco.cep)].slice(0, LIMITE);
  localStorage.setItem(CHAVE, JSON.stringify(lista));
  return lista;
}

export function limparRecentes(): Endereco[] {
  localStorage.removeItem(CHAVE);
  return [];
}
