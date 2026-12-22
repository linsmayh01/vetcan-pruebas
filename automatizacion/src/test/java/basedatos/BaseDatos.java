package basedatos;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Datos de conexión a la base de datos de XAMPP. Si cambian, se cambian SOLO aquí
// (o con  -Dbd.url=...  -Dbd.usuario=...  -Dbd.clave=...).
public class BaseDatos {

    private static final String URL = System.getProperty("bd.url", "jdbc:mysql://localhost:3306/vetcan");
    private static final String USUARIO = System.getProperty("bd.usuario", "root");
    private static final String CLAVE = System.getProperty("bd.clave", "");     // XAMPP: root sin contraseña

    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
}
