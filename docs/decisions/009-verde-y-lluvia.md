# ADR 009 — Ruido verde y lluvia, sintetizados

- **Fecha**: 2026-12-22
- **Estado**: aceptada.
- **Contexto**: evolutivo posterior a la 1.1.1, a partir de comentarios de usuarios.

## Problema

Un usuario pide ruido verde «porque a quien le gustan las tormentas y la lluvia le encantaría». Otro
pregunta si se pueden sintetizar truenos, y añade que la app «ya suena un poco a lluvia». Las palabras
son distintas y lo que buscan es lo mismo: **lluvia**. El ruido verde solo, que es un ruido continuo de
tonos medios, contesta a la palabra y no a la petición.

La especificación de la 1.0 dejaba fuera los sonidos naturales, y la ficha presume de «cuatro sonidos,
y ni uno más».

## Decisión

1. **Dos sonidos nuevos, los dos sintetizados.** No se empaqueta ninguna grabación: el ADR 001 sigue
   en pie.
   - **Verde**: joroba entre 350 y 700 Hz, con caídas de 12 dB por octava. No hay norma que lo defina,
     así que la forma es una elección. Lo que lo separa de los demás es no tener graves ni siseo.
   - **Lluvia**: fondo de ruido algo más oscuro que el blanco, 140 gotas por segundo al azar, y una
     deriva de nivel de ±12 % en tramos de siete segundos.
2. **Sin truenos, de momento.** Un trueno es un sobresalto en una app para dormir, y el 76 % de la
   energía del prototipo caía por debajo de 200 Hz, donde el altavoz de un móvil o una tableta apenas
   llega. Si se hacen, serán una opción de la lluvia, apagada por defecto, y no un séptimo botón.
3. **La rejilla pasa de 2×2 a 3×2**, con el icono encima del nombre. Una tercera fila habría salido del
   aro, que es la pantalla.
4. **El sonido por defecto sigue siendo el enmascarador.** El verde pone más energía en la banda de la
   voz, pero menos entre 1 y 4 kHz, que es la que decide si se entienden las palabras (ADR 006).

## Consecuencias

- El catálogo deja de ser de cuatro. El criterio se mantiene: cada sonido hace algo que los otros no.
- **La ficha de Play, la de F-Droid, los README y las capturas siguen hablando de cuatro sonidos**, que
  es lo que hay publicado. Se cambian al preparar la versión que lleve estos dos.
- Las formas se aprobaron de oído sobre un prototipo. El generador de la app coincide con él en
  ±0,7 dB por octava entre 125 Hz y 8 kHz.
- Los tests pillaron dos defectos de la lluvia: todas las gotas empezaban hacia el mismo lado y dejaban
  3,6·10⁻³ de continua, y alguna, sin límite de tamaño, llegaba al techo. Ahora el signo es aleatorio y
  el tamaño está acotado.
- La lluvia limita unas 80 muestras por segundo en dos minutos, por debajo del tope de 200 del ADR 006.

## Referencias

- Medidas: `NoiseSpectrumTest` y `NoiseLevelTest`
- Generadores: `GreenNoiseGenerator`, `RainGenerator`
