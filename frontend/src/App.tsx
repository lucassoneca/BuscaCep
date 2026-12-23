import { BrowserRouter, Navigate, NavLink, Route, Routes } from 'react-router-dom';
import PorCep from './pages/PorCep';
import PorRua from './pages/PorRua';

export default function App() {
  return (
    <BrowserRouter>
      <header className="topo">
        <span className="marca">BuscaCEP</span>
        <nav aria-label="Tipo de busca">
          <NavLink to="/" end>Pelo CEP</NavLink>
          <NavLink to="/rua">Pela rua</NavLink>
        </nav>
      </header>
      <main>
        <Routes>
          <Route path="/" element={<PorCep />} />
          <Route path="/rua" element={<PorRua />} />
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </main>
      <footer>
        Endereços da API pública <a href="https://viacep.com.br">ViaCEP</a>. <a href="/api/docs">Documentação da API</a>
      </footer>
    </BrowserRouter>
  );
}
