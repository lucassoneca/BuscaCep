interface CampoCepProps {
  valor: string;
  onChange: (digitos: string) => void;
}

/** Os quadradinhos de CEP do envelope. Por cima deles existe um campo de texto comum. */
export default function CampoCep({ valor, onChange }: CampoCepProps) {
  return (
    <div className="campo-cep">
      <label htmlFor="cep">CEP</label>
      <div className="quadros">
        {Array.from({ length: 8 }, (_, i) => (
          <span key={i} aria-hidden="true" className={i === valor.length ? 'quadro atual' : 'quadro'}>
            {valor[i]}
          </span>
        ))}
        <input
          id="cep"
          inputMode="numeric"
          autoComplete="postal-code"
          autoFocus
          value={valor}
          onChange={(e) => onChange(e.target.value.replace(/\D/g, '').slice(0, 8))}
        />
      </div>
    </div>
  );
}
