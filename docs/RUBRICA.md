# Seguimiento de calidad

Lista interna de objetivos tecnicos.

- [ ] Abstracciones utiles y responsabilidades claras.
- [ ] Encapsulamiento e invariantes.
- [ ] Polimorfismo de las cinco variantes.
- [ ] Composicion y bajo acoplamiento.
- [ ] Principios SOLID.
- [ ] Motor de reglas y apuestas.
- [ ] Conservacion de fichas y botes secundarios.
- [ ] Interfaz movil funcional.
- [ ] Adaptacion a ambas orientaciones.
- [ ] Pruebas automatizadas del dominio.
- [ ] Documentacion y capacidad de explicar el codigo.

La evaluacion formal se consulta en la documentacion
academica correspondiente, mantenida fuera del repositorio.

## Auditoría de cierre — 03-12-2026

La revisión estática de `feature/implementacion-final` identifica evidencia
de abstracción, invariantes, cinco estrategias polimórficas, composición,
motor, botes secundarios y UI sin reglas. Se corrigió el bloqueo de
orientación (requisito explícito de interfaz), el estado terminal LAN,
showdown y media apuesta. La lista formal de aceptación no se da por
validada hasta ejecutar la regresión y probar ambas orientaciones físicas.
La defensa es individual y no puede sustituirse por el número de tests.

## Ratificación funcional

Compilación y objetivos de pruebas JVM exitosos en `4a6e030e`.
El propietario confirmó las tres pruebas físicas finales (rotación durante
una partida, showdown y fin de partida LAN). Se acepta el cierre funcional
y se integra la versión en main. El conteo XML y las pruebas instrumentadas
no se declaran ejecutados sin informes; la puntuación y defensa permanecen
sujetas a evaluación del profesor.
