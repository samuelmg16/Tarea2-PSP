public class Principal{
    public static void main(String[] args) {
        Sincronizacion sincronizacion = new Sincronizacion();
        Lector lector1 = new Lector("Italia", sincronizacion);
        Lector lector2 = new Lector("Francia", sincronizacion);
        Lector lector3 = new Lector("Portugal", sincronizacion);
        Lector lector4 = new Lector("Inglaterra", sincronizacion);

        Escritor escritor1 = new Escritor("Italia", "Oslo", sincronizacion);
        Escritor escritor2 = new Escritor("Holanda", "Amsterdam", sincronizacion);
        Escritor escritor3 = new Escritor("Inglaterra", "Londres", sincronizacion);

        lector1.start();
        lector2.start();
        lector3.start();
        lector4.start();

        escritor1.start();
        escritor2.start();
        escritor3.start();
    }
}
