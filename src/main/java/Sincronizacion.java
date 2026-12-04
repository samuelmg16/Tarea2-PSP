import java.util.concurrent.Semaphore;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Sincronizacion {

    // Semaforos para controlar el acceso al fichero
    private Semaphore semaforoLectores;
    private Semaphore semaforoMutex;
    private Semaphore semaforoFichero;

    // Semaforo para bloquear lectores que no encuentran su pais
    private Semaphore semaforoBloqueo;

    // Contador de lectores activos
    private int lectoresActivos;

    public Sincronizacion() {

        //Limite lectores
        semaforoLectores = new Semaphore(4);
        // Semaforo para controlar el acceso al contador de lectores activos
        semaforoMutex = new Semaphore(1);
        // Semaforo para controlar el acceso al fichero
        semaforoFichero = new Semaphore(1);

        // Semaforo para bloquear lectores que no encuentran el pais o capital
        semaforoBloqueo = new Semaphore(0);

        lectoresActivos = 0;
    }

    // Metodo para que un lector acceda al fichero
    public void accesoLector(){
        try {
            semaforoLectores.acquire();
            // Se adquiere el semaforoMutex para modificar el contador de lectores activos
            semaforoMutex.acquire();

            lectoresActivos++;

            // Si es el primer lector, bloqueamos el acceso al fichero
            // Los demás lectores pueden acceder al fichero mientras haya al menos un lector activo
            // Solo se bloquea el acceso a esos lectores si son más de 4 mediante el semaforoLectores
            if (lectoresActivos == 1) {
                semaforoFichero.acquire();
            }

            semaforoMutex.release();

        } catch (InterruptedException ex) {
            Logger.getLogger(Sincronizacion.class.getName())
                    .log(Level.SEVERE, null, ex);
        }
    }

    // Metodo para liberar hilo lector
    public void liberarLector(){
        try {
            // que otro hilo no modifique a la vez el contador de lectores activos
            semaforoMutex.acquire();

            lectoresActivos--;

            if (lectoresActivos == 0) {
                semaforoFichero.release();
            }

            semaforoMutex.release();
            semaforoLectores.release();

        } catch (InterruptedException ex) {
            Logger.getLogger(Sincronizacion.class.getName())
                    .log(Level.SEVERE, null, ex);
        }
    }

    // Metodo para bloquear un hilo lector que no encuentra un pais o capital
    public void bloquearLector() {
        try {
            semaforoBloqueo.acquire();
        } catch (InterruptedException ex) {
            Logger.getLogger(Sincronizacion.class.getName())
                    .log(Level.SEVERE, null, ex);
        }
    }

    // Metodo para liberar todos los hilos lectores bloqueados
    public void liberarLectores() {
        semaforoBloqueo.release(semaforoBloqueo.getQueueLength());
    }

    // Metodo para que un escritor acceda al fichero
    public void accesoEscritor() {
        try {
            // Gracias al semaforoFichero, el escritor espera a que no haya lectores activos
            semaforoFichero.acquire();
            System.out.println("Un escritor ha entrado al fichero");
        } catch (InterruptedException ex) {
            Logger.getLogger(Sincronizacion.class.getName())
                    .log(Level.SEVERE, null, ex);
        }
    }

    // Metodo para liberar hilo escritor
    public void liberarEscritor() {
        semaforoFichero.release();
        System.out.println("Un escritor ha salido del fichero");
    }

}
