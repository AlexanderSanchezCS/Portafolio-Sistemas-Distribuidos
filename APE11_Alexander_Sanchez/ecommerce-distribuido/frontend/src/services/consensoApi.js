const BASE_URL = import.meta.env.VITE_CONSENSO_URL || 'http://localhost:8086/api/consenso';

async function request(path, options = {}) {
  let response;
  try {
    response = await fetch(`${BASE_URL}${path}`, {
      ...options,
      headers: options.body ? { 'Content-Type': 'application/json', ...options.headers } : options.headers,
    });
  } catch {
    throw new Error('No hay conexión con ms-consenso. Verifica que esté activo en el puerto 8086.');
  }

  if (!response.ok) {
    const body = await response.text();
    let message = body;
    try {
      const data = JSON.parse(body);
      message = data.error || data.message || body;
    } catch {
      // La respuesta de error no siempre es JSON.
    }
    throw new Error(message || `Error HTTP ${response.status}`);
  }
  return response;
}

// Facade: centraliza los endpoints y el formato de intercambio con ms-consenso.
export const consensoApi = {
  async crearNodos(n) {
    return (await request('/nodos', { method: 'POST', body: JSON.stringify({ n }) })).json();
  },
  async caerNodo(id) {
    return (await request(`/nodos/${id}/caer`, { method: 'POST' })).json();
  },
  async aplicarBizantinos(ids) {
    return (await request('/bizantinos', { method: 'POST', body: JSON.stringify({ ids }) })).json();
  },
  async ejecutarRondas(datos) {
    return (await request('/rondas', { method: 'POST', body: JSON.stringify(datos) })).json();
  },
  async ejecutarExperimento(datos) {
    return (await request('/experimento', { method: 'POST', body: JSON.stringify(datos) })).json();
  },
  async obtenerGrafico() {
    const response = await request(`/experimento/grafico?t=${Date.now()}`);
    return response.blob();
  },
};
