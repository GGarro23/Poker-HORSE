# Estado del proyecto

## Infraestructura

- [x] Android Studio y SDK configurados.
- [x] Gradle Wrapper funcional.
- [x] Modulos core y app creados.
- [x] Dependencia app -> core.
- [x] Primera prueba unitaria exitosa.
- [x] Aplicacion ejecutada en dispositivo fisico.
- [x] Repositorio local inicializado.
- [x] Repositorio remoto configurado.
- [x] Primer commit publicado.

## Dominio

Hito 1 implementado y probado.
Pendiente de ratificación final e integración.

- [x] Carta, Rango y Palo.
- [x] Mazo y ResultadoExtraccion.
- [x] JugadorId y Asiento.
- [x] Jugador y EstadoJugador.
- [x] ParticipacionMano y ResultadoAporte.
- [x] Variante y Calle.
- [x] Accion.
- [x] ConfiguracionPartida.
- [x] EstadoMano.
- [x] EstadoPartida.
- [x] ResultadoTransicion y ErrorDominio.
- [x] Pruebas unitarias del modelo base.

Pruebas acumuladas: 134 exitosas.

El dominio se construyó desde cero, sin utilizar
la base preliminar 00.

## Motor

Implementado en `feature/motor-de-juego` y validado localmente:
196 pruebas, 0 fallos, 0 errores y 0 omitidas.
Pendiente de revisión e integración a main.
Sesión autoritativa disponible; transporte LAN y Android pendientes.

## Interfaz

Pantalla provisional de integracion disponible.
Diseno pixel art definitivo pendiente.

## Siguiente paso

Ratificar los contratos del modelo de dominio.

Continuar con evaluadores, estrategias HORSE
y motor de juego.

Resolver los ajustes de integración de forma coordinada.

## Cierre del Hito 0

Commit de infraestructura:
fae8536b13cd706c736b4676d14a2fc5ca37ad50

Infraestructura publicada y sincronizada con GitHub.

Siguiente responsable: chat 02 - Modelo de dominio.



## Chat 03 — Evaluadores y variantes (27-11-2026)

Evaluadores alto y bajo y cinco estrategias implementados en
feature/implementacion-variantes. Base validada localmente por Gabriel:
c9cc1a6, BUILD SUCCESSFUL (10 segundos). Contrato general ratificado
provisionalmente por 00. Cierre agrega pruebas de orden, bring-in,
excepción de cuarta calle y mazo insuficiente. Validación local de cierre:
174 pruebas, 0 fallos, 0 errores, 0 omitidas, en el commit 9cf2a0e.
Evaluadores y estrategias verificados; listos para consumo por el motor.
Integración a main pendiente de coordinación final con 04 y 00.

## Chat 04 — Motor

Commit probado: `cd49a83d4ace31c976bfd02287aefa87a2ab5229`.
BUILD SUCCESSFUL y 196 pruebas confirmadas por el propietario mediante XML.
No se alteraron los contratos previos de dominio y variantes. Las reglas
pendientes de ratificación están en REGLAS.md y DECISIONES.md.

## Chat 05 — Android (28-11-2026)

Implementación en feature/android-compose: menú, configuración, sesión local
autoritativa, ViewModel, mesa adaptable, acciones legales, bots, premios y fin.
Arte definitivo y validación física pendientes. Ver docs/ANDROID.md.

## Cierre funcional — 03-12-2026

Rama de estabilización: `feature/implementacion-final`, a partir de
`2261112533cbba0b2702d58706d1d2bc1cadcc2e` (LAN y nuevo ícono).

- [x] Juego local y multijugador LAN (humanos y bots), con evidencia física
  comunicada por Gabriel: partidas largas, cambios de variante, sustitución
  de invitada desconectada por bot y fin de partida.
- [x] Interfaz adaptable sin bloqueo de orientación en el manifiesto.
- [x] Showdown: manos de contendientes y premios por alta/baja.
- [x] Fin de partida proyectado en local y LAN; todos los clientes reciben
  el estado terminal y muestran la clasificación.
- [x] Regla de media apuesta de fixed-limit, completado de all-in corto y
  reapertura acumulada por jugador.
- [x] Pruebas nuevas de regresión escritas y documentación actualizada.
- [x] Compilación del APK y objetivos de pruebas JVM exitosos en CLI,
  confirmados por Gabriel en `4a6e030e` (BUILD SUCCESSFUL, 12 s).
- [x] Validación física de las tres comprobaciones finales comunicada por
  Gabriel: rotación durante partida, cartas reveladas en showdown y fin
  de partida sincronizado por LAN (APK de la revisión final).
- [x] Cierre funcional ratificado por el propietario.
- [ ] Ejecutar pruebas instrumentadas y cotejar conteos de informes XML
  como complemento de trazabilidad; no bloquean la integración del código
  ya comprobado en el dispositivo.

Los estados anteriores de este documento son históricos. La versión final
se integra en main por avance rápido, conservando feature/implementacion-final.
Las validaciones comunicadas no sustituyen los informes independientes de las
pruebas instrumentadas ni la defensa académica.
