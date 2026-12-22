# Sesión 2 – Método del camino básico y cobertura de código

Método bajo análisis: `ReglasPaciente.evaluarAtencion(tipo, historia, minutosEspera)` (`unitarias/src/main/java/pe/edu/iestp/vetcan/ReglasPaciente.java`).

## 1. Código numerado

```java
if (tipo == null || minutosEspera < 0) {       // A: tipo == null   B: minutos < 0
    throw new IllegalArgumentException(...);              // C
}
if (tipo.equals("Emergencia")) {                 // D
    nivel = "EMERGENCIA";                                       // E
} else if (tipo.equals("Consulta")) {              // F
    nivel = "CONSULTA";                                   // G
} else {
    nivel = "CONTROL";                                  // H
}
if (historia) {                                  // I
    return "HISTORIA_NUEVA";                              // J
} else if (minutosEspera > tiempoMaximo(tipo)) { // K
    return "REPROGRAMAR";                                   // L
}
return nivel;                                        // M
```

## 2. Grafo de flujo

```mermaid
flowchart TD
    A{A: tipo nulo?} -- sí --> C[C: lanza excepción]
    A -- no --> B{B: minutos < 0?}
    B -- sí --> C
    B -- no --> D{D: es Emergencia?}
    D -- sí --> E[E: nivel = EMERGENCIA]
    D -- no --> F{F: es Consulta?}
    F -- sí --> G[G: nivel = CONSULTA]
    F -- no --> H[H: nivel = CONTROL]
    E --> I
    G --> I
    H --> I
    I{I: ¿historia nueva?} -- sí --> J[J: HISTORIA_NUEVA]
    I -- no --> K{K: minutos > máximo?}
    K -- sí --> L[L: REPROGRAMAR]
    K -- no --> M[M: return nivel]
    C --> X((fin))
    J --> X
    L --> X
    M --> X
```

## 3. Complejidad ciclomática V(G)

- Nodos de decisión (predicados): A, B, D, F, I, K = **6**  →  V(G) = 6 + 1 = **7**
- Por aristas y nodos: E = 19, N = 14  →  V(G) = E − N + 2 = 19 − 14 + 2 = **7**
- Por regiones del grafo: **7**

Son necesarios **7 casos de prueba** para recorrer todos los caminos independientes.

## 4. Caminos independientes y casos de prueba

| Camino | Recorrido | Entrada | Salida esperada | Prueba JUnit |
|---|---|---|---|---|
| 1 | A → C → fin | `null`, false, 1 | `IllegalArgumentException` | `camino1_tipo_nulo` |
| 2 | A → B → C → fin | "Consulta", false, −1 | `IllegalArgumentException` | `camino2_minutos_negativos` |
| 3 | A → B → D → E → I → K → M | "Emergencia", false, 5 | `EMERGENCIA` | `camino3_emergencia` |
| 4 | A → B → D → F → G → I → K → M | "Consulta", false, 20 | `CONSULTA` | `camino4_consulta` |
| 5 | A → B → D → F → H → I → K → M | "Control", false, 40 | `CONTROL` | `camino5_control` |
| 6 | A → B → D → F → H → I → J | "Control", true, 0 | `HISTORIA_NUEVA` | `camino6_historia` |
| 7 | A → B → D → F → G → I → K → L | "Consulta", false, 45 | `REPROGRAMAR` | `camino7_reprogramar` |

## 5. Cobertura de código

Los 7 caminos cubren el 100 % de las sentencias y de las ramas de `evaluarAtencion`.

Para medirla:

- **IntelliJ:** clic derecho sobre `ReglasPacienteTest` → *Run 'ReglasPacienteTest' with Coverage*.
- **Maven (JaCoCo):** `mvn test` dentro de `unitarias/` y abrir `unitarias/target/site/jacoco/index.html`.

Captura el reporte y pégalo aquí: `docs/img/cobertura.png`.
