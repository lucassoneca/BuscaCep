import { apiRequest } from './api';
import type { Endereco } from '../types';

export const buscarPorCep = (cep: string) => apiRequest<Endereco>(`/ceps/${cep}`);

export const buscarPorRua = (uf: string, cidade: string, logradouro: string) =>
  apiRequest<Endereco[]>(`/ceps?${new URLSearchParams({ uf, cidade, logradouro })}`);

export const linkDoArquivo = (cep: string) => `/api/ceps/${cep}/arquivo`;
