package TAREA23;

import java.util.Random;
import java.util.concurrent.BlockingQueue;

public class Cliente implements Runnable {
    private final String nombre;
    private final int numCajas;
    private final BlockingQueue<Cliente>[] colasCaja; // Referencia al array de colas del supermercado
    private final Random random = new Random();

    @SuppressWarnings("unchecked")
    public Cliente(int id, int numCajas, BlockingQueue<Cliente>[] colasCaja) {
        this.nombre = "Cliente-" + id;
        this.numCajas = numCajas;
        this.colasCaja = colasCaja;
    }

    public String getNombre() {
        return nombre;
    }

    @Override
    public void run() {
        try {
            // simulacion de cliente haciendo la compra con tiempo random
            int tiempoCompra = 1000 + random.nextInt(3000); // 1 a 4 segundos
            System.out.println(nombre + " empieza a comprar (T: " + (tiempoCompra / 1000.0) + "s).");
            Thread.sleep(tiempoCompra);

            // eligue cualquiera de las colas y va a ella
            int cajaElegida = random.nextInt(numCajas); // Elije una caja al azar
            System.out.println(nombre + " termina y se dirige a la Cola de la Caja " + cajaElegida + ".");

            colasCaja[cajaElegida].put(this);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
