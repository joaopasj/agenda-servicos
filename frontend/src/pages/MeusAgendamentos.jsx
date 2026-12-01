import { useEffect, useState } from "react";
import { api } from "../api";

export function formatarData(texto) {
  return new Date(texto).toLocaleString("pt-BR", { dateStyle: "short", timeStyle: "short" });
}

const hoje = new Date().toLocaleDateString("sv-SE");

function PainelReagendar({ agendamento, aoConcluir, aoFechar, aoErro }) {
  const [data, setData] = useState("");
  const [horarios, setHorarios] = useState([]);
  const [horario, setHorario] = useState("");

  useEffect(() => {
    setHorario("");
    setHorarios([]);
    if (data) {
      api(`/agendamentos/horarios?profissionalId=${agendamento.profissionalId}&servicoId=${agendamento.servicoId}&data=${data}`)
        .then(setHorarios)
        .catch((e) => aoErro(e.message));
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [data]);

  async function confirmar() {
    try {
      await api(`/agendamentos/${agendamento.id}/reagendar`, {
        method: "PATCH",
        body: { dataHoraInicio: horario },
      });
      aoConcluir();
    } catch (e) {
      aoErro(e.message);
    }
  }

  return (
    <div className="cartao" style={{ background: "#f8fafc" }}>
      <h3>Reagendar: {agendamento.servicoNome} com {agendamento.profissionalNome}</h3>
      <p>Horário atual: {formatarData(agendamento.dataHoraInicio)}</p>
      <label>Nova data
        <input type="date" min={hoje} value={data} onChange={(e) => setData(e.target.value)} />
      </label>
      {data && (horarios.length === 0 ? (
        <p>Nenhum horário disponível nesta data.</p>
      ) : (
        <div className="horarios">
          {horarios.map((h) => (
            <button type="button" key={h} className={h === horario ? "ativo" : ""} onClick={() => setHorario(h)}>
              {h.slice(11, 16)}
            </button>
          ))}
        </div>
      ))}
      <button disabled={!horario} onClick={confirmar}>Confirmar novo horário</button>{" "}
      <button className="cinza" onClick={aoFechar}>Fechar</button>
    </div>
  );
}

export default function MeusAgendamentos() {
  const [lista, setLista] = useState([]);
  const [msg, setMsg] = useState(null);
  const [reagendando, setReagendando] = useState(null);

  function carregar() {
    api("/agendamentos/meus").then(setLista).catch((e) => setMsg({ tipo: "erro", texto: e.message }));
  }

  useEffect(carregar, []);

  async function cancelar(id) {
    try {
      await api(`/agendamentos/${id}/cancelar`, { method: "PATCH" });
      setMsg({ tipo: "ok", texto: "Agendamento cancelado." });
    } catch (e) {
      setMsg({ tipo: "erro", texto: e.message });
    }
    carregar();
  }

  return (
    <div className="cartao">
      <h2>Meus agendamentos</h2>
      {msg && <p className={msg.tipo}>{msg.texto}</p>}

      {reagendando && (
        <PainelReagendar
          agendamento={reagendando}
          aoErro={(texto) => setMsg({ tipo: "erro", texto })}
          aoFechar={() => setReagendando(null)}
          aoConcluir={() => {
            setReagendando(null);
            setMsg({ tipo: "ok", texto: "Agendamento reagendado com sucesso." });
            carregar();
          }}
        />
      )}

      {lista.length === 0 ? (
        <p>Você ainda não tem agendamentos.</p>
      ) : (
        <table>
          <thead>
            <tr><th>Data</th><th>Serviço</th><th>Profissional</th><th>Valor</th><th>Status</th><th></th></tr>
          </thead>
          <tbody>
            {lista.map((a) => (
              <tr key={a.id}>
                <td>{formatarData(a.dataHoraInicio)}</td>
                <td>{a.servicoNome}</td>
                <td>{a.profissionalNome}</td>
                <td>R$ {Number(a.precoCobrado).toFixed(2)}</td>
                <td><span className={`status ${a.status}`}>{a.status}</span></td>
                <td>
                  {a.status === "AGENDADO" && (
                    <div className="linha">
                      <button onClick={() => { setMsg(null); setReagendando(a); }}>Reagendar</button>
                      <button className="perigo" onClick={() => cancelar(a.id)}>Cancelar</button>
                    </div>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}