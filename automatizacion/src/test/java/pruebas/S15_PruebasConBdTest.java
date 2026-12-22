package pruebas;

import basedatos.ConsultasBD;
import datos.DatosMascotas;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.LoginPagina;
import pages.NuevoPacientePagina;
import pages.PanelPagina;

import java.sql.SQLException;

// Sesión 15 (segunda parte): la pantalla contra la base de datos.
// Datos de prueba leídos de MySQL y verificación de que lo que se ve es lo que hay.
public class S15_PruebasConBdTest extends PruebaBase {

    @Test(dataProvider = "loginsInvalidos", dataProviderClass = DatosMascotas.class, groups = {"regresion"},
            description = "Logins inválidos leídos de la tabla casos_login")
    public void loginInvalidoDesdeBd(String usuario, String clave, String mensajeEsperado) {
        LoginPagina login = new LoginPagina(driver).abrir().intentarIniciarSesion(usuario, clave);
        Assert.assertEquals(login.leerError(), mensajeEsperado);
    }

    @Test(dataProvider = "usuariosActivos", dataProviderClass = DatosMascotas.class, groups = {"humo", "regresion"},
            description = "Cada usuario activo de la BD puede ingresar")
    public void usuarioActivoIngresa(String usuario, String clave, String nombre, String rol) {
        PanelPagina panel = new LoginPagina(driver).abrir().iniciarSesion(usuario, clave);
        Assert.assertEquals(panel.leerBienvenida(), "Bienvenido(a), " + nombre);
        Assert.assertEquals(panel.leerRol(), "Rol: " + rol);
    }

    @Test(dataProvider = "usuariosBloqueados", dataProviderClass = DatosMascotas.class, groups = {"regresion"},
            description = "Cada usuario bloqueado de la BD es rechazado")
    public void usuarioBloqueadoNoIngresa(String usuario, String clave, String nombre, String rol) {
        LoginPagina login = new LoginPagina(driver).abrir().intentarIniciarSesion(usuario, clave);
        Assert.assertEquals(login.leerError(), "Usuario bloqueado");
    }

    @Test(groups = {"regresion"}, description = "El resumen de pantalla coincide con la base de datos")
    public void resumenCoincideConBd() throws SQLException {
        PanelPagina panel = new LoginPagina(driver).abrir().iniciarSesion("ana", "1234");
        String esperado = String.format("Resumen cargado: %d pacientes (%d en espera, %d en consulta, %d atendidos)",
                ConsultasBD.contarPacientes(),
                ConsultasBD.contarPorEstado("En espera"),
                ConsultasBD.contarPorEstado("En consulta"),
                ConsultasBD.contarPorEstado("Atendido"));
        Assert.assertEquals(panel.leerResumen(), esperado);
    }

    @Test(groups = {"regresion"}, description = "Las filas de la tabla son las pacientes de la base de datos")
    public void filasCoincidenConBd() throws SQLException {
        PanelPagina panel = new LoginPagina(driver).abrir().iniciarSesion("ana", "1234");
        Assert.assertEquals(panel.contarFilas(), ConsultasBD.contarPacientes());
    }

    @DataProvider(name = "estados")
    public Object[][] estados() {
        return new Object[][] {{"En espera"}, {"En consulta"}, {"Atendido"}};
    }

    @Test(dataProvider = "estados", groups = {"regresion"},
            description = "Filtrar por estado muestra tantas filas como pacientes hay en la base de datos")
    public void filtroCoincideConBd(String estado) throws SQLException {
        PanelPagina panel = new LoginPagina(driver).abrir().iniciarSesion("ana", "1234");
        panel.filtrarPorEstado(estado);
        Assert.assertEquals(panel.contarFilas(), ConsultasBD.contarPorEstado(estado));
    }

    @Test(groups = {"regresion"}, description = "Solo el administrador ve el total de usuarios y coincide con la BD")
    public void totalDeUsuariosCoincideConBd() throws SQLException {
        PanelPagina panel = new LoginPagina(driver).abrir().iniciarSesion("ana", "1234");
        Assert.assertEquals(panel.leerTotalUsuarios(), "Usuarios registrados: " + ConsultasBD.contarUsuarios());
    }

    // ¿La pantalla GUARDA en la BD? Un paciente creado en pantalla debe estar en MySQL.
    @Test(groups = {"humo", "regresion"}, description = "El paciente registrado en pantalla queda guardado en la BD")
    public void pacienteSeGuardaEnLaBd() throws SQLException {
        NuevoPacientePagina nuevo = new LoginPagina(driver).abrir()
                .iniciarSesion("ana", "1234")
                .irANuevoPaciente()
                .escribirTitulo("Kiwi - Chequeo general")
                .escribirDescripcion("Pérdida de apetito desde hace dos días")
                .elegirAtencion("Consulta")
                .guardar();
        Assert.assertEquals(nuevo.leerMensaje(), "Paciente registrado: Kiwi - Chequeo general (Consulta)");

        String codigo = nuevo.leerCodigo();                 // el código se lee, no se escribe fijo
        Assert.assertEquals(ConsultasBD.datosDelPaciente(codigo), "Kiwi - Chequeo general | Consulta | En espera | ana");
        Assert.assertEquals(ConsultasBD.contarPacientes(), 9);
    }

    @Test(groups = {"regresion"}, description = "Atender un paciente en pantalla cambia su estado en la BD")
    public void atendidoSeGuardaEnLaBd() throws SQLException {
        PanelPagina panel = new LoginPagina(driver).abrir().iniciarSesion("luis", "abcd");
        Assert.assertEquals(ConsultasBD.estadoDePaciente("PC-001"), "En espera");
        panel.atenderPaciente("PC-001", true);
        Assert.assertEquals(ConsultasBD.estadoDePaciente("PC-001"), "Atendido");
    }
}
