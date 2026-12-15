# PacaZon

Juego de escritorio en Java 17 y libGDX. Mueve la camioneta para recoger paquetes marrones y amarillos. Cada paquete que toca el suelo cuesta una vida. La partida termina al perder los tres corazones.

![Partida de PacaZon](Partida.png)

## Cómo jugar

Con JDK 17 y Gradle 8 instalados, abre una terminal en la raíz del proyecto y ejecuta

```sh
gradle run
```

La primera ejecución necesita conexión a internet para descargar las dependencias de Maven Central. También puedes abrir el proyecto Gradle en IntelliJ IDEA y ejecutar la tarea `application → run`.

| Tecla | Acción |
| --- | --- |
| Espacio | Empezar |
| A / D o ← / → | Mover la camioneta |
| Esc | Salir |

## Concurrencia

En `src/Almacen.java`, dos productores generan paquetes cada 1150 a 2450 ms. Un consumidor tarda entre 720 y 1250 ms en servir cada paquete. Cada hilo genera sus propias esperas con `ThreadLocalRandom`. La barra derecha indica la ocupación de la cola FIFO de cinco plazas.

En `src/PacaZon.java`, al perder la última vida se interrumpen los tres hilos y se espera a que terminen con `join()`. Tras mostrar el resultado, libGDX llama a `dispose()` y cierra la ventana.

## Gráficos

El juego incluye gráficos de sustitución en `assets/`. Para usar los originales del aula, coloca `sprites.zip` junto a `build.gradle`. El lector de `src/Sprites.java` identifica los PNG por tamaño y color. El ZIP local está excluido de Git.
