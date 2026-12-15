import React from 'react';

// Componente reutilizable para resumir los resultados de cada escenario BFT.
export default function ResumenExperimento({ resumen }) {
  return (
    <div className="consenso-tabla-scroll">
      <table className="consenso-tabla">
        <thead><tr><th>Bizantinos</th><th>Rondas con consenso</th><th>Consenso</th><th>N ≥ 3f + 1</th></tr></thead>
        <tbody>
          {resumen.map((fila) => (
            <tr key={fila.bizantinos}>
              <td>{fila.bizantinos}</td>
              <td>{fila.rondasConConsenso}</td>
              <td>{Number(fila.porcentajeConsenso).toFixed(1)}%</td>
              <td><span className={`consenso-indicador ${fila.cumpleNMayorIgual3FMas1 ? 'cumple' : 'no-cumple'}`}>
                {fila.cumpleNMayorIgual3FMas1 ? 'Sí' : 'No'}
              </span></td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
