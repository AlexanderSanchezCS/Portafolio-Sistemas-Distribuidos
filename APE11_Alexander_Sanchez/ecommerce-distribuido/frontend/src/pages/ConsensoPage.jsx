import React, { useState } from 'react';
import Encabezado from '../components/layout/Encabezado.jsx';
import DecisionBadge from '../components/consenso/DecisionBadge.jsx';
import MatrizVotos from '../components/consenso/MatrizVotos.jsx';
import NodoCard from '../components/consenso/NodoCard.jsx';
import ResumenExperimento from '../components/consenso/ResumenExperimento.jsx';
import useConsenso from '../hooks/useConsenso.js';

export default function ConsensoPage() {
  const consenso = useConsenso();
  const [nodosN, setNodosN] = useState(4);
  const [ordenId, setOrdenId] = useState(1);
  const [monto, setMonto] = useState(250);
  const [rondas, setRondas] = useState(3);
  const [experimentoN, setExperimentoN] = useState(4);
  const [experimentoRondas, setExperimentoRondas] = useState(5);
  const ocupado = Boolean(consenso.cargando);

  const indicador = (cumple) => (
    <span className={`consenso-indicador ${cumple ? 'cumple' : 'no-cumple'}`}>
      {cumple ? 'Cumple N ≥ 3f + 1' : 'No cumple N ≥ 3f + 1'}
    </span>
  );

  return (
    <div className="shop-shell">
      <Encabezado />
      <main className="shop-content una-columna consenso-contenido">
        <section className="products-column">
          <div className="section-heading consenso-encabezado">
            <div><h1>Consenso BFT</h1><p>Simulación de elección Bully y consenso bizantino.</p></div>
          </div>
          {consenso.error && <p className="order-message error" role="alert">{consenso.error}</p>}

          <section className="consenso-panel">
            <header className="consenso-panel-header">
              <div><h2>Nodos y coordinador (Bully)</h2><p>Configura los nodos participantes del escenario.</p></div>
              <form className="consenso-form-inline" onSubmit={(event) => { event.preventDefault(); consenso.crearNodos(Number(nodosN)); }}>
                <label>Número de nodos
                  <input type="number" min="4" value={nodosN} onChange={(event) => setNodosN(event.target.value)} required />
                </label>
                <button className="create-button" disabled={ocupado}>{consenso.cargando === 'nodos' ? 'Creando…' : 'Crear nodos'}</button>
              </form>
            </header>
            {consenso.nodos.length > 0
              ? <div className="consenso-nodos-grid">{consenso.nodos.map((nodo) => (
                <NodoCard key={nodo.id} nodo={nodo} esCoordinador={nodo.id === consenso.coordinadorId}
                  marcado={consenso.idsBizantinos.includes(nodo.id)} onCaer={consenso.caerNodo}
                  onAlternar={consenso.alternarBizantino} deshabilitado={ocupado} />
              ))}</div>
              : <p className="consenso-vacio">Crea los nodos para comenzar.</p>}
          </section>

          <section className="consenso-panel">
            <header className="consenso-panel-header">
              <div><h2>Configurar bizantinos</h2><p>Seleccionados: {consenso.idsBizantinos.length} · f actual: {consenso.nodosBizantinos}</p></div>
              <button className="create-button" disabled={ocupado || !consenso.nodos.length} onClick={consenso.aplicarBizantinos}>
                {consenso.cargando === 'bizantinos' ? 'Aplicando…' : 'Aplicar bizantinos'}
              </button>
            </header>
            <div className="consenso-bft-resumen">
              <span>N = {consenso.nodos.length} · f = {consenso.nodosBizantinos}</span>
              {indicador(consenso.cumpleBft)}
            </div>
          </section>

          <section className="consenso-panel">
            <header className="consenso-panel-header">
              <div><h2>Ronda de consenso — Aprobar Transacción</h2><p>Ejecuta votaciones sobre la transacción simulada.</p></div>
            </header>
            <form className="consenso-form" onSubmit={(event) => {
              event.preventDefault();
              consenso.ejecutarRondas({ ordenId: Number(ordenId), monto: Number(monto), rondas: Number(rondas) });
            }}>
              <label>ordenId<input type="number" min="1" value={ordenId} onChange={(event) => setOrdenId(event.target.value)} required /></label>
              <label>Monto<input type="number" min="0" step="0.01" value={monto} onChange={(event) => setMonto(event.target.value)} required /></label>
              <label>Número de rondas<input type="number" min="1" value={rondas} onChange={(event) => setRondas(event.target.value)} required /></label>
              <button className="create-button" disabled={ocupado || !consenso.nodos.length}>
                {consenso.cargando === 'rondas' ? 'Ejecutando…' : 'Ejecutar rondas'}
              </button>
            </form>
            {consenso.resultadoRondas && <div className="consenso-resultados-rondas">
              <p className="consenso-bft-resumen">N = {consenso.resultadoRondas.n} · f = {consenso.resultadoRondas.bizantinos} {indicador(consenso.resultadoRondas.cumpleNMayorIgual3FMas1)}</p>
              {consenso.resultadoRondas.rondas.map((ronda) => (
                <article className="consenso-ronda" key={ronda.numero}>
                  <h3>Ronda {ronda.numero}</h3>
                  <h4>Matriz de votos recibidos</h4>
                  <MatrizVotos votosRecibidos={ronda.votosRecibidos} />
                  <h4>Decisiones locales</h4>
                  <div className="consenso-decisiones-locales">{Object.entries(ronda.decisionesLocales).map(([id, decision]) => (
                    <span key={id}>Nodo {id}: <DecisionBadge decision={decision} /></span>
                  ))}</div>
                  <div className={`consenso-decision-final ${ronda.decisionFinal === 'SI' ? 'voto-si' : ronda.decisionFinal === 'NO' ? 'voto-no' : 'sin-consenso'}`}>
                    Decisión final: {ronda.decisionFinal === 'SI' ? 'APROBADA' : ronda.decisionFinal === 'NO' ? 'RECHAZADA' : 'SIN CONSENSO'}
                  </div>
                  <p><strong>Inconsistencias:</strong> {ronda.inconsistencias.length ? ronda.inconsistencias.map((id) => `Nodo ${id}`).join(', ') : 'Ninguna'}</p>
                </article>
              ))}
            </div>}
          </section>

          <section className="consenso-panel">
            <header className="consenso-panel-header">
              <div><h2>Experimento 0/1/2 bizantinos</h2><p>Compara el consenso con distintos niveles de fallos bizantinos.</p></div>
            </header>
            <form className="consenso-form" onSubmit={(event) => {
              event.preventDefault();
              consenso.ejecutarExperimento({ n: Number(experimentoN), rondas: Number(experimentoRondas) });
            }}>
              <label>Número de nodos (n)<input type="number" min="4" value={experimentoN} onChange={(event) => setExperimentoN(event.target.value)} required /></label>
              <label>Rondas<input type="number" min="1" value={experimentoRondas} onChange={(event) => setExperimentoRondas(event.target.value)} required /></label>
              <button className="create-button" disabled={ocupado}>
                {consenso.cargando === 'experimento' ? 'Ejecutando…' : 'Ejecutar experimento'}
              </button>
            </form>
            {consenso.resultadoExperimento && <>
              <ResumenExperimento resumen={consenso.resultadoExperimento.resumen} />
              {consenso.graficoUrl && <div className="consenso-grafico">
                <h3>Gráfico de rondas con consenso</h3>
                <img src={consenso.graficoUrl} alt="Gráfico de resultados del experimento BFT" />
              </div>}
            </>}
          </section>
        </section>
      </main>
    </div>
  );
}
