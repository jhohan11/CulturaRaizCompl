# Reglas de usabilidad para cambios con Codex

Codex SÍ puede modificar la apariencia y usabilidad de CulturaRaíz.

## Puede cambiar libremente

En `mobile`:
- colores;
- tipografía;
- espaciados;
- tamaños;
- Cards;
- botones;
- jerarquía visual;
- disposición de Home, Explorar, Crear y Detalle;
- textos de ayuda;
- Snackbar y mensajes;
- accesibilidad y `contentDescription`;
- estados vacíos;
- estados loading/error;
- filtros;
- navegación visual.

En `tv`:
- tamaño de títulos;
- contraste;
- espaciado;
- foco;
- botones compatibles con D-pad;
- distribución de imagen/video;
- indicadores de conexión;
- mensajes de espera;
- estado de reproducción.

## No debe cambiar sin autorización

- formato de `SocketMessage`;
- `SocketMessageType`;
- rutas `/ws`, `/media/upload` y `/media`;
- host `10.0.2.2`;
- puerto `8080`;
- separación de módulos;
- flujo WebSocket;
- lógica Play/Pause/Stop;
- nombres de módulos;
- dependencias principales.

## Criterios UX Mobile

1. Una acción primaria clara por pantalla.
2. Botones táctiles grandes.
3. No saturar con texto.
4. Siempre mostrar estado de TV.
5. Mostrar éxito o error después de operaciones.
6. Confirmar `Mostrar en TV`.
7. Formularios cortos y etiquetas claras.
8. Deshabilitar acciones inválidas.
9. Mantener colores y estilos consistentes.
10. Navegación fácil de explicar durante exposición.

## Criterios UX TV

1. Texto legible a distancia.
2. Alto contraste.
3. Elementos grandes.
4. Navegación por D-pad.
5. Foco visible.
6. Pocos elementos simultáneos.
7. Imagen/video como protagonista.
8. Estado de conexión visible.
9. Estado de reproducción visible.
10. Evitar formularios o navegación compleja.

## Prompt recomendado para cambios visuales

Cuando quieras modificar una pantalla, usa:

"Lee CODEX_CONTEXT.md y CODEX_USABILITY.md. Mejora únicamente la usabilidad de [NOMBRE DE PANTALLA]. No cambies modelos, WebSocket, servidor, rutas, dependencias ni arquitectura. Conserva la funcionalidad actual. Antes de editar, indica qué problemas de UX observas; después realiza cambios pequeños, consistentes con la identidad cultural de CulturaRaíz y fáciles de explicar académicamente."
