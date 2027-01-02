# Screens

Pantallas completas para el Hammerhead Karoo con un estilo visual propio. Cada pantalla es un único campo gráfico que ocupa la página entera.

## Pantallas

- **Rodar**: potencia (media de 3 s) y pulso con media, máximo y zona; velocidad, cadencia, distancia y tiempo.
- **Pedaleo**: cadencia, potencia, equilibrio izquierda-derecha (3 s), marcha y baterías del cambio. Las de las manetas necesitan una versión de [Ki2](https://github.com/valterc/ki2) que las comparta.
- **Resumen**: distancia, tiempo, velocidad media, ascenso, IF, TSS, potencia normalizada y energía.

Al abrir la app se elige el estilo de todas ellas:

- **Franjas**: fondo liso y líneas finas.
- **Tarjetas**: cada dato en su recuadro.
- **Bloques**: el fondo de la potencia y del pulso es el color de la zona.
- **Cuadro**: como un cuadro de mandos digital, con barras que se encienden.

![Franjas](docs/franjas.png)

![Tarjetas](docs/tarjetas.png)

![Bloques](docs/bloques.png)

![Cuadro](docs/cuadro.png)

Las zonas y las unidades salen del perfil del Karoo, y los colores siguen su modo día/noche.

## Instalar

1. Abre en el móvil el enlace de la última versión y compártelo con la app Hammerhead Companion:
   `https://github.com/eduferro26/karoo-screens-by-claude/releases/latest/download/karoo-screens.apk`
2. En el Karoo, edita un perfil, añade una página con **un solo campo** y elige Screens → la pantalla que quieras.

## Cómo está organizado

| Archivo | Qué contiene |
|---|---|
| `Metric.kt` | Los datos del Karoo que se pueden usar |
| `Format.kt` | Unidades, decimales y cálculo de la zona |
| `Ki2.kt` | La batería de las manetas, que comparte Ki2 |
| `Screens.kt` | Las pantallas: qué pieza va dónde y con qué dato |
| `Style.kt` | Los estilos y cuál está elegido |
| `Theme.kt` | Los colores de cada estilo, de día y de noche, y los de las zonas |
| `StylePainter.kt` | El dibujo que comparten los estilos |
| `BandsPainter.kt`, `CardsPainter.kt`, `BlocksPainter.kt`, `GaugePainter.kt` | El dibujo de cada estilo |
| `GridPainter.kt` | Lo común a Bloques y Cuadro |
| `ZoneDelay.kt` | El retraso del color de zona, para que no parpadee |
| `Scale.kt` | Entre qué valores se mueven las barras del Cuadro |
| `SettingsActivity.kt` | La pantalla para elegir el estilo |
| `ScreenDataType.kt` | La conexión con el Karoo |

- **Cambiar un dato**: añádelo a `Metric.kt` si no está y cámbialo en `Screens.kt`.
- **Añadir una pantalla**: nueva `Screen` en `Screens.kt` y su `DataType` en `res/xml/extension_info.xml`.
- **Añadir un estilo**: nuevo `StylePainter` y su línea en `Style.kt`.

Los tests dibujan la pantalla y dejan las imágenes en `app/build/capturas`.

Las versiones publicadas se firman con una clave que no está en el repositorio. `app/sideload.keystore` es la antigua, y se conserva para que las versiones nuevas se instalen encima de las anteriores.

Letras, todas con licencia OFL (en `maquetas/fuentes`): [Barlow Semi Condensed](https://github.com/jpt/barlow) en Franjas, una modificación de [Dosis](https://github.com/impallari/Dosis) en Tarjetas, [IBM Plex Sans](https://github.com/IBM/plex) en Bloques y [Saira Condensed](https://github.com/Omnibus-Type/Saira) en Cuadro.
