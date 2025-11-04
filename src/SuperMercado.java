package TAREA23;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.ArrayBlockingQueue;

public class SuperMercado {

    private final java.util.concurrent.atomic.AtomicInteger resultados = new java.util.concurrent.atomic.AtomicInteger(0);

    // Array para una cola de clientes (BlockingQueue) para cada caja.
    @SuppressWarnings("unchecked")
    private final BlockingQueue<Cliente>[] colasCaja;
    private final int numCajas;

    public SuperMercado(int nCajas) {
        this.numCajas = nCajas;
        this.colasCaja = new BlockingQueue[nCajas];
        // Inicializar cada cola
        for (int i = 0; i < nCajas; i++) {
            // Capacidad de 20 clientes por cola
            this.colasCaja[i] = new ArrayBlockingQueue<>(20);
        }
    }

    public java.util.concurrent.atomic.AtomicInteger getResultados() {
        return resultados;
    }

    // Inicia la simulación del supermercado
    public void simular(int mClientes) {
        System.out.println("--- SUPERMERCADO: " + numCajas + " Cajas y " + mClientes + " Clientes ---");

        // crear el pool de hilos para las Cajas (ExecutorService)
        ExecutorService poolCajas = Executors.newFixedThreadPool(numCajas);
        for (int i = 0; i < numCajas; i++) {
            poolCajas.execute(new Caja(i, colasCaja[i], this));
        }

        // crear el pool de hilos para los Clientes (ExecutorService)
        ExecutorService poolClientes = Executors.newCachedThreadPool();

        // enviar las M tareas de clientes al pool
        for (int i = 0; i < mClientes; i++) {
            poolClientes.execute(new Cliente(i, numCajas, colasCaja));
        }
        // cerramos y esperamos
        poolClientes.shutdown();
        try {
            // Esperar a que todos los clientes terminen de comprar y entren en una cola
            System.out.println("\nEsperando a que todos los clientes terminen de comprar...");
            poolClientes.awaitTermination(10, TimeUnit.SECONDS);

            // Esperar a que las cajas vacíen las colas antes de cerrar
            while (hayClientesEnCola()) {
                Thread.sleep(500);
            }

            // Cerrar las cajas. shutdownNow() interrumpe los hilos bloqueados en .take().
            poolCajas.shutdownNow();
            System.out.println("\nTodas las colas vacías. Cajas cerradas.");

        } catch (InterruptedException e) {
            poolClientes.shutdownNow();
            poolCajas.shutdownNow();
        }

        System.out.println("-----------------------------");
        System.out.println("RECAUDACIÓN TOTAL DEL DÍA: " + resultados.get() + "€");
    }
    // Comprueba si queda algún cliente en cualquiera de las colas

    private boolean hayClientesEnCola() {
        for (BlockingQueue<Cliente> cola : colasCaja) {
            if (!cola.isEmpty()) {
                return true;
            }
        }
        return false;
    }
    public static void main(String[] args) {

        int numCajas;
        int numClientes;

        if (args.length != 2) {
            // Asigna valores por defecto si no se proporcionan argumentos
            numCajas = 2;
            numClientes = 8;
        } else {
            // Si se proporcionan argumentos, intenta parsearlos
            try {
                numCajas = Integer.parseInt(args[0]);
                numClientes = Integer.parseInt(args[1]);

                if (numCajas <= 0 || numClientes <= 0) {
                    System.err.println("N_Cajas y M_Clientes deben ser números positivos. Usando valores por defecto (2 Cajas, 8 Clientes).");
                    numCajas = 2;
                    numClientes = 8;
                }
            } catch (NumberFormatException e) {
                System.err.println("Los argumentos deben ser números enteros válidos. Usando valores por defecto (2 Cajas, 8 Clientes).");
                numCajas = 2;
                numClientes = 8;
            }
        }
        SuperMercado sim = new SuperMercado(numCajas);
        sim.simular(numClientes);

    }
}