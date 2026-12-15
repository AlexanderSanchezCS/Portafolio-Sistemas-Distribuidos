import React from 'react';

// Componente reutilizable que adapta los mapas de votos a una matriz legible.
export default function MatrizVotos({ votosRecibidos }) {
  const receptores = Object.keys(votosRecibidos || {}).sort((a, b) => Number(a) - Number(b));
  const emisores = [...new Set(receptores.flatMap((id) => Object.keys(votosRecibidos[id] || {})))]
    .sort((a, b) => Number(a) - Number(b));

  return (
    <div className="consenso-tabla-scroll">
      <table className="consenso-tabla consenso-matriz">
        <thead><tr><th>Receptor ↓ / Emisor →</th>{emisores.map((id) => <th key={id}>Nodo {id}</th>)}</tr></thead>
        <tbody>
          {receptores.map((receptor) => (
            <tr key={receptor}>
              <th>Nodo {receptor}</th>
              {emisores.map((emisor) => {
                const voto = votosRecibidos[receptor]?.[emisor];
                return <td key={emisor} className={voto === 'SI' ? 'voto-si' : voto === 'NO' ? 'voto-no' : ''}>{voto || '—'}</td>;
              })}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
