# ¿Se juega?

Proyecto de programación móvil desarrollado en Kotlin: una app para reservar canchas de fútbol y encontrar jugadores para completar el equipo.

Este proyecto reúne lo visto en clase. Cada tema aparece primero en un proyecto de práctica y aquí se aplica en una app completa.

## Contenido

1. [Qué hace la app](#qué-hace-la-app)
2. [Cómo ejecutarla](#cómo-ejecutarla)
3. [Avance por proyecto](#avance-por-proyecto)
4. [Kotlin aplicado](#kotlin-aplicado)
5. [Componentes de Android](#componentes-de-android)
6. [Visto en clase y todavía no usado aquí](#visto-en-clase-y-todavía-no-usado-aquí)
7. [Estructura del proyecto](#estructura-del-proyecto)
8. [Alcance](#alcance)

## Qué hace la app

**Jugador**
- Ve la introducción, se registra e inicia sesión.
- Busca canchas en el mapa y las filtra por tipo u horario.
- Elige fecha y hora, reserva y sube el comprobante del adelanto.
- Revisa sus reservas y divide el pago con su equipo.
- Publica un partido en "Nos falta uno", ve la alineación y acepta jugadores.

**Dueño de cancha**
- Ve su agenda por día o por semana.
- Bloquea y desbloquea horarios.
- Valida un comprobante o lo rechaza con un motivo, que le llega al jugador.

## Cómo ejecutarla

1. Clona el repositorio:
   ```
   git clone https://github.com/Carryd-piedra/se_juega-.git
   ```
2. Ábrelo en Android Studio y espera a que termine de sincronizar Gradle.
3. Ejecútalo en un emulador o teléfono con Android 7.0 (API 24) o superior.

Cuentas de prueba:

| Rol | Correo | Contraseña |
|---|---|---|
| Jugador | `nombre@correo.com` | `12345678` |
| Dueño | `dueno@correo.com` | `12345678` |

## Avance por proyecto

| Proyecto | Qué se vio | Cómo se usa en ¿Se juega? |
|---|---|---|
| **MyPracticaMovil** | Formulario en XML: `ScrollView`, `LinearLayout`, `EditText`, `DatePicker`, `TimePicker`, `ProgressBar` | Formularios con scroll, calendario de reservas, bloqueo de horarios y avance del equipo |
| **MyFirstConect** | Conectar XML con Kotlin: `findViewById`, `setOnClickListener`, `visibility` | Todas las pantallas |
| **KotlinAdvance** | Funciones, sobrecarga, lambdas, funciones de orden superior, clases, `companion object`, nulos | Modelos de datos y lógica de `MainActivity` |
| **XMlComponents** | Material Design: `TextInputLayout`, tarjetas, diálogos, `Toast`, validación al escribir | Login, registro, perfil, diálogos y avisos |

## Kotlin aplicado

### Fundamentos

| Tema | Dónde se ve |
|---|---|
| `val` y `var` | En los modelos: `val` para lo fijo y `var` para lo que cambia, como `Booking.status` |
| `if` / `else` como expresión | `missingText()` |
| `when` | `showScreen()` elige la pantalla; `longDate()` arma el texto del día |
| `for` y rangos | `showWeek()` recorre los próximos 7 días |
| Plantillas y textos | `getString()` con parámetros; `substringBefore()` en `firstName()` |

### Funciones

| Tema | Dónde se ve |
|---|---|
| Parámetros y retorno | `slotStatus(field, date, hour)` devuelve el estado de un horario |
| Sobrecarga | `showError()` recibe un id o un `TextInputLayout` |
| Lambdas | Cada `setOnClickListener { }` |
| Función de orden superior | `askDate(date, onDateChosen)` |

`askDate()` abre el calendario y avisa qué día se eligió. Es la misma idea de `sumTwoNumbersFOS` en KotlinAdvance: recibir una función y llamarla cuando el resultado está listo.

```kotlin
private fun askDate(date: Int, onDateChosen: (Int) -> Unit)

askDate(selectedDate) { date ->
    selectedDate = date
    selectedHour = firstFreeHour(selectedField, selectedDate)
    showSlots()
}
```

### Clases y objetos

| Tema | Dónde se ve |
|---|---|
| `data class` | `Account`, `Booking`, `Candidate`, `Field`, `Match`, `Player` |
| Valores por defecto | `Match.owner`, `Candidate.invited` |
| Parámetros con nombre | `Match(..., owner = ..., lineup = ...)` al publicar un partido |
| Herencia y `override` | `MainActivity` hereda de `AppCompatActivity` |
| `companion object` | Cuentas, reservas y partidos en memoria |
| Encapsulamiento | Variables y funciones `private` en `MainActivity` |

### Colecciones y nulos

| Tema | Dónde se ve |
|---|---|
| `listOf` y `mutableListOf` | Canchas fijas; reservas y partidos que cambian |
| `find`, `any`, `count` | Buscar la cuenta, correo repetido, puestos ocupados |
| `filter`, `map`, `distinct` | Posiciones libres de la alineación |
| `removeAll` | Borrar los datos al eliminar la cuenta |
| Tipos que aceptan nulo | `findBooking()` devuelve `Booking?` |
| `?.` y `?:` | `showDay()` y `firstFreeHour()` |

```kotlin
// Primer horario libre de una cancha en un día (0 = ninguno)
private fun firstFreeHour(field: Int, date: Int): Int {
    return hours.firstOrNull { slotStatus(field, date, it) == "free" } ?: 0
}
```

## Componentes de Android

### Contenedores

| Componente | Dónde se usa |
|---|---|
| `LinearLayout` | Base de casi todas las pantallas |
| `ConstraintLayout` | Ubicar a los jugadores en la cancha (`activity_lineup.xml`) |
| `FrameLayout` | Superponer elementos, como los precios sobre el mapa |
| `ScrollView` y `HorizontalScrollView` | Contenido largo y filas de filtros |
| `MaterialCardView` | Imagen de la cancha en el detalle |
| `include` | Reutilizar `top_bar.xml`, `bottom_nav.xml` y `owner_nav.xml` |

### Controles

| Componente | Dónde se usa |
|---|---|
| `TextView`, `ImageView`, `ImageButton` | Textos, íconos y botones de ícono |
| `AppCompatButton` | Botones con fondo propio |
| `TextInputLayout` y `TextInputEditText` | Campos con mensaje de error |
| `EditText` | Buscador de distritos |
| `DatePicker` | Fecha de la reserva y día de la agenda |
| `TimePicker` | Hora que el dueño quiere bloquear |
| `ProgressBar` | Jugadores confirmados |

### Mensajes y comportamiento

| Tema | Dónde se ve |
|---|---|
| `Toast` | `showMessage()` |
| `MaterialAlertDialogBuilder` | `showDialog()`: cerrar sesión, cancelar, elegir fecha |
| Validación al escribir | `addTextChangedListener` en login, registro y motivo del rechazo |
| `Patterns` | `emailError()` revisa el correo |
| `layoutInflater.inflate` | Crear cada fila de una lista desde un `item_*.xml` |
| `onSaveInstanceState` | No perder los datos al girar el teléfono |
| `OnBackPressedCallback` | `goBack()` decide a dónde volver |
| `enableEdgeToEdge` e insets | `setupInsets()` respeta las barras del sistema |

### Recursos

- Textos en `strings_app.xml` y colores en `colors_app.xml`.
- Íconos, fondos, mapa y canchas dibujados en XML dentro de `drawable`.

## Visto en clase y todavía no usado aquí

| Proyecto | Temas |
|---|---|
| MyPracticaMovil | `RadioGroup`, `RadioButton`, `CheckBox`, `SwitchCompat`, `SearchView` |
| MyFirstConect | `TextToSpeech`, `Log` |
| KotlinAdvance | `interface`, `enum class`, `open class` propias, constructor secundario e `init`, `vararg`, `Thread`, `is` / `as` / `as?`, funciones de alcance (`let`, `apply`, `run`, `also`, `with`) |
| XMlComponents | ViewBinding, Glide, `Snackbar`, `Chip`, `Slider`, `SwitchMaterial`, `BottomAppBar`, `FloatingActionButton`, `BadgeDrawable`, menú de opciones |

## Estructura del proyecto

```
app/src/main/
├── java/com/example/se_juega/
│   ├── MainActivity.kt    Pantallas, navegación y lógica
│   ├── Account.kt         Cuenta de jugador o dueño
│   ├── Booking.kt         Reserva
│   ├── Candidate.kt       Jugador que pide unirse o está libre
│   ├── Field.kt           Cancha
│   ├── Match.kt           Partido publicado
│   └── Player.kt          Jugador al dividir el pago
└── res/
    ├── layout/
    │   ├── activity_*.xml Pantallas
    │   ├── dialog_*.xml   Contenido de los diálogos
    │   └── item_*.xml     Filas de las listas
    ├── drawable/          Íconos, fondos y dibujos
    └── values/            Textos y colores
```

La app tiene una sola `Activity`. Cada pantalla es un layout que se muestra con `setContentView`, y `goTo()` cambia de una a otra.

## Alcance

- No usa base de datos, API ni Firebase: los datos son de ejemplo y se pierden al cerrar la app.
- El mapa es un dibujo, y los permisos, la cámara y la galería están simulados.
- "Hoy" siempre es el domingo 4 de octubre de 2026.
- Los precios están en dólares y el número de cuenta es inventado.

**Tecnologías:** Kotlin, XML, Material Components 1.10.0, ConstraintLayout 2.1.4, minSdk 24 y targetSdk 37.
