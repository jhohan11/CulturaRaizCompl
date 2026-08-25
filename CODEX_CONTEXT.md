# Contexto de CulturaRaíz para Codex

Antes de modificar código, lee este archivo y `CODEX_USABILITY.md`.

## Arquitectura obligatoria

- `mobile`: UI, ViewModel y comunicación de la app móvil.
- `tv`: UI TV, ViewModel, WebSocket y Media3.
- `core`: modelos y contratos compartidos.
- `server`: servidor Ktor local.

Dependencias:

```text
mobile -> core
tv -> core
server -> core
```

No agregar dependencias directas entre mobile, tv y server.

## Comunicación

- WebSocket: eventos, comandos y estados.
- HTTP: multimedia.
- Host de emulador a PC: `10.0.2.2`.
- Puerto: `8080`.

## Alcance prohibido

No agregar:
- Firebase
- autenticación
- pagos
- IA
- Room sin necesidad
- backend remoto
- Wi-Fi Direct
- Bluetooth
- Chromecast
- múltiples TVs
- Clean Architecture completa
- DI framework sin necesidad

## Reglas

- Kotlin idiomático.
- Mantener MVVM.
- No lógica de negocio dentro de Composables.
- StateFlow para estado.
- Coroutines para asincronía.
- No duplicar modelos que ya existen en `core`.
- Antes de cambiar arquitectura o dependencias, explicar por qué.
- Realizar cambios pequeños y compilables.
