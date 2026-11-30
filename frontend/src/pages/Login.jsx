import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { api, salvarSessao } from "../api";

export default function Login({ aoEntrar }) {
  const [email, setEmail] = useState("");
  const [senha, setSenha] = useState("");
  const [erro, setErro] = useState("");
  const navigate = useNavigate();

  async function entrar(e) {
    e.preventDefault();
    setErro("");
    try {
      const dados = await api("/auth/login", { method: "POST", body: { email, senha } });
      salvarSessao(dados);
      aoEntrar(dados);
      navigate(dados.perfil === "ADMIN" ? "/admin" : "/agendar");
    } catch (err) {
      setErro(err.message);
    }
  }

  return (
    <form className="cartao" onSubmit={entrar} style={{ maxWidth: 400, margin: "0 auto" }}>
      <h2>Entrar</h2>
      {erro && <p className="erro">{erro}</p>}
      <label>E-mail
        <input type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
      </label>
      <label>Senha
        <input type="password" value={senha} onChange={(e) => setSenha(e.target.value)} required />
      </label>
      <button type="submit">Entrar</button>
      <p>Não tem conta? <Link to="/registro">Cadastre-se</Link></p>
    </form>
  );
}