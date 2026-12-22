package pruebas;

import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;
import utilidades.AccesoRapido;
import utilidades.Rutas;

import java.time.Duration;

// Sesión 9: interacción con elementos (clic, escribir, seleccionar, casillas y alertas)
public class S09_InteraccionesTest extends PruebaBase {

    @Test(groups = {"regresion"}, description = "Escribir, borrar y hacer clic")
    public void escribirBorrarYClic() {
        driver.get(Rutas.pagina("login.php"));
        driver.findElement(By.id("usuario")).sendKeys("ana");
        driver.findElement(By.id("usuario")).clear();
        driver.findElement(By.id("btnIngresar")).click();
        Assert.assertEquals(driver.findElement(By.id("error")).getText(), "Ingrese usuario y clave");
    }

    @Test(groups = {"regresion"}, description = "Marcar y desmarcar una casilla")
    public void casilla() {
        driver.get(Rutas.pagina("login.php"));
        Assert.assertFalse(driver.findElement(By.id("recordar")).isSelected());
        driver.findElement(By.id("recordar")).click();
        Assert.assertTrue(driver.findElement(By.id("recordar")).isSelected());
        driver.findElement(By.id("recordar")).click();
        Assert.assertFalse(driver.findElement(By.id("recordar")).isSelected());
    }

    @Test(groups = {"regresion"}, description = "Elegir en listas desplegables de tres formas")
    public void listas() {
        AccesoRapido.entrarComoAna(driver);
        Select lista = new Select(driver.findElement(By.id("filtroEstado")));
        lista.selectByVisibleText("Atendido");
        Assert.assertEquals(lista.getFirstSelectedOption().getText(), "Atendido");
        lista.selectByIndex(1);
        Assert.assertEquals(lista.getFirstSelectedOption().getText(), "En espera");
        Assert.assertEquals(lista.getOptions().size(), 4);
    }

    @Test(groups = {"regresion"}, description = "Elegir por value (atencion) y leer atributos")
    public void listaPorValor() {
        AccesoRapido.entrarComoAna(driver);
        driver.get(Rutas.pagina("nuevo.php"));
        Select atencion = new Select(driver.findElement(By.id("atencion")));
        Assert.assertEquals(atencion.getFirstSelectedOption().getText(), "Consulta");   // viene seleccionada
        atencion.selectByValue("emergencia");
        Assert.assertEquals(atencion.getFirstSelectedOption().getText(), "Emergencia");
        Assert.assertEquals(driver.findElement(By.id("titulo")).getAttribute("placeholder"), "Mínimo 5 caracteres");
    }

    @Test(groups = {"regresion"}, description = "Un botón se habilita al escribir")
    public void botonSeHabilita() {
        AccesoRapido.entrarComoAna(driver);
        driver.get(Rutas.pagina("nuevo.php"));
        Assert.assertFalse(driver.findElement(By.id("btnGuardar")).isEnabled());
        driver.findElement(By.id("titulo")).sendKeys("Firulais - Desparasitación");
        Assert.assertTrue(driver.findElement(By.id("btnGuardar")).isEnabled());
    }

    @Test(groups = {"regresion"}, description = "Alerta de confirmación: aceptar y cancelar")
    public void alertas() {
        AccesoRapido.entrarComoAna(driver);
        WebDriverWait espera = new WebDriverWait(driver, Duration.ofSeconds(10));

        driver.findElement(By.id("btnAtender-PC-001")).click();
        Alert alerta = espera.until(ExpectedConditions.alertIsPresent());
        Assert.assertEquals(alerta.getText(), "¿Atender el paciente PC-001?");
        alerta.dismiss();                                                      // Cancelar
        Assert.assertEquals(driver.findElement(By.id("estado-PC-001")).getText(), "En espera");

        driver.findElement(By.id("btnAtender-PC-001")).click();
        espera.until(ExpectedConditions.alertIsPresent()).accept();            // Aceptar: la página se recarga
        espera.until(ExpectedConditions.textToBe(By.id("estado-PC-001"), "Atendido"));
        // (la base de datos vuelve a su estado inicial en PruebaBase.limpiarBaseDeDatos)
    }
}
