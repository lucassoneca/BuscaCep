import type { ReactNode } from 'react';
import type { Endereco } from '../types';
import { ESTADOS } from '../services/estados';

interface EnvelopeProps {
  endereco: Endereco | null;
  children: ReactNode;
}

/** Envelope com o selo do estado e as linhas do destinatário. */
export default function Envelope({ endereco, children }: EnvelopeProps) {
  return (
    <section className="envelope" aria-label="Envelope">
      <div className="selo" aria-hidden="true">
        <strong>{endereco?.uf ?? 'BR'}</strong>
        <span>{endereco ? ESTADOS[endereco.uf] : 'Brasil'}</span>
      </div>
      <div className="destinatario" aria-live="polite">
        <p className="linha linha-rua">{endereco && (endereco.logradouro || 'CEP único da cidade')}</p>
        <p className="linha">{endereco && [endereco.bairro, endereco.complemento].filter(Boolean).join(', ')}</p>
        <p className="linha">{endereco && `${endereco.localidade} - ${endereco.uf}`}</p>
      </div>
      {children}
    </section>
  );
}
