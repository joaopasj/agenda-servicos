import { useEffect, useState } from "react";
import { api } from "../api";
import { formatarData } from "./MeusAgendamentos";

export default function Admin() {
  const [aba, setAba] = useState("agendamentos");

  return (
    <div>
      <div className="linha" style={{ marginBottom: 16 }}>
        <button className={aba === "agendamentos" ? "" : "cinza"} onClick={() => setAba("agendamentos")}>
          Agendamentos
        </button>
        <button className={aba === "servicos" ? "" : "cinza"} onClick={() => setAba("servicos")}>
          Serviços
        </button>
        <button className={aba === "profissionais" ? "" : "cinza"} onClick={() => setAba("profissionais")}>
          Profissionais
        </button>
        <button className={aba === "relatorio" ? "" : "cinza"} onClick={() => setAba("relatorio")}>
          Relatório
        </button>
      </div>
      {aba === "agendamentos" && <Agendamentos />}
      {aba === "servicos" && <Servicos />}
      {aba === "profissionais" && <Profissionais />}
      {aba === "relatorio" && <Relatorio />}
    </div>
  );
}

function Agendamentos() {
  const [lista, setLista] = useState([]);
  const [profissionais, setProfissionais] = useState([]);
  const [filtros, setFiltros] = useState({ profissionalId: "", status: "", data: "" });
  const [msg, setMsg] = useState(null);

  useEffect(() => {
    api("/profissionais").then(setProfissionais).catch(() => {});
  }, []);

  function carregar() {
    const params = new URLSearchParams();
    Object.entries(filtros).forEach(([chave, valor]) => {
      if (valor) params.append(chave, valor);
    });
    api(`/agendamentos?${params.toString()}`)
      .then(setLista)
      .catch((e) => setMsg({ tipo: "erro", texto: e.message }));
  }

  useEffect(carregar, [filtros]);

  async function acao(id, tipo) {
    try {
      await api(`/agendamentos/${id}/${tipo}`, { method: "PATCH" });
      setMsg({ tipo: "ok", texto: tipo === "concluir" ? "Agendamento concluído." : "Agendamento cancelado." });
    } catch (e) {
      setMsg({ tipo: "erro", texto: e.message });
    }
    carregar();
  }

  const contar = (status) => lista.filter((a) => a.status === status).length;
  const faturamento = lista
    .filter((a) => a.status !== "CANCELADO")
    .reduce((soma, a) => soma + Number(a.precoCobrado), 0);

  return (
    <>
      <div className="cartao">
        <h2>Resumo</h2>
        <div className="linha">
          <div><strong>{lista.length}</strong><br />Total</div>
          <div><strong>{contar("AGENDADO")}</strong><br />Agendados</div>
          <div><strong>{contar("CONCLUIDO")}</strong><br />Concluídos</div>
          <div><strong>{contar("CANCELADO")}</strong><br />Cancelados</div>
          <div><strong>R$ {faturamento.toFixed(2)}</strong><br />Faturamento previsto</div>
        </div>
      </div>

      <div className="cartao">
        <h2>Agendamentos</h2>
        {msg && <p className={msg.tipo}>{msg.texto}</p>}

        <div className="linha">
          <label>Profissional
            <select value={filtros.profissionalId}
                    onChange={(e) => setFiltros({ ...filtros, profissionalId: e.target.value })}>
              <option value="">Todos</option>
              {profissionais.map((p) => <option key={p.id} value={p.id}>{p.nome}</option>)}
            </select>
          </label>
          <label>Status
            <select value={filtros.status} onChange={(e) => setFiltros({ ...filtros, status: e.target.value })}>
              <option value="">Todos</option>
              <option value="AGENDADO">Agendado</option>
              <option value="CONCLUIDO">Concluído</option>
              <option value="CANCELADO">Cancelado</option>
            </select>
          </label>
          <label>Data
            <input type="date" value={filtros.data} onChange={(e) => setFiltros({ ...filtros, data: e.target.value })} />
          </label>
        </div>
        <button className="cinza" onClick={() => setFiltros({ profissionalId: "", status: "", data: "" })}>
          Limpar filtros
        </button>

        {lista.length === 0 ? (
          <p>Nenhum agendamento encontrado.</p>
        ) : (
          <table style={{ marginTop: 16 }}>
            <thead>
              <tr><th>Data</th><th>Cliente</th><th>Serviço</th><th>Profissional</th><th>Valor</th><th>Status</th><th></th></tr>
            </thead>
            <tbody>
              {lista.map((a) => (
                <tr key={a.id}>
                  <td>{formatarData(a.dataHoraInicio)}</td>
                  <td>{a.clienteNome}</td>
                  <td>{a.servicoNome}</td>
                  <td>{a.profissionalNome}</td>
                  <td>R$ {Number(a.precoCobrado).toFixed(2)}</td>
                  <td><span className={`status ${a.status}`}>{a.status}</span></td>
                  <td>
                    {a.status === "AGENDADO" && (
                      <div className="linha">
                        <button className="verde" onClick={() => acao(a.id, "concluir")}>Concluir</button>
                        <button className="perigo" onClick={() => acao(a.id, "cancelar")}>Cancelar</button>
                      </div>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </>
  );
}

const servicoVazio = { nome: "", descricao: "", duracaoMinutos: "", preco: "" };

function Servicos() {
  const [lista, setLista] = useState([]);
  const [form, setForm] = useState(servicoVazio);
  const [editando, setEditando] = useState(null);
  const [msg, setMsg] = useState(null);

  function carregar() {
    api("/servicos").then(setLista).catch((e) => setMsg({ tipo: "erro", texto: e.message }));
  }

  useEffect(carregar, []);

  function mudar(campo, valor) {
    setForm({ ...form, [campo]: valor });
  }

  async function salvar(e) {
    e.preventDefault();
    const body = {
      nome: form.nome,
      descricao: form.descricao,
      duracaoMinutos: Number(form.duracaoMinutos),
      preco: Number(form.preco),
    };
    try {
      if (editando) {
        await api(`/servicos/${editando}`, { method: "PUT", body });
      } else {
        await api("/servicos", { method: "POST", body });
      }
      setMsg({ tipo: "ok", texto: editando ? "Serviço atualizado." : "Serviço cadastrado." });
      setForm(servicoVazio);
      setEditando(null);
      carregar();
    } catch (err) {
      setMsg({ tipo: "erro", texto: err.message });
    }
  }

  function editar(s) {
    setEditando(s.id);
    setForm({ nome: s.nome, descricao: s.descricao ?? "", duracaoMinutos: s.duracaoMinutos, preco: s.preco });
  }

  async function desativar(id) {
    if (!window.confirm("Desativar este serviço?")) return;
    try {
      await api(`/servicos/${id}`, { method: "DELETE" });
      setMsg({ tipo: "ok", texto: "Serviço desativado." });
    } catch (err) {
      setMsg({ tipo: "erro", texto: err.message });
    }
    carregar();
  }

  return (
    <div className="cartao">
      <h2>Serviços</h2>
      {msg && <p className={msg.tipo}>{msg.texto}</p>}

      <form onSubmit={salvar}>
        <div className="linha">
          <label>Nome
            <input value={form.nome} onChange={(e) => mudar("nome", e.target.value)} required />
          </label>
          <label>Descrição
            <input value={form.descricao} onChange={(e) => mudar("descricao", e.target.value)} />
          </label>
          <label>Duração (min)
            <input type="number" min="1" value={form.duracaoMinutos}
                   onChange={(e) => mudar("duracaoMinutos", e.target.value)} required />
          </label>
          <label>Preço (R$)
            <input type="number" min="0.01" step="0.01" value={form.preco}
                   onChange={(e) => mudar("preco", e.target.value)} required />
          </label>
        </div>
        <button type="submit">{editando ? "Salvar alterações" : "Cadastrar serviço"}</button>{" "}
        {editando && (
          <button type="button" className="cinza" onClick={() => { setEditando(null); setForm(servicoVazio); }}>
            Cancelar edição
          </button>
        )}
      </form>

      <table style={{ marginTop: 16 }}>
        <thead>
          <tr><th>Nome</th><th>Descrição</th><th>Duração</th><th>Preço</th><th></th></tr>
        </thead>
        <tbody>
          {lista.map((s) => (
            <tr key={s.id}>
              <td>{s.nome}</td>
              <td>{s.descricao}</td>
              <td>{s.duracaoMinutos} min</td>
              <td>R$ {Number(s.preco).toFixed(2)}</td>
              <td>
                <div className="linha">
                  <button onClick={() => editar(s)}>Editar</button>
                  <button className="perigo" onClick={() => desativar(s.id)}>Desativar</button>
                </div>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

const profissionalVazio = { nome: "", especialidade: "" };

function Profissionais() {
  const [lista, setLista] = useState([]);
  const [form, setForm] = useState(profissionalVazio);
  const [editando, setEditando] = useState(null);
  const [msg, setMsg] = useState(null);

  function carregar() {
    api("/profissionais").then(setLista).catch((e) => setMsg({ tipo: "erro", texto: e.message }));
  }

  useEffect(carregar, []);

  async function salvar(e) {
    e.preventDefault();
    try {
      if (editando) {
        await api(`/profissionais/${editando}`, { method: "PUT", body: form });
      } else {
        await api("/profissionais", { method: "POST", body: form });
      }
      setMsg({ tipo: "ok", texto: editando ? "Profissional atualizado." : "Profissional cadastrado." });
      setForm(profissionalVazio);
      setEditando(null);
      carregar();
    } catch (err) {
      setMsg({ tipo: "erro", texto: err.message });
    }
  }

  function editar(p) {
    setEditando(p.id);
    setForm({ nome: p.nome, especialidade: p.especialidade ?? "" });
  }

  async function desativar(id) {
    if (!window.confirm("Desativar este profissional?")) return;
    try {
      await api(`/profissionais/${id}`, { method: "DELETE" });
      setMsg({ tipo: "ok", texto: "Profissional desativado." });
    } catch (err) {
      setMsg({ tipo: "erro", texto: err.message });
    }
    carregar();
  }

  return (
    <div className="cartao">
      <h2>Profissionais</h2>
      {msg && <p className={msg.tipo}>{msg.texto}</p>}

      <form onSubmit={salvar}>
        <div className="linha">
          <label>Nome
            <input value={form.nome} onChange={(e) => setForm({ ...form, nome: e.target.value })} required />
          </label>
          <label>Especialidade
            <input value={form.especialidade}
                   onChange={(e) => setForm({ ...form, especialidade: e.target.value })} />
          </label>
        </div>
        <button type="submit">{editando ? "Salvar alterações" : "Cadastrar profissional"}</button>{" "}
        {editando && (
          <button type="button" className="cinza"
                  onClick={() => { setEditando(null); setForm(profissionalVazio); }}>
            Cancelar edição
          </button>
        )}
      </form>

      <table style={{ marginTop: 16 }}>
        <thead>
          <tr><th>Nome</th><th>Especialidade</th><th></th></tr>
        </thead>
        <tbody>
          {lista.map((p) => (
            <tr key={p.id}>
              <td>{p.nome}</td>
              <td>{p.especialidade}</td>
              <td>
                <div className="linha">
                  <button onClick={() => editar(p)}>Editar</button>
                  <button className="perigo" onClick={() => desativar(p.id)}>Desativar</button>
                </div>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

function Barras({ titulo, itens }) {
  const maximo = Math.max(...itens.map((i) => Number(i.total)), 1);
  return (
    <div className="cartao">
      <h3>{titulo}</h3>
      {itens.length === 0 && <p>Sem dados no período.</p>}
      {itens.map((i) => (
        <div key={i.nome}>
          <div>{i.nome}: <strong>R$ {Number(i.total).toFixed(2)}</strong> ({i.quantidade} agendamento(s))</div>
          <div className="barra-fundo">
            <div className="barra" style={{ width: `${(Number(i.total) / maximo) * 100}%` }} />
          </div>
        </div>
      ))}
    </div>
  );
}

function Relatorio() {
  const [periodo, setPeriodo] = useState({ de: "", ate: "" });
  const [dados, setDados] = useState(null);
  const [erro, setErro] = useState("");

  useEffect(() => {
    const params = new URLSearchParams();
    if (periodo.de) params.append("de", periodo.de);
    if (periodo.ate) params.append("ate", periodo.ate);
    api(`/relatorios/faturamento?${params.toString()}`)
      .then((d) => { setDados(d); setErro(""); })
      .catch((e) => setErro(e.message));
  }, [periodo]);

  return (
    <>
      <div className="cartao">
        <h2>Relatório de faturamento</h2>
        <p>Considera agendamentos ativos e concluídos (cancelados ficam de fora).</p>
        {erro && <p className="erro">{erro}</p>}
        <div className="linha">
          <label>De
            <input type="date" value={periodo.de} onChange={(e) => setPeriodo({ ...periodo, de: e.target.value })} />
          </label>
          <label>Até
            <input type="date" value={periodo.ate} onChange={(e) => setPeriodo({ ...periodo, ate: e.target.value })} />
          </label>
        </div>
        {dados && (
          <p>
            Total: <strong>R$ {Number(dados.totalGeral).toFixed(2)}</strong> em {dados.totalAgendamentos} agendamento(s)
          </p>
        )}
      </div>
      {dados && (
        <>
          <Barras titulo="Por serviço" itens={dados.porServico} />
          <Barras titulo="Por profissional" itens={dados.porProfissional} />
        </>
      )}
    </>
  );
}