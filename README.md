# Karoo Screens

Pantallas completas para el Hammerhead Karoo con un estilo visual propio. Cada pantalla es un único campo gráfico que ocupa la página entera.

## Pantallas

- **Pantalla básica**: potencia (media de 3 s) y pulso con su escalera de zonas, velocidad, velocidad media, distancia y ascenso.
- **Franjas**: los mismos datos, más media y máximo de potencia y pulso, y la posición dentro de cada zona.
- **Franjas cambio**: IF, TSS, equilibrio izquierda-derecha (3 s), cadencia, marcha y batería del cambio.

Las zonas y las unidades salen del perfil del Karoo, y los colores siguen su modo día/noche.

## Instalar

1. Abre en el móvil el enlace de la última versión y compártelo con la app Hammerhead Companion:
   `https://github.com/eduferro26/karoo-screens-by-claude/releases/latest/download/karoo-screens.apk`
2. En el Karoo, edita un perfil, añade una página con **un solo campo** y elige Karoo Screens → la pantalla que quieras.

## Cómo está organizado

| Archivo | Qué contiene |
|---|---|
| `Metric.kt` | Los datos del Karoo que se pueden usar |
| `Format.kt` | Unidades, decimales y cálculo de la zona |
| `Screens.kt` | Las pantallas: qué tarjeta o franja va dónde y con qué dato |
| `Theme.kt` | Los colores de día, de noche y de las zonas |
| `ScreenRenderer.kt` | El dibujo de cada tipo de tarjeta |
| `BandPainter.kt` | El dibujo de cada tipo de franja |
| `ScreenDataType.kt` | La conexión con el Karoo |

- **Cambiar un dato**: añádelo a `Metric.kt` si no está y cámbialo en `Screens.kt`.
- **Añadir una pantalla**: nueva `Screen` en `Screens.kt` y su `DataType` en `res/xml/extension_info.xml`.

Los tests dibujan la pantalla y dejan las imágenes en `app/build/capturas`.

La clave `app/sideload.keystore` es pública a propósito: solo sirve para que cada versión se instale encima de la anterior.

La letra de las tarjetas es una modificación de [Dosis](https://github.com/googlefonts/dosis-vf) (licencia OFL, en `maquetas/fuentes/LICENSE-dosis`), con el cero sin punto. La de las franjas es [Barlow Semi Condensed](https://github.com/jpt/barlow) (OFL, en `maquetas/fuentes/LICENSE-barlow-semi-condensed`).
