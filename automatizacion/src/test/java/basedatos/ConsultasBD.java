package basedatos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// Todas las consultas que usan las pruebas, en un solo lugar
// (es la misma idea de POM, pero para la base de datos).
// Siempre PreparedStatement con ? y try ( ... ): evita la inyección SQL y cierra las conexiones.
public class ConsultasBD {

    // ---------- CONSULTAS (SELECT): leer para verificar ----------

    public static int contarPacientes() throws SQLException {
        return entero("SELECT COUNT(*) FROM pacientes");
    }

    public static int contarPorEstado(String estado) throws SQLException {
        return entero("SELECT COUNT(*) FROM pacientes WHERE estado = ?", estado);
    }

    public static int contarPacientesConTitulo(String texto) throws SQLException {
        return entero("SELECT COUNT(*) FROM pacientes WHERE titulo LIKE ?", "%" + texto + "%");
    }

    public static int contarUsuarios() throws SQLException {
        return entero("SELECT COUNT(*) FROM usuarios");
    }

    // Devuelve el nombre del usuario, o null si no existe
    public static String nombreDeUsuario(String usuario) throws SQLException {
        return texto("SELECT nombre FROM usuarios WHERE usuario = ?", usuario);
    }

    public static String rolDeUsuario(String usuario) throws SQLException {
        return texto("SELECT rol FROM usuarios WHERE usuario = ?", usuario);
    }

    public static String estadoDePaciente(String codigo) throws SQLException {
        return texto("SELECT estado FROM pacientes WHERE codigo = ?", codigo);
    }

    // Datos de un paciente en una sola línea: "Kiwi - Chequeo general | Consulta | En espera | ana"
    public static String datosDelPaciente(String codigo) throws SQLException {
        String sql = "SELECT t.titulo, t.atencion, t.estado, u.usuario FROM pacientes t "
                + "JOIN usuarios u ON u.id = t.usuario_id WHERE t.codigo = ?";
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return rs.getString("titulo") + " | " + rs.getString("atencion") + " | "
                        + rs.getString("estado") + " | " + rs.getString("usuario");
            }
        }
    }

    // Filas {usuario, clave, nombre, rol} para un DataProvider
    public static Object[][] usuarios(boolean bloqueados) throws SQLException {
        String sql = "SELECT usuario, clave, nombre, rol FROM usuarios WHERE bloqueado = ? ORDER BY id";
        List<Object[]> filas = new ArrayList<>();
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, bloqueados);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    filas.add(new Object[] {rs.getString("usuario"), rs.getString("clave"),
                            rs.getString("nombre"), rs.getString("rol")});
                }
            }
        }
        return filas.toArray(new Object[0][]);
    }

    // Filas {usuario, clave, mensaje esperado} de la tabla casos_login
    public static Object[][] casosLoginInvalidos() throws SQLException {
        String sql = "SELECT usuario, clave, mensaje_esperado FROM casos_login ORDER BY id";
        List<Object[]> filas = new ArrayList<>();
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                filas.add(new Object[] {rs.getString(1), rs.getString(2), rs.getString(3)});
            }
        }
        return filas.toArray(new Object[0][]);
    }

    // ---------- CAMBIOS (INSERT, UPDATE, DELETE): preparar y limpiar ----------

    public static void borrarPacientesConTitulo(String titulo) throws SQLException {
        ejecutar("DELETE FROM pacientes WHERE titulo = ?", titulo);
    }

    public static void borrarUsuario(String usuario) throws SQLException {
        ejecutar("DELETE FROM usuarios WHERE usuario = ?", usuario);
    }

    public static void insertarUsuario(String usuario, String clave, String nombre) throws SQLException {
        ejecutar("INSERT INTO usuarios (usuario, clave, nombre) VALUES (?, ?, ?)", usuario, clave, nombre);
    }

    public static void reabrirPaciente(String codigo) throws SQLException {
        ejecutar("UPDATE pacientes SET estado = 'En espera' WHERE codigo = ?", codigo);
    }

    // AISLAMIENTO: deja la base de datos como al inicio (los 8 pacientes y los 4 usuarios del script).
    // Se llama después de CADA prueba para que ninguna dependa de la anterior.
    public static void restaurarDatosIniciales() throws SQLException {
        ejecutar("DELETE FROM pacientes WHERE id > 8");
        ejecutar("UPDATE pacientes SET estado = 'En espera'    WHERE id IN (1, 4, 5, 8)");
        ejecutar("UPDATE pacientes SET estado = 'En consulta' WHERE id IN (2, 6)");
        ejecutar("UPDATE pacientes SET estado = 'Atendido'    WHERE id IN (3, 7)");
        ejecutar("DELETE FROM usuarios WHERE id > 4");
    }

    // ---------- Auxiliares ----------

    private static int entero(String sql, Object... valores) throws SQLException {
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = preparar(con, sql, valores);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }

    private static String texto(String sql, Object... valores) throws SQLException {
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = preparar(con, sql, valores);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getString(1) : null;
        }
    }

    // Ejecuta un INSERT, UPDATE o DELETE con sus valores en orden
    private static void ejecutar(String sql, Object... valores) throws SQLException {
        try (Connection con = BaseDatos.conectar();
             PreparedStatement ps = preparar(con, sql, valores)) {
            ps.executeUpdate();
        }
    }

    private static PreparedStatement preparar(Connection con, String sql, Object... valores) throws SQLException {
        PreparedStatement ps = con.prepareStatement(sql);
        for (int i = 0; i < valores.length; i++) {
            ps.setObject(i + 1, valores[i]);
        }
        return ps;
    }
}
