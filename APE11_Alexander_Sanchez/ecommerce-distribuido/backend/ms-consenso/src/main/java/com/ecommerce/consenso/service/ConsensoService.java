package com.ecommerce.consenso.service;

import com.ecommerce.consenso.dto.ConsensoDtos.*;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;
import org.springframework.stereotype.Service;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class ConsensoService {
    private final NodoFactory factory;
    private final List<RondaObserver> observadores;
    private final ResultadosObserver resultadosObserver;
    private final Map<Integer, Nodo> nodos = new LinkedHashMap<>();
    private Integer coordinadorId;

    public ConsensoService(
        NodoFactory factory,
        List<RondaObserver> observadores,
        ResultadosObserver resultadosObserver
    ) {
        this.factory = factory;
        this.observadores = observadores;
        this.resultadosObserver = resultadosObserver;
    }

    public synchronized NodosResponse crearNodos(int n) {
        nodos.clear();
        coordinadorId = null;
        for (int id = 1; id <= n; id++) {
            nodos.put(id, factory.crear(id));
        }
        elegirCoordinador();
        return respuestaNodos();
    }

    public synchronized CoordinadorResponse obtenerCoordinador() {
        return new CoordinadorResponse(coordinadorId);
    }

    public synchronized NodosResponse caer(int id) {
        Nodo nodo = buscarNodo(id);
        boolean eraCoordinador = nodo.getId() == coordinadorId;
        nodo.caer();
        if (eraCoordinador) {
            elegirCoordinador();
        }
        return respuestaNodos();
    }

    public synchronized NodosResponse marcarBizantinos(List<Integer> ids) {
        if (nodos.isEmpty()) {
            throw new IllegalStateException("Primero debe crear los nodos con POST /api/consenso/nodos");
        }
        Set<Integer> seleccionados = new LinkedHashSet<>(ids);
        for (int id : seleccionados) {
            buscarNodo(id);
        }
        for (Nodo nodo : nodos.values()) {
            nodo.setComportamiento(factory.comportamiento(seleccionados.contains(nodo.getId())));
        }
        return respuestaNodos();
    }

    public synchronized RondasResponse ejecutarRondas(RondasRequest request) {
        validarEscenario();
        int bizantinos = contarBizantinos();
        List<RondaResultado> resultados = new ArrayList<>();
        for (int ronda = 1; ronda <= request.rondas(); ronda++) {
            resultados.add(simularRonda(ronda, request.monto(), bizantinos, false));
        }
        return new RondasResponse(request.ordenId(), nodos.size(), bizantinos,
            cumpleBft(bizantinos), resultados);
    }

    public synchronized ExperimentoResponse ejecutarExperimento(ExperimentoRequest request) {
        List<ResumenExperimento> resumen = new ArrayList<>();
        for (int f = 0; f <= 2; f++) {
            crearNodos(request.n());
            List<Integer> idsBizantinos = new ArrayList<>();
            for (int id = 1; id <= f; id++) {
                idsBizantinos.add(id);
            }
            marcarBizantinos(idsBizantinos);
            int consensos = 0;
            for (int ronda = 1; ronda <= request.rondas(); ronda++) {
                RondaResultado resultado = simularRonda(ronda, 250.0, f, true);
                if (resultado.consenso()) {
                    consensos++;
                }
            }
            resumen.add(new ResumenExperimento(f, consensos,
                consensos * 100.0 / request.rondas(), cumpleBft(f)));
        }
        return new ExperimentoResponse(request.n(), request.rondas(), resumen);
    }

    public synchronized byte[] generarGrafico() throws IOException {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        resultadosObserver.porcentajesAcumulados().forEach(
            (f, porcentaje) -> dataset.addValue(porcentaje, "Consenso", f.toString()));
        JFreeChart chart = ChartFactory.createBarChart(
            "Rondas con consenso por nodos bizantinos",
            "Número de nodos bizantinos",
            "% de rondas con consenso",
            dataset,
            PlotOrientation.VERTICAL,
            false,
            true,
            false);
        BufferedImage imagen = chart.createBufferedImage(800, 500);
        try (ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            ImageIO.write(imagen, "png", salida);
            return salida.toByteArray();
        }
    }

    private RondaResultado simularRonda(int numero, double monto, int bizantinos, boolean experimento) {
        List<Nodo> activos = nodos.values().stream().filter(Nodo::isActivo).toList();
        Map<Integer, Map<Integer, String>> votosRecibidos = new LinkedHashMap<>();
        for (Nodo receptor : activos) {
            Map<Integer, String> votos = new LinkedHashMap<>();
            activos.stream().sorted(Comparator.comparingInt(Nodo::getId)).forEach(emisor ->
                votos.put(emisor.getId(), emisor.getComportamiento().votar(monto, receptor.getId())));
            votosRecibidos.put(receptor.getId(), votos);
        }

        Map<Integer, String> decisiones = new LinkedHashMap<>();
        for (Nodo nodo : activos) {
            if (nodo.esBizantino()) {
                continue;
            }
            Map<Integer, String> recibidos = votosRecibidos.get(nodo.getId());
            long si = recibidos.values().stream().filter("SI"::equals).count();
            long no = recibidos.values().stream().filter("NO"::equals).count();
            String decision = si > no ? "SI" : no > si ? "NO" : "INDECISO";
            decisiones.put(nodo.getId(), decision);
        }

        List<String> valores = new ArrayList<>(decisiones.values());
        boolean consenso = !valores.isEmpty() && valores.stream().allMatch(valores.getFirst()::equals);
        String decisionFinal = consenso ? valores.getFirst() : "SIN CONSENSO";
        List<Integer> inconsistencias = new ArrayList<>();
        if (!consenso && !decisiones.isEmpty()) {
            String referencia = decisiones.values().iterator().next();
            decisiones.forEach((id, decision) -> {
                if (!referencia.equals(decision)) {
                    inconsistencias.add(id);
                }
            });
        }
        RondaResultado resultado = new RondaResultado(numero, votosRecibidos, decisiones,
            decisionFinal, consenso, inconsistencias, cumpleBft(bizantinos));
        observadores.forEach(observer -> observer.observar(resultado, bizantinos, experimento));
        return resultado;
    }

    private void elegirCoordinador() {
        List<Nodo> activos = nodos.values().stream().filter(Nodo::isActivo)
            .sorted(Comparator.comparingInt(Nodo::getId)).toList();
        coordinadorId = null;
        for (Nodo iniciador : activos) {
            for (Nodo destino : activos) {
                if (destino.getId() > iniciador.getId()) {
                    logBully(iniciador.getId(), destino.getId(), "ELECTION");
                    logBully(destino.getId(), iniciador.getId(), "OK");
                }
            }
        }
        if (!activos.isEmpty()) {
            Nodo coordinador = activos.getLast();
            coordinadorId = coordinador.getId();
            for (Nodo destino : activos) {
                if (destino.getId() != coordinadorId) {
                    logBully(coordinadorId, destino.getId(), "COORDINATOR");
                }
            }
        }
    }

    private void logBully(int desde, int hacia, String mensaje) {
        org.slf4j.LoggerFactory.getLogger(ConsensoService.class)
            .info("[BULLY] Nodo {} -> Nodo {} : {}", desde, hacia, mensaje);
    }

    private Nodo buscarNodo(int id) {
        Nodo nodo = nodos.get(id);
        if (nodo == null) {
            throw new IllegalArgumentException("No existe el nodo " + id);
        }
        return nodo;
    }

    private void validarEscenario() {
        if (nodos.isEmpty()) {
            throw new IllegalStateException("Primero debe crear los nodos con POST /api/consenso/nodos");
        }
        if (coordinadorId == null) {
            throw new IllegalStateException("No hay nodos activos ni coordinador");
        }
    }

    private int contarBizantinos() {
        return (int) nodos.values().stream().filter(Nodo::esBizantino).count();
    }

    private boolean cumpleBft(int bizantinos) {
        return nodos.size() >= 3 * bizantinos + 1;
    }

    private NodosResponse respuestaNodos() {
        List<NodoResponse> respuesta = nodos.values().stream()
            .map(nodo -> new NodoResponse(nodo.getId(), nodo.isActivo() ? "ACTIVO" : "CAIDO",
                nodo.getComportamiento().nombre()))
            .toList();
        return new NodosResponse(nodos.size(), respuesta, coordinadorId);
    }
}
