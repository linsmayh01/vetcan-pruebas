package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;

// Page Object de nuevo.php
public class NuevoPacientePagina extends PaginaBase {

    // 1. LOCALIZADORES
    private final By tituloPagina = By.id("tituloPagina");
    private final By campoTitulo = By.id("titulo");
    private final By campoDescripcion = By.id("descripcion");
    private final By listaEspecie = By.id("especie");
    private final By listaAtencion = By.id("atencion");
    private final By casillaHistoria = By.id("historia");
    private final By botonGuardar = By.id("btnGuardar");
    private final By botonVolver = By.id("btnVolver");
    private final By mensajeError = By.id("error");
    private final By mensaje = By.id("mensaje");
    private final By codigoPaciente = By.id("codigoPaciente");

    public NuevoPacientePagina(WebDriver driver) {
        super(driver);
        espera.until(ExpectedConditions.visibilityOfElementLocated(tituloPagina));
    }

    // 2. ACCIONES
    public NuevoPacientePagina escribirTitulo(String titulo) {
        escribir(campoTitulo, titulo);
        return this;
    }

    public NuevoPacientePagina escribirDescripcion(String descripcion) {
        escribir(campoDescripcion, descripcion);
        return this;
    }

    public NuevoPacientePagina elegirEspecie(String especie) {
        new Select(driver.findElement(listaEspecie)).selectByVisibleText(especie);
        return this;
    }

    public NuevoPacientePagina elegirAtencion(String atencion) {
        new Select(driver.findElement(listaAtencion)).selectByVisibleText(atencion);
        return this;
    }

    public NuevoPacientePagina marcarHistoria() {
        if (!driver.findElement(casillaHistoria).isSelected()) {
            hacerClic(casillaHistoria);
        }
        return this;
    }

    public NuevoPacientePagina guardar() {
        hacerClic(botonGuardar);
        return this;
    }

    public PanelPagina volver() {
        hacerClic(botonVolver);
        return new PanelPagina(driver);
    }

    // 3. LECTURAS
    public boolean estaGuardarHabilitado() {
        return driver.findElement(botonGuardar).isEnabled();
    }

    public String leerError() {
        return leerTextoNoVacio(mensajeError);
    }

    // Al guardar la página se recarga; leerTexto espera a que aparezca el mensaje
    public String leerMensaje() {
        return leerTexto(mensaje);
    }

    // "Código de paciente: PC-009" -> "PC-009"
    public String leerCodigo() {
        return leerTexto(codigoPaciente).replace("Código de paciente: ", "");
    }

    public String leerAtencionElegida() {
        return new Select(driver.findElement(listaAtencion)).getFirstSelectedOption().getText();
    }
}
