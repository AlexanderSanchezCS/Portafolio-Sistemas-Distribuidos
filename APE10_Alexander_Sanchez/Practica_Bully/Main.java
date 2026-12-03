
import java.util.ArrayList;
import java.util.List;

class Proceso {

    private int id;
    private boolean activo;
    private boolean coordinador;

    public Proceso(int id) {
        this.id = id;
        this.activo = true;
        this.coordinador = false;
    }

    public int getId() {
        return id;
    }

    public boolean estaActivo() {
        return activo;
    }

    public void desactivar() {
        activo = false;
        coordinador = false;
    }

    public void establecerCoordinador(boolean estado) {
        coordinador = estado;
    }

    public boolean esCoordinador() {
        return coordinador;
    }

    public void enviarMensaje(Proceso destino, String tipo, int[] mensajes) {
        mensajes[0]++;
        System.out.println(
            tipo + ": P" + id + " -> P" + destino.getId()
        );
    }
}

public class Main {

    public static void main(String[] args) {

        int cantidad = 5;

        try {
            if (args.length > 0) {
                cantidad = Integer.parseInt(args[0]);
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: ingresa una cantidad válida.");
            return;
        }

        if (cantidad < 2) {
            System.out.println("Se necesitan al menos 2 procesos.");
            return;
        }

        long inicio = System.nanoTime();

        List<Proceso> procesos = new ArrayList<>();
        int[] mensajes = {0};

        // Crear los procesos
        for (int i = 1; i <= cantidad; i++) {
            procesos.add(new Proceso(i));
        }

        System.out.println("======================================");
        System.out.println("   ALGORITMO DE ELECCION BULLY");
        System.out.println("======================================");

        System.out.println("\nProcesos creados: " + cantidad);

        // El proceso con mayor ID es el coordinador inicial
        Proceso coordinador = procesos.get(cantidad - 1);
        coordinador.establecerCoordinador(true);

        System.out.println(
            "Coordinador inicial: P" + coordinador.getId()
        );

        // Simular la caída del coordinador
        coordinador.desactivar();

        System.out.println(
            "\nP" + coordinador.getId() + " se encuentra INACTIVO."
        );

        // P2 inicia el proceso de elección
        Proceso iniciador = procesos.get(1);

        System.out.println("\n===== INICIO DE ELECCION =====");

        System.out.println(
            "P" + iniciador.getId() + " inicia el proceso de elección."
        );

        List<Proceso> respondedores = new ArrayList<>();

        // Enviar mensajes ELECTION a procesos con ID superior
        for (Proceso proceso : procesos) {

            if (proceso.getId() > iniciador.getId()) {

                iniciador.enviarMensaje(
                    proceso, "ELECTION", mensajes
                );

                if (proceso.estaActivo()) {

                    proceso.enviarMensaje(
                        iniciador, "OK", mensajes
                    );

                    respondedores.add(proceso);

                } else {

                    System.out.println(
                        "P" + proceso.getId()
                        + " no responde (INACTIVO)."
                    );
                }
            }
        }

        // Determinar el proceso activo con mayor ID
        Proceso nuevoCoordinador = iniciador;

        for (Proceso proceso : respondedores) {

            if (proceso.getId() > nuevoCoordinador.getId()) {
                nuevoCoordinador = proceso;
            }
        }

        // Si otro proceso respondió, este realiza su propia elección
        if (nuevoCoordinador.getId() != iniciador.getId()) {

            System.out.println("\n===== NUEVA ELECCION =====");

            for (Proceso proceso : procesos) {

                if (proceso.getId() > nuevoCoordinador.getId()) {

                    nuevoCoordinador.enviarMensaje(
                        proceso, "ELECTION", mensajes
                    );

                    if (proceso.estaActivo()) {

                        proceso.enviarMensaje(
                            nuevoCoordinador, "OK", mensajes
                        );

                    } else {

                        System.out.println(
                            "P" + proceso.getId()
                            + " no responde (INACTIVO)."
                        );
                    }
                }
            }
        }

        // Declarar al nuevo coordinador
        nuevoCoordinador.establecerCoordinador(true);

        System.out.println("\n===== ANUNCIO DEL COORDINADOR =====");

        for (Proceso proceso : procesos) {

            if (proceso.estaActivo()
                    && proceso.getId() != nuevoCoordinador.getId()) {

                nuevoCoordinador.enviarMensaje(
                    proceso, "COORDINATOR", mensajes
                );
            }
        }

        // Mostrar resultados finales
        long fin = System.nanoTime();
        double tiempo = (fin - inicio) / 1_000_000.0;

        System.out.println("\n======================================");
        System.out.println("          RESULTADOS FINALES");
        System.out.println("======================================");

        System.out.println(
            "Nuevo coordinador: P" + nuevoCoordinador.getId()
        );

        System.out.println("\nEstado de los procesos:");

        for (Proceso proceso : procesos) {

            System.out.print("P" + proceso.getId() + ": ");

            if (!proceso.estaActivo()) {
                System.out.println("INACTIVO");
            } else if (proceso.esCoordinador()) {
                System.out.println("ACTIVO - COORDINADOR");
            } else {
                System.out.println("ACTIVO");
            }
        }

        System.out.println("\nTotal de mensajes: " + mensajes[0]);

        System.out.printf(
            "Tiempo de ejecucion: %.4f ms%n", tiempo
        );

        System.out.println("======================================");
    }
}
