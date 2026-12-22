package pruebas;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.LoginPagina;
import pages.NuevoPacientePagina;
import pages.PanelPagina;

// Sesión 13: Page Object Model. Aquí no hay ni un By, ni un findElement, ni una espera.
public class S13_PomTest extends PruebaBase {

    @Test(groups = {"humo", "regresion"}, description = "Login correcto como administrador")
    public void loginCorrecto() {
        PanelPagina panel = new LoginPagina(driver).abrir().iniciarSesion("ana", "1234");
        Assert.assertEquals(panel.leerBienvenida(), "Bienvenido(a), Ana Quispe");
        Assert.assertEquals(panel.leerRol(), "Rol: Administrador");
    }

    @Test(groups = {"regresion"}, description = "Clave incorrecta muestra un error")
    public void loginIncorrecto() {
        LoginPagina login = new LoginPagina(driver).abrir().intentarIniciarSesion("ana", "9999");
        Assert.assertEquals(login.leerError(), "Usuario o clave incorrectos");
    }

    @Test(groups = {"regresion"}, description = "Campos vacíos piden usuario y clave")
    public void loginVacio() {
        LoginPagina login = new LoginPagina(driver).abrir().intentarIniciarSesion("", "");
        Assert.assertEquals(login.leerError(), "Ingrese usuario y clave");
    }

    @Test(groups = {"regresion"}, description = "Usuario bloqueado no entra")
    public void usuarioBloqueado() {
        LoginPagina login = new LoginPagina(driver).abrir().intentarIniciarSesion("pedro", "0000");
        Assert.assertEquals(login.leerError(), "Usuario bloqueado");
    }

    @Test(groups = {"regresion"}, description = "Sin sesión, el panel devuelve al login")
    public void accesoSinSesion() {
        LoginPagina login = new LoginPagina(driver).intentarEntrarAlPanelSinSesion();
        Assert.assertEquals(login.leerTitulo(), "Iniciar sesión");
    }

    @Test(groups = {"regresion"}, description = "Solo el administrador ve la sección Administración")
    public void permisosPorRol() {
        PanelPagina ana = new LoginPagina(driver).abrir().iniciarSesion("ana", "1234");
        Assert.assertTrue(ana.haySeccionAdministracion(), "Ana es administradora");
        LoginPagina login = ana.cerrarSesion();
        PanelPagina luis = login.iniciarSesion("luis", "abcd");
        Assert.assertEquals(luis.leerRol(), "Rol: Veterinario");
        Assert.assertFalse(luis.haySeccionAdministracion(), "Luis es veterinario");
    }

    @Test(groups = {"regresion"}, description = "Cerrar sesión vuelve al login")
    public void cerrarSesion() {
        LoginPagina login = new LoginPagina(driver).abrir()
                .iniciarSesion("luis", "abcd")
                .cerrarSesion();
        Assert.assertEquals(login.leerTitulo(), "Iniciar sesión");
    }

    @Test(groups = {"regresion"}, description = "Atender un paciente: cancelar no lo cierra, aceptar sí")
    public void atenderPaciente() {
        PanelPagina panel = new LoginPagina(driver).abrir().iniciarSesion("ana", "1234");
        Assert.assertEquals(panel.atenderPaciente("PC-001", false), "¿Atender el paciente PC-001?");
        Assert.assertEquals(panel.leerEstadoDe("PC-001"), "En espera");
        panel.atenderPaciente("PC-001", true);
        Assert.assertEquals(panel.leerEstadoDe("PC-001"), "Atendido");
        Assert.assertFalse(panel.sePuedeAtender("PC-001"), "un paciente atendido ya no se puede atender");
        Assert.assertEquals(panel.leerMensaje(), "Paciente PC-001 atendido");
    }

    @Test(groups = {"regresion"}, description = "Registrar un paciente nuevo")
    public void registrarPaciente() {
        NuevoPacientePagina nuevo = new LoginPagina(driver).abrir()
                .iniciarSesion("ana", "1234")
                .irANuevoPaciente();
        Assert.assertFalse(nuevo.estaGuardarHabilitado(), "con el título vacío no se puede guardar");
        nuevo.escribirTitulo("Firulais - Desparasitación")
                .escribirDescripcion("Pastilla cada 3 meses")
                .elegirEspecie("Perro")
                .elegirAtencion("Emergencia")
                .marcarHistoria()
                .guardar();
        Assert.assertEquals(nuevo.leerMensaje(), "Paciente registrado: Firulais - Desparasitación (Emergencia - HISTORIA NUEVA)");
        Assert.assertTrue(nuevo.leerCodigo().startsWith("PC-"), "el paciente recibe un código PC-nnn");
    }

    @Test(groups = {"regresion"}, description = "La descripción es obligatoria")
    public void descripcionObligatoria() {
        NuevoPacientePagina nuevo = new LoginPagina(driver).abrir()
                .iniciarSesion("ana", "1234")
                .irANuevoPaciente()
                .escribirTitulo("Sin descripcion")
                .guardar();
        Assert.assertEquals(nuevo.leerError(), "La descripción es obligatoria");
    }
}
