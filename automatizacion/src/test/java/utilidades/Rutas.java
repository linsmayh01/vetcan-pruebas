package utilidades;

// Dirección de las páginas de VetCan en XAMPP.
// Si tu app está en otra dirección:  mvn test -Dbase.url=http://localhost:8080/vetcan/
public class Rutas {

    public static String base() {
        String base = System.getProperty("base.url", "http://localhost/vetcan/");
        return base.endsWith("/") ? base : base + "/";
    }

    public static String pagina(String archivo) {
        return base() + archivo;
    }
}
