import java.io.*;

public class Escritor extends Thread{
    private String pais;
    private String capital;
    private Sincronizacion sincronizacion;
    private static final String FICHERO = "paises.txt";;

    public Escritor(String pais, String capital,
                    Sincronizacion sincronizacion) {

        this.pais = pais;
        this.capital = capital;
        this.sincronizacion = sincronizacion;
    }

    // Metodo para comprobar si existe un país en el fichero
    private int existePais() {

        // 0 será no encontrado, 1 encontrado sin capital y 2 encontrado con capital
        int encontrado = 0;

        try (BufferedReader br = new BufferedReader(new FileReader(FICHERO))) {

            String linea;

            // Mientras no se encuentre el país y haya líneas en el fichero
            while ((linea = br.readLine()) != null && (encontrado == 0)) {

                // Dividir la línea en país y capital
                String[] datos = linea.split(":");

                // Si existe el país
                if (datos[0].equalsIgnoreCase(pais)) {
                    encontrado = 1;
                }

                // Si existe el país y tiene capital
                if (datos[0].equalsIgnoreCase(pais) && datos.length == 2) {
                    encontrado = 2;
                }
            }

        } catch (IOException ex) {
            System.out.println("Error al leer el fichero: " + ex.getMessage());
        }

        return encontrado;
    }

    // Metodo para escribir pais en el fichero
    // Devuelve booleano indicando si se ha escrito correctamente para que el lector pueda salir del bucle
    private boolean escribirPais() {

        boolean modificado = false;
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(FICHERO, true))) {

            bw.newLine();
            bw.write(pais + ":" + capital);

            System.out.println("Se ha añadido la capital " + capital + " del pais " + pais + "" +
                    " correctamente a la Base de Datos");
            modificado = true;

        } catch (IOException ex) {
            System.out.println("Error al escribir en el fichero: " + ex.getMessage());
        }

        return modificado;
    }

    // Metodo para añadir capital a pais existente en el fichero
    // Devuelve booleano indicando si se ha escrito correctamente para que el lector pueda salir del bucle
    private boolean updatePais() {

        boolean modificado = false;

        // Crear un fichero temporal para escribir los datos modificados
        File fichero = new File(FICHERO);
        File ficheroTmp = new File("temp.txt");
        try{
            try (BufferedReader br = new BufferedReader(new FileReader(fichero));
                 BufferedWriter bw = new BufferedWriter(new FileWriter(ficheroTmp))) {

                String linea;

                while ((linea = br.readLine()) != null) {

                    //-1 para conservar campos vacíos
                    String[] datos = linea.split(":", -1);

                    // Si el pais coincide, se añade la capital
                    if (datos[0].equalsIgnoreCase(pais)) {
                        bw.write(pais + ":" + capital);
                    } else {
                        // Si no coincide, se escribe la línea tal cual
                        bw.write(linea);
                    }
                    bw.newLine();
                }
            }

            // Borrar el fichero original
            if (!fichero.delete()) {
                System.out.println("No se pudo eliminar el archivo original.");
                return modificado;
            }

            // Renombrar el fichero temporal al nombre del fichero original
            if (!ficheroTmp.renameTo(fichero)) {
                System.out.println("No se pudo renombrar el archivo temporal.");
                return modificado;
            }

            System.out.println("Se ha añadido la capital " + capital + " del pais " + pais +
                    " correctamente a la Base de Datos");
            modificado = true;
        }
         catch (IOException ex) {
            System.out.println("Error al actualizar el fichero: " + ex.getMessage());
        }

        return modificado;
    }

    @Override
    public void run() {
        boolean modificado = false;

        // Entrar como escritor
        sincronizacion.accesoEscritor();

        try {
            int existePais = existePais();
            // Comprobar si el país ya existe
            if (existePais == 1) {
                // Actualizar la capital del país existente
                modificado=updatePais();
            } else if (existePais == 0) {
                // Añadir un nuevo país y su capital
                modificado=escribirPais();
            } else {
                System.out.println("El pais " + pais + " ya tiene una capital asignada, no se puede modificar");
            }
        } finally {
            // Salir del acceso al fichero
            sincronizacion.liberarEscritor();
        }

        // Liberar lectores bloqueados si se ha modificado el fichero
        if (modificado){
            sincronizacion.liberarLectores();
        }
    }

}
