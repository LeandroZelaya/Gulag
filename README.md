# Gulag

## Integrante

- Leandro Zelaya

## Descripción del Proyecto

Gulag es un videojuego de acción y combate 2D con perspectiva top-down inspirado en el estilo de juego de Hotline Miami.
El prototipo actual permite jugar rondas locales contra un segundo personaje que permanece quieto. El primer jugador que suma tres victorias gana la partida. El cuchillo puede recogerse y equiparse durante la ronda.

La conexión cliente-servidor por UDP llega hasta una sala de espera para dos clientes. La sincronización de movimiento, combate y rondas por red sigue pendiente.

## Tecnologías Utilizadas

- Java 21 LTS
- LibGDX 1.14.2
- LWJGL3 (plataforma de escritorio)
- Gradle
- UDP para toda la comunicación en red

## Estado Actual

- **Colisiones.** El mapa de Tiled define los obstáculos mediante rectángulos. Los dos personajes también se bloquean entre sí con sus hitboxes rectangulares y el movimiento se resuelve por eje.
- **Personajes.** Dos instancias de `Jugador` usan sus propios sprites y orientación. El jugador 1 responde a los controles y el segundo permanece quieto.
- **HUD.** `ShapeRenderer` dibuja las barras de vida y las marcas de victoria. El texto indica la ronda y el marcador.
- **Rondas locales.** Las pantallas de resultado muestran el ganador de la ronda o el ganador final. La siguiente ronda reinicia las vidas, las posiciones y el cuchillo, y conserva el marcador.
- **Sala UDP.** Las opciones **Crear partida** y **Unirse a partida** abren la pantalla de conexión. Allí se muestran el ID, la cantidad de jugadores y el estado de la sala.

## Probar una sala UDP

1. Abrí Gulag y elegí **Crear partida**. El anfitrión entra automáticamente y la pantalla muestra su ID y cuántos jugadores hay en la sala.
2. En otra instancia de la misma computadora o red local, elegí **Unirse a partida**. La búsqueda se inicia automáticamente. Si no aparece ninguna sala, podés pulsar **Reintentar** o **Enter**.
3. Cuando ambas estén conectadas, la pantalla muestra **La partida está lista**. **Cancelar** o **Esc** vuelve al menú y cierra la conexión.

La sala usa el puerto UDP `5000`. Durante cinco segundos, el cliente envía `BUSCAR_PARTIDA` por broadcast a la red local y también a localhost. Toma la dirección del primer servidor que responde `PARTIDA_ENCONTRADA` y reintenta la conexión una vez por segundo durante otros cinco segundos si hace falta. El primer `PONG` de cada cliente confirma que recibió su ID. Una vez confirmados los dos, el servidor reenvía `INICIO` hasta que cada cliente lo confirme. El intercambio periódico de `PING` y `PONG` permite detectar desconexiones abruptas.

## Configuración

Abrí **Configuración** desde el menú principal o desde la pausa. **Volver** regresa a la pantalla anterior. Si entraste desde la pausa, podés reanudar la misma partida.

- **Pantalla.** En modo ventana, usá los botones anterior y siguiente para recorrer 800 × 600, 1280 × 720, 1366 × 768 y 1920 × 1080, según cuáles entren en el monitor. La pantalla completa usa el modo actual del monitor y oculta el selector. Al volver a ventana se recupera la última resolución elegida si entra. El espacio virtual sigue siendo de 1280 × 720.
- **Audio.** Hacé clic en la barra y arrastrá el mouse para ajustar el volumen de 0% a 100%. La música cambia al instante y los nuevos efectos usan ese volumen. En 0% también se detienen los efectos que estén sonando.
- **Controles.** Usá WASD para moverte, el mouse para apuntar, el clic izquierdo para atacar, E para recoger el cuchillo y Escape para pausar.

La resolución y el modo de pantalla se guardan al aplicarlos. El volumen cambia mientras movés el deslizador y se guarda al salir de Configuración. LibGDX recupera estos valores al iniciar el juego desde las preferencias locales `gulag-configuracion`.

## Wiki del Proyecto

La documentación completa puede consultarse en la Wiki del repositorio:

https://github.com/LeandroZelaya/Gulag/wiki

## Cómo compilar y ejecutar

### Requisitos

- JDK 21

### Clonar el repositorio

```bash
git clone https://github.com/LeandroZelaya/Gulag.git
```

### Ingresar a la carpeta del proyecto

```bash
cd Gulag
```

### Ejecutar en Windows

```bash
gradlew.bat lwjgl3:run
```

### Ejecutar en Linux/macOS

```bash
./gradlew lwjgl3:run
```
## Video de Demostración

Podés ver el funcionamiento del prototipo en el siguiente enlace:

- [Ver Video de Demostración (Drive)](https://drive.google.com/file/d/1n4fdg5RR-ZC4Kg_2TeZgSqFQRGVeo_h6/view?usp=sharing)
