package pruebas;

import basedatos.BaseDatos;
import basedatos.ConsultasBD;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

// Sesión 15 (primera parte): JDBC. Solo base de datos, sin abrir el navegador.
public class S15_ConsultasBdTest {

    @Test(groups = {"humo", "regresion"}, description = "Conectarse a la base de datos")
    public void conectar() throws SQLException {
        try (Connection con = BaseDatos.conectar()) {
            Assert.assertTrue(con.isValid(2), "La conexión debe estar activa");
        }
    }

    @Test(groups = {"regresion"}, description = "Los cinco pasos de JDBC: contar pacientes")
    public void cincoPasosDeJdbc() throws SQLException {
        Connection con = BaseDatos.conectar();                                          // 1. conectar
        PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM pacientes");     // 2. preparar
        ResultSet rs = ps.executeQuery();                                                // 3. ejecutar
        rs.next();                                                                       // 4. leer
        int cantidad = rs.getInt(1);
        con.close();                                                                     // 5. atender
        Assert.assertEquals(cantidad, 8);
    }

    @Test(groups = {"regresion"}, description = "Pacientes por estado")
    public void pacientesPorEstado() throws SQLException {
        Assert.assertEquals(ConsultasBD.contarPorEstado("En espera"), 4);
        Assert.assertEquals(ConsultasBD.contarPorEstado("En consulta"), 2);
        Assert.assertEquals(ConsultasBD.contarPorEstado("Atendido"), 2);
        Assert.assertEquals(ConsultasBD.contarPorEstado("Inexistente"), 0);
    }

    @Test(groups = {"regresion"}, description = "Consulta con parámetro (?): datos de un usuario")
    public void datosDeUsuario() throws SQLException {
        Assert.assertEquals(ConsultasBD.nombreDeUsuario("ana"), "Ana Quispe");
        Assert.assertEquals(ConsultasBD.rolDeUsuario("luis"), "Veterinario");
        Assert.assertNull(ConsultasBD.nombreDeUsuario("fantasma"));
    }

    @Test(groups = {"regresion"}, description = "Consulta con JOIN: datos de un paciente")
    public void datosDeUnPaciente() throws SQLException {
        Assert.assertEquals(ConsultasBD.datosDelPaciente("PC-001"), "Rocky - Vacuna antirrábica | Consulta | En espera | luis");
        Assert.assertNull(ConsultasBD.datosDelPaciente("PC-999"));
    }

    @Test(groups = {"regresion"}, description = "Búsqueda con LIKE")
    public void pacientesConTitulo() throws SQLException {
        Assert.assertEquals(ConsultasBD.contarPacientesConTitulo("vacuna"), 3);
    }
}
