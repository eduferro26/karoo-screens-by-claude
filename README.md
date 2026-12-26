# Screens

Pantallas completas para el Hammerhead Karoo con un estilo visual propio. Cada pantalla es un único campo gráfico que ocupa la página entera.

## Pantallas

- **Rodar**: potencia (media de 3 s) y pulso con media, máximo y zona; velocidad, cadencia, distancia y tiempo.
- **Pedaleo**: cadencia, potencia, equilibrio izquierda-derecha (3 s), marcha y baterías del cambio. Las de las manetas necesitan una versión de [Ki2](https://github.com/valterc/ki2) que las comparta.
- **Resumen**: distancia, tiempo, velocidad media, ascenso, IF, TSS, potencia normalizada y energía.

Al abrir la app se elige el estilo de todas ellas: **Franjas** (fondo liso y líneas finas) o **Tarjetas** (cada dato en su recuadro).

![Franjas](docs/franjas.png)

![Tarjetas](docs/tarjetas.png)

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
| `BandsPainter.kt`, `CardsPainter.kt` | El dibujo de cada estilo |
| `SettingsActivity.kt` | La pantalla para elegir el estilo |
| `ScreenDataType.kt` | La conexión con el Karoo |

- **Cambiar un dato**: añádelo a `Metric.kt` si no está y cámbialo en `Screens.kt`.
- **Añadir una pantalla**: nueva `Screen` en `Screens.kt` y su `DataType` en `res/xml/extension_info.xml`.
- **Añadir un estilo**: nuevo `StylePainter` y su línea en `Style.kt`.

Los tests dibujan la pantalla y dejan las imágenes en `app/build/capturas`.

La clave `app/sideload.keystore` es pública a propósito: solo sirve para que cada versión se instale encima de la anterior.

La letra de Franjas es [Barlow Semi Condensed](https://github.com/jpt/barlow) y la de Tarjetas, una modificación de [Dosis](https://github.com/impallari/Dosis); las dos, con licencia OFL (en `maquetas/fuentes`).
