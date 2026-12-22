# VetCan – Proyecto final de Testing y Automatización de Pruebas Funcionales

IESTP «Manuel Núñez Butrón» · Desarrollo de Sistemas de Información · 2026-II

VetCan es un **sistema de clínica veterinaria** (pacientes y consultas de una clínica veterinaria) hecho en **PHP + MySQL y ejecutado en XAMPP**, igual que BiblioTech de la guía 15. Las pruebas se escriben en **IntelliJ IDEA** y aplican todo el semestre: casos de prueba, JUnit, Postman/Newman, Selenium IDE, WebDriver, esperas, excepciones, Page Object Model, TestNG, DataProvider, humo y regresión, y JDBC contra MySQL.

## Requisitos
XAMPP (Apache y MySQL) · JDK 21 · IntelliJ IDEA · Firefox y/o Chrome · Git · (opcional) Postman y Node.js para Newman.

## 1. Instalar la aplicación en XAMPP (una sola vez)
1. Abre el **XAMPP Control Panel** y pulsa *Start* en **Apache** y **MySQL**.
2. Doble clic en `xampp/instalar-en-xampp.bat` (copia la app a `C:\xampp\htdocs\vetcan` e importa la base).
   Si prefieres hacerlo a mano: copia la carpeta `xampp/vetcan` a `C:\xampp\htdocs\` e importa `xampp/vetcan.sql` en `http://localhost/phpmyadmin` (pestaña *Importar*).
3. Prueba en el navegador: **http://localhost/vetcan/login.php** (usuario `ana`, clave `1234`).

Para dejar los datos como al inicio en cualquier momento, vuelve a importar `xampp/vetcan.sql`.
Si tu MySQL tiene contraseña u otro puerto: cámbialo en `xampp/vetcan/conexion.php` y en `BaseDatos.java` (o con `-Dbd.url`, `-Dbd.usuario`, `-Dbd.clave`).

## 2. Abrir las pruebas en IntelliJ
`File → Open` → la carpeta del proyecto (el `pom.xml` de la raíz) → *Trust Project* → espera a que Maven descargue las dependencias. Selenium Manager descarga solo el driver del navegador.

## Estructura
```
pom.xml                      proyecto padre (2 módulos)
xampp/                       el sistema bajo prueba: vetcan/ (PHP), vetcan.sql, instalar-en-xampp.bat
docs/                        sesiones 1 y 2: casos de prueba y camino básico
unitarias/                   sesiones 2-3: JUnit 5 + JaCoCo
postman/                     sesiones 4-5: colección, entorno y script de Newman
selenium-ide/                sesión 6: proyecto .side
automatizacion/
  src/test/java/basedatos    BaseDatos (conexión) y ConsultasBD (consultas JDBC)
  src/test/java/utilidades   Navegador, Rutas, AccesoRapido, captura de fallos
  src/test/java/pages        Page Objects (sesión 13)
  src/test/java/datos        DataProviders (sesiones 14-15)
  src/test/java/pruebas      una clase por sesión: S07 … S16
  testng*.xml                suites: regresión, humo, cross browser, final
git/                         scripts para subir cada semana a GitHub
```

## Qué corresponde a cada semana del sílabo
| Sem. | Sesión | Contenido | Dónde está |
|---|---|---|---|
| 2 | 1 | Diseño de casos de prueba | `docs/01-casos-de-prueba.md` |
| 3 | 2 | Camino básico, cobertura | `docs/02-camino-basico.md`, `ReglasPaciente.java` |
| 4 | 3 | JUnit, AAA, aserciones | `unitarias/…/ReglasPacienteTest.java` |
| 5 | 4 | Pruebas de API con Postman | `postman/VetCan.postman_collection.json` (API en `xampp/vetcan/api`) |
| 6 | 5 | Colecciones y Newman | `postman/ejecutar-newman.*` |
| 7 | 6 | Selenium IDE | `selenium-ide/VetCan.side` |
| 8 | 7 | WebDriver y cross browser | `S07_WebDriverTest`, `testng-crossbrowser.xml` |
| 9 | 8 | Localizadores, selectores | `S08_LocalizadoresTest` |
| 10 | 9 | Interacciones y alertas | `S09_InteraccionesTest` |
| 11 | 10 | Localizadores relativos | `S10_RelativosTest` |
| 12 | 11 | Esperas | `S11_EsperasTest` |
| 13 | 12 | Excepciones | `S12_ExcepcionesTest` |
| 14 | 13 | Page Object Model | `pages/`, `S13_PomTest` |
| 15 | 14 | TestNG, DataProvider, humo y regresión | `S14_*`, `testng*.xml` |
| 16 | 15 | Pruebas con base de datos (JDBC) | `basedatos/`, `S15_*` |
| 17 | 16 | Proyecto final | `S16_ProyectoFinalTest`, `testng-final.xml` |

## 3. Ejecutar
En IntelliJ: ▶ junto a cualquier clase `S..._Test` (o clic derecho sobre un `testng*.xml` → Run).
Por terminal (carpeta `automatizacion/`):
```
mvn test                                  regresión completa
mvn test -Dsuite=testng-humo.xml          solo humo
mvn test -Dsuite=testng-crossbrowser.xml  Firefox y Chrome
mvn test -Dsuite=testng-final.xml         recorrido final (sustentación)
mvn test -Dnavegador=chrome
mvn test -Dbase.url=http://localhost:8080/vetcan/     si Apache usa otro puerto
```
- **Unitarias y cobertura:** `mvn test` en `unitarias/` → `target/site/jacoco/index.html`.
- **Reportes de TestNG:** `automatizacion/target/surefire-reports/` (abre `emailable-report.html`). Las capturas de pruebas fallidas van a `automatizacion/capturas/`.
- **Newman:** `postman/ejecutar-newman.bat` (necesita Node.js y `npm install -g newman`).
- **Selenium IDE:** importa `selenium-ide/VetCan.side` (la Base URL ya es `http://localhost/vetcan`).

**Aislamiento:** después de cada prueba, `PruebaBase.limpiarBaseDeDatos()` deja MySQL como al inicio (borra lo creado y reabre lo atendido), así las pruebas se pueden repetir mil veces. Al terminar, la tabla `pacientes` debe tener 8 filas y `usuarios` 4.

## 4. Subir a GitHub
1. Crea en github.com un repositorio **vacío** (sin README) llamado `vetcan-pruebas`.
2. En la terminal de IntelliJ, en la raíz del proyecto:
```
bash git/crear-historial.sh        (Windows: git\crear-historial.bat)
git remote add origin https://github.com/TU_USUARIO/vetcan-pruebas.git
git push -u origin main --tags
```
Se crea un commit y una etiqueta por semana (`semana-02` … `semana-17`).
3. Para lo que sigue: `bash git/subir-semana.sh 18 "lo que hice"` (Windows: `git\subir-semana.bat 18 "lo que hice"`).

Si GitHub pide contraseña, usa un *Personal Access Token* (Settings → Developer settings → Tokens) o inicia sesión desde IntelliJ (`Settings → Version Control → GitHub`).

## Si algo falla
| Síntoma | Causa probable |
|---|---|
| `Communications link failure` | MySQL no está encendido en XAMPP. |
| `Unknown database 'vetcan'` | Falta importar `xampp/vetcan.sql`. |
| Firefox muestra "No se puede conectar" | Apache apagado o la app no está en `htdocs\vetcan`. |
| `TimeoutException` al esperar un elemento | Revisa la captura en `capturas/` y que la página cargue a mano. |
| Un conteo no coincide (por ejemplo 9 pacientes) | Quedaron datos de una prueba interrumpida: vuelve a importar `vetcan.sql`. |

## Notas
- ElementNotVisibleException ya no existe en Selenium 4; la clase equivalente es `ElementNotInteractableException`.
- Los tiempos del resumen (1.5 s) y del reporte (2 s) están en `xampp/vetcan/api` y sirven para practicar esperas.
- La API no tiene autenticación: es solo para practicar.
