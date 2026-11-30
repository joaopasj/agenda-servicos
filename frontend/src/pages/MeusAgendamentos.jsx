import { useEffect, useState } from "react";
import { api } from "../api";

export function formatarData(texto) {
  return new Date(texto).toLocaleString("pt-BR", { dateStyle: "short", timeStyle: "short" });
}

export default function MeusAgendamentos() {
  const [lista, setLista] = useState([]);
  const [msg, setMsg] = useState(null);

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
                    <button className="perigo" onClick={() => cancelar(a.id)}>Cancelar</button>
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