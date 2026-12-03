# Registro de pruebas

## 2026-11-25 - Infraestructura

### Compilacion Android inicial

Comando: ./gradlew :app:assembleDebug

Resultado: BUILD SUCCESSFUL.
36 tareas ejecutadas.
Duracion: 1m 54s.
APK: aproximadamente 12 MB.

### Compilacion multimodulo

Comando: ./gradlew :core:build :app:assembleDebug

Resultado: BUILD SUCCESSFUL.
37 tareas ejecutadas.
Duracion: 1m 26s.

### Prueba unitaria de core

Comando: ./gradlew :core:test

Prueba: CoreInfoTest.mensajeCorrecto

- Pruebas: 1.
- Fallos: 0.
- Errores: 0.
- Omitidas: 0.

Resultado confirmado mediante informe XML y HTML.

### Integracion fisica

Dispositivo: Samsung SM-S931B.
Android: 16.
API: 36.

La aplicacion presenta correctamente el mensaje
proporcionado por core.

Resultado: verificado visualmente en dispositivo fisico.

### Observaciones

Advertencia no bloqueante al retirar simbolos de
depuracion de libandroidx.graphics.path.so.

La base preliminar 00 no forma parte de estas pruebas.

Las pruebas del dominio, motor y orientacion horizontal
continuan pendientes.

### Revalidacion final de infraestructura

Comando:
./gradlew :core:test :app:assembleDebug --rerun-tasks

Resultado: BUILD SUCCESSFUL.
40 tareas ejecutadas.
Duracion: 11 segundos.

Commit de infraestructura: fae8536.

## 2026-11-26 - Cartas, rangos y palos

Comando:
./gradlew :core:test --rerun-tasks

Resultados verificados mediante informes XML:

- CoreInfoTest: 1 prueba.
- CartaTest: 9 pruebas.
- Total: 10 pruebas.
- Fallos: 0.
- Errores: 0.
- Omitidas: 0.

Resultado: exitoso.

## 2026-11-26 - Mazo inmutable

Comando:
./gradlew :core:test --rerun-tasks

Primera ejecución:
- 19 pruebas.
- 1 fallo en extraerDeMazoVacio.
- Se corrigió la validación del estado del mazo
  antes de acceder a la primera carta.

Ejecución posterior verificada mediante XML:
- CoreInfoTest: 1 prueba.
- CartaTest: 9 pruebas.
- MazoTest: 9 pruebas.
- Total: 19.
- Fallos: 0.
- Errores: 0.
- Omitidas: 0.

Resultado: exitoso.

## 2026-11-26 - Jugadores, identidad y participación

Comando:
./gradlew :core:test --rerun-tasks

Resultados confirmados mediante informes XML:

- CoreInfoTest: 1 prueba.
- CartaTest: 9 pruebas.
- MazoTest: 9 pruebas.
- AsientoTest: 5 pruebas.
- JugadorIdTest: 5 pruebas.
- JugadorTest: 17 pruebas.
- ParticipacionManoTest: 23 pruebas.

Total: 69 pruebas.
Fallos: 0.
Errores: 0.
Omitidas: 0.

Resultado: exitoso.

Se verificaron las invariantes, la inmutabilidad,
la protección de colecciones, los límites numéricos
y la conservación local de fichas.

## 2026-11-27 - Acciones del dominio

Comando:
./gradlew :core:test --rerun-tasks

- Pruebas anteriores: 71.
- AccionTest: 12.
- Total: 83.
- Fallos: 0.
- Errores: 0.
- Omitidas: 0.

Resultado: BUILD SUCCESSFUL.
Duración: 7 segundos.
Evidencia: informes XML.

## 2026-11-27 - Cierre del modelo de dominio

Comando:
./gradlew :core:test --rerun-tasks

- CoreInfoTest: 1.
- CartaTest: 9.
- MazoTest: 9.
- AsientoTest: 5.
- JugadorIdTest: 5.
- JugadorTest: 17.
- ParticipacionManoTest: 23.
- VarianteCalleTest: 2.
- AccionTest: 12.
- ConfiguracionPartidaTest: 16.
- EstadoManoTest: 19.
- EstadoPartidaTest: 10.
- ResultadoTransicionTest: 6.

Total: 134 pruebas.
Fallos: 0.
Errores: 0.
Omitidas: 0.

Resultado: BUILD SUCCESSFUL.
Duración: 7 segundos.

Evidencia: informes XML de Gradle.
Fecha UTC: 2026-11-28T03:55:41Z.

## 2026-11-27 — Chat 03

- Evaluador alto: ejecución local completa exitosa (11 s), específica (15 s).
- Base de evaluadores y variantes c9cc1a6: ejecución local
  `./gradlew :core:test --rerun-tasks`, BUILD SUCCESSFUL (10 s),
  4 tareas ejecutadas. No se recibió el XML, por lo que no se afirma un total.
- Cierre: commit 9cf2a0ea8a5d275374eb56a331e09663408aae75.
- Comando: `./gradlew :core:test --rerun-tasks`.
- Resultado local comunicado por Gabriel tras sincronizar la rama: BUILD SUCCESSFUL.
- Total acumulado según suma de informes XML: 174 pruebas, 0 fallos,
  0 errores, 0 omitidas. Incluye las 13 pruebas nuevas de OrdenAccionTest.
- Distribución esperada cotejada con fuentes: dominio e infraestructura 134,
  evaluador alto 6, evaluador bajo 10, variantes 11, orden y casos límite 13.
- Evidencia: salida del conteo XML comunicada por el propietario; no se
  ejecutó Gradle en el entorno del chat. Integración con motor pendiente.

## Chat 04 — Motor de juego

- Commit probado: `cd49a83d4ace31c976bfd02287aefa87a2ab5229`.
- Comando: `./gradlew :core:test --rerun-tasks`.
- Resultado local comunicado por Gabriel: BUILD SUCCESSFUL.
- Conteo XML comunicado: `{'tests': 196, 'failures': 0, 'errors': 0, 'skipped': 0}`.
- 174 pruebas anteriores y 22 nuevas: reparto (5), inicio (2), apuestas (2),
  botes (5), motor (6), vista (1) y sesión autoritativa (1).
- Evidencia: resultado y suma de XML proporcionados por el propietario;
  no se ejecutó Gradle en el entorno del chat.
- Alcance: core; transporte LAN real y aplicación Android pendientes.
- Las convenciones de reapertura y fichas impares siguen pendientes de
  ratificación en el centro de control (ver REGLAS.md).

## 2026-12-03 — Multijugador y estabilización final

Evidencia física comunicada por el propietario sobre la versión LAN
anterior (`22611125`): ejecución en teléfonos, selección de personajes,
rotación de variantes durante partidas largas, hasta 51 manos completadas,
desconexión de Lady Nails con sustitución por bot y fin de partida. No se
adjuntan fotos privadas ni se considera esto prueba exhaustiva de las reglas.

La rama `feature/implementacion-final` agrega ocho pruebas de core:
media apuesta exacta, acumulación y reapertura individual, apertura corta
y apertura de media apuesta, privacidad en showdown y fold, estado terminal
para todos y Hi-Lo sin baja calificable. Se refuerzan pruebas de split con
tipos de premio y objetivos de subida tras all-in corto. Añade dos pruebas
instrumentadas: manifiesto sin bloqueo de orientación y fin de partida
sincronizado mediante LAN con mazo determinista.

Conteo estático de anotaciones @Test tras estas correcciones:
- 204 pruebas de core.
- 15 pruebas JVM de app.
- 4 instrumentadas.
- Total declarado: 223.

Estado inicial: la revisión estática no pudo ejecutar Gradle. La
validación local comunicada posteriormente por el propietario se registra
más abajo.

Comandos de validación local:

```bash
./gradlew :core:test :app:testDebugUnitTest :app:assembleDebug --rerun-tasks
./gradlew :app:connectedDebugAndroidTest
```

Comprobar en dispositivo: menu y mesa en vertical/horizontal, rotar en
turno de bot/humano manteniendo la partida, revelar únicamente las cartas de
contendientes al showdown, premios alta/baja, desconexión de invitado y fin
de partida sincronizado. Instalar APK del mismo protocolo v3 en ambos
teléfonos. Registrar los XML/resultados y commit probado antes del cierre.

### Validación local — 03-12-2026

Commit de código validado: `4a6e030e8e508ffac6ad044b003f86d5fa92853b`.

Primera ejecución: error de compilación de pruebas por importación ausente
de TipoPremio en CalculadorDeBotesTest; corregido en `4a6e030e`.

Comando ejecutado por Gabriel en Linux Mint:

```bash
./gradlew :core:test :app:testDebugUnitTest :app:assembleDebug
```

- Resultado comunicado: BUILD SUCCESSFUL en 12 s.
- 47 tareas: 9 ejecutadas, 38 actualizadas (up-to-date).
- Caché de configuración reutilizada.
- Los objetivos de pruebas JVM y compilación del APK finalizaron sin error.
- Conteo de casos ejecutados y omitidos: pendiente de cotejar los XML;
  no se afirma que las 223 pruebas se reejecutaran.
- Pruebas instrumentadas: sin ejecución confirmada. Validación física
  comunicada posteriormente, registrada a continuación.

### Validación física de cierre — 03-12-2026

Gabriel confirmó que completó exitosamente las tres verificaciones del
APK final, compilado después del arreglo de importación en `4a6e030e`:

- Rotar la pantalla durante una partida.
- Ver las cartas de los contendientes reveladas en el showdown.
- Confirmar el fin de partida sincronizado por LAN en los teléfonos.

Resultado: las tres comprobaciones manuales fueron reportadas como exitosas.
Se ratifica el cierre funcional y la integración en main sin cambios de
código respecto al commit probado. No se recibieron nuevas capturas ni
informes XML; la ejecución de las cuatro pruebas instrumentadas no se
considera confirmada. El registro previo de pruebas JVM y compilación se
mantiene como evidencia de los objetivos Gradle exitosos.
