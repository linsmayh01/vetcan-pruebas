package pe.edu.iestp.vetcan;

/**
 * Reglas de negocio de VetCan.
 * Sesión 2 (camino básico): evaluarAtencion tiene V(G) = 7  -> ver docs/02-camino-basico.md
 */
public class ReglasPaciente {

    // Minutos máximos de espera antes de reprogramar la atención
    public static int tiempoMaximo(String tipo) {
        switch (tipo) {
            case "Emergencia": return 10;
            case "Consulta":   return 30;
            default:           return 60;
        }
    }

    // Tarifa de la atención en soles
    public static int tarifa(String tipo) {
        switch (tipo) {
            case "Emergencia": return 80;
            case "Consulta":   return 40;
            default:           return 25;
        }
    }

    /**
     * Evaluación de la atención.
     * Devuelve EMERGENCIA, CONSULTA, CONTROL, HISTORIA_NUEVA o REPROGRAMAR según el caso.
     */
    public static String evaluarAtencion(String tipo, boolean historia, int minutosEspera) {
        if (tipo == null || minutosEspera < 0) {                                // 1 y 2
            throw new IllegalArgumentException("Datos del paciente inválidos");
        }
        String nivel;
        if (tipo.equals("Emergencia")) {                                  // 3
            nivel = "EMERGENCIA";
        } else if (tipo.equals("Consulta")) {                          // 4
            nivel = "CONSULTA";
        } else {
            nivel = "CONTROL";
        }
        if (historia) {                                                    // 5
            return "HISTORIA_NUEVA";
        } else if (minutosEspera > tiempoMaximo(tipo)) {                      // 6
            return "REPROGRAMAR";
        }
        return nivel;
    }

    // Se puede cambiar al estado final si todavía no lo está y lo hace un Administrador o un Veterinario
    public static boolean puedeAtender(String estado, String rol) {
        if ("Atendido".equals(estado)) {
            return false;
        }
        return "Administrador".equals(rol) || "Veterinario".equals(rol);
    }

    // El título es válido si tiene 5 o más caracteres (sin contar espacios de los bordes)
    public static boolean tituloValido(String titulo) {
        return titulo != null && titulo.trim().length() >= 5;
    }
}
