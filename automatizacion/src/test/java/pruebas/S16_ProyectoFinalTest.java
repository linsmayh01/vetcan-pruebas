package pruebas;

import basedatos.ConsultasBD;
import org.openqa.selenium.WebDriver;
import org.testng.Assert;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import pages.LoginPagina;
import pages.NuevoPacientePagina;
import pages.PanelPagina;
import utilidades.CapturaFallos;
import utilidades.ConDriver;
import utilidades.Navegador;

import java.sql.SQLException;

// Sesión 16 - PROYECTO FINAL: recorrido completo de VetCan en UN solo navegador,
// verificando la pantalla contra la base de datos MySQL.
// Cada paso depende del anterior: si uno falla, los siguientes se omiten.
@Listeners(CapturaFallos.class)
public class S16_ProyectoFinalTest implements ConDriver {

    private WebDriver driver;
    private PanelPagina panel;
    private NuevoPacientePagina nuevo;
    private String codigoNuevo;

    @BeforeClass(alwaysRun = true)
    public void abrirNavegador() throws SQLException {
        ConsultasBD.restaurarDatosIniciales();          // PREPARAR: partir de los datos del script
        driver = Navegador.abrir();
    }

    @AfterClass(alwaysRun = true)
    public void cerrarNavegador() throws SQLException {
        if (driver != null) driver.quit();
        ConsultasBD.restaurarDatosIniciales();          // LIMPIAR: dejar la BD como estaba
    }

    @Override
    public WebDriver getDriver() {
        return driver;
    }

    @Test(groups = {"humo", "regresion"}, description = "Paso 1: iniciar sesión como administradora")
    public void paso1IniciarSesion() throws SQLException {
        panel = new LoginPagina(driver).abrir().iniciarSesion("ana", "1234");
        Assert.assertEquals(panel.leerBienvenida(), "Bienvenido(a), " + ConsultasBD.nombreDeUsuario("ana"));
    }

    @Test(dependsOnMethods = "paso1IniciarSesion", groups = {"humo", "regresion"},
            description = "Paso 2: el resumen coincide con la base de datos")
    public void paso2Resumen() throws SQLException {
        String esperado = "Resumen cargado: " + ConsultasBD.contarPacientes() + " pacientes ("
                + ConsultasBD.contarPorEstado("En espera") + " en espera, "
                + ConsultasBD.contarPorEstado("En consulta") + " en consulta, "
                + ConsultasBD.contarPorEstado("Atendido") + " atendidos)";
        Assert.assertEquals(panel.leerResumen(), esperado);
    }

    @Test(dependsOnMethods = "paso2Resumen", groups = {"humo", "regresion"},
            description = "Paso 3: buscar un paciente por título")
    public void paso3Buscar() {
        panel.buscar("plumaje");
        Assert.assertEquals(panel.leerResultado(), "1 paciente encontrado");
        Assert.assertEquals(panel.leerIds().get(0), "PC-002");
    }

    @Test(dependsOnMethods = "paso3Buscar", groups = {"regresion"},
            description = "Paso 4: filtrar por estado y comparar con la base de datos")
    public void paso4Filtrar() throws SQLException {
        panel.buscar("");                                   // quita el texto de búsqueda
        panel.filtrarPorEstado("En espera");
        Assert.assertEquals(panel.contarFilas(), ConsultasBD.contarPorEstado("En espera"));
    }

    @Test(dependsOnMethods = "paso4Filtrar", groups = {"humo", "regresion"},
            description = "Paso 5: registrar un paciente nuevo y verlo en la BD")
    public void paso5NuevoPaciente() throws SQLException {
        nuevo = panel.irANuevoPaciente();
        nuevo.escribirTitulo("Kiwi - Chequeo general")
                .escribirDescripcion("Pérdida de apetito desde hace dos días")
                .elegirEspecie("Perro")
                .elegirAtencion("Consulta")
                .guardar();
        Assert.assertEquals(nuevo.leerMensaje(), "Paciente registrado: Kiwi - Chequeo general (Consulta)");
        codigoNuevo = nuevo.leerCodigo();
        Assert.assertEquals(ConsultasBD.datosDelPaciente(codigoNuevo), "Kiwi - Chequeo general | Consulta | En espera | ana");
    }

    @Test(dependsOnMethods = "paso5NuevoPaciente", groups = {"regresion"},
            description = "Paso 6: volver al panel y atender un paciente (se guarda en la BD)")
    public void paso6AtenderPaciente() throws SQLException {
        panel = nuevo.volver();
        panel.atenderPaciente("PC-001", true);
        Assert.assertEquals(panel.leerEstadoDe("PC-001"), "Atendido");
        Assert.assertEquals(panel.leerMensaje(), "Paciente PC-001 atendido");
        Assert.assertEquals(ConsultasBD.estadoDePaciente("PC-001"), "Atendido");
    }

    @Test(dependsOnMethods = "paso6AtenderPaciente", groups = {"regresion"},
            description = "Paso 7: generar el reporte")
    public void paso7Reporte() {
        Assert.assertEquals(panel.generarReporte(), "Reporte listo");
    }

    @Test(dependsOnMethods = "paso7Reporte", groups = {"humo", "regresion"},
            description = "Paso 8: atender sesión")
    public void paso8CerrarSesion() {
        LoginPagina login = panel.cerrarSesion();
        Assert.assertEquals(login.leerTitulo(), "Iniciar sesión");
    }
}
