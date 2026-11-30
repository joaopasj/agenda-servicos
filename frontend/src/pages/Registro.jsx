import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { api, salvarSessao } from "../api";

export default function Registro({ aoEntrar }) {
  const [form, setForm] = useState({ nome: "", email: "", telefone: "", senha: "" });
  const [erro, setErro] = useState("");
  const navigate = useNavigate();

  function mudar(campo, valor) {
    setForm({ ...form, [campo]: valor });
  }

  async function cadastrar(e) {
    e.preventDefault();
    setErro("");
    try {
      const dados = await api("/auth/registro", { method: "POST", body: form });
      salvarSessao(dados);
      aoEntrar(dados);
      navigate("/agendar");
    } catch (err) {
      setErro(err.message);
    }
  }

  return (
    <form className="cartao" onSubmit={cadastrar} style={{ maxWidth: 400, margin: "0 auto" }}>
      <h2>Criar conta</h2>
      {erro && <p className="erro">{erro}</p>}
      <label>Nome
        <input value={form.nome} onChange={(e) => mudar("nome", e.target.value)} required />
      </label>
      <label>E-mail
        <input type="email" value={form.email} onChange={(e) => mudar("email", e.target.value)} required />
      </label>
      <label>Telefone
        <input value={form.telefone} onChange={(e) => mudar("telefone", e.target.value)} />
      </label>
      <label>Senha (mínimo 6 caracteres)
        <input type="password" value={form.senha} onChange={(e) => mudar("senha", e.target.value)} required />
      </label>
      <button type="submit">Cadastrar</button>
      <p>Já tem conta? <Link to="/login">Entrar</Link></p>
    </form>
  );
}