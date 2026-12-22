package datos;

import basedatos.ConsultasBD;
import org.testng.annotations.DataProvider;

import java.sql.SQLException;

// Todos los DataProvider en un solo lugar. Los de login salen de la BASE DE DATOS.
public class DatosMascotas {

    // {usuario, clave, mensaje esperado}  (tabla casos_login)
    @DataProvider(name = "loginsInvalidos")
    public static Object[][] loginsInvalidos() throws SQLException {
        return ConsultasBD.casosLoginInvalidos();
    }

    // {usuario, clave, nombre, rol}  (usuarios activos de la tabla usuarios)
    @DataProvider(name = "usuariosActivos")
    public static Object[][] usuariosActivos() throws SQLException {
        return ConsultasBD.usuarios(false);
    }

    @DataProvider(name = "usuariosBloqueados")
    public static Object[][] usuariosBloqueados() throws SQLException {
        return ConsultasBD.usuarios(true);
    }

    // {texto a buscar, cantidad de pacientes, mensaje esperado}
    @DataProvider(name = "busquedas")
    public static Object[][] busquedas() {
        return new Object[][] {
                {"plumaje", 1, "1 paciente encontrado"},
                {"PLUMAJE", 1, "1 paciente encontrado"},
                {"vacuna", 3, "3 pacientes encontrados"},
                {"xyz", 0, "0 pacientes encontrados"},
                {"", 8, "8 pacientes encontrados"}
        };
    }

    // {nombre, usuario, clave}
    @DataProvider(name = "registrosValidos")
    public static Object[][] registrosValidos() {
        return new Object[][] {
                {"Mario Huanca", "prueba_mario", "m123"},
                {"Elena Ccori", "prueba_elena", "e456"}
        };
    }

    // {nombre, usuario, clave, error esperado}
    @DataProvider(name = "registrosInvalidos")
    public static Object[][] registrosInvalidos() {
        return new Object[][] {
                {"", "prueba_x1", "1234", "Complete todos los campos"},
                {"Sin Usuario", "", "1234", "Complete todos los campos"},
                {"Sin Clave", "prueba_x2", "", "Complete todos los campos"},
                {"Otra Ana", "ana", "9999", "El usuario ya existe"}
        };
    }
}
