package pe.edu.iestp.vetcan;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

// Sesión 3: pruebas unitarias con JUnit 5 y el patrón Arrange - Act - Assert
class ReglasPacienteTest {

    // ---------- Los 7 caminos independientes de evaluarAtencion (sesión 2) ----------

    @Test
    @DisplayName("Camino 1: tipo nulo lanza excepción")
    void camino1_tipo_nulo() {
        // Arrange
        String tipo = null;
        // Act + Assert
        assertThrows(IllegalArgumentException.class,
                () -> ReglasPaciente.evaluarAtencion(tipo, false, 1));
    }

    @Test
    @DisplayName("Camino 2: minutos negativos lanza excepción")
    void camino2_minutos_negativos() {
        assertThrows(IllegalArgumentException.class,
                () -> ReglasPaciente.evaluarAtencion("Consulta", false, -1));
    }

    @Test
    @DisplayName("Camino 3: Emergencia dentro del tiempo -> EMERGENCIA")
    void camino3_emergencia() {
        assertEquals("EMERGENCIA", ReglasPaciente.evaluarAtencion("Emergencia", false, 5));
    }

    @Test
    @DisplayName("Camino 4: Consulta dentro del tiempo -> CONSULTA")
    void camino4_consulta() {
        assertEquals("CONSULTA", ReglasPaciente.evaluarAtencion("Consulta", false, 20));
    }

    @Test
    @DisplayName("Camino 5: Control dentro del tiempo -> CONTROL")
    void camino5_control() {
        assertEquals("CONTROL", ReglasPaciente.evaluarAtencion("Control", false, 40));
    }

    @Test
    @DisplayName("Camino 6: paciente con historia nueva -> HISTORIA_NUEVA")
    void camino6_historia() {
        assertEquals("HISTORIA_NUEVA", ReglasPaciente.evaluarAtencion("Control", true, 0));
    }

    @Test
    @DisplayName("Camino 7: espera mayor al máximo -> REPROGRAMAR")
    void camino7_reprogramar() {
        assertEquals("REPROGRAMAR", ReglasPaciente.evaluarAtencion("Consulta", false, 45));
    }

    // ---------- Más pruebas ----------

    @Test
    void valorLimite() {
        // Arrange + Act + Assert: 10 minutos todavía está en tiempo y 11 no
        assertEquals("EMERGENCIA", ReglasPaciente.evaluarAtencion("Emergencia", false, 10));
        assertEquals("REPROGRAMAR", ReglasPaciente.evaluarAtencion("Emergencia", false, 11));
    }

    @ParameterizedTest(name = "tarifa {0} -> {1}")
    @CsvSource({"Emergencia,80", "Consulta,40", "Control,25", "Otro,25"})
    void tarifa(String tipo, int esperado) {
        assertEquals(esperado, ReglasPaciente.tarifa(tipo));
    }

    @ParameterizedTest(name = "estado={0}, rol={1} -> {2}")
    @CsvSource({"En espera,Administrador,true", "En consulta,Veterinario,true", "Atendido,Administrador,false", "En espera,Visitante,false"})
    void puedeAtender(String estado, String rol, boolean esperado) {
        assertEquals(esperado, ReglasPaciente.puedeAtender(estado, rol));
    }

    @Test
    void validacionDeTitulo() {
        assertAll("título",
                () -> assertTrue(ReglasPaciente.tituloValido("Parcial 1")),
                () -> assertTrue(ReglasPaciente.tituloValido("  Redes  ")),
                () -> assertFalse(ReglasPaciente.tituloValido("PC")),
                () -> assertFalse(ReglasPaciente.tituloValido("     ")),
                () -> assertFalse(ReglasPaciente.tituloValido(null)));
    }
}
