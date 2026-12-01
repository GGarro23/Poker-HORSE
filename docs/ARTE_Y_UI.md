# Arte e interfaz — Hito 5

## Dirección artística

Casino de fantasía medieval, cálido y elegante, en pixel art inspirado en SNES/GBA.
Gabriel dirige el arte. Identidad: herradura dorada, madera, verde de paño y
cartas marfil. Los personajes conservan personalidades y siluetas distintas.

## Paleta

| Elemento | Color |
| --- | --- |
| Fondo y contorno | #172C25 |
| Mesa | #285943 |
| Madera | #795039 |
| Dorado | #E4BB70 |
| Cartas | #F5E7CE |
| Rojo | #B74444 |

## Recursos disponibles

Originales editables en `assets/`. Exportaciones RGBA en
`app/src/main/res/drawable-nodpi/` para evitar reescalado automático por densidad.

| Recurso | Cantidad | Tamaño nativo | Nomenclatura |
| --- | ---: | --- | --- |
| Caras | 52 | 32 × 48 | card_<palo>_<rango>.png |
| Dorso | 1 | 32 × 48 | card_back.png |
| Fichas | 5 | 16 × 16 | chip_{1,5,25,100,500}.png |
| Retratos | 8 | 48 × 48 | avatar_<personaje>.png |
| Mesa | 1 | 256 × 128 | table.png |

Palos: spades, hearts, clubs, diamonds. Rangos: 2..10, j, q, k, a.
Los ocho retratos representan a Sir Gabriel (knight), Sir Croak (frog),
Björn (bear), Myco (myco), Aldric (wizard), Lady Nails (cat), Elrion (elf,
elfa) y Rootwick (ent, sin género definido). Se utilizan los sprites v3
aprobados por Gabriel.

## Integración parcial de Compose

- PixelSprite dibuja PNG con Canvas, relación de aspecto original y
  FilterQuality.None. Los tamaños dp se adaptan a la densidad y a las restricciones.
- CartaVisual usa referencias estáticas a los 53 recursos y mantiene
  descripciones de accesibilidad. null siempre significa carta oculta.
- RecursosJugador mapea el ID local estable del jugador (0..7) a un retrato.
  En LAN se podrá sustituir el mapeo por una elección visual acordada.
- FichaVisual usa una ficha representativa según el monto; el importe numérico
  es la fuente de verdad. No modifica denominaciones ni reglas del motor.
- JugadorVisual muestra retrato, nombre, fichas, aportes, estado y cartas
  en función de la proyección autorizada. El jugador local conserva sus
  cartas a la vista en horizontal, con desplazamiento para las manos largas.
- MesaScreen incorpora la mesa con pozo y comunitarias reales. En Stud/Razz
  no se inventan cartas comunitarias. El resto de los jugadores conserva
  la cuadrícula desplazable provisional; la disposición alrededor de la
  mesa será una fase posterior.
- Controles Material, lógica MVVM, acciones, contratos y motor se conservan.
- Botones, HUD, indicadores específicos, tipografía pixel y logotipo
  pendientes. Las fuentes de la app siguen siendo las originales de Compose.

## Procedencia y licencia

Cartas, dorso, fichas y mesa: arte original de Gabriel Garro, composición
y exportación asistidas por ChatGPT. Los originales ASE se conservan intactos.
Retratos: diseños dirigidos por Gabriel y elaborados con asistencia de ChatGPT;
Sir Gabriel a partir del boceto suministrado, Lady Nails inspirada en su gata.
Myco homenajea Smurfcat y Björn al oso de Graduation. Revisar derechos de
publicación de esos homenajes y las referencias antes de distribuir el
proyecto públicamente; no se otorga una licencia nueva a los recursos.
No se agregaron fuentes ni imágenes de terceros descargadas.

## Validación

Base Android del chat 05: b2b7e6c3f6298a11bbc5d6065abfcae2a5eae188.
Gabriel confirmó BUILD SUCCESSFUL: :core:test :app:testDebugUnitTest
:app:assembleDebug y mostró la aplicación ejecutándose en horizontal
en el dispositivo. Los 67 PNG de su copia local fueron comprobados:
nombres esperados, RGBA y dimensiones correctas; no se modificaron.

La integración visual debe compilarse y probarse físicamente. Se incluyen
pruebas JUnit de mapeo de la baraja, los retratos y fichas. Revisar
2–8 jugadores, cada variante, rotación, desplazamiento de cartas y
legibilidad. La disposición definitiva y la revisión de licencias están pendientes.

## Dirección aprobada: taberna de fantasía (30-11-2026)

Gabriel aprobó el boceto `poker_horse_tabernita.png`: paredes y suelo de madera,
faroles, estandartes, alfombra, mesa central, retratos sin paneles rectangulares,
cartas frente a jugadores, acciones inferiores y salida discreta arriba.

### Recursos nuevos
- `tavern_background.png`: fondo RGBA 360 × 165, sin datos de juego, en drawable-nodpi.
- `assets/backgrounds/source/tavern.ase`: original editable de una capa;
  regeneración con `python3 tools/generate_tavern_background.py` (Pillow).
  El script sobrescribe el PNG y el ASE: respaldar ediciones manuales.
- `app/src/main/res/font/horse_pixel.ttf`: tipografía de pantalla original HORSE
  Pixel, 99 caracteres del alfabeto latino con números, signos y acentos
  habituales del español. Su matriz de glifos editable está en
  `tools/generate_horse_pixel_font.py` (fonttools). No contiene una fuente
  externa modificada o redistribuida. El sistema puede aplicar fallback para
  letras no presentes en la fuente.
- Fondo y tipografía generados para esta dirección artística con asistencia
  de ChatGPT. No se añaden recursos descargados. Licencia de distribución
  del proyecto por definir, como se indicó arriba.

### Interfaz horizontal
MesaTaberna usa coordenadas visuales de 720 × 284 unidades más una franja
inferior de acciones. La escala se ajusta al espacio; la mesa no se deforma.
Los retratos siguen el orden de asientos alrededor del jugador local.
Se definieron disposiciones para todos los conteos de 2 a 8 jugadores;
las manos largas reducen el tamaño visual de las cartas. Tocar un retrato o
su zona de cartas abre el detalle existente, incluida la mano local y
solamente las cartas ajenas autorizadas por VistaJugador. El detalle conserva
totales de fichas y aportes. Los botones muestran las acciones legales y sus
montos; el resultado conserva todos los premios. Salir se ve pequeño, pero su
objetivo táctil es de 48 dp. La alternativa desplazable anterior se conserva
en pantallas estrechas, bajas o con escala de fuente grande.

### Estado de pruebas
Gabriel mostró la primera versión de integración artística ejecutándose
en horizontal en su dispositivo. El parche de taberna es una segunda fase:
requiere compilar, instalar y comprobar tamaños e interacción reales, en
particular Hold'em y Stud con 2, 4 y 8 jugadores, finales de mano, rotación,
estados y las cinco variantes. Se añadió prueba de límites y unicidad de
posiciones. No se ha cambiado el motor, el estado MVVM ni los contratos.

## Pantalla adaptable e inmersiva (30-11-2026)

La captura de la segunda integración en el teléfono de Gabriel mostró
la taberna en funcionamiento, pero con barras del sistema y margen fijo.
Se aprobó priorizar exclusivamente la orientación horizontal.

- MainActivity: orientación sensorLandscape (ambos sentidos horizontales)
  y categoría Android game; modo inmersivo con barras transitorias por gesto.
- PokerApp: sin el margen exterior de 12 dp en la mesa. Se conservan los
  insets de seguridad para recortes físicos y zonas del sistema.
- MedidasTaberna calcula una escala uniforme a partir del espacio real
  disponible en dp. Escenario virtual 720 × 284; HUD de 46 unidades con
  mínimo de 50 dp. La escena se centra sin deformar los sprites. El fondo
  comparte el sistema de coordenadas mediante un recorte nativo de 360 × 142;
  los márgenes adicionales reciben decoración oscurecida.
- El HUD adapta tamaño y tipografía; controles con objetivo táctil mínimo
  de 48 dp y desplazamiento horizontal si es necesario. Salir sigue arriba.
- PixelSprite conserva FilterQuality.None. La escala fraccional es intencional
  para aprovechar pantallas distintas: no se promete un múltiplo entero
  exacto de píxel físico en todas las densidades.
- Se mantiene la alternativa desplazable para multiventana excepcional,
  ventanas demasiado pequeñas o accesibilidad con fuente ampliada.
- No se modifican recursos, motor, reglas, MVVM ni contratos.

Se añaden pruebas unitarias de proporción, límites y adaptación a distintas
ventanas. Verificación pendiente en Android: ambos sentidos horizontales,
pantalla completa, 2–8 jugadores, cinco variantes, teclado de configuración
y dispositivos con proporciones y densidades diferentes.
