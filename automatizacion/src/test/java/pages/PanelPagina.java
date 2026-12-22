package pages;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

import java.util.ArrayList;
import java.util.List;

// Page Object de panel.php
public class PanelPagina extends PaginaBase {

    // 1. LOCALIZADORES
    private final By bienvenida = By.id("bienvenida");
    private final By rol = By.id("rol");
    private final By botonSalir = By.id("btnSalir");
    private final By cargando = By.id("cargando");
    private final By resumen = By.id("resumen");
    private final By campoBuscar = By.id("buscar");
    private final By listaEstado = By.id("filtroEstado");
    private final By botonBuscar = By.id("btnBuscar");
    private final By resultado = By.id("resultado");
    private final By filas = By.cssSelector("#tablaPacientes tbody tr");
    private final By mensaje = By.id("mensaje");
    private final By botonNuevo = By.id("btnNuevo");
    private final By botonReporte = By.id("btnReporte");
    private final By reporte = By.id("reporte");
    private final By seccionAdmin = By.id("seccionAdmin");
    private final By totalUsuarios = By.id("totalUsuarios");

    public PanelPagina(WebDriver driver) {
        super(driver);
        // Al crear la página esperamos a que el panel esté cargado
        espera.until(ExpectedConditions.visibilityOfElementLocated(bienvenida));
    }

    // Localizador que depende del paciente (cadena de texto + id)
    private By botonAtenderDe(String idPaciente) {
        return By.id("btnAtender-" + idPaciente);
    }

    // 2. ACCIONES
    public void buscar(String texto) {
        escribir(campoBuscar, texto);
        enviarBusqueda();
    }

    public void filtrarPorEstado(String estado) {
        new Select(espera.until(ExpectedConditions.visibilityOfElementLocated(listaEstado)))
                .selectByVisibleText(estado);
        enviarBusqueda();
    }

    // Buscar recarga la página: esperamos a que el resultado viejo desaparezca (stale)
    // y a que aparezca el nuevo "N pacientes encontrados".
    private void enviarBusqueda() {
        WebElement resultadoViejo = driver.findElement(resultado);
        hacerClic(botonBuscar);
        espera.until(ExpectedConditions.stalenessOf(resultadoViejo));
        espera.until(ExpectedConditions.textToBePresentInElementLocated(resultado, "encontrado"));
    }

    // Cierra un paciente: acepta o cancela la ventana de confirmación y devuelve su texto
    public String atenderPaciente(String idPaciente, boolean confirmar) {
        hacerClic(botonAtenderDe(idPaciente));
        Alert alerta = espera.until(ExpectedConditions.alertIsPresent());
        String texto = alerta.getText();
        if (confirmar) {
            alerta.accept();
            // la página se recarga: esperamos el mensaje "Paciente PC-001 atendido"
            espera.until(ExpectedConditions.textToBePresentInElementLocated(mensaje, "atendido"));
        } else {
            alerta.dismiss();
        }
        return texto;
    }

    public String generarReporte() {
        hacerClic(botonReporte);
        return leerTexto(reporte);          // tarda 2 s: leerTexto espera hasta 10 s
    }

    public NuevoPacientePagina irANuevoPaciente() {
        hacerClic(botonNuevo);
        return new NuevoPacientePagina(driver);
    }

    public LoginPagina cerrarSesion() {
        hacerClic(botonSalir);
        return new LoginPagina(driver);
    }

    // 3. LECTURAS
    public String leerBienvenida() {
        return leerTexto(bienvenida);
    }

    public String leerRol() {
        return leerTexto(rol);
    }

    // El resumen tarda 1.5 s: esperamos a que desaparezca "Cargando resumen..."
    public String leerResumen() {
        espera.until(ExpectedConditions.invisibilityOfElementLocated(cargando));
        return leerTexto(resumen);
    }

    public String leerResultado() {
        return leerTexto(resultado);
    }

    public int contarFilas() {
        return driver.findElements(filas).size();
    }

    public List<String> leerIds() {
        List<String> ids = new ArrayList<>();
        for (WebElement fila : driver.findElements(filas)) {
            ids.add(fila.findElement(By.tagName("td")).getText());
        }
        return ids;
    }

    public String leerEstadoDe(String idPaciente) {
        return leerTexto(By.id("estado-" + idPaciente));
    }

    public boolean sePuedeAtender(String idPaciente) {
        return driver.findElement(botonAtenderDe(idPaciente)).isEnabled();
    }

    public String leerMensaje() {
        return leerTexto(mensaje);
    }

    public String leerTotalUsuarios() {
        return leerTexto(totalUsuarios);
    }

    public boolean haySeccionAdministracion() {
        return existe(seccionAdmin);
    }
}
