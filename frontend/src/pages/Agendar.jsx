
import { useEffect, useState } from "react";
import { api } from "../api";

const hoje = new Date().toLocaleDateString("sv-SE"); // AAAA-MM-DD no horário local

export default function Agendar() {
  const [servicos, setServicos] = useState([]);
  const [profissionais, setProfissionais] = useState([]);
  const [servicoId, setServicoId] = useState("");
  const [profissionalId, setProfissionalId] = useState("");
  const [data, setData] = useState("");
  const [horarios, setHorarios] = useState([]);
  const [horario, setHorario] = useState("");
  const [msg, setMsg] = useState(null);

  useEffect(() => {
    api("/servicos").then(setServicos).catch((e) => setMsg({ tipo: "erro", texto: e.message }));
    api("/profissionais").then(setProfissionais).catch((e) => setMsg({ tipo: "erro", texto: e.message }));
  }, []);

  function carregarHorarios() {
    setHorario("");
    setHorarios([]);
    if (servicoId && profissionalId && data) {
      api(`/agendamentos/horarios?profissionalId=${profissionalId}&servicoId=${servicoId}&data=${data}`)
        .then(setHorarios)
        .catch((e) => setMsg({ tipo: "erro", texto: e.message }));
    }
  }

  // eslint-disable-next-line react-hooks/exhaustive-deps
  useEffect(carregarHorarios, [servicoId, profissionalId, data]);

  async function confirmar() {
    try {
      await api("/agendamentos", {
        method: "POST",
        body: {
          servicoId: Number(servicoId),
          profissionalId: Number(profissionalId),
          dataHoraInicio: horario,
        },
      });
      setMsg({ tipo: "ok", texto: "Agendamento realizado com sucesso!" });
      carregarHorarios();
    } catch (e) {
      setMsg({ tipo: "erro", texto: e.message });
      carregarHorarios();
    }
  }

  return (
    <div className="cartao">
      <h2>Novo agendamento</h2>
      {msg && <p className={msg.tipo}>{msg.texto}</p>}

      <label>Serviço
        <select value={servicoId} onChange={(e) => setServicoId(e.target.value)}>
          <option value="">Selecione...</option>
          {servicos.map((s) => (
            <option key={s.id} value={s.id}>
              {s.nome} - {s.duracaoMinutos} min - R$ {Number(s.preco).toFixed(2)}
            </option>
          ))}
        </select>
      </label>

      <label>Profissional
        <select value={profissionalId} onChange={(e) => setProfissionalId(e.target.value)}>
          <option value="">Selecione...</option>
          {profissionais.map((p) => (
            <option key={p.id} value={p.id}>{p.nome}</option>
          ))}
        </select>
      </label>

      <label>Data
        <input type="date" min={hoje} value={data} onChange={(e) => setData(e.target.value)} />
      </label>

      {servicoId && profissionalId && data && (
        <>
          <h3>Horários disponíveis</h3>
          {horarios.length === 0 ? (
            <p>Nenhum horário disponível nesta data.</p>
          ) : (
            <div className="horarios">
              {horarios.map((h) => (
                <button type="button" key={h} className={h === horario ? "ativo" : ""} onClick={() => setHorario(h)}>
                  {h.slice(11, 16)}
                </button>
              ))}
            </div>
          )}
        </>
      )}

      <button disabled={!horario} onClick={confirmar}>Confirmar agendamento</button>
    </div>
  );
}