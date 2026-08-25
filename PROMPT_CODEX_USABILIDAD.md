# Prompt para Codex — Mejoras de usabilidad

Lee primero:

- `CODEX_CONTEXT.md`
- `CODEX_USABILITY.md`

Actúa como desarrollador Android senior especializado en Jetpack Compose y UX.

Quiero mejorar la usabilidad visual de CulturaRaíz SIN alterar su arquitectura ni su comunicación.

## Objetivo

Revisar las vistas actuales de Mobile y Smart TV y realizar únicamente mejoras de UX/UI que:

- reduzcan saturación;
- mejoren jerarquía visual;
- mantengan botones grandes;
- hagan evidente el estado de conexión;
- hagan evidente la acción principal;
- mejoren feedback de éxito/error;
- mantengan buen contraste;
- hagan TV legible a distancia;
- mantengan navegación con D-pad.

## Restricciones

NO modificar:
- `core`;
- formato de mensajes WebSocket;
- rutas del servidor;
- puerto/host;
- lógica de carga multimedia;
- flujo Play/Pause/Stop;
- arquitectura de módulos;
- dependencias, salvo error imprescindible.

## Flujo de trabajo

1. Inspecciona las pantallas.
2. Enumera máximo 5 problemas reales de usabilidad.
3. Propón cambios concretos.
4. Modifica solamente UI/UX.
5. Mantén los Composables pequeños.
6. No introduzcas nuevas capas.
7. Comprueba que no se alteró el comportamiento funcional.
8. Resume los archivos modificados.

No rediseñes todo innecesariamente.
