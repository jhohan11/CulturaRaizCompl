# CulturaRaíz

Proyecto académico individual: **Ejercicio Final entre mobile y Smart TV**.

CulturaRaíz permite administrar contenido cultural desde una app Android Mobile y mostrarlo en una app Android TV mediante un servidor local Ktor.

## Módulos

```text
CulturaRaiz/
├── mobile/  -> Android Mobile + Jetpack Compose
├── tv/      -> Android TV + Compose for TV + Media3
├── core/    -> Modelos y mensajes compartidos
└── server/  -> Kotlin/JVM + Ktor
```

## Comunicación

```text
Mobile
   │
   │ HTTP + WebSocket
   ▼
Ktor Server (PC)
   ▲
   │ HTTP + WebSocket
   │
Smart TV
```

- HTTP: carga y entrega de imagen/video.
- WebSocket: contenido seleccionado, Play/Pause/Stop y estados de reproducción.
- Mobile y TV usan `10.0.2.2:8080` para acceder al servidor ejecutado en la PC.

## Flujo de demostración

1. Ejecutar `server`.
2. Ejecutar `tv` en Android TV Emulator.
3. Ejecutar `mobile` en Android Emulator.
4. Abrir `Artesanía regional`.
5. Presionar `Mostrar en TV`.
6. La TV recibe imagen, título y descripción.
7. Mobile envía Play / Pause / Stop.
8. TV responde con PLAYING / PAUSED / STOPPED.

## Cómo abrir

Abre la carpeta raíz `CulturaRaiz_Complete` en Android Studio.

### Requisitos

- Android Studio reciente con soporte para AGP 9.3.
- JDK 17.
- Android SDK API 37.
- Android Emulator.
- Android TV Emulator.

> El paquete contiene `gradle-wrapper.properties` pero no el binario `gradle-wrapper.jar`. Android Studio puede importar el proyecto usando una instalación local/embebida de Gradle. Si deseas wrapper por terminal, genera el wrapper una vez desde Android Studio/Gradle.

## Ejecutar servidor

En Android Studio puedes ejecutar la función `main()` de:

`server/src/main/kotlin/com/culturaraiz/server/Application.kt`

Debe iniciar en:

`http://localhost:8080`

Prueba en el navegador:

`http://localhost:8080/health`

## Multimedia de ejemplo

El servidor incluye:

- `sample_artesania.jpg`
- `sample_cultura.mp4`

Se copian automáticamente a `storage/media` al iniciar.

## Crear contenido

Para subir imagen/video desde el emulador móvil:

1. Inicia el servidor.
2. En el emulador coloca una imagen/video usando drag & drop o Files.
3. En Mobile abre `Crear contenido`.
4. Selecciona los archivos.
5. El servidor los guarda temporalmente y genera una URL accesible para TV.

## Git sugerido

Commit inicial:

`chore: initialize CulturaRaiz project`

Commit funcional:

`feat: implement mobile and Smart TV cultural content flow`

Commit UX:

`style: improve CulturaRaiz mobile and TV usability`

Commit final:

`chore: prepare CulturaRaiz final academic release`
