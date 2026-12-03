import multiprocessing
from multiprocessing import Process, Queue
import time
import random

# ==========================================
# SECCIÓN CRÍTICA SIMULADA
# ==========================================
def execute_critical_section(node_id, algo_name):
    print(f"[{algo_name}] NODO {node_id} ENTRANDO a la Sección Crítica...")
    time.sleep(random.uniform(0.5, 1.5))
    print(f"[{algo_name}] NODO {node_id} SALIENDO de la Sección Crítica.")


# ==========================================
# 1. ALGORITMO SERVIDOR CENTRALIZADO
# ==========================================
def centralized_server(request_q, grant_queues, release_q):
    granted_to = None

    while True:
        # Revisar liberaciones
        if not release_q.empty():
            released_node = release_q.get()
            granted_to = None
            print(f"[Centralizado] Servidor: Nodo {released_node} liberó la SC.")

        # Atender nuevas solicitudes
        if granted_to is None and not request_q.empty():
            req_node = request_q.get()
            granted_to = req_node
            grant_queues[req_node].put("GRANT")
            print(f"[Centralizado] Servidor: Otorgando SC a Nodo {req_node}")

        time.sleep(0.1)


def centralized_node(node_id, request_q, grant_q, release_q):
    for _ in range(2):
        time.sleep(random.uniform(1, 4))

        print(f"[Centralizado] Nodo {node_id} solicitando SC...")
        request_q.put(node_id)

        msg = grant_q.get()

        if msg == "GRANT":
            execute_critical_section(node_id, "Centralizado")
            release_q.put(node_id)


def run_centralized():
    num_nodes = 3

    request_q = Queue()
    release_q = Queue()
    grant_queues = [Queue() for _ in range(num_nodes)]

    server = Process(
        target=centralized_server,
        args=(request_q, grant_queues, release_q)
    )

    server.start()

    nodes = [
        Process(
            target=centralized_node,
            args=(i, request_q, grant_queues[i], release_q)
        )
        for i in range(num_nodes)
    ]

    for n in nodes:
        n.start()

    for n in nodes:
        n.join()

    server.terminate()


# ==========================================
# 2. ALGORITMO RICART Y AGRAWALA
# ==========================================
def ricart_agrawala_node(node_id, queues, num_nodes):

    logical_clock = 0

    for _ in range(2):

        time.sleep(random.uniform(1, 4))

        logical_clock += 1
        request_timestamp = logical_clock
        replies_received = 0
        deferred = []

        print(
            f"[R&A] Nodo {node_id} solicita SC "
            f"(Tiempo lógico: {request_timestamp})"
        )

        # Enviar REQUEST a todos
        for i in range(num_nodes):
            if i != node_id:
                queues[i].put(
                    ("REQUEST", node_id, request_timestamp)
                )

        # Esperar N-1 respuestas
        while replies_received < num_nodes - 1:

            msg_type, sender_id, timestamp = queues[node_id].get()

            logical_clock = max(logical_clock, timestamp) + 1

            if msg_type == "REPLY":
                replies_received += 1

            elif msg_type == "REQUEST":

                # Comparación de prioridad
                if (
                    request_timestamp < timestamp
                    or (
                        request_timestamp == timestamp
                        and node_id < sender_id
                    )
                ):
                    deferred.append(sender_id)

                else:
                    queues[sender_id].put(
                        ("REPLY", node_id, logical_clock)
                    )

        # Entrar sección crítica
        execute_critical_section(node_id, "Ricart-Agrawala")

        # Enviar respuestas pendientes
        for dest in deferred:
            queues[dest].put(
                ("REPLY", node_id, logical_clock)
            )

    print(f"[R&A] Nodo {node_id} finalizado.")


def run_ricart_agrawala():

    num_nodes = 3

    queues = [Queue() for _ in range(num_nodes)]

    nodes = [
        Process(
            target=ricart_agrawala_node,
            args=(i, queues, num_nodes)
        )
        for i in range(num_nodes)
    ]

    for n in nodes:
        n.start()

    for n in nodes:
        n.join()


# ==========================================
# 3. ALGORITMO ANILLO DE TOKEN
# ==========================================
def token_ring_node(node_id, queues, num_nodes, initial_token=False):

    has_token = initial_token

    for _ in range(5):

        if not has_token:
            msg = queues[node_id].get()

            if msg == "TOKEN":
                has_token = True

        # Probabilidad alta de querer SC
        want_cs = (node_id == 0) or random.choice([True, False])

        if want_cs:
            execute_critical_section(node_id, "Anillo")

        # Pasar token
        next_node = (node_id + 1) % num_nodes

        queues[next_node].put("TOKEN")
        has_token = False

        print(
            f"[Anillo] Nodo {node_id} pasa Token a Nodo {next_node}"
        )

        time.sleep(random.uniform(0.5, 1.5))

    print(f"[Anillo] Nodo {node_id} finalizado.")


def run_token_ring():

    num_nodes = 3

    queues = [Queue() for _ in range(num_nodes)]

    nodes = [
        Process(
            target=token_ring_node,
            args=(i, queues, num_nodes, i == 0)
        )
        for i in range(num_nodes)
    ]

    for n in nodes:
        n.start()

    for n in nodes:
        n.join()


# ==========================================
# MENÚ PRINCIPAL
# ==========================================
if __name__ == "__main__":

    print("\n--- Práctica de Exclusión Mutua Distribuida ---")
    print("1. Servidor Centralizado")
    print("2. Ricart y Agrawala")
    print("3. Anillo de Token")

    choice = input("\nSeleccione el algoritmo a ejecutar (1-3): ")

    if choice == "1":
        run_centralized()

    elif choice == "2":
        run_ricart_agrawala()

    elif choice == "3":
        run_token_ring()

    else:
        print("Opción no válida.")
