import { useState } from "react";
import { BrowserRouter, Routes, Route, Navigate, Link } from "react-router-dom";
import { getSessao, limparSessao } from "./api";
import Login from "./pages/Login";
import Registro from "./pages/Registro";
import Agendar from "./pages/Agendar";
import MeusAgendamentos from "./pages/MeusAgendamentos";
import Admin from "./pages/Admin";

function Navbar({ sessao, sair }) {
  return (
    <header className="topo">
      <strong>Agenda de Serviços</strong>
      <nav>
        {sessao?.perfil === "CLIENTE" && (
          <>
            <Link to="/agendar">Agendar</Link>
            <Link to="/meus">Meus agendamentos</Link>
          </>
        )}
        {sessao?.perfil === "ADMIN" && <Link to="/admin">Painel</Link>}
        {sessao ? (
          <>
            <span>{sessao.nome}</span>
            <button onClick={sair}>Sair</button>
          </>
        ) : (
          <>
            <Link to="/login">Entrar</Link>
            <Link to="/registro">Cadastrar</Link>
          </>
        )}
      </nav>
    </header>
  );
}

export default function App() {
  const [sessao, setSessao] = useState(getSessao());

  function sair() {
    limparSessao();
    setSessao(null);
  }

  const inicio = sessao ? (sessao.perfil === "ADMIN" ? "/admin" : "/agendar") : "/login";

  return (
    <BrowserRouter>
      <Navbar sessao={sessao} sair={sair} />
      <main className="conteudo">
        <Routes>
          <Route path="/login" element={<Login aoEntrar={setSessao} />} />
          <Route path="/registro" element={<Registro aoEntrar={setSessao} />} />
          <Route path="/agendar" element={sessao ? <Agendar /> : <Navigate to="/login" />} />
          <Route path="/meus" element={sessao ? <MeusAgendamentos /> : <Navigate to="/login" />} />
          <Route path="/admin" element={sessao?.perfil === "ADMIN" ? <Admin /> : <Navigate to="/login" />} />
          <Route path="*" element={<Navigate to={inicio} />} />
        </Routes>
      </main>
    </BrowserRouter>
  );
}