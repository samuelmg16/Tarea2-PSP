import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Lector extends Thread
{
    private String pais;
    private Sincronizacion sincronizacion;
    private static final String FICHERO = "paises.txt";;
    private String capital;

    public Lector(String pais, Sincronizacion sincronizacion) {
        this.pais = pais;
        this.sincronizacion = sincronizacion;
        this.capital = null;
    }

    // Metodo para buscar el país y su capital en el fichero
    private boolean buscarPais() {


        boolean encontrado = false;
        try (BufferedReader br = new BufferedReader(new FileReader(FICHERO))) {

            String linea;

            while (((linea = br.readLine()) != null) && (!encontrado)) {

                String[] datos = linea.split(":");

                if (datos[0].equalsIgnoreCase(pais) && datos.length == 2) {
                    capital = datos[1];
                    encontrado = true;
                } else if (datos[0].equalsIgnoreCase(pais) && datos.length != 2) {

                    encontrado = true;
                }
            }

        } catch (IOException ex) {
            System.out.println("Error al leer el fichero: " + ex.getMessage());
        }

        return encontrado;
    }

    @Override
    public void run() {

        boolean encontrado;

        // Bucle para buscar el país y que el hilo lector se quede bloqueado si no lo encuentra
        while (capital == null) {
            // Entrar como lector
            sincronizacion.accesoLector();

            try {
                // Buscar el país
                encontrado = buscarPais();

            } finally {
                // Salir del acceso al fichero
                sincronizacion.liberarLector();
            }

            // Si no se ha encontrado el país o capital, esperar a que el hilo escritor lo escriba
            if (capital == null && encontrado) {
                System.out.println("No se ha encontrado la capital del pais " + pais +
                        " esperando la actualización de un escritor");
                sincronizacion.bloquearLector();
            } else if (!encontrado){
                System.out.println("No se ha encontrado el pais " + pais + " esperando la actualización de un escritor");
                sincronizacion.bloquearLector();
            } else if (encontrado) {
                System.out.println("La capital de " + pais + " es " + capital);
            }
        }


    }
}
