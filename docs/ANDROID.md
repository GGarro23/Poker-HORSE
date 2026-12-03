# Android — Hito 4 (chat 05)

Base: b4df191cec62a464717af8e60f374d3862cedf47.
Rama: feature/android-compose.

## Implementación

- MainActivity configura Compose y respeta insets.
- PokerApp navega entre menú, configuración, mesa y fin.
- PartidaViewModel mantiene StateFlow, serializa eventos de usuario y conserva
  la sesión durante recreaciones de Activity. No persiste partidas tras muerte
  del proceso. Los bots avanzan fuera del hilo principal.
- SesionPartida define el puerto de cliente, SesionLocal contiene la autoridad
  y publica únicamente VistaVersionada del humano. Los bots reciben su propia
  VistaJugador y usan comandos versionados. LAN se implementó después mediante AnfitrionLAN y SesionRemotaLAN; ranked no forma parte del alcance.
- MesaScreen presenta jugadores, cartas, pozo, aportes, turno, acciones y premios.
  Disposición por ancho disponible, con panel lateral en horizontal.
- Siguiente mano y fin de partida los decide el motor; rotación automática HORSE.
- Extensión aditiva de VistaJugador: montosAcciones y cantidadCartasOcultas en
  VistaParticipante. El importe se obtiene de GestorApuestas.monto, compartido
  con ejecución de acciones. No hay reglas nuevas ni exposición de cartas
  privadas. El resumen presenta premios autorizados; no revela cartas ajenas
  ni inventa categorías de mano. Coordinar revelación de showdown con 00 si
  se requiere ampliar el contrato.

## Dirección artística (chat 06)

Recursos provisionales, sin motor gráfico externo. La paleta está en
ui/theme/Color.kt, la tipografía en Type.kt y el tema en Theme.kt.
Reemplazar CartaVisual y JugadorVisual por sprites sin modificar el motor;
mantener semántica de accesibilidad. Los assets Android exportados deben ir
en res/drawable-nodpi cuando corresponda. MesaScreen controla layout.
No se incorporan sprites ni fuentes definitivas.

## Verificación

- Se revisó la base y los contratos existentes. 196 pruebas previas registradas
  por el propietario (no reejecutadas aquí).
- Se ampliaron assertions de VistaJugadorTest para metadatos privados/legales.
- Se añadieron dos pruebas de SesionLocal: rotación completa y revisión
  obsoleta. Pendientes de ejecución.
- Intento de ./gradlew :core:test :app:assembleDebug bloqueado antes de
  compilar: descarga Gradle 9.6.0, Network is unreachable. El entorno tampoco
  tiene Android SDK ni dispositivo conectado.
- git diff --check sin errores.

En el equipo del propietario:
```sh
git fetch origin
git switch feature/android-compose
git pull --ff-only
./gradlew :core:test :app:testDebugUnitTest :app:assembleDebug
adb devices
./gradlew :app:installDebug
```

Probar Galaxy S25: inicio, 2–8 jugadores, comandos, rotación de pantalla
durante turno de bot, manos HORSE (manosPorVariante=1), premios, salida,
fin de partida y privacidad. No considerar cerrado el hito antes de
confirmar compilación, instalación y pruebas.

## Menú, personajes y roles LAN

El menú de taberna reutiliza los ocho retratos, cartas, fichas y fuente pixel art.
Cada humano selecciona su personaje antes de iniciar o unirse. La elección se
conserva al volver al menú durante la sesión de la aplicación; el nombre del
jugador sigue siendo independiente. Los bots reciben personajes disponibles,
y si un invitado se desconecta el bot conserva su personaje.

El protocolo LAN versión 2 (histórico) incluye `personaje` en `UNIRSE` y `perfiles` públicos
(id, personaje y bot) en cada `ESTADO`. Ambos dispositivos deben instalar la
misma versión. La vista privada por jugador sigue intacta; el módulo :core
no cambia. La interfaz distingue turno propio, humano rival y bot; continuar
la mano es una acción exclusiva del anfitrión.

Pruebas añadidas: `PerfilMesaTest` e integración ampliada en
`IntegracionLANTest` (selecciones sincronizadas, privacidad, autoridad y
reemplazo por bot). Ejecutar las pruebas JVM y de dispositivo antes del cierre.

## Estabilización final — 03-12-2026

- El manifiesto no fuerza orientación: la mesa pixel art se utiliza cuando
  las dimensiones lo permiten y la vista alternativa vertical mantiene
  los controles legales y el estado del ViewModel.
- `VistaJugador.showdown` revela manos de contendientes cuando se liquida
  una mano disputada; un fold no publica cartas privadas.
- `VistaJugador.partidaFinalizada` distingue fin de mano y de partida.
  El ViewModel navega a FIN con el estado terminal publicado por la autoridad,
  tanto en local como en los invitados. Se presenta clasificación,
  premios de alta/baja y cartas de la última mano si hubo showdown.
- Los premios incluyen `TipoPremio` y la UI presenta el nombre del personaje
  y del jugador de manera consistente.
- Protocolo LAN versión 3: añade showdown, partidaFinalizada y tipo de premio.
  Instalar el mismo APK en todos los teléfonos. Los clientes antiguos se
  rechazan como protocolo incompatible.
- Se añadió prueba instrumentada de manifiesto sin orientación forzada y
  test LAN determinista de sincronización terminal (mazo inyectado solo
  para pruebas), además de las regresiones de core.

Validación física final comunicada por Gabriel el 03-12-2026: rotación
durante una partida, cartas de showdown y fin de partida sincronizado
por LAN comprobados exitosamente. Las pruebas instrumentadas quedan como
verificación complementaria pendiente (ver REGISTRO_PRUEBAS.md).
