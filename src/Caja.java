package TAREA23;

import java.util.Random;
import java.util.concurrent.BlockingQueue;

public class Caja implements Runnable {
    private final int id;
    private final BlockingQueue<Cliente> cola;
    private final SuperMercado supermercado; // Referencia al supermercado para acceder a los resultados
    private final Random random = new Random();

    public Caja(int id, BlockingQueue<Cliente> cola, SuperMercado supermercado) {
        this.id = id;
        this.cola = cola;
        this.supermercado = supermercado;
    }

    @Override
    public void run() {
        System.out.println("Caja " + id + " abierta y esperando clientes.");
        while (!Thread.currentThread().isInterrupted()) {
            try {
                // .take() se bloquea y espera hasta que haya un Cliente en la cola.
                Cliente cliente = cola.take();
                String nombreCliente = cliente.getNombre();

                // la caja atiende a cliente
                System.out.println("Caja " + id + " empieza a atender a " + nombreCliente + ".");

                int tiempoPago = 500 + random.nextInt(1500); // 0.5 a 2 segundos
                Thread.sleep(tiempoPago);

                // el cliente paga y se registra
                int importe = 10 + random.nextInt(100); // Importe aleatorio
                supermercado.getResultados().addAndGet(importe);

                System.out.println(nombreCliente + " ha pagado " + importe + "€. Caja " + id + " libre.");

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Caja " + id + " cerrando.");
            }
        }
    }
}