import { useEffect, useRef, useState } from 'react';
import { consensoApi } from '../services/consensoApi.js';

// Custom hook: mantiene la lógica, carga y errores fuera de los componentes de vista.
export default function useConsenso() {
  const [nodos, setNodos] = useState([]);
  const [coordinadorId, setCoordinadorId] = useState(null);
  const [idsBizantinos, setIdsBizantinos] = useState([]);
  const [resultadoRondas, setResultadoRondas] = useState(null);
  const [resultadoExperimento, setResultadoExperimento] = useState(null);
  const [graficoUrl, setGraficoUrl] = useState('');
  const [cargando, setCargando] = useState('');
  const [error, setError] = useState('');
  const urlGraficoActual = useRef('');

  useEffect(() => () => {
    if (urlGraficoActual.current) URL.revokeObjectURL(urlGraficoActual.current);
  }, []);

  const ejecutar = async (accion, operacion) => {
    setCargando(accion);
    setError('');
    try {
      return await operacion();
    } catch (e) {
      setError(e.message || 'No se pudo completar la operación.');
      return null;
    } finally {
      setCargando('');
    }
  };

  const actualizarNodos = (respuesta) => {
    setNodos(respuesta.nodos);
    setCoordinadorId(respuesta.coordinadorId);
    setIdsBizantinos(respuesta.nodos.filter((nodo) => nodo.comportamiento === 'BIZANTINO').map((nodo) => nodo.id));
  };

  const crearNodos = (n) => ejecutar('nodos', async () => {
    actualizarNodos(await consensoApi.crearNodos(n));
    setResultadoRondas(null);
    return true;
  });

  const caerNodo = (id) => ejecutar('caer', async () => {
    actualizarNodos(await consensoApi.caerNodo(id));
    return true;
  });

  const aplicarBizantinos = () => ejecutar('bizantinos', async () => {
    actualizarNodos(await consensoApi.aplicarBizantinos(idsBizantinos));
    return true;
  });

  const ejecutarRondas = (datos) => ejecutar('rondas', async () => {
    setResultadoRondas(await consensoApi.ejecutarRondas(datos));
    return true;
  });

  const ejecutarExperimento = (datos) => ejecutar('experimento', async () => {
    const resultado = await consensoApi.ejecutarExperimento(datos);
    setResultadoExperimento(resultado);
    const grafico = await consensoApi.obtenerGrafico();
    const siguienteUrl = URL.createObjectURL(grafico);
    if (urlGraficoActual.current) URL.revokeObjectURL(urlGraficoActual.current);
    urlGraficoActual.current = siguienteUrl;
    setGraficoUrl(siguienteUrl);
    return true;
  });

  const alternarBizantino = (id) => {
    setIdsBizantinos((actuales) => actuales.includes(id)
      ? actuales.filter((seleccionado) => seleccionado !== id)
      : [...actuales, id]);
  };

  const nodosBizantinos = nodos.filter((nodo) => nodo.comportamiento === 'BIZANTINO').length;
  return {
    nodos,
    coordinadorId,
    idsBizantinos,
    nodosBizantinos,
    cumpleBft: nodos.length >= 3 * nodosBizantinos + 1,
    resultadoRondas,
    resultadoExperimento,
    graficoUrl,
    cargando,
    error,
    crearNodos,
    caerNodo,
    aplicarBizantinos,
    ejecutarRondas,
    ejecutarExperimento,
    alternarBizantino,
  };
}
