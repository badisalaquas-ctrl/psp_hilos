import java.util.concurrent.*;

final class Almacen implements AutoCloseable {
    enum Tipo { NORMAL, AMARILLO }
    private final BlockingQueue<Tipo> cola = new ArrayBlockingQueue<>(5, true);
    private final BlockingQueue<Tipo> salida = new ArrayBlockingQueue<>(1);
    private final Thread[] hilos = {
        productor(Tipo.NORMAL), productor(Tipo.AMARILLO),
        new Thread(this::servir, "Servicio")
    };

    void iniciar() {
        for (Thread hilo : hilos) hilo.start();
    }

    private Thread productor(Tipo tipo) {
        return new Thread(() -> {
            try {
                while (!Thread.currentThread().isInterrupted()) {
                    Thread.sleep(ThreadLocalRandom.current().nextLong(1150, 2451));
                    cola.put(tipo);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Productor-" + tipo);
    }

    private void servir() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                Tipo paquete = cola.take();
                Thread.sleep(ThreadLocalRandom.current().nextLong(720, 1251));
                salida.put(paquete);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    int cantidad() { return cola.size(); }
    Tipo siguiente() { return salida.poll(); }

    public void close() {
        for (Thread hilo : hilos) hilo.interrupt();
        boolean interrumpido = false;
        for (Thread hilo : hilos) {
            while (hilo.isAlive()) {
                try { hilo.join(); }
                catch (InterruptedException e) { interrumpido = true; }
            }
        }
        if (interrumpido) Thread.currentThread().interrupt();
    }
}
