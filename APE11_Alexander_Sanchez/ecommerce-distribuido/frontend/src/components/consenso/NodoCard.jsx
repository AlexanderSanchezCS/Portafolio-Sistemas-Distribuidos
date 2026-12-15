import React from 'react';

// Componente reutilizable para presentar el estado y acciones de cada nodo.
export default function NodoCard({ nodo, esCoordinador, marcado, onCaer, onAlternar, deshabilitado }) {
  return (
    <article className={`consenso-nodo-card ${esCoordinador ? 'es-coordinador' : ''}`}>
      <div className="consenso-nodo-titulo">
        <h3>Nodo {nodo.id}</h3>
        {esCoordinador && <span className="consenso-coordinador">Coordinador</span>}
      </div>
      <p>Estado: <strong>{nodo.estado}</strong></p>
      <p>Comportamiento: <strong>{nodo.comportamiento}</strong></p>
      {nodo.estado === 'ACTIVO' && (
        <div className="consenso-nodo-acciones">
          <label><input type="checkbox" checked={marcado} disabled={deshabilitado} onChange={() => onAlternar(nodo.id)} /> Bizantino</label>
          <button type="button" className="consenso-link-button" disabled={deshabilitado} onClick={() => onCaer(nodo.id)}>
            Simular caída
          </button>
        </div>
      )}
    </article>
  );
}
