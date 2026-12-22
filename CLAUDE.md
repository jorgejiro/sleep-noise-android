# CLAUDE.md — Sleep Noise

Guía de trabajo para este repositorio. Léela entera antes de tocar nada.

> **Estado del proyecto: 1.0 publicada en Google Play el 2026-08-27** (enviada el 24, aprobada el 27),
> y **1.0.1 publicada** también: las flechas de la notificación cambian de sonido, se va la barra
> de progreso y el temporizador pasa a ir de diez en diez (ADR 007).
>
> **1.1.0 (versionCode 3) nunca se envió a Play.** Se quedó en validación como
> [release de GitHub](https://github.com/jorgejiro/sleep-noise-android/releases/tag/v1.1.0), y sus
> dos evolutivos —**No molestar mientras suena** (RF-22, ADR 008) y el temporizador de cinco en
> cinco hasta la media hora— van dentro de la 1.1.1, no de una release propia.
>
> **1.2.0 (versionCode 5) enviada a Play el 2026-12-22** y etiquetada para F-Droid, donde la app está
> publicada desde octubre. Suma ruido verde y lluvia (ADR 009) y explica cada sonido dentro de la app
> (RF-23). Quedan sin probar en hardware real una noche con la lluvia y el recorrido con TalkBack.
>
> **1.1.1 (versionCode 4) publicada.** Además de los dos
> evolutivos de la 1.1.0, arregla el icono de pausa: las dos barras se tocaban en x=12 y se leía como
> un cuadrado (`bf2f575`). El mecanismo de No molestar está verificado en emulador API 37 y API 31
> con el build de release; lo que no lo está es una noche entera.
>
> Hechos H0 a H9: la app funciona entera, con cuatro sonidos, y está firmada, con sus 42 capturas,
> su icono de tienda, su política de privacidad publicada y su ficha escrita.
>
> De las dos pruebas que necesitaban tiempo real y una persona, **el recorrido con TalkBack sigue
> pendiente** y **la sesión de resistencia de ocho horas quedó cerrada sin conclusión**: no se va a
> ejecutar. Eso deja RNF-01 y RNF-02 sin verificar para siempre, y no es un pendiente que haya que
> volver a proponer — el detalle de lo que queda sin saber está en la especificación §15 bis.
>
> Para un evolutivo: leer esta guía entera, y `docs/decisions/` antes de proponer cambiar algo que ya
> se decidió. El ADR 006 es el que explica de verdad qué es este producto.
>
> <details><summary>Estado anterior, por si hace falta el contexto</summary>
>
> **H0 a H7 hechos, H8 a medias.** La app suena: ruido sintetizado en el
> dispositivo, servicio en primer plano que sobrevive a cerrar la app y apagar la pantalla,
> notificación de control, aro y slider de volumen, cambio de sonido con crossfade de igual potencia,
> temporizador con apagado progresivo, ajustes, novedades y las dos lenguas. 59 tests en verde y el
> APK de release minificado verificado en el emulador.
>
> **Lo que faltaba para publicar**: el recorrido completo con TalkBack, la sesión de resistencia de
> ocho horas con el build de release, las filas de §7 que necesitan hardware real y todo H9.
>
> </details>
>
> La especificación completa está en `docs/especificacion-release-1.0.md` y la publicación en Play
> preparada por escrito (§7 bis): textos de la ficha, notas de la versión, política de privacidad y
> pipeline de capturas.

---

## 1. Visión del producto

Una app para poner un ruido de fondo continuo, y tiene **dos propósitos que pesan igual**:

- **Dormirse.** Un ruido estable que tape los golpes y las voces que despiertan de madrugada.
- **Tapar el ruido de alrededor cuando no puedes irte de donde estás.** Con auriculares, y a veces con
  tapones debajo, en un sitio donde hay gente hablando o trabajando.

No es una app de dormir con un extra: el segundo uso es el que decide cosas del producto —el sonido que
viene puesto, el nivel de salida, la forma espectral de la mitad del catálogo— y está detrás del
ADR 006. Se abre, suena, y no pide nada más. La referencia funcional es
[White Noise de TMSOFT](https://play.google.com/store/apps/details?id=com.tmsoft.whitenoise.full),
pero solo su núcleo: escuchar un ruido y poder cambiarlo por otro.

### Principios de diseño

- **Cero fricción.** Abrir la app ya es escuchar. Sin bienvenida, sin login, sin pulsar play.
- **Silencio de interfaz.** Quien la usa está a punto de dormirse o intentando concentrarse. La UI no
  compite por la atención en ninguno de los dos casos.
- **Enmascarar es una función, no un efecto secundario.** Un ruido que suena bonito y no tapa nada no
  sirve para la mitad de lo que la app promete. Cuando haya que elegir entre que un sonido sea
  agradable y que tape, **hay que medir dónde pone su energía** antes de decidir (ADR 006).
- **Funciona con la pantalla apagada y durante horas.** Es el caso de uso principal, no un extra.
- **Sin red, sin cuentas, sin analítica.** La app no necesita internet para nada.

---

## 2. Funcionalidad de la v1

| # | Funcionalidad | Estado |
|---|---|---|
| F1 | Seis sonidos —blanco, rosa, marrón, enmascarador, verde y lluvia— en bucle indefinido | ✅ Hecho; verde y lluvia, en la 1.2.0 (ADR 009) |
| F2 | Cambio de sonido en caliente, con crossfade | ✅ Hecho, en el generador y no en el player |
| F3 | Al abrir la app suena el último sonido escuchado (por defecto, el enmascarador) | ✅ Hecho |
| F4 | Volumen a nivel medio al arrancar, con slider en la pantalla principal | ✅ Hecho, aro y slider |
| F5 | Notificación `MediaStyle` para pausar y parar | ✅ Hecho |
| F6 | Temporizador de apagado con fade out | ✅ Hecho |
| F7 | Ajustes: changelog, versión, feedback por email, idioma | ✅ Hecho |
| F8 | Inglés y español, con fallback a inglés y cambio desde Ajustes | ✅ Hecho |
| F9 | No molestar mientras suena, activado por defecto y desactivable en Ajustes | ✅ Hecho, va en la 1.1.1 (la 1.1.0 nunca se envió), sin probar en hardware durante una noche entera |

Los requisitos detallados, con sus criterios de aceptación, están en
`docs/especificacion-release-1.0.md` §5. Esta tabla es solo el mapa.

**Fuera de la v1**: ruido gris, sonidos grabados, mezclas simultáneas, ecualizador, widget,
tile de ajustes rápidos, Wear OS, alarma de despertador.

---

## 3. Stack técnico

**Vinculante** (no cambiar sin justificarlo con un ADR en `docs/decisions/`):

| Capa | Decisión |
|---|---|
| Lenguaje | Kotlin **2.4.10** |
| UI | Jetpack Compose con BOM **2026.08.00** |
| Material | **Material 3 Expressive** — `androidx.compose.material3` **1.5.0-alpha26**, fijado por encima de la BOM |
| Tema | **Oscuro único**, cálido. **Sin modo claro y sin dynamic color** (ADR 002). Tokens en `docs/especificacion-release-1.0.md` §3.1 |
| Tipografía | **Sora** (200/300/400/600) empaquetada en la app. No se descargan fuentes: la app no usa red |
| Audio | **Media3 1.11.0**: `media3-exoplayer`, `media3-session`, `media3-ui-compose` |
| `minSdk` | 31 (Android 12) |
| `compileSdk` | **37** — lo exigen la Compose BOM 2026.08 y `material3` 1.5.0-alpha. Ver ADR 005 |
| `targetSdk` | 36 (Android 16) |
| Build | Gradle Kotlin DSL + version catalog (`libs.versions.toml`), wrapper **9.7.1** |
| AGP | **9.3.2** |
| KSP | **2.3.11** (para Hilt; **no usar kapt**) |
| Arquitectura | MVVM + UDF, capas `ui` / `domain` / `data` |
| DI | Hilt **2.60.1** |
| Persistencia | **Solo DataStore Preferences 1.1.4**. **Sin Room**: no hay historial, solo preferencias |
| Navegación | Navigation Compose **2.9.0** |
| Background | **`MediaSessionService` de Media3** como foreground service `mediaPlayback`. **Sin `AlarmManager`** ni `WorkManager` |
| Concurrencia | Coroutines **1.11.0** + Flow |
| i18n | `values/` en inglés (base y fallback) + `values-es/`; `locale_config.xml`; cambio en runtime con `AppCompatDelegate.setApplicationLocales` |
| Tests | JUnit 4 + MockK **1.14.11** + Turbine **1.2.1** + Compose UI Test |
| Logs | Timber **5.0.1**, solo en debug |
| Backup | `android:allowBackup="false"` |

### Política de versiones

**Todo en su última versión estable, con una única excepción.** Las versiones se **consultan en los
repositorios** antes de subirlas, no se recuerdan, y `./gradlew lint` avisa cuando algo se queda
atrás: si aparecen avisos `GradleDependency` o `NewerVersionAvailable`, es deuda, no ruido.

La excepción es **`material3`**, fijada en `1.5.0-alpha26`. La estable es 1.4.0 y **no trae
Expressive**: `MaterialExpressiveTheme`, las formas morphing y el slider ondulado solo existen en la
rama alpha, y de ellos depende toda la dirección visual (ADR 002). Bajarla no sería actualizar, sería
renunciar a la dirección. El catálogo lo explica donde se lee.

Los avisos de lint que **sí** se dejan a la vista, porque son decisiones y no descuidos:

- `OldTargetApi` — `targetSdk` 36 con `compileSdk` 37, a propósito (ADR 005).
- `UnusedResources` sobre recursos que se estrenan en un hito posterior. Se dejan avisando: si se
  suprimieran, nadie se enteraría el día que de verdad quedaran huérfanos.

### Permisos requeridos

```xml
<uses-permission android:name="android.permission.FOREGROUND_SERVICE" />
<uses-permission android:name="android.permission.FOREGROUND_SERVICE_MEDIA_PLAYBACK" />
<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
<uses-permission android:name="android.permission.ACCESS_NOTIFICATION_POLICY" />
```

`ACCESS_NOTIFICATION_POLICY` es el único que la app **no puede conseguir por sí misma**: es un acceso
especial, no hay diálogo que pedir, y declararlo solo hace que la app aparezca en una lista de Ajustes
del sistema. Sin él, la app suena igual y RF-22 no hace nada. Ver ADR 008.

No se declara `SCHEDULE_EXACT_ALARM`: el temporizador es una corrutina dentro del servicio en
foreground, que es fiable mientras hay audio sonando.

---

## 4. Audio: lo que hay que entender antes de tocarlo

**El ruido se genera en tiempo real, no se reproduce desde ficheros.** El razonamiento completo está
en `docs/analisis-tecnico.md` §3 y en `docs/decisions/001-sintesis-procedural-de-ruido.md`. En resumen:
los codecs perceptuales destrozan el ruido blanco de forma audible, el PCM sin comprimir pesa 5,5 MB
por minuto, y cualquier bucle acaba siendo detectable por el oído.

Reglas:

- **El nivel de salida es -12 dBFS RMS y no se sube más** (ADR 006). El tope no es estético: por
  encima, los picos gaussianos chocan con el techo tantas veces por segundo que el limitador se oye.
  Está medido en `NoiseLevelTest`, que falla si algún sonido pasa de 200 muestras limitadas por
  segundo.
- **El enmascarador no es un color, es una forma con un trabajo**: plano hasta 800 Hz y cayendo
  después, para poner la energía donde está la voz. Si alguna vez se toca su filtro, el test que
  importa es el que mide su energía en la banda de 250 Hz a 4 kHz, no el que mira su pendiente.
- La síntesis vive en `audio/` y es **matemática pura, sin dependencias de Android**. Así se testea en
  JVM: RMS, offset de DC, ausencia de clipping y pendiente espectral con FFT.
- Se conecta a ExoPlayer mediante un `DataSource` propio que sirve cabecera WAV más PCM sintetizado en
  un stream de longitud infinita.
- El ruido marrón necesita corrección de deriva de DC, normalización de sonoridad respecto al blanco y
  un limitador suave. Sin eso, se va a clipping y se percibe mucho más flojo.
- Estéreo con **dos generadores independientes**, uno por canal. Duplicar el mismo canal suena como un
  punto fijo en el centro de la cabeza.
- **Pausar termina la sesión.** No es una interrupción: la notificación desaparece y el servicio sale
  de primer plano, como cerrar la app. Vale igual para el temporizador cuando vence.
  **Pero la pausa que impone el sistema —una llamada, otra app, unos auriculares desenchufados— no
  termina nada**, o una llamada acabaría con el ruido de la noche. La diferencia está en de dónde
  viene: la petición de un controlador pasa por `onPlayerCommandRequest`, y la del foco de audio no.
  Si alguna vez hay que tocar esto, esa distinción es lo primero que hay que entender.
- **El No molestar se devuelve en cada pausa, incluidas las del sistema** (RF-22). Una llamada
  entrante que el usuario no puede oír es peor que una noche de ruido interrumpida; al reanudar se
  vuelve a pedir. Y se devuelve **solo si lo cogió la app**: `DoNotDisturbController.isHeld` es toda
  la clase, y sin esa bandera pausar apagaría el No molestar de quien lo puso él.
- **Nunca parar el audio en seco.** Todo arranque, parada y cambio de sonido pasa por una rampa de
  volumen (`Fader`). Un corte abrupto despierta a quien se estaba durmiendo, y produce un clic audible.
- **La sesión no declara duración, y sus botones sirven todos** (ADR 007). El ruido no dura nada:
  `FadingPlayer` responde `C.TIME_UNSET`, y por eso el sistema no dibuja barra de progreso. Los huecos
  de las flechas, en cambio, los pinta la plantilla del sistema haya o no acción detrás, así que se
  ocupan con sonido anterior y siguiente en vez de dejarlos apagados. Los botones se declaran con
  `setMediaButtonPreferences`, que es la API que entiende de huecos.

### Configuración del reproductor que no se toca sin motivo

- `AudioAttributes`: `USAGE_MEDIA` + `CONTENT_TYPE_MUSIC`, `handleAudioFocus = true`.
- `handleAudioBecomingNoisy(true)`: al desenchufar auriculares se pausa. La alternativa es ruido a todo
  volumen por el altavoz a las cuatro de la mañana.
- `setWakeMode(C.WAKE_MODE_LOCAL)`: sin esto Doze corta el audio en sesiones largas.
- `onTaskRemoved`: **no** parar la reproducción. Va contra la recomendación por defecto de Google, que
  está pensada para música; aquí el usuario cierra la app precisamente porque se va a dormir.
- Buffer del `AudioTrack` grande (`setAudioTrackBufferSizeProvider`): menos despertares de CPU en una
  sesión de ocho horas. La latencia es irrelevante en esta app.

---

## 5. Internacionalización

**Requisito**: inglés y español. Sistema en inglés → inglés; en español → español; **cualquier otro
idioma → inglés**. Y cambiable desde Ajustes.

- **Inglés es el idioma base**, en `res/values/strings.xml`. Eso *es* el fallback: un dispositivo en
  alemán no encuentra `values-de` y cae en `values/`. No hace falta lógica ninguna.
- Español en `res/values-es/strings.xml`, **sin cualificador de región**, para cubrir `es-ES`, `es-MX`, etc.
- `res/xml/locale_config.xml` con `en` y `es`, referenciado desde el manifest con `android:localeConfig`.
- Cambio en Ajustes con `AppCompatDelegate.setApplicationLocales()`:
  `LocaleListCompat.getEmptyLocaleList()` para «Automático (sistema)»,
  `LocaleListCompat.forLanguageTags("en"|"es")` para forzar uno. La Activity hereda de `AppCompatActivity`.
- `androidResources { localeFilters += listOf("en", "es") }`, para que las traducciones de las librerías
  de AndroidX no metan cuarenta idiomas en el APK ni descuadren el selector del sistema.

Reglas:

- **Nunca hardcodees un string en un Composable.** Todo por `stringResource`.
- Cada string nuevo se añade **a la vez** en `values/strings.xml` y `values-es/strings.xml`. Un string
  sin traducir no es un aviso de lint: es una frase en inglés en medio de una pantalla en español.
- Los textos de la notificación también van por recursos: los genera el servicio.
- Números, duraciones y fechas con `java.time` y `NumberFormat` sensibles al locale. Nunca concatenando.

---

## 5 bis. Dirección visual

Dirección **«Noche profunda»** (ADR 002). Lo que no se toca sin un ADR nuevo:

- **Tema oscuro único** de base cálida. No hay modo claro. No hay dynamic color. Es una decisión de
  diseño, no un pendiente: el contexto de uso de esta app es la oscuridad.
- **Un solo elemento dominante** en la pantalla principal: el aro de volumen de 264 dp con el botón de
  play/pausa en el centro. Todo lo demás es subordinado.
- **Un solo color saturado** en toda la app: el acento ámbar `#E8A860`. El resto es escala de grises
  cálidos. No se añaden colores sin quitar otro.
- **El aro es un atajo, no el único camino**: debajo va siempre un slider de volumen convencional.
  Un control que hay que descubrir no puede ser la única forma de hacer algo.
- **El halo respira** con ciclo de 9 s, y se para cuando la app pasa a segundo plano o cuando el
  sistema tiene las animaciones desactivadas.
- Los valores exactos de color, tipografía, radios y movimiento están en
  `docs/especificacion-release-1.0.md` §3. No inventes estilos: ábrelo.

- **El icono es «Luna de grano»** (ADR 004): un creciente de 230 puntos de grano ámbar. Son **cuatro
  piezas** —fondo, primer plano, monocromo y el icono de notificación de 24 dp, que es un dibujo
  aparte—, y **se generan con `scripts/generar-iconos.py`, no se editan a mano**: el grano sale de un
  PRNG determinista y un XML retocado se perdería en la siguiente pasada.

El mockup aprobado de la pantalla principal es `docs/design/Main.dc.html` y el del icono
`docs/design/icono/Main.dc.html`. Las direcciones de UI B, C y D y las otras tres propuestas de icono
quedaron descartadas de forma definitiva y no se retoman.

---

## 6. Convenciones de código

- **Idioma del código y de los comentarios técnicos**: inglés. Strings de UI: recursos i18n.
  La documentación del repo (`docs/`, este fichero): español.
- **Package raíz**: `com.jjrapps.sleepnoise`.
- **Nomenclatura Compose**: una pantalla son tres ficheros — `PlayerScreen.kt`, `PlayerViewModel.kt`,
  `PlayerUiState.kt`.
- **Estado de pantalla**: `sealed interface XxxUiState` con `Loading`, `Success(data)`, `Error`.
  Eventos de una sola vez (snackbars, navegación) por `Channel<UiEvent>`.
- **Inyección por constructor** siempre. Nada de `@Inject lateinit`.
- **No usar `LiveData`** ni RxJava. Solo Flow/StateFlow.
- **No usar XML para UI.** Todo Compose. Única excepción tolerable: el splash con `androidx.core.splashscreen`.
- **Previews**: cada Composable público con al menos un `@Preview`, usando `@PreviewLightDark`.
- Lógica de negocio en `ViewModel` o `UseCase`. Nunca en Composables ni en la `Activity`.

---

## 7. Cómo trabajar en este repo

### Antes de cada tarea

1. Lee este fichero entero, `docs/especificacion-release-1.0.md` y `docs/analisis-tecnico.md`. Si la
   tarea contradice algo de ahí, pregunta antes de tirar adelante.
2. Mira el último commit y `git status` para no pisar cambios.
3. Si vas a tocar UI, abre `Theme.kt`, `Color.kt`, `Type.kt` y `Shape.kt` antes de inventarte estilos.

### Al hacer cambios

- Strings en `strings.xml`, en los **dos** idiomas. Ver §5.
- Si subes `versionCode`/`versionName` → actualiza `CHANGELOG.md`, los `string-array` `changelog_*`
  (EN y ES) y `ChangelogCatalog.kt`.
- Cada versión sale también en **F-Droid**, y ahí no hay que abrir nada: su bot detecta el tag
  `vX.Y.Z` y compila la app. Lo que sí hay que añadir es
  `fastlane/metadata/android/{en-US,es-ES}/changelogs/<versionCode>.txt` (máximo 500 caracteres),
  con el mismo texto que las notas de Play. Sin él, la versión sale en F-Droid sin novedades. Si
  cambian los textos de la ficha o las capturas, la ficha de fastlane se vuelve a copiar. Ver
  `docs/fdroid/LEEME.md`.
- Si la versión se publica en Play → **no edites a mano** `docs/play-release-notes.md` ni
  `docs/play-store-publication-texts.md`: los dos los **genera** `scripts/generar-textos-ficha.py`,
  que además verifica los límites de caracteres de Play y escribe los conteos. Edita los textos en el
  script y vuelve a pasarlo. Editar el markdown deja los conteos mintiendo, que es peor que no
  tenerlos.
- Cada bloque de novedades lleva **tres** subsecciones: `es-ES`, `en-US` (máximo 500 caracteres cada
  una) y **el formato con etiquetas de idioma**, que repite ambos textos envueltos en
  `<es-ES>`/`<en-US>` para pegarlos de una vez en Play Console. La tercera no es opcional: sin ella
  hay que copiar idioma por idioma.
- Los tres textos de una versión dicen lo mismo con distinto destinatario, y no se copian entre sí:
  `CHANGELOG.md` es interno, los `string-array` `changelog_*` son para quien ya tiene la app, y las
  notas de Play para quien todavía no la tiene.
- Si cambias una pantalla → las capturas de la ficha quedan desactualizadas. Se regeneran con el
  pipeline de `docs/store-assets/generar-capturas/`, **nunca a mano**, y se pasa `revisar.py` antes de
  subirlas.
- Si tocas audio o el servicio → prueba **una sesión larga real** con auriculares y pantalla apagada.
  Los tests no te dicen si suena bien.
- Si tocas notificaciones o permisos → prueba en emulador con Android 12, 13 y 16: la lógica cambia en
  cada uno. Y si tocas RF-22, en 14 y 16 por separado: desde Android 15 `setInterruptionFilter` ya no
  cambia el estado global, sino que el sistema lo convierte en una regla zen implícita de la app.
- No añadas dependencias sin justificarlas y sin actualizar `libs.versions.toml`.

### Al terminar una tarea

- `./gradlew lint test`, todo en verde.
- Commit con [Conventional Commits](https://www.conventionalcommits.org/): `feat(player): …`,
  `fix(playback): …`, `refactor(audio): …`.
- Si has tomado decisiones técnicas no triviales (cambio de stack, librería nueva, workaround), añade
  un ADR ligero en `docs/decisions/NNN-titulo.md`.

### Lo que NO hacer (rojo)

- No usar WebView, Cordova, Capacitor, React Native, Flutter ni KMP para la UI. Esto es Android nativo
  en Compose.
- No mezclar layouts XML con Compose.
- No empaquetar ficheros de audio para los ruidos. Se generan. Ver §4.
- No usar `runBlocking` fuera de tests.
- No declarar `SCHEDULE_EXACT_ALARM` ni `USE_EXACT_ALARM`.
- No parar la reproducción cuando el usuario desliza la app fuera de recientes.
- No añadir analítica de terceros, crash reporting con telemetría ni SDKs de marketing en la v1.
- No subir secretos, claves de Play Console ni el `keystore` al repo.

---

## 7 bis. Publicación en Play

Todo lo que no es código y hace falta para publicar está escrito ya. En H9 se ejecuta, no se redacta.

| Pieza | Fichero |
|---|---|
| Ficha completa, cuestionarios y declaración de servicio en primer plano | `docs/play-store-publication-texts.md` |
| Notas de la versión, en tres subsecciones | `docs/play-release-notes.md` |
| Los dos anteriores se **generan**, no se editan | `scripts/generar-textos-ficha.py` |
| Política de privacidad bilingüe | **Publicada en https://jorgejiro.es/apps/sleep-noise/privacidad/**, que es la URL que Play lee. El HTML vive solo en el repositorio `vps`, no aquí: ver `docs/privacy-policy/LEEME.md` |
| Pipeline de capturas: 6 escenas × 2 idiomas × 3 formatos | `docs/store-assets/generar-capturas/README.md` |
| Icono en sus cuatro piezas, y el 512 de la ficha | `docs/design/icono/`, generado por `scripts/generar-iconos.py` |
| Changelog interno | `CHANGELOG.md` |

**Subir una versión** es un comando, con la clave de firma en Bitwarden y la cuenta de servicio de Play
en `~/.config/play/jjrmobileapps.json`:

```bash
fastlane validar                      # comprueba ficha y credenciales, no publica nada
con-claves 'fastlane subir'           # compila el AAB y lo publica en producción
con-claves 'fastlane subir images:true'   # además, icono, cabecera y capturas de teléfono
```

La ficha que sube es `fastlane/metadata/android/`, la misma que lee F-Droid, y sus textos los escribe
`scripts/generar-textos-ficha.py`. Las capturas de tablet no están ahí: se suben aparte desde
`docs/store-assets/capturas/`. F-Droid no necesita más que el tag `vX.Y.Z`.

Dos trampas conocidas, ambas capaces de bloquear una release:

- **La declaración de servicio en primer plano** para `mediaPlayback` se prepara **antes** de subir el
  AAB. Sin ella, la revisión se para. El texto en los dos idiomas ya está escrito.
- **El requisito de 12 testers durante 14 días** puede aplicar a la cuenta. Hay que confirmarlo en
  Play Console antes de prometer una fecha.

---

## 8. Roadmap posterior a la v1

Sin compromiso de fechas ni de orden:

- Ruido rosa y ruido gris (mismo motor, otro filtro).
- Ecualizador simple: un control de «brillo» que interpola entre pendientes espectrales.
- Widget de escritorio con Glance y tile de ajustes rápidos.
- Fade in progresivo al arrancar, configurable.
- Mezcla de dos ruidos simultáneos.
- Wear OS.

---

## 9. Referencias

- Especificación y plan de la 1.0: `docs/especificacion-release-1.0.md`
- Análisis técnico completo: `docs/analisis-tecnico.md`
- Decisiones de arquitectura y diseño: `docs/decisions/`
- Publicación en Play: `docs/play-store-publication-texts.md`, `docs/play-release-notes.md`
- Capturas de la ficha: `docs/store-assets/generar-capturas/README.md`
- [Media3 1.11: What's new](https://android-developers.googleblog.com/2026/08/media3-1-11-whats-new.html)
- [Background playback with MediaSessionService](https://developer.android.com/media/media3/session/background-playback)
- [Compose Material3 release notes](https://developer.android.com/jetpack/androidx/releases/compose-material3)
- [Per-app language preferences](https://developer.android.com/guide/topics/resources/app-languages)
- [Behavior changes: apps targeting Android 15](https://developer.android.com/about/versions/15/behavior-changes-15)
  — el cambio de No molestar que decide el ADR 008
