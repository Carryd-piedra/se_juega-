package com.example.se_juega

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.DatePicker
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.ScrollView
import android.widget.TextView
import android.widget.TimePicker
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.addTextChangedListener
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.util.Calendar
import java.util.Locale

class MainActivity : AppCompatActivity() {

    // Pantalla que se está mostrando: "onboarding", "login", "register",
    // "location", "search", "home", "detail", "confirm", "upload", "status", "taken",
    // "bookings", "matches", "publish", "joined", "split", "lineup", "players",
    // "profile", "schedule" o "validate"
    private var currentScreen = "onboarding"

    // Paso de la bienvenida: 1, 2 o 3
    private var step = 1

    // Tipo de cuenta en el registro: false = Jugador, true = Dueño de cancha
    private var isOwner = false

    // Ubicación simulada: true si se aceptó el permiso
    private var locationEnabled = false

    // Distrito o dirección que se busca
    private var district = "Los Olivos"

    // true si la búsqueda se abrió desde el mapa: sirve para saber a dónde volver
    private var searchFromHome = false

    // Mapa: filtro marcado ("all", "football7" o "today") y cancha elegida
    private var filter = "all"
    private var selectedField = 0

    // Reserva en curso: fecha y hora elegidas (0 = sin horarios libres) y captura agregada
    // La fecha se guarda como días desde hoy: 0 = hoy, 1 = mañana...
    private var selectedDate = 0
    private var selectedHour = 8
    private var hasReceipt = false

    // Posición en la lista bookings de la reserva abierta (-1 = todavía no se crea)
    private var selectedBooking = -1

    // Mis reservas: pestaña "next" o "history", y modo sin conexión simulado
    private var bookingsTab = "next"
    private var isOffline = false

    // Nos falta uno: partido abierto y datos del formulario para publicar
    private var selectedMatch = 0
    private var missingPlayers = 1
    private var matchPosition = "Cualquiera"
    private var matchLevel = "Recreativo"
    private var publishFromMatches = false
    private var playersTab = "requests"

    // Agenda del dueño: pestaña "day" o "week" y día que se mira
    private var scheduleTab = "day"
    private var scheduleDate = 0

    // Puesto que corresponde a cada posición de la lista lineup de un partido
    private val spotPositions =
        listOf("Arquero", "Defensa", "Defensa", "Medio", "Medio", "Medio", "Delantero")

    // true si otro jugador ya ganó el horario de ejemplo (ver isTakenByOther)
    private var slotLost = false

    // Adelanto fijo, en dólares
    private val advance = 6

    // Se puede reservar desde hoy hasta 30 días después
    private val maxDays = 30
    private val hours = listOf(6, 7, 8, 9, 10)

    private val districts = listOf("Los Olivos", "San Miguel", "Santiago de Surco")

    // Canchas de ejemplo, de la más cercana a la más lejana
    private val fields = listOf(
        Field("Cancha Los Olivos", "Av. Principal 123", "1.2", "Fútbol 7", "Sintética", "8:00 p. m.", 23),
        Field("Cancha El Golazo", "Av. Central 456", "2.0", "Fútbol 7", "Sintética", "9:00 p. m.", 20),
        Field("Cancha San Martín", "Jr. Los Pinos 210", "2.4", "Fútbol 5", "Losa", "8:00 p. m.", 26),
        Field("Cancha La Once", "Av. Las Palmeras 780", "2.8", "Fútbol 7", "Sintética", "10:00 p. m.", 21)
    )

    companion object {
        // Cuentas de prueba: viven solo en memoria, no hay base de datos
        private val accounts = mutableListOf(
            Account("Luis R.", "nombre@correo.com", "999 999 999", "12345678", false),
            Account("Rosa M.", "dueno@correo.com", "988 888 888", "12345678", true),
            Account("Pedro S.", "pedro@correo.com", "977 777 777", "12345678", false)
        )

        // Cuenta con la que se inició sesión
        private var session = accounts[0]

        // Notificaciones del perfil: reserva, recordatorio, lista de espera, falta uno
        private val notifications = mutableListOf(true, true, true, false)

        // Horarios que el dueño bloqueó o desbloqueó (ver isBlocked)
        private val changedSlots = mutableListOf<String>()

        // Intentos fallidos seguidos y hasta cuándo hay que esperar (en milisegundos)
        private var failedAttempts = 0
        private var lockedUntil = 0L

        // Reservas y partidos de ejemplo, también solo en memoria
        private val bookings = mutableListOf(
            Booking(1, "mar 6 oct", 9, "waiting", "nombre@correo.com"),
            Booking(0, "dom 27 sep", 8, "played", "nombre@correo.com"),
            Booking(0, "lun 5 oct", 9, "pending", "pedro@correo.com")
        )
        private val matches = mutableListOf(
            Match(0, "dom 4 oct", 8, 1, "Cualquiera", "Recreativo"),
            Match(1, "dom 4 oct", 9, 0, "Delantero", "Intermedio")
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Si se gira el celular, sigue en la misma pantalla
        if (savedInstanceState != null) {
            currentScreen = savedInstanceState.getString("currentScreen", "onboarding")
            step = savedInstanceState.getInt("step", 1)
            isOwner = savedInstanceState.getBoolean("isOwner", false)
            locationEnabled = savedInstanceState.getBoolean("locationEnabled", false)
            district = savedInstanceState.getString("district", "Los Olivos")
            searchFromHome = savedInstanceState.getBoolean("searchFromHome", false)
            filter = savedInstanceState.getString("filter", "all")
            selectedField = savedInstanceState.getInt("selectedField", 0)
            selectedDate = savedInstanceState.getInt("selectedDate", 0)
            selectedHour = savedInstanceState.getInt("selectedHour", 8)
            hasReceipt = savedInstanceState.getBoolean("hasReceipt", false)
            slotLost = savedInstanceState.getBoolean("slotLost", false)
            selectedBooking = savedInstanceState.getInt("selectedBooking", -1)
            bookingsTab = savedInstanceState.getString("bookingsTab", "next")
            isOffline = savedInstanceState.getBoolean("isOffline", false)
            selectedMatch = savedInstanceState.getInt("selectedMatch", 0)
            missingPlayers = savedInstanceState.getInt("missingPlayers", 1)
            matchPosition = savedInstanceState.getString("matchPosition", "Cualquiera")
            matchLevel = savedInstanceState.getString("matchLevel", "Recreativo")
            publishFromMatches = savedInstanceState.getBoolean("publishFromMatches", false)

            playersTab = savedInstanceState.getString("playersTab", "requests")
            scheduleTab = savedInstanceState.getString("scheduleTab", "day")
            scheduleDate = savedInstanceState.getInt("scheduleDate", 0)

            // Si Android cerró la app, las listas en memoria volvieron al ejemplo inicial
            if (selectedBooking >= bookings.size || selectedMatch >= matches.size) {
                selectedBooking = -1
                selectedMatch = 0
                currentScreen = "home"
            }
            if (savedInstanceState.getString("sessionEmail", session.email) != session.email) {
                currentScreen = "login"
            }
        }
        showScreen()

        // Botón Atrás del celular
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                goBack()
            }
        })
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("currentScreen", currentScreen)
        outState.putInt("step", step)
        outState.putBoolean("isOwner", isOwner)
        outState.putBoolean("locationEnabled", locationEnabled)
        outState.putString("district", district)
        outState.putBoolean("searchFromHome", searchFromHome)
        outState.putString("filter", filter)
        outState.putInt("selectedField", selectedField)
        outState.putInt("selectedDate", selectedDate)
        outState.putInt("selectedHour", selectedHour)
        outState.putBoolean("hasReceipt", hasReceipt)
        outState.putInt("selectedBooking", selectedBooking)
        outState.putString("bookingsTab", bookingsTab)
        outState.putBoolean("isOffline", isOffline)
        outState.putInt("selectedMatch", selectedMatch)
        outState.putInt("missingPlayers", missingPlayers)
        outState.putString("matchPosition", matchPosition)
        outState.putString("matchLevel", matchLevel)
        outState.putBoolean("publishFromMatches", publishFromMatches)
        outState.putString("playersTab", playersTab)
        outState.putString("scheduleTab", scheduleTab)
        outState.putInt("scheduleDate", scheduleDate)
        outState.putString("sessionEmail", session.email)
        outState.putBoolean("slotLost", slotLost)
    }

    // ---------- Navegación ----------

    private fun goTo(screen: String) {
        currentScreen = screen
        showScreen()
    }

    private fun showScreen() {
        when (currentScreen) {
            "login" -> showLogin()
            "register" -> showRegister()
            "location" -> showLocation()
            "search" -> showSearch()
            "home" -> showHome()
            "detail" -> showDetail()
            "confirm" -> showConfirm()
            "upload" -> showUpload()
            "status" -> showStatus()
            "taken" -> showTaken()
            "bookings" -> if (isOffline) showOffline() else showBookings()
            "matches" -> showMatches()
            "publish" -> showPublish()
            "joined" -> showJoined()
            "split" -> showSplit()
            "lineup" -> showLineup()
            "players" -> showFindPlayers()
            "profile" -> showProfile()
            "schedule" -> showSchedule()
            "validate" -> showValidate()
            else -> showOnboarding()
        }
    }

    private fun goBack() {
        if (currentScreen == "register") {
            goTo("login")
        } else if (currentScreen == "login") {
            goTo("onboarding")
        } else if (currentScreen == "location") {
            goTo("login")
        } else if (currentScreen == "search") {
            if (searchFromHome) goTo("home") else goTo("location")
        } else if (currentScreen == "home" || currentScreen == "schedule") {
            finish()
        } else if (currentScreen == "profile") {
            if (session.isOwner) goTo("schedule") else goTo("home")
        } else if (currentScreen == "validate") {
            goTo("schedule")
        } else if (currentScreen == "lineup") {
            goTo("matches")
        } else if (currentScreen == "players") {
            goTo("lineup")
        } else if (currentScreen == "detail" || currentScreen == "bookings" || currentScreen == "matches") {
            goTo("home")
        } else if (currentScreen == "status") {
            goTo("bookings")
        } else if (currentScreen == "split") {
            goTo("status")
        } else if (currentScreen == "joined") {
            goTo("matches")
        } else if (currentScreen == "publish") {
            if (publishFromMatches) goTo("matches") else goTo("status")
        } else if (currentScreen == "confirm" || currentScreen == "taken") {
            goTo("detail")
        } else if (currentScreen == "upload") {
            // Si se está reemplazando un comprobante rechazado, vuelve al estado
            if (selectedBooking >= 0) goTo("status") else goTo("confirm")
        } else if (step > 1) {
            step--
            showScreen()
        } else {
            finish()
        }
    }

    // ---------- Bienvenida ----------

    private fun showOnboarding() {
        enableEdgeToEdge(
            SystemBarStyle.dark(Color.TRANSPARENT),
            SystemBarStyle.dark(Color.TRANSPARENT)
        )
        when (step) {
            1 -> setContentView(R.layout.activity_onboarding1)
            2 -> setContentView(R.layout.activity_onboarding2)
            else -> setContentView(R.layout.activity_onboarding3)
        }
        setupInsets(findViewById<View>(R.id.scrollView))

        if (step < 3) {
            findViewById<Button>(R.id.btnNext).setOnClickListener {
                step++
                showScreen()
            }
            findViewById<Button>(R.id.btnSkip).setOnClickListener {
                goTo("login")
            }
        } else {
            findViewById<Button>(R.id.btnStart).setOnClickListener {
                goTo("login")
            }
        }
    }

    // ---------- Inicio de sesión ----------

    private fun showLogin() {
        enableEdgeToEdge(
            SystemBarStyle.dark(Color.TRANSPARENT),
            SystemBarStyle.light(Color.TRANSPARENT, Color.BLACK)
        )
        setContentView(R.layout.activity_login)
        setupInsets(null)

        // El correo se valida mientras se escribe; el error de contraseña se quita al escribir
        findViewById<TextInputEditText>(R.id.tfEmail).addTextChangedListener { text ->
            val email = text.toString().trim()
            showError(R.id.tilEmail, if (email.isEmpty()) null else emailError(email))
        }
        findViewById<TextInputEditText>(R.id.tfPassword).addTextChangedListener {
            showError(R.id.tilPassword, null)
        }

        findViewById<Button>(R.id.btnLogin).setOnClickListener {
            login()
        }
        findViewById<Button>(R.id.btnGoRegister).setOnClickListener {
            isOwner = false
            goTo("register")
        }
    }

    private fun login() {
        val email = findViewById<TextInputEditText>(R.id.tfEmail).text.toString().trim()
        val password = findViewById<TextInputEditText>(R.id.tfPassword).text.toString()
        val layoutError = findViewById<LinearLayout>(R.id.layoutError)

        val account = accounts.find { it.email == email && it.password == password }

        val emailError = emailError(email)
        val passwordError = if (password.isEmpty()) getString(R.string.error_password_empty) else null
        showError(R.id.tilEmail, emailError)
        showError(R.id.tilPassword, passwordError)

        if (emailError != null || passwordError != null) {
            // Datos incompletos: no cuenta como intento fallido
            layoutError.visibility = View.GONE
        } else if (System.currentTimeMillis() < lockedUntil) {
            showLoginError()
        } else if (account != null) {
            failedAttempts = 0
            layoutError.visibility = View.GONE
            openSession(account)
        } else {
            failedAttempts++
            if (failedAttempts == 5) {
                // Espera simulada de 30 segundos
                failedAttempts = 0
                lockedUntil = System.currentTimeMillis() + 30000
            }
            showLoginError()
        }
    }

    // El dueño entra a su agenda; el jugador, al mapa (o al permiso si falta la ubicación)
    private fun openSession(account: Account) {
        session = account
        selectedBooking = -1
        selectedMatch = 0
        scheduleTab = "day"
        scheduleDate = 0
        bookingsTab = "next"
        if (account.isOwner) {
            goTo("schedule")
        } else if (locationEnabled) {
            goTo("home")
        } else {
            goTo("location")
        }
    }

    // Muestra el aviso rojo: datos incorrectos o cuántos segundos faltan
    private fun showLoginError() {
        val tvError = findViewById<TextView>(R.id.tvError)
        val waitTime = lockedUntil - System.currentTimeMillis()
        if (waitTime > 0) {
            tvError.text = getString(R.string.login_locked, (waitTime + 999) / 1000)
        } else {
            tvError.setText(R.string.login_error)
        }
        findViewById<LinearLayout>(R.id.layoutError).visibility = View.VISIBLE
        findViewById<ScrollView>(R.id.scrollView).smoothScrollTo(0, 0)
    }

    // ---------- Crear cuenta ----------

    private fun showRegister() {
        enableEdgeToEdge(
            SystemBarStyle.light(Color.TRANSPARENT, Color.BLACK),
            SystemBarStyle.light(Color.TRANSPARENT, Color.BLACK)
        )
        setContentView(R.layout.activity_register)
        setupInsets(findViewById<View>(R.id.topBar))
        selectRole(isOwner)

        findViewById<ImageButton>(R.id.ibBack).setOnClickListener {
            goBack()
        }
        findViewById<LinearLayout>(R.id.cardPlayer).setOnClickListener {
            selectRole(false)
        }
        findViewById<LinearLayout>(R.id.cardOwner).setOnClickListener {
            selectRole(true)
        }

        // Validación mientras se escribe: con el campo vacío no se muestra error
        findViewById<TextInputEditText>(R.id.tfName).addTextChangedListener {
            showError(R.id.tilName, null)
        }
        findViewById<TextInputEditText>(R.id.tfEmail).addTextChangedListener { text ->
            val email = text.toString().trim()
            showError(R.id.tilEmail, if (email.isEmpty()) null else emailError(email))
        }
        findViewById<TextInputEditText>(R.id.tfPhone).addTextChangedListener { text ->
            val phone = text.toString()
            showError(R.id.tilPhone, if (phone.isEmpty()) null else phoneError(phone))
        }
        findViewById<TextInputEditText>(R.id.tfPassword).addTextChangedListener { text ->
            val password = text.toString()
            showError(R.id.tilPassword, if (password.isEmpty()) null else passwordError(password))
        }

        findViewById<Button>(R.id.btnRegister).setOnClickListener {
            register()
        }
    }

    // Marca la tarjeta elegida y desmarca la otra
    private fun selectRole(owner: Boolean) {
        isOwner = owner

        val cardPlayer = findViewById<LinearLayout>(R.id.cardPlayer)
        val imgPlayer = findViewById<ImageView>(R.id.imgPlayer)
        val tvPlayerStatus = findViewById<TextView>(R.id.tvPlayerStatus)
        val cardOwner = findViewById<LinearLayout>(R.id.cardOwner)
        val imgOwner = findViewById<ImageView>(R.id.imgOwner)
        val tvOwnerStatus = findViewById<TextView>(R.id.tvOwnerStatus)

        if (owner) {
            cardOwner.setBackgroundResource(R.drawable.bg_card_selected)
            imgOwner.setImageResource(R.drawable.ic_check)
            tvOwnerStatus.setText(R.string.role_selected)
            tvOwnerStatus.setTextColor(getColor(R.color.green_deep))

            cardPlayer.setBackgroundResource(R.drawable.bg_card)
            imgPlayer.setImageResource(R.drawable.ic_person)
            tvPlayerStatus.setText(R.string.role_choose)
            tvPlayerStatus.setTextColor(getColor(R.color.text_secondary))
        } else {
            cardPlayer.setBackgroundResource(R.drawable.bg_card_selected)
            imgPlayer.setImageResource(R.drawable.ic_check)
            tvPlayerStatus.setText(R.string.role_selected)
            tvPlayerStatus.setTextColor(getColor(R.color.green_deep))

            cardOwner.setBackgroundResource(R.drawable.bg_card)
            imgOwner.setImageResource(R.drawable.ic_calendar)
            tvOwnerStatus.setText(R.string.role_choose)
            tvOwnerStatus.setTextColor(getColor(R.color.text_secondary))
        }
    }

    private fun register() {
        val tfName = findViewById<TextInputEditText>(R.id.tfName)
        val tfEmail = findViewById<TextInputEditText>(R.id.tfEmail)
        val tfPhone = findViewById<TextInputEditText>(R.id.tfPhone)
        val tfPassword = findViewById<TextInputEditText>(R.id.tfPassword)

        val email = tfEmail.text.toString().trim()
        val password = tfPassword.text.toString()

        val nameError = if (tfName.text.toString().isBlank()) getString(R.string.error_name) else null
        val emailUsed = accounts.any { it.email == email }
        val emailError = if (emailUsed) getString(R.string.error_email_used) else emailError(email)
        val phoneError = phoneError(tfPhone.text.toString())
        val passwordError = passwordError(password)

        // Se muestran todos los errores a la vez
        showError(R.id.tilName, nameError)
        showError(R.id.tilEmail, emailError)
        showError(R.id.tilPhone, phoneError)
        showError(R.id.tilPassword, passwordError)

        // El cursor va al primer campo con error
        if (nameError != null) {
            tfName.requestFocus()
        } else if (emailError != null) {
            tfEmail.requestFocus()
        } else if (phoneError != null) {
            tfPhone.requestFocus()
        } else if (passwordError != null) {
            tfPassword.requestFocus()
        } else {
            accounts.add(
                Account(tfName.text.toString().trim(), email, tfPhone.text.toString().trim(), password, isOwner)
            )
            failedAttempts = 0
            lockedUntil = 0L
            showMessage("Cuenta creada. Ahora inicia sesión")
            goTo("login")
        }
    }

    // ---------- Validaciones ----------
    // Devuelven el mensaje de error, o null si el dato es correcto

    private fun emailError(email: String): String? {
        return if (email.isEmpty()) {
            getString(R.string.error_email_empty)
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            getString(R.string.error_email)
        } else {
            null
        }
    }

    private fun phoneError(text: String): String? {
        val phone = text.replace(" ", "")
        return if (phone.length == 9 && phone.all { it.isDigit() }) null else getString(R.string.error_phone)
    }

    private fun passwordError(password: String): String? {
        return if (password.length < 8) getString(R.string.error_password) else null
    }

    // Pone o quita el error debajo de un campo
    private fun showError(layoutId: Int, message: String?) {
        showError(findViewById<TextInputLayout>(layoutId), message)
    }

    private fun showError(textInputLayout: TextInputLayout, message: String?) {
        textInputLayout.error = message
        textInputLayout.isErrorEnabled = message != null
    }

    // ---------- Permiso de ubicación ----------

    private fun showLocation() {
        enableEdgeToEdge(
            SystemBarStyle.dark(Color.TRANSPARENT),
            SystemBarStyle.dark(Color.TRANSPARENT)
        )
        setContentView(R.layout.activity_location)
        setupInsets(findViewById<View>(R.id.scrollView))

        findViewById<Button>(R.id.btnAllowLocation).setOnClickListener {
            askLocation()
        }
        findViewById<Button>(R.id.btnNotNow).setOnClickListener {
            denyLocation()
        }
    }

    // Permiso simulado: un diálogo propio, no el de Android
    private fun askLocation() {
        showDialog(
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.location_dialog_title)
                .setMessage(R.string.location_dialog_message)
                .setPositiveButton(R.string.location_dialog_yes) { _, _ ->
                    locationEnabled = true
                    goTo("home")
                }
                .setNegativeButton(R.string.location_dialog_no) { _, _ ->
                    // En la búsqueda ya está la opción por distrito: no hay que moverse
                    if (currentScreen == "location") denyLocation()
                }
        )
    }

    private fun denyLocation() {
        locationEnabled = false
        searchFromHome = false
        goTo("search")
    }

    // ---------- Buscar por distrito ----------

    private fun showSearch() {
        enableEdgeToEdge(
            SystemBarStyle.light(Color.TRANSPARENT, Color.BLACK),
            SystemBarStyle.light(Color.TRANSPARENT, Color.BLACK)
        )
        setContentView(R.layout.activity_search)
        setupInsets(findViewById<View>(R.id.topBar))

        val etDistrict = findViewById<EditText>(R.id.etDistrict)
        val btnEnableLocation = findViewById<Button>(R.id.btnEnableLocation)

        // Con la ubicación activada no hacen falta ni el aviso ni el botón
        if (locationEnabled) {
            findViewById<LinearLayout>(R.id.layoutInfo).visibility = View.GONE
            btnEnableLocation.visibility = View.GONE
        }

        // Al cambiar el texto se marca el distrito que coincida
        etDistrict.addTextChangedListener { text ->
            markDistrict(text.toString().trim())
        }
        etDistrict.setText(district)

        findViewById<TextView>(R.id.tvDistrict1).setOnClickListener {
            etDistrict.setText(districts[0])
        }
        findViewById<TextView>(R.id.tvDistrict2).setOnClickListener {
            etDistrict.setText(districts[1])
        }
        findViewById<TextView>(R.id.tvDistrict3).setOnClickListener {
            etDistrict.setText(districts[2])
        }
        findViewById<ImageButton>(R.id.ibBack).setOnClickListener {
            goBack()
        }
        findViewById<Button>(R.id.btnSearchFields).setOnClickListener {
            searchFields()
        }
        btnEnableLocation.setOnClickListener {
            askLocation()
        }
    }

    private fun markDistrict(text: String) {
        val views = listOf(
            findViewById<TextView>(R.id.tvDistrict1),
            findViewById<TextView>(R.id.tvDistrict2),
            findViewById<TextView>(R.id.tvDistrict3)
        )
        for (i in views.indices) {
            if (districts[i].equals(text, ignoreCase = true)) {
                views[i].text = getString(R.string.district_selected, districts[i])
                views[i].setBackgroundResource(R.drawable.bg_card_selected)
                views[i].setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_check, 0, 0, 0)
            } else {
                views[i].text = districts[i]
                views[i].setBackgroundResource(R.drawable.bg_card)
                views[i].setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_location, 0, 0, 0)
            }
        }
    }

    private fun searchFields() {
        val etDistrict = findViewById<EditText>(R.id.etDistrict)
        val text = etDistrict.text.toString().trim()

        if (text.isEmpty()) {
            etDistrict.error = "Escribe un distrito o dirección"
            etDistrict.requestFocus()
        } else {
            district = text
            goTo("home")
        }
    }

    // ---------- Inicio con mapa ----------

    private fun showHome() {
        enableEdgeToEdge(
            SystemBarStyle.light(Color.TRANSPARENT, Color.BLACK),
            SystemBarStyle.light(Color.TRANSPARENT, Color.BLACK)
        )
        setContentView(R.layout.activity_home)
        setupInsets(findViewById<View>(R.id.layoutMap))
        setupBottomNav("home")

        // Sin ubicación no hay punto azul, y el buscador muestra el distrito
        val tvSearch = findViewById<TextView>(R.id.tvSearch)
        if (!locationEnabled) {
            findViewById<ImageView>(R.id.imgMyLocation).visibility = View.GONE
            tvSearch.text = district
        }
        tvSearch.setOnClickListener {
            searchFromHome = true
            goTo("search")
        }

        findViewById<TextView>(R.id.tvFilterAll).setOnClickListener { selectFilter("all") }
        findViewById<TextView>(R.id.tvFilterFootball7).setOnClickListener { selectFilter("football7") }
        findViewById<TextView>(R.id.tvFilterToday).setOnClickListener { selectFilter("today") }

        findViewById<TextView>(R.id.tvMarker1).setOnClickListener { selectField(0) }
        findViewById<TextView>(R.id.tvMarker2).setOnClickListener { selectField(1) }
        findViewById<TextView>(R.id.tvMarker3).setOnClickListener { selectField(2) }
        findViewById<TextView>(R.id.tvMarker4).setOnClickListener { selectField(3) }

        // Pantallas que todavía no existen
        findViewById<ImageButton>(R.id.ibFilters).setOnClickListener {
            showMessage("Los filtros aún no están disponibles")
        }
        findViewById<TextView>(R.id.tvList).setOnClickListener {
            showMessage("La vista de lista aún no está disponible")
        }
        findViewById<Button>(R.id.btnSeeSlots).setOnClickListener {
            openDetail()
        }

        // Pinta el mapa con el filtro que estaba marcado
        selectFilter(filter)
    }

    private fun selectFilter(newFilter: String) {
        filter = newFilter
        // Si ninguna cancha cumple (todo reservado), se vuelve a "Todas"
        if (fields.indices.none { matchesFilter(it) }) {
            filter = "all"
            showMessage("No quedan canchas libres con ese filtro")
        }
        // Si la cancha elegida queda fuera del filtro, se elige la primera que cumpla
        if (!matchesFilter(selectedField)) {
            selectedField = fields.indices.first { matchesFilter(it) }
        }
        showFields()
    }

    private fun selectField(position: Int) {
        selectedField = position
        showFields()
    }

    private fun matchesFilter(position: Int): Boolean {
        return when (filter) {
            "football7" -> fields[position].type == "Fútbol 7"
            "today" -> slotStatus(position, 0, 8) == "free"
            else -> true
        }
    }

    // Pinta los filtros, los precios del mapa y el panel de la cancha elegida
    private fun showFields() {
        paintFilter(findViewById(R.id.tvFilterAll), filter == "all")
        paintFilter(findViewById(R.id.tvFilterFootball7), filter == "football7")
        paintFilter(findViewById(R.id.tvFilterToday), filter == "today")

        val markers = listOf(
            findViewById<TextView>(R.id.tvMarker1),
            findViewById<TextView>(R.id.tvMarker2),
            findViewById<TextView>(R.id.tvMarker3),
            findViewById<TextView>(R.id.tvMarker4)
        )
        for (i in markers.indices) {
            paintMarker(markers[i], i)
        }

        // Cancha elegida
        val field = fields[selectedField]
        val tvNearest = findViewById<TextView>(R.id.tvNearest)
        val tvFieldAddress = findViewById<TextView>(R.id.tvFieldAddress)

        findViewById<TextView>(R.id.tvFieldName).text = field.name
        findViewById<TextView>(R.id.tvFieldType).text = field.type
        findViewById<TextView>(R.id.tvFieldSurface).text = field.surface
        findViewById<TextView>(R.id.tvFieldSlot).text = nextSlotText(selectedField)
        findViewById<TextView>(R.id.tvFieldPrice).text = getString(R.string.home_price_hour, field.price)

        // Sin ubicación no se puede saber la distancia
        if (locationEnabled) {
            tvFieldAddress.text = getString(R.string.home_address, field.address, field.distance)
        } else {
            tvFieldAddress.text = field.address
        }
        if (locationEnabled && selectedField == 0) {
            tvNearest.visibility = View.VISIBLE
        } else {
            tvNearest.visibility = View.GONE
        }

        // Otra cancha que también cumpla el filtro (puede no haber ninguna)
        val layoutOther = findViewById<LinearLayout>(R.id.layoutOther)
        val otherPosition = fields.indices.firstOrNull { it != selectedField && matchesFilter(it) }
        if (otherPosition == null) {
            layoutOther.visibility = View.GONE
        } else {
            layoutOther.visibility = View.VISIBLE
            showOtherField(otherPosition)
        }
    }

    private fun showOtherField(position: Int) {
        val other = fields[position]
        val tvOtherDetail = findViewById<TextView>(R.id.tvOtherDetail)
        val hour = firstFreeHour(position, 0)

        findViewById<TextView>(R.id.tvOtherName).text = other.name
        findViewById<TextView>(R.id.tvOtherPrice).text = getString(R.string.home_price, other.price)
        if (hour == 0) {
            tvOtherDetail.setText(R.string.home_no_slots)
        } else if (locationEnabled) {
            tvOtherDetail.text = getString(R.string.home_other_detail, other.distance, hourText(hour))
        } else {
            tvOtherDetail.text = getString(R.string.home_other_slot, hourText(hour))
        }
        findViewById<LinearLayout>(R.id.layoutOther).setOnClickListener {
            selectField(position)
        }
    }

    // Próximo horario libre de hoy, sin contar los ya reservados
    private fun nextSlotText(position: Int): String {
        val hour = firstFreeHour(position, 0)
        return if (hour == 0) getString(R.string.home_no_slots) else getString(R.string.home_slot, hourText(hour))
    }

    private fun paintFilter(textView: TextView, selected: Boolean) {
        val color = if (selected) getColor(R.color.white) else getColor(R.color.text_primary)
        textView.setTextColor(color)
        textView.compoundDrawableTintList = ColorStateList.valueOf(color)
        textView.isSelected = selected
        if (selected) {
            textView.setBackgroundResource(R.drawable.bg_chip_selected)
        } else {
            textView.setBackgroundResource(R.drawable.bg_chip)
        }
    }

    private fun paintMarker(textView: TextView, position: Int) {
        textView.text = getString(R.string.home_price, fields[position].price)
        textView.contentDescription = fields[position].name + ", " + textView.text

        if (matchesFilter(position)) {
            textView.visibility = View.VISIBLE
        } else {
            textView.visibility = View.GONE
        }

        if (position == selectedField) {
            textView.setBackgroundResource(R.drawable.bg_marker_selected)
            textView.setTextColor(getColor(R.color.white))
            textView.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_location_small, 0, 0, 0)
        } else {
            textView.setBackgroundResource(R.drawable.bg_marker)
            textView.setTextColor(getColor(R.color.text_primary))
            textView.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, 0, 0)
        }
    }

    // ---------- Detalle de la cancha ----------

    // Abre la cancha elegida en el mapa con su primer horario libre marcado
    private fun openDetail() {
        selectedDate = 0
        selectedHour = firstFreeHour(selectedField, selectedDate)
        goTo("detail")
    }

    // "8:00 p. m." -> 8
    private fun nextHour(field: Field): Int {
        return field.nextSlot.substringBefore(":").toInt()
    }

    // Primer horario libre de una cancha en un día (0 = ninguno)
    private fun firstFreeHour(field: Int, date: Int): Int {
        return hours.firstOrNull { slotStatus(field, date, it) == "free" } ?: 0
    }

    // Reserva activa en ese horario, de cualquier jugador (null = no hay)
    private fun findBooking(field: Int, date: Int, hour: Int): Booking? {
        return bookings.find {
            it.field == field && it.date == shortDate(date) && it.hour == hour && isActive(it)
        }
    }

    private fun isActive(booking: Booking): Boolean {
        return booking.status == "pending" || booking.status == "confirmed" || booking.status == "rejected"
    }

    private fun showDetail() {
        val field = fields[selectedField]
        setLightBars()
        setContentView(R.layout.activity_field_detail)
        setupTopBar(field.name)

        findViewById<TextView>(R.id.tvFieldPrice).text = getString(R.string.home_price_hour, field.price)
        findViewById<TextView>(R.id.tvFieldAddress).text = field.address
        findViewById<TextView>(R.id.tvDate).setOnClickListener {
            chooseDate()
        }
        findViewById<Button>(R.id.btnBook).setOnClickListener {
            goTo("confirm")
        }
        showSlots()
    }

    private fun chooseDate() {
        askDate(selectedDate) { date ->
            selectedDate = date
            selectedHour = firstFreeHour(selectedField, selectedDate)
            showSlots()
        }
    }

    // Abre un calendario (DatePicker) y avisa qué día se eligió, contado desde hoy
    private fun askDate(date: Int, onDateChosen: (Int) -> Unit) {
        val view = layoutInflater.inflate(R.layout.dialog_date, null)
        val datePicker = view.findViewById<DatePicker>(R.id.datePicker)
        val current = calendarOf(date)

        datePicker.minDate = calendarOf(0).timeInMillis
        datePicker.maxDate = calendarOf(maxDays).timeInMillis
        datePicker.updateDate(
            current.get(Calendar.YEAR), current.get(Calendar.MONTH), current.get(Calendar.DAY_OF_MONTH)
        )

        showDialog(
            MaterialAlertDialogBuilder(this)
                .setView(view)
                .setPositiveButton(R.string.dialog_accept) { _, _ ->
                    for (i in 0..maxDays) {
                        val day = calendarOf(i)
                        if (day.get(Calendar.MONTH) == datePicker.month &&
                            day.get(Calendar.DAY_OF_MONTH) == datePicker.dayOfMonth
                        ) {
                            onDateChosen(i)
                        }
                    }
                }
                .setNegativeButton(R.string.dialog_cancel, null)
        )
    }

    // En los datos de ejemplo, "hoy" siempre es el domingo 4 de octubre de 2026
    private fun calendarOf(date: Int): Calendar {
        val calendar = Calendar.getInstance()
        calendar.set(2026, Calendar.OCTOBER, 4, 12, 0, 0)
        calendar.add(Calendar.DAY_OF_MONTH, date)
        return calendar
    }

    // 0 -> "dom 4 oct"
    private fun shortDate(date: Int): String {
        val days = listOf("dom", "lun", "mar", "mié", "jue", "vie", "sáb")
        val months = listOf("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic")
        val calendar = calendarOf(date)
        val day = days[calendar.get(Calendar.DAY_OF_WEEK) - 1]
        return day + " " + calendar.get(Calendar.DAY_OF_MONTH) + " " + months[calendar.get(Calendar.MONTH)]
    }

    // 0 -> "Hoy, dom 4 oct"
    private fun longDate(date: Int): String {
        return when (date) {
            0 -> "Hoy, " + shortDate(date)
            1 -> "Mañana, " + shortDate(date)
            else -> shortDate(date)
        }
    }

    // Ejemplo de choque: las 9:00 p. m. de hoy en la primera cancha
    // se las lleva otro jugador justo al confirmar
    private fun isTakenByOther(hour: Int): Boolean {
        return selectedField == 0 && selectedDate == 0 && hour == 9
    }

    // Estado de un horario: "busy", "closed" o "free"
    private fun slotStatus(field: Int, date: Int, hour: Int): String {
        val next = nextHour(fields[field])
        return when {
            hour < next -> "busy"
            slotLost && field == 0 && date == 0 && hour == 9 -> "busy"
            findBooking(field, date, hour) != null -> "busy"
            field == 0 && isBlocked(date, hour) -> "closed"
            field != 0 && hour == 10 && next != 10 -> "closed"
            else -> "free"
        }
    }

    // Cancha Los Olivos: las 10:00 p. m. empiezan bloqueadas y el resto no.
    // changedSlots guarda los horarios que el dueño cambió.
    private fun isBlocked(date: Int, hour: Int): Boolean {
        val changed = changedSlots.contains(shortDate(date) + "-" + hour)
        return if (hour == 10) !changed else changed
    }

    private fun toggleBlocked(date: Int, hour: Int) {
        val slot = shortDate(date) + "-" + hour
        if (!changedSlots.remove(slot)) changedSlots.add(slot)
    }

    // Dibuja la fecha, los horarios y el texto del botón
    private fun showSlots() {
        findViewById<TextView>(R.id.tvDate).text = longDate(selectedDate)
        val btnBook = findViewById<Button>(R.id.btnBook)
        if (selectedHour == 0) {
            btnBook.setText(R.string.slots_none)
            btnBook.isEnabled = false
            btnBook.alpha = 0.5f
        } else {
            btnBook.text = getString(R.string.detail_book, hourText(selectedHour))
            btnBook.isEnabled = true
            btnBook.alpha = 1f
        }

        val layoutSlots = findViewById<LinearLayout>(R.id.layoutSlots)
        layoutSlots.removeAllViews()

        for (hour in hours) {
            val item = layoutInflater.inflate(R.layout.item_slot, layoutSlots, false)
            val tvSlotTime = item.findViewById<TextView>(R.id.tvSlotTime)
            val tvSlotStatus = item.findViewById<TextView>(R.id.tvSlotStatus)
            tvSlotTime.text = hourText(hour)

            when (slotStatus(selectedField, selectedDate, hour)) {
                "busy" -> paintTag(tvSlotStatus, R.string.slot_busy, R.drawable.ic_block, R.drawable.bg_tag, R.color.text_secondary)
                "closed" -> paintTag(tvSlotStatus, R.string.slot_closed, R.drawable.ic_lock_small, R.drawable.bg_tag, R.color.text_secondary)
                else -> {
                    paintTag(tvSlotStatus, R.string.slot_free, R.drawable.ic_check_small, R.drawable.bg_tag_success, R.color.green_deep)
                    item.setOnClickListener {
                        selectedHour = hour
                        showSlots()
                    }
                }
            }
            if (hour == selectedHour) {
                item.setBackgroundResource(R.drawable.bg_slot_selected)
                tvSlotTime.text = getString(R.string.slot_chosen, hourText(hour))
                tvSlotTime.setTypeface(null, Typeface.BOLD)
            }
            layoutSlots.addView(item)
        }
    }

    private fun hourText(hour: Int): String {
        return getString(R.string.slot_time, hour)
    }

    // ---------- Confirmar reserva ----------

    private fun showConfirm() {
        val field = fields[selectedField]
        setLightBars()
        setContentView(R.layout.activity_confirm)
        setupTopBar(getString(R.string.confirm_title))

        findViewById<TextView>(R.id.tvRowField).text = field.name
        findViewById<TextView>(R.id.tvRowDate).text = shortDate(selectedDate)
        findViewById<TextView>(R.id.tvRowHour).text =
            getString(R.string.confirm_hours, selectedHour, selectedHour + 1)
        findViewById<TextView>(R.id.tvRowTotal).text = getString(R.string.home_price, field.price)
        findViewById<TextView>(R.id.tvRowAdvance).text = getString(R.string.home_price, advance)
        findViewById<TextView>(R.id.tvStep2).text =
            getString(R.string.confirm_step2, advance, field.name)

        findViewById<Button>(R.id.btnConfirm).setOnClickListener {
            confirmBooking()
        }
    }

    private fun confirmBooking() {
        if (isTakenByOther(selectedHour)) {
            slotLost = true
            goTo("taken")
        } else {
            hasReceipt = false
            selectedBooking = -1
            goTo("upload")
        }
    }

    // ---------- Horario ocupado ----------

    private fun showTaken() {
        val field = fields[selectedField]
        // El horario perdido ya no se puede elegir: queda marcado el próximo libre
        selectedHour = firstFreeHour(selectedField, selectedDate)

        setLightBars()
        setContentView(R.layout.activity_slot_taken)
        setupInsets(findViewById<View>(R.id.scrollView))

        findViewById<TextView>(R.id.tvStatusText).text =
            getString(R.string.taken_text, hourText(9), field.name)
        findViewById<Button>(R.id.btnWait).setOnClickListener {
            bookings.add(0, Booking(selectedField, shortDate(selectedDate), 9, "waiting", session.email))
            showMessage("Te uniste a la lista de espera")
            bookingsTab = "next"
            goTo("bookings")
        }
        findViewById<Button>(R.id.btnOthers).setOnClickListener {
            goTo("detail")
        }
    }

    // ---------- Subir comprobante ----------

    private fun showUpload() {
        val field = fields[selectedField]
        setLightBars()
        setContentView(R.layout.activity_upload)
        setupTopBar(getString(R.string.upload_title))
        showReceipt()

        findViewById<TextView>(R.id.tvSummary).text =
            getString(R.string.upload_summary, advance, field.name, shortDate(selectedDate), hourText(selectedHour))
        findViewById<TextView>(R.id.tvPrivacy).text = getString(R.string.upload_privacy, field.name)

        // Cámara y galería simuladas: las dos ponen la misma captura de ejemplo
        findViewById<Button>(R.id.btnCamera).setOnClickListener {
            hasReceipt = true
            showReceipt()
        }
        findViewById<Button>(R.id.btnGallery).setOnClickListener {
            hasReceipt = true
            showReceipt()
        }
        findViewById<Button>(R.id.btnSend).setOnClickListener {
            sendReceipt()
        }
    }

    private fun showReceipt() {
        if (hasReceipt) {
            findViewById<ImageView>(R.id.imgReceipt).setImageResource(R.drawable.img_receipt)
            findViewById<TextView>(R.id.tvReceipt).setText(R.string.upload_ready)
        }
    }

    private fun sendReceipt() {
        if (hasReceipt) {
            if (selectedBooking == -1) {
                // Reserva nueva: va primera en la lista
                bookings.add(0, Booking(selectedField, shortDate(selectedDate), selectedHour, "pending", session.email))
                selectedBooking = 0
            } else {
                bookings[selectedBooking].status = "pending"
            }
            goTo("status")
        } else {
            showMessage("Primero agrega la captura de tu pago")
        }
    }

    // ---------- Estado de la reserva ----------

    private fun showStatus() {
        setLightBars()
        setContentView(R.layout.activity_booking_status)
        setupTopBar(getString(R.string.status_title))

        val booking = bookings[selectedBooking]
        findViewById<TextView>(R.id.tvRowField).text = fields[booking.field].name
        findViewById<TextView>(R.id.tvRowDateHour).text =
            getString(R.string.status_date_hour, booking.date, hourText(booking.hour))
        findViewById<TextView>(R.id.tvRowAdvance).text = getString(R.string.home_price, advance)

        when (booking.status) {
            "confirmed" -> showConfirmed()
            "rejected" -> showRejected()
            else -> showPending()
        }
    }

    private fun showPending() {
        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        paintStatus(R.drawable.ic_status_pending, R.drawable.bg_status_pending, R.string.pending_title, R.string.pending_text)
        paintTag(tvStatus, R.string.pending_tag, R.drawable.ic_clock, R.drawable.bg_tag_nearest, R.color.warning_text)

        // Atajo para la demostración: tocar el reloj responde como el dueño.
        // Lo normal es entrar con su cuenta y usar "Validar comprobante"
        findViewById<ImageView>(R.id.imgStatus).setOnClickListener {
            askOwner()
        }
        findViewById<Button>(R.id.btnSecondary).visibility = View.GONE
        val btnPrimary = findViewById<Button>(R.id.btnPrimary)
        btnPrimary.setText(R.string.pending_button)
        btnPrimary.setOnClickListener {
            bookingsTab = "next"
            goTo("bookings")
        }
    }

    private fun askOwner() {
        showDialog(
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.owner_dialog_title)
                .setMessage(R.string.owner_dialog_message)
                .setPositiveButton(R.string.owner_dialog_yes) { _, _ ->
                    bookings[selectedBooking].status = "confirmed"
                    showScreen()
                }
                .setNegativeButton(R.string.owner_dialog_no) { _, _ ->
                    bookings[selectedBooking].status = "rejected"
                    showScreen()
                }
        )
    }

    private fun showConfirmed() {
        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        paintStatus(R.drawable.ic_status_confirmed, R.drawable.bg_status_confirmed, R.string.confirmed_title, R.string.confirmed_text)
        paintTag(tvStatus, R.string.confirmed_tag, R.drawable.ic_check_small, R.drawable.bg_tag_success, R.color.green_deep)

        val btnPrimary = findViewById<Button>(R.id.btnPrimary)
        val btnSecondary = findViewById<Button>(R.id.btnSecondary)
        btnPrimary.setText(R.string.confirmed_publish)
        btnSecondary.setText(R.string.confirmed_split)
        btnPrimary.setOnClickListener {
            openPublish(false)
        }
        btnSecondary.setOnClickListener {
            goTo("split")
        }
    }

    private fun showRejected() {
        val tvStatus = findViewById<TextView>(R.id.tvStatus)
        paintStatus(R.drawable.ic_status_rejected, R.drawable.bg_status_rejected, R.string.rejected_title, R.string.rejected_text)
        paintTag(tvStatus, R.string.rejected_tag, R.drawable.ic_close_small, R.drawable.bg_tag_error, R.color.error_text)

        // En lugar del resumen se muestra el motivo del rechazo
        findViewById<LinearLayout>(R.id.cardSummary).visibility = View.GONE
        findViewById<LinearLayout>(R.id.layoutReason).visibility = View.VISIBLE
        findViewById<TextView>(R.id.tvReason).text = getString(R.string.rejected_reason, bookings[selectedBooking].reason)

        val btnPrimary = findViewById<Button>(R.id.btnPrimary)
        val btnSecondary = findViewById<Button>(R.id.btnSecondary)
        btnPrimary.setText(R.string.rejected_upload)
        btnPrimary.setOnClickListener {
            hasReceipt = false
            goTo("upload")
        }
        btnSecondary.setText(R.string.rejected_cancel)
        btnSecondary.setBackgroundResource(R.drawable.bg_button_outline_red)
        btnSecondary.setTextColor(getColor(R.color.error_text))
        btnSecondary.setOnClickListener {
            askCancel(selectedBooking)
        }
    }

    private fun askCancel(position: Int) {
        showDialog(
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.cancel_dialog_title)
                .setMessage(R.string.cancel_dialog_message)
                .setPositiveButton(R.string.cancel_dialog_yes) { _, _ ->
                    val booking = bookings[position]
                    booking.status = "cancelled"
                    // Si el partido estaba publicado en "Nos falta uno", también se quita
                    removeMyMatch(booking)
                    showMessage("Reserva cancelada")
                    goTo("bookings")
                }
                .setNegativeButton(R.string.cancel_dialog_no, null)
        )
    }

    // Círculo grande, título y texto del estado
    private fun paintStatus(icon: Int, background: Int, title: Int, text: Int) {
        val imgStatus = findViewById<ImageView>(R.id.imgStatus)
        imgStatus.setImageResource(icon)
        imgStatus.setBackgroundResource(background)
        findViewById<TextView>(R.id.tvStatusTitle).setText(title)
        findViewById<TextView>(R.id.tvStatusText).setText(text)
    }

    // Etiqueta redondeada con ícono: "Disponible", "Confirmada", etc.
    private fun paintTag(textView: TextView, text: Int, icon: Int, background: Int, color: Int) {
        textView.setText(text)
        textView.setBackgroundResource(background)
        textView.setTextColor(getColor(color))
        textView.setCompoundDrawablesRelativeWithIntrinsicBounds(icon, 0, 0, 0)
        textView.compoundDrawableTintList = ColorStateList.valueOf(getColor(color))
    }

    // ---------- Mis reservas ----------

    private fun showBookings() {
        setLightBars()
        setContentView(R.layout.activity_bookings)
        setupInsets(findViewById<View>(R.id.topBar))
        setupBottomNav("bookings")

        val tvTabNext = findViewById<TextView>(R.id.tvTabNext)
        val tvTabHistory = findViewById<TextView>(R.id.tvTabHistory)
        val layoutNext = findViewById<LinearLayout>(R.id.layoutNext)
        val layoutHistory = findViewById<LinearLayout>(R.id.layoutHistory)

        paintTab(tvTabNext, bookingsTab == "next")
        paintTab(tvTabHistory, bookingsTab == "history")
        tvTabNext.setOnClickListener {
            bookingsTab = "next"
            showScreen()
        }
        tvTabHistory.setOnClickListener {
            bookingsTab = "history"
            showScreen()
        }

        for (i in bookings.indices) {
            // Solo las reservas de esta cuenta
            if (bookings[i].email != session.email) continue

            if (isActive(bookings[i]) || bookings[i].status == "waiting") {
                layoutNext.addView(createBookingView(i, layoutNext))
            } else {
                layoutHistory.addView(createBookingView(i, layoutHistory))
            }
        }

        // "Próximas" muestra las dos partes; "Historial", solo lo pasado
        if (bookingsTab == "history") {
            layoutNext.visibility = View.GONE
            findViewById<TextView>(R.id.tvHistoryTitle).visibility = View.GONE
        } else if (layoutNext.childCount == 0) {
            findViewById<TextView>(R.id.tvEmpty).visibility = View.VISIBLE
        }

        // Sin conexión simulado: se activa manteniendo presionado el título
        findViewById<TextView>(R.id.tvTitle).setOnLongClickListener {
            isOffline = true
            showScreen()
            true
        }
    }

    private fun paintTab(textView: TextView, selected: Boolean) {
        textView.isSelected = selected
        if (selected) {
            textView.setBackgroundResource(R.drawable.bg_tab_selected)
            textView.setTextColor(getColor(R.color.green_primary))
            textView.setTypeface(null, Typeface.BOLD)
        }
    }

    // Crea la tarjeta de una reserva con su etiqueta, su texto y sus botones
    private fun createBookingView(position: Int, parent: LinearLayout): View {
        val booking = bookings[position]
        val item = layoutInflater.inflate(R.layout.item_booking, parent, false)
        val tvBookingStatus = item.findViewById<TextView>(R.id.tvBookingStatus)
        val tvBookingDetail = item.findViewById<TextView>(R.id.tvBookingDetail)
        val whenText = getString(R.string.booking_when, booking.date, hourText(booking.hour))

        item.findViewById<TextView>(R.id.tvBookingField).text = fields[booking.field].name

        when (booking.status) {
            "pending" -> paintTag(tvBookingStatus, R.string.pending_short, R.drawable.ic_clock, R.drawable.bg_tag_nearest, R.color.warning_text)
            "confirmed" -> paintTag(tvBookingStatus, R.string.confirmed_tag, R.drawable.ic_check_small, R.drawable.bg_tag_success, R.color.green_deep)
            "rejected" -> paintTag(tvBookingStatus, R.string.rejected_tag, R.drawable.ic_close_small, R.drawable.bg_tag_error, R.color.error_text)
            "waiting" -> paintTag(tvBookingStatus, R.string.waiting_tag, R.drawable.ic_clock, R.drawable.bg_tag_nearest, R.color.warning_text)
            "played" -> paintTag(tvBookingStatus, R.string.played_tag, R.drawable.ic_check_small, R.drawable.bg_tag_success, R.color.green_deep)
            else -> paintTag(tvBookingStatus, R.string.cancelled_tag, R.drawable.ic_close_small, R.drawable.bg_tag, R.color.text_secondary)
        }

        if (isOffline) {
            tvBookingDetail.text = getString(R.string.booking_saved, whenText)
        } else if (isActive(booking)) {
            tvBookingDetail.text = getString(R.string.booking_advance, whenText, advance)
        } else if (booking.status == "waiting") {
            tvBookingDetail.text = getString(R.string.booking_waiting, whenText)
        } else {
            tvBookingDetail.text = whenText
        }

        // Sin conexión no se puede abrir ni cancelar
        if (isOffline || !isActive(booking)) {
            item.findViewById<LinearLayout>(R.id.layoutActions).visibility = View.GONE
        }
        item.findViewById<Button>(R.id.btnDetail).setOnClickListener {
            openBooking(position)
        }
        item.findViewById<Button>(R.id.btnCancel).setOnClickListener {
            askCancel(position)
        }
        return item
    }

    // Abre el estado de una reserva y deja listos sus datos por si se sube otro comprobante
    private fun openBooking(position: Int) {
        val booking = bookings[position]
        selectedBooking = position
        selectedField = booking.field
        selectedDate = (0..maxDays).first { shortDate(it) == booking.date }
        selectedHour = booking.hour
        goTo("status")
    }

    private fun showOffline() {
        setLightBars()
        setContentView(R.layout.activity_bookings_offline)
        setupInsets(findViewById<View>(R.id.topBar))

        val layoutSaved = findViewById<LinearLayout>(R.id.layoutSaved)
        for (i in bookings.indices) {
            if (bookings[i].email == session.email && isActive(bookings[i])) {
                layoutSaved.addView(createBookingView(i, layoutSaved))
            }
        }
        findViewById<Button>(R.id.btnRetry).setOnClickListener {
            isOffline = false
            showScreen()
        }
    }

    // ---------- Nos falta uno ----------

    private fun showMatches() {
        setLightBars()
        setContentView(R.layout.activity_matches)
        setupInsets(findViewById<View>(R.id.topBar))
        setupBottomNav("matches")

        findViewById<Button>(R.id.btnPublishMine).setOnClickListener {
            publishMine()
        }

        val layoutMatches = findViewById<LinearLayout>(R.id.layoutMatches)
        for (i in matches.indices) {
            layoutMatches.addView(createMatchView(i, layoutMatches))
        }
    }

    private fun createMatchView(position: Int, parent: LinearLayout): View {
        val match = matches[position]
        val field = fields[match.field]
        val item = layoutInflater.inflate(R.layout.item_match, parent, false)
        val tvMatchStatus = item.findViewById<TextView>(R.id.tvMatchStatus)
        val tvMatchWhen = item.findViewById<TextView>(R.id.tvMatchWhen)
        val tvMatchDetail = item.findViewById<TextView>(R.id.tvMatchDetail)
        val btnJoin = item.findViewById<Button>(R.id.btnJoin)

        item.findViewById<TextView>(R.id.tvMatchField).text = field.name

        // Sin ubicación no se puede saber la distancia. "1.2" -> "1"
        if (locationEnabled) {
            tvMatchWhen.text = getString(
                R.string.match_when_distance, dayText(match.date), hourText(match.hour), field.distance.substringBefore(".")
            )
        } else {
            tvMatchWhen.text = getString(R.string.match_when, dayText(match.date), hourText(match.hour))
        }

        if (match.missing == 0) {
            tvMatchDetail.text = getString(R.string.match_full_detail, match.position, match.level)
        } else if (match.missing == 1) {
            tvMatchDetail.text = getString(R.string.match_missing_one, match.missing, match.position, match.level)
        } else {
            tvMatchDetail.text = getString(R.string.match_missing_many, match.missing, match.position, match.level)
        }

        val isMine = match.owner == session.email
        val isJoined = match.joinedBy == session.email
        if (isJoined) {
            paintTag(tvMatchStatus, R.string.joined_tag, R.drawable.ic_check_small, R.drawable.bg_tag_success, R.color.green_deep)
        } else if (isMine) {
            paintTag(tvMatchStatus, R.string.match_mine, R.drawable.ic_check_small, R.drawable.bg_tag_success, R.color.green_deep)
        } else if (match.missing == 0) {
            paintTag(tvMatchStatus, R.string.match_full, R.drawable.ic_block, R.drawable.bg_tag, R.color.text_secondary)
        } else {
            paintTag(tvMatchStatus, R.string.match_spot_one, R.drawable.ic_check_small, R.drawable.bg_tag_success, R.color.green_deep)
            if (match.missing == 1) {
                tvMatchStatus.text = getString(R.string.match_spot_one, match.missing)
            } else {
                tvMatchStatus.text = getString(R.string.match_spot_many, match.missing)
            }
        }

        if (isMine) {
            btnJoin.setText(R.string.lineup_see)
        } else if (isJoined || match.missing == 0) {
            btnJoin.visibility = View.GONE
        }
        btnJoin.setOnClickListener {
            selectedMatch = position
            if (isMine) {
                goTo("lineup")
            } else {
                match.joinedBy = session.email
                match.missing--
                goTo("joined")
            }
        }
        return item
    }

    // "dom 4 oct" -> "Hoy" si es la fecha de hoy
    private fun dayText(date: String): String {
        return if (date == shortDate(0)) "Hoy" else date
    }

    // Reutiliza el diseño del estado de la reserva
    private fun showJoined() {
        val match = matches[selectedMatch]
        val field = fields[match.field]
        setLightBars()
        setContentView(R.layout.activity_booking_status)
        setupTopBar(getString(R.string.matches_title))

        paintStatus(R.drawable.ic_status_confirmed, R.drawable.bg_status_confirmed, R.string.joined_title, R.string.joined_text)
        paintTag(findViewById(R.id.tvStatus), R.string.joined_tag, R.drawable.ic_check_small, R.drawable.bg_tag_success, R.color.green_deep)
        findViewById<TextView>(R.id.tvRowField).text = field.name
        findViewById<TextView>(R.id.tvRowDateHour).text =
            getString(R.string.status_date_hour, dayText(match.date), hourText(match.hour))
        findViewById<TextView>(R.id.tvLabelAdvance).setText(R.string.joined_share)
        findViewById<TextView>(R.id.tvRowAdvance).text =
            getString(R.string.split_share, shareText(field.price, 8))

        findViewById<Button>(R.id.btnSecondary).visibility = View.GONE
        val btnPrimary = findViewById<Button>(R.id.btnPrimary)
        btnPrimary.setText(R.string.joined_button)
        btnPrimary.setOnClickListener {
            goTo("matches")
        }
    }

    // Desde la pestaña se publica la primera reserva confirmada
    private fun publishMine() {
        val position = bookings.indexOfFirst { it.status == "confirmed" && it.email == session.email }
        if (position == -1) {
            showMessage("Primero necesitas una reserva confirmada")
        } else {
            selectedBooking = position
            openPublish(true)
        }
    }

    private fun openPublish(fromMatches: Boolean) {
        publishFromMatches = fromMatches
        missingPlayers = 1
        matchPosition = getString(R.string.position_any)
        matchLevel = getString(R.string.level_casual)
        goTo("publish")
    }

    private fun showPublish() {
        val booking = bookings[selectedBooking]
        setLightBars()
        setContentView(R.layout.activity_publish)
        setupTopBar(getString(R.string.matches_title))

        findViewById<TextView>(R.id.tvMatch).text = getString(
            R.string.publish_match, fields[booking.field].name, booking.date, hourText(booking.hour)
        )

        // Como máximo falta todo el equipo menos el organizador
        val maxMissing = if (fields[booking.field].type == "Fútbol 5") 4 else 6
        val tvMissing = findViewById<TextView>(R.id.tvMissing)
        tvMissing.text = missingPlayers.toString()
        findViewById<ImageButton>(R.id.ibMinus).setOnClickListener {
            if (missingPlayers > 1) missingPlayers--
            tvMissing.text = missingPlayers.toString()
        }
        findViewById<ImageButton>(R.id.ibPlus).setOnClickListener {
            if (missingPlayers < maxMissing) missingPlayers++
            tvMissing.text = missingPlayers.toString()
        }

        val positionViews = listOf<TextView>(
            findViewById(R.id.tvGoalkeeper),
            findViewById(R.id.tvDefender),
            findViewById(R.id.tvMidfielder),
            findViewById(R.id.tvForward),
            findViewById(R.id.tvAny)
        )
        val levelViews = listOf<TextView>(
            findViewById(R.id.tvCasual),
            findViewById(R.id.tvMedium),
            findViewById(R.id.tvCompetitive)
        )
        paintOptions(positionViews, matchPosition)
        paintOptions(levelViews, matchLevel)

        for (view in positionViews) {
            view.setOnClickListener {
                matchPosition = view.text.toString()
                paintOptions(positionViews, matchPosition)
            }
        }
        for (view in levelViews) {
            view.setOnClickListener {
                matchLevel = view.text.toString()
                paintOptions(levelViews, matchLevel)
            }
        }
        findViewById<Button>(R.id.btnPublish).setOnClickListener {
            publish()
        }
    }

    // Marca la opción elegida y desmarca las demás
    private fun paintOptions(views: List<TextView>, selected: String) {
        for (view in views) {
            if (view.text.toString() == selected) {
                view.setBackgroundResource(R.drawable.bg_option_selected)
                view.setTextColor(getColor(R.color.green_deep))
                view.setCompoundDrawablesRelativeWithIntrinsicBounds(R.drawable.ic_check_small, 0, 0, 0)
                view.compoundDrawableTintList = ColorStateList.valueOf(getColor(R.color.green_deep))
            } else {
                view.setBackgroundResource(R.drawable.bg_option)
                view.setTextColor(getColor(R.color.text_primary))
                view.setCompoundDrawablesRelativeWithIntrinsicBounds(0, 0, 0, 0)
            }
        }
    }

    private fun publish() {
        val booking = bookings[selectedBooking]
        // Si ya estaba publicado, se reemplaza
        removeMyMatch(booking)
        matches.add(
            0,
            Match(
                booking.field, booking.date, booking.hour, missingPlayers, matchPosition, matchLevel,
                owner = session.email, lineup = createLineup(fields[booking.field].type)
            )
        )
        showMessage("Partido publicado")
        goTo("matches")
    }

    private fun removeMyMatch(booking: Booking) {
        matches.removeAll {
            it.owner == booking.email && it.field == booking.field && it.date == booking.date && it.hour == booking.hour
        }
    }

    // Muestra un diálogo con los colores de la app: fondo blanco y botones verdes
    private fun showDialog(builder: MaterialAlertDialogBuilder): AlertDialog {
        val dialog = builder.setBackground(getDrawable(R.drawable.bg_dialog)).show()
        val green = getColor(R.color.green_primary)
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.setTextColor(green)
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)?.setTextColor(green)
        return dialog
    }

    // ---------- Alineación ----------

    // Arma el equipo y deja libres los puestos que faltan, empezando por la posición buscada
    private fun createLineup(type: String): MutableList<String> {
        val lineup = mutableListOf("me", "Juan", "Diego", "Ismael", "Carlos", "Mateo", "Bruno")
        if (type == "Fútbol 5") {
            lineup[3] = "none"
            lineup[4] = "none"
        }
        // Si se busca arquero, el organizador juega de delantero
        if (matchPosition == "Arquero") {
            lineup[0] = "Bruno"
            lineup[6] = "me"
        }
        val spots = lineup.indices.reversed().filter { lineup[it] != "me" && lineup[it] != "none" }
        val ordered = spots.filter { spotPositions[it] == matchPosition } +
            spots.filter { spotPositions[it] != matchPosition }
        for (spot in ordered.take(missingPlayers)) {
            lineup[spot] = ""
        }
        return lineup
    }

    private fun showLineup() {
        val match = matches[selectedMatch]
        val field = fields[match.field]
        val total = match.lineup.count { it != "none" }
        setLightBars()
        setContentView(R.layout.activity_lineup)
        setupTopBar(getString(R.string.lineup_title))

        findViewById<TextView>(R.id.tvLineupField).text = field.name
        findViewById<TextView>(R.id.tvLineupWhen).text =
            getString(R.string.lineup_when, dayText(match.date), hourText(match.hour), field.type)
        findViewById<TextView>(R.id.tvLineupCount).text =
            getString(R.string.lineup_count, total - match.missing, total)

        val pbPlayers = findViewById<ProgressBar>(R.id.pbPlayers)
        pbPlayers.max = total
        pbPlayers.progress = total - match.missing

        val spotViews = listOf<View>(
            findViewById(R.id.spot0), findViewById(R.id.spot1), findViewById(R.id.spot2),
            findViewById(R.id.spot3), findViewById(R.id.spot4), findViewById(R.id.spot5),
            findViewById(R.id.spot6)
        )
        for (i in spotViews.indices) {
            paintSpot(spotViews[i], match.lineup[i], spotPositions[i])
        }

        val tvLineupMissing = findViewById<TextView>(R.id.tvLineupMissing)
        val tvLineupPositions = findViewById<TextView>(R.id.tvLineupPositions)
        val btnFind = findViewById<Button>(R.id.btnFind)
        if (match.missing == 0) {
            paintTag(tvLineupMissing, R.string.match_full, R.drawable.ic_check_small, R.drawable.bg_tag_success, R.color.green_deep)
            tvLineupPositions.setText(R.string.lineup_complete)
            btnFind.visibility = View.GONE
        } else {
            paintTag(tvLineupMissing, R.string.lineup_missing, R.drawable.ic_players_small, R.drawable.bg_tag_nearest, R.color.warning_text)
            tvLineupMissing.text = missingText(match.missing)
            tvLineupPositions.text = missingPositionsText(match)
        }
        btnFind.setOnClickListener {
            openPlayers()
        }
    }

    private fun paintSpot(view: View, name: String, position: String) {
        val tvInitials = view.findViewById<TextView>(R.id.tvInitials)
        val tvSpotName = view.findViewById<TextView>(R.id.tvSpotName)
        view.findViewById<TextView>(R.id.tvSpotPosition).text = position

        if (name == "none") {
            view.visibility = View.GONE
        } else if (name == "me") {
            tvInitials.text = initials(firstName())
            tvSpotName.text = getString(R.string.lineup_you, firstName())
        } else if (name.isEmpty()) {
            tvSpotName.setText(R.string.lineup_free)
            tvInitials.setBackgroundResource(R.drawable.bg_spot_free)
            tvInitials.foreground = getDrawable(R.drawable.ic_add_player)
            tvInitials.elevation = 0f
            view.findViewById<View>(R.id.layoutLabel).setBackgroundResource(R.drawable.bg_spot_label_free)
            view.setOnClickListener {
                openPlayers()
            }
        } else {
            tvInitials.text = initials(name)
            tvSpotName.text = name
        }
    }

    private fun openPlayers() {
        playersTab = "requests"
        goTo("players")
    }

    // "Luis R." -> "Luis"
    private fun firstName(): String {
        return session.name.substringBefore(" ")
    }

    // "Marco T." -> "MT"; "Juan" -> "JU"
    private fun initials(name: String): String {
        val words = name.split(" ").filter { it.isNotEmpty() }
        val text = if (words.size > 1) words[0].take(1) + words[1].take(1) else name.take(2)
        return text.uppercase()
    }

    private fun missingText(missing: Int): String {
        return if (missing == 1) getString(R.string.lineup_missing_one, missing) else getString(R.string.lineup_missing, missing)
    }

    // Posiciones de los puestos libres, por ejemplo ["Medio", "Delantero"]
    private fun freePositions(match: Match): List<String> {
        return match.lineup.indices.filter { match.lineup[it].isEmpty() }.map { spotPositions[it] }
    }

    // "Faltan 1 medio y 1 delantero"
    private fun missingPositionsText(match: Match): String {
        val positions = freePositions(match)
        val parts = positions.distinct().map { position ->
            val count = positions.count { it == position }
            count.toString() + " " + position.lowercase() + (if (count > 1) "s" else "")
        }
        return (if (positions.size == 1) "Falta " else "Faltan ") + joinText(parts)
    }

    // ["a", "b", "c"] -> "a, b y c"
    private fun joinText(parts: List<String>): String {
        return if (parts.size < 2) parts.joinToString() else parts.dropLast(1).joinToString() + " y " + parts.last()
    }

    // ---------- Encontrar jugadores ----------

    private fun showFindPlayers() {
        setLightBars()
        setContentView(R.layout.activity_find_players)
        setupTopBar(getString(R.string.lineup_find))
        findViewById<TextView>(R.id.tvLevel).text = matches[selectedMatch].level

        findViewById<TextView>(R.id.tvTabRequests).setOnClickListener {
            playersTab = "requests"
            showCandidates()
        }
        findViewById<TextView>(R.id.tvTabFree).setOnClickListener {
            playersTab = "free"
            showCandidates()
        }
        showCandidates()
    }

    private fun showCandidates() {
        val match = matches[selectedMatch]
        val tvTabRequests = findViewById<TextView>(R.id.tvTabRequests)
        tvTabRequests.text = getString(R.string.players_requests, match.requests.size)
        val tvTabFree = findViewById<TextView>(R.id.tvTabFree)
        tvTabFree.setText(R.string.players_free)
        paintSegment(tvTabRequests, playersTab == "requests")
        paintSegment(tvTabFree, playersTab == "free")

        // "Medio y delantero"
        val positions = freePositions(match).distinct().map { it.lowercase() }
        findViewById<TextView>(R.id.tvMissing).text = missingText(match.missing)
        findViewById<TextView>(R.id.tvPositions).text =
            joinText(positions).replaceFirstChar { it.uppercase() }

        val candidates = if (playersTab == "requests") match.requests else match.freePlayers
        val layoutCandidates = findViewById<LinearLayout>(R.id.layoutCandidates)
        layoutCandidates.removeAllViews()
        for (candidate in candidates) {
            layoutCandidates.addView(createCandidateView(candidate, match, layoutCandidates))
        }
        findViewById<TextView>(R.id.tvEmpty).visibility =
            if (candidates.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun paintSegment(textView: TextView, selected: Boolean) {
        textView.isSelected = selected
        if (selected) {
            textView.setBackgroundResource(R.drawable.bg_segment_selected)
            textView.setTextColor(getColor(R.color.green_deep))
        } else {
            textView.background = null
            textView.setTextColor(getColor(R.color.text_secondary))
        }
    }

    private fun createCandidateView(candidate: Candidate, match: Match, parent: LinearLayout): View {
        val item = layoutInflater.inflate(R.layout.item_candidate, parent, false)
        val tvCandidateDetail = item.findViewById<TextView>(R.id.tvCandidateDetail)
        val tvCandidateStatus = item.findViewById<TextView>(R.id.tvCandidateStatus)
        val btnAccept = item.findViewById<Button>(R.id.btnAccept)
        val btnReject = item.findViewById<Button>(R.id.btnReject)
        val fits = freePositions(match).contains(candidate.position)

        item.findViewById<TextView>(R.id.tvInitials).text = initials(candidate.name)
        item.findViewById<TextView>(R.id.tvCandidateName).text = candidate.name
        if (locationEnabled) {
            tvCandidateDetail.text = getString(R.string.player_distance, candidate.position, candidate.distance)
        } else {
            tvCandidateDetail.text = candidate.position
        }

        if (fits) {
            paintTag(tvCandidateStatus, R.string.player_fits, R.drawable.ic_check_small, R.drawable.bg_tag_success, R.color.green_deep)
        } else {
            paintTag(tvCandidateStatus, R.string.player_covered, 0, R.drawable.bg_tag, R.color.text_secondary)
        }

        if (playersTab == "requests") {
            btnAccept.setText(if (fits) R.string.player_accept else R.string.player_accept_anyway)
            btnAccept.setOnClickListener {
                acceptCandidate(candidate, match)
            }
            btnReject.setOnClickListener {
                match.requests.remove(candidate)
                showCandidates()
            }
        } else {
            btnReject.visibility = View.GONE
            btnAccept.setText(if (candidate.invited) R.string.player_invited else R.string.player_invite)
            btnAccept.isEnabled = !candidate.invited
            btnAccept.alpha = if (candidate.invited) 0.5f else 1f
            btnAccept.setOnClickListener {
                candidate.invited = true
                showCandidates()
            }
        }
        return item
    }

    // Ocupa el puesto de su posición; si ya está cubierto, el primero que quede libre
    private fun acceptCandidate(candidate: Candidate, match: Match) {
        val freeSpots = match.lineup.indices.filter { match.lineup[it].isEmpty() }
        val spot = freeSpots.firstOrNull { spotPositions[it] == candidate.position } ?: freeSpots.first()
        match.lineup[spot] = candidate.name
        match.missing--
        match.requests.remove(candidate)
        showMessage(candidate.name + " se unió a tu equipo")
        if (match.missing == 0) goTo("lineup") else showCandidates()
    }

    // ---------- Perfil ----------

    private fun showProfile() {
        setLightBars()
        setContentView(R.layout.activity_profile)
        setupInsets(findViewById<View>(R.id.topBar))

        // Cada tipo de cuenta tiene su barra de abajo
        if (session.isOwner) {
            findViewById<View>(R.id.playerNav).visibility = View.GONE
            setupOwnerNav("profile")
        } else {
            findViewById<View>(R.id.ownerNav).visibility = View.GONE
            setupBottomNav("profile")
        }

        findViewById<TextView>(R.id.tvRowName).text = session.name
        findViewById<TextView>(R.id.tvRowEmail).text = session.email
        findViewById<TextView>(R.id.tvRowPhone).text = session.phone
        showNotifications()

        findViewById<Button>(R.id.btnEdit).setOnClickListener {
            editProfile()
        }
        findViewById<Button>(R.id.btnLogout).setOnClickListener {
            askLogout()
        }
        findViewById<Button>(R.id.btnDelete).setOnClickListener {
            askDeleteAccount()
        }
    }

    // Al tocar una notificación cambia entre "Activada" y "Desactivada"
    private fun showNotifications() {
        val names = listOf(
            R.string.notification_booking, R.string.notification_reminder,
            R.string.notification_waiting, R.string.notification_matches
        )
        val layoutNotifications = findViewById<LinearLayout>(R.id.layoutNotifications)
        layoutNotifications.removeAllViews()

        for (i in names.indices) {
            val item = layoutInflater.inflate(R.layout.item_player, layoutNotifications, false)
            val tvStatus = item.findViewById<TextView>(R.id.tvPlayerStatus)
            item.findViewById<TextView>(R.id.tvPlayerName).setText(names[i])
            if (notifications[i]) {
                paintTag(tvStatus, R.string.notification_on, R.drawable.ic_check_small, R.drawable.bg_tag_success, R.color.green_deep)
            } else {
                paintTag(tvStatus, R.string.notification_off, R.drawable.ic_block, R.drawable.bg_tag, R.color.text_secondary)
            }
            item.setOnClickListener {
                notifications[i] = !notifications[i]
                showNotifications()
            }
            layoutNotifications.addView(item)
        }
    }

    private fun editProfile() {
        val view = layoutInflater.inflate(R.layout.dialog_edit_profile, null)
        val tfName = view.findViewById<TextInputEditText>(R.id.tfName)
        val tfPhone = view.findViewById<TextInputEditText>(R.id.tfPhone)
        tfName.setText(session.name)
        tfPhone.setText(session.phone)

        val dialog = showDialog(
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.profile_edit)
                .setView(view)
                .setPositiveButton(R.string.profile_save, null)
                .setNegativeButton(R.string.dialog_cancel, null)
        )

        // Se conecta después de show() para que el diálogo no se cierre si hay errores
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val name = tfName.text.toString().trim()
            val phone = tfPhone.text.toString().trim()
            val nameError = if (name.isEmpty()) getString(R.string.error_name) else null
            val phoneError = phoneError(phone)
            showError(view.findViewById<TextInputLayout>(R.id.tilName), nameError)
            showError(view.findViewById<TextInputLayout>(R.id.tilPhone), phoneError)

            if (nameError == null && phoneError == null) {
                session.name = name
                session.phone = phone
                dialog.dismiss()
                showScreen()
            }
        }
    }

    private fun askLogout() {
        val view = layoutInflater.inflate(R.layout.dialog_logout, null)
        val dialog = showDialog(
            MaterialAlertDialogBuilder(this)
                .setView(view)
        )
        view.findViewById<Button>(R.id.btnCancel).setOnClickListener {
            dialog.dismiss()
        }
        view.findViewById<Button>(R.id.btnLogout).setOnClickListener {
            dialog.dismiss()
            goTo("login")
        }
    }

    private fun askDeleteAccount() {
        val view = layoutInflater.inflate(R.layout.dialog_password, null)
        val tfPassword = view.findViewById<TextInputEditText>(R.id.tfPassword)
        val dialog = showDialog(
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.delete_title)
                .setView(view)
                .setPositiveButton(R.string.profile_delete, null)
                .setNegativeButton(R.string.dialog_cancel, null)
        )

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            if (tfPassword.text.toString() == session.password) {
                dialog.dismiss()
                deleteAccount()
            } else {
                showError(view.findViewById<TextInputLayout>(R.id.tilPassword), getString(R.string.error_password_wrong))
            }
        }
    }

    private fun deleteAccount() {
        accounts.remove(session)
        bookings.removeAll { it.email == session.email }
        matches.removeAll { it.owner == session.email }
        selectedBooking = -1
        selectedMatch = 0
        showMessage("Cuenta eliminada")
        goTo("login")
    }

    // ---------- Agenda del dueño ----------

    private fun showSchedule() {
        setLightBars()
        setContentView(R.layout.activity_schedule)
        setupInsets(findViewById<View>(R.id.topBar))
        setupOwnerNav("schedule")

        val tvTabDay = findViewById<TextView>(R.id.tvTabDay)
        val tvTabWeek = findViewById<TextView>(R.id.tvTabWeek)
        paintTab(tvTabDay, scheduleTab == "day")
        paintTab(tvTabWeek, scheduleTab == "week")
        tvTabDay.setOnClickListener {
            scheduleTab = "day"
            showScreen()
        }
        tvTabWeek.setOnClickListener {
            scheduleTab = "week"
            showScreen()
        }

        val tvScheduleDate = findViewById<TextView>(R.id.tvScheduleDate)
        tvScheduleDate.text = shortDate(scheduleDate)
        tvScheduleDate.setOnClickListener {
            askDate(scheduleDate) { date ->
                scheduleDate = date
                showScreen()
            }
        }
        findViewById<Button>(R.id.btnBlock).setOnClickListener {
            askBlock()
        }

        if (scheduleTab == "week") {
            tvScheduleDate.visibility = View.GONE
            findViewById<LinearLayout>(R.id.layoutAlert).visibility = View.GONE
            findViewById<Button>(R.id.btnBlock).visibility = View.GONE
            showWeek()
        } else {
            showDay()
        }
    }

    private fun showDay() {
        // Aviso con los comprobantes pendientes de ese día
        val pending = hours.filter { findBooking(0, scheduleDate, it)?.status == "pending" }
        val tvAlert = findViewById<TextView>(R.id.tvAlert)
        if (pending.isEmpty()) {
            findViewById<LinearLayout>(R.id.layoutAlert).visibility = View.GONE
        } else if (pending.size == 1) {
            tvAlert.text = getString(R.string.schedule_alert_one, hourText(pending[0]).replace(" ", "\u00A0"))
        } else {
            tvAlert.text = getString(R.string.schedule_alert_many, pending.size)
        }

        val layoutSchedule = findViewById<LinearLayout>(R.id.layoutSchedule)
        for (hour in hours) {
            layoutSchedule.addView(createScheduleView(hour, layoutSchedule))
        }
    }

    private fun createScheduleView(hour: Int, parent: LinearLayout): View {
        val item = layoutInflater.inflate(R.layout.item_player, parent, false)
        val tvNote = item.findViewById<TextView>(R.id.tvPlayerNote)
        val tvStatus = item.findViewById<TextView>(R.id.tvPlayerStatus)
        val booking = findBooking(0, scheduleDate, hour)

        item.findViewById<TextView>(R.id.tvPlayerName).text = hourText(hour)
        tvNote.visibility = View.VISIBLE

        if (booking != null) {
            val name = playerOf(booking).name
            when (booking.status) {
                "pending" -> {
                    tvNote.text = getString(R.string.schedule_to_validate, name)
                    paintTag(tvStatus, R.string.pending_short, R.drawable.ic_clock, R.drawable.bg_tag_nearest, R.color.warning_text)
                    item.setBackgroundResource(R.drawable.bg_slot_selected)
                    item.setOnClickListener {
                        openValidate(booking)
                    }
                }
                "rejected" -> {
                    tvNote.text = getString(R.string.schedule_rejected, name)
                    paintTag(tvStatus, R.string.rejected_tag, R.drawable.ic_close_small, R.drawable.bg_tag_error, R.color.error_text)
                }
                else -> {
                    tvNote.text = name
                    paintTag(tvStatus, R.string.confirmed_tag, R.drawable.ic_check_small, R.drawable.bg_tag_success, R.color.green_deep)
                }
            }
        } else {
            when (slotStatus(0, scheduleDate, hour)) {
                "free" -> {
                    tvNote.setText(R.string.schedule_free)
                    paintTag(tvStatus, R.string.slot_free, R.drawable.ic_check_small, R.drawable.bg_tag_success, R.color.green_deep)
                }
                "closed" -> {
                    tvNote.setText(R.string.schedule_blocked)
                    paintTag(tvStatus, R.string.slot_closed, R.drawable.ic_lock_small, R.drawable.bg_tag, R.color.text_secondary)
                    item.setOnClickListener {
                        askUnblock(hour)
                    }
                }
                else -> {
                    // Reservas de ejemplo de otros jugadores
                    tvNote.text = when (hour) {
                        6 -> "Carlos R."
                        7 -> "Marco T."
                        else -> "Andrés G."
                    }
                    paintTag(tvStatus, R.string.confirmed_tag, R.drawable.ic_check_small, R.drawable.bg_tag_success, R.color.green_deep)
                }
            }
        }
        return item
    }

    // Resumen de los próximos 7 días; al tocar uno se abre ese día
    private fun showWeek() {
        val layoutSchedule = findViewById<LinearLayout>(R.id.layoutSchedule)
        for (date in 0..6) {
            val item = layoutInflater.inflate(R.layout.item_player, layoutSchedule, false)
            val tvNote = item.findViewById<TextView>(R.id.tvPlayerNote)
            val pending = hours.count { findBooking(0, date, it)?.status == "pending" }
            val rejected = hours.count { findBooking(0, date, it)?.status == "rejected" }
            val busy = hours.count { slotStatus(0, date, it) == "busy" }
            val free = hours.count { slotStatus(0, date, it) == "free" }

            item.findViewById<TextView>(R.id.tvPlayerName).text = longDate(date)
            tvNote.text = getString(R.string.schedule_summary, busy - pending - rejected, pending, free)
            tvNote.visibility = View.VISIBLE
            item.findViewById<TextView>(R.id.tvPlayerStatus).visibility = View.GONE
            item.setOnClickListener {
                scheduleDate = date
                scheduleTab = "day"
                showScreen()
            }
            layoutSchedule.addView(item)
        }
    }

    // Elige con un TimePicker la hora que se quiere bloquear
    private fun askBlock() {
        val view = layoutInflater.inflate(R.layout.dialog_time, null)
        val timePicker = view.findViewById<TimePicker>(R.id.timePicker)
        timePicker.setIs24HourView(false)
        timePicker.hour = 21
        timePicker.minute = 0

        showDialog(
            MaterialAlertDialogBuilder(this)
                .setTitle(R.string.schedule_block)
                .setMessage(R.string.block_message)
                .setView(view)
                .setPositiveButton(R.string.block_yes) { _, _ ->
                    // 21 -> 9 (p. m.)
                    val hour = timePicker.hour - 12
                    if (timePicker.minute == 0 && hour in hours && slotStatus(0, scheduleDate, hour) == "free") {
                        toggleBlocked(scheduleDate, hour)
                        showScreen()
                    } else {
                        showMessage(getString(R.string.block_error))
                    }
                }
                .setNegativeButton(R.string.dialog_cancel, null)
        )
    }

    private fun askUnblock(hour: Int) {
        showDialog(
            MaterialAlertDialogBuilder(this)
                .setTitle(getString(R.string.unblock_title, hourText(hour)))
                .setMessage(R.string.unblock_message)
                .setPositiveButton(R.string.unblock_yes) { _, _ ->
                    toggleBlocked(scheduleDate, hour)
                    showScreen()
                }
                .setNegativeButton(R.string.dialog_cancel, null)
        )
    }

    // ---------- Validar comprobante ----------

    private fun playerOf(booking: Booking): Account {
        return accounts.first { it.email == booking.email }
    }

    private fun openValidate(booking: Booking) {
        selectedBooking = bookings.indexOf(booking)
        goTo("validate")
    }

    private fun showValidate() {
        val booking = bookings[selectedBooking]
        val player = playerOf(booking)
        setLightBars()
        setContentView(R.layout.activity_validate)
        setupTopBar(getString(R.string.validate_title))

        findViewById<TextView>(R.id.tvRowPlayer).text = player.name
        findViewById<TextView>(R.id.tvRowPhone).text = player.phone
        findViewById<TextView>(R.id.tvRowSchedule).text =
            getString(R.string.status_date_hour, booking.date, hourText(booking.hour))
        findViewById<TextView>(R.id.tvRowExpected).text = getString(R.string.home_price, advance)

        findViewById<LinearLayout>(R.id.layoutReceipt).setOnClickListener {
            showLargeReceipt()
        }
        findViewById<TextInputEditText>(R.id.tfReason).addTextChangedListener {
            showError(R.id.tilReason, null)
        }
        findViewById<Button>(R.id.btnValidate).setOnClickListener {
            booking.status = "confirmed"
            showMessage("Adelanto validado")
            closeValidate(booking)
        }
        findViewById<Button>(R.id.btnReject).setOnClickListener {
            val reason = findViewById<TextInputEditText>(R.id.tfReason).text.toString().trim()
            if (reason.isEmpty()) {
                showError(R.id.tilReason, getString(R.string.error_reason))
            } else {
                booking.status = "rejected"
                booking.reason = reason
                showMessage("Comprobante rechazado")
                closeValidate(booking)
            }
        }
    }

    // Vuelve a la agenda en el día de esa reserva
    private fun closeValidate(booking: Booking) {
        scheduleDate = (0..maxDays).first { shortDate(it) == booking.date }
        scheduleTab = "day"
        goTo("schedule")
    }

    private fun showLargeReceipt() {
        val imageView = ImageView(this)
        imageView.setImageResource(R.drawable.img_receipt)
        imageView.adjustViewBounds = true
        imageView.setPadding(48, 48, 48, 48)
        showDialog(
            MaterialAlertDialogBuilder(this)
                .setView(imageView)
                .setPositiveButton(R.string.receipt_close, null)
        )
    }

    // Barra de abajo del dueño
    private fun setupOwnerNav(selected: String) {
        val green = getColor(R.color.green_primary)
        if (selected == "schedule") {
            findViewById<ImageView>(R.id.imgNavSchedule).setColorFilter(green)
            findViewById<TextView>(R.id.tvNavSchedule).setTextColor(green)
        } else {
            findViewById<ImageView>(R.id.imgNavOwnerProfile).setColorFilter(green)
            findViewById<TextView>(R.id.tvNavOwnerProfile).setTextColor(green)
        }
        findViewById<LinearLayout>(R.id.navSchedule).setOnClickListener {
            if (selected != "schedule") goTo("schedule")
        }
        findViewById<LinearLayout>(R.id.navOwnerProfile).setOnClickListener {
            if (selected != "profile") goTo("profile")
        }
        // "Validar" abre el primer comprobante pendiente de cualquier día
        findViewById<LinearLayout>(R.id.navValidate).setOnClickListener {
            val pending = bookings.find { it.field == 0 && it.status == "pending" }
            if (pending == null) {
                showMessage("No tienes comprobantes por validar")
            } else {
                openValidate(pending)
            }
        }
    }

    // ---------- Dividir pago ----------

    private fun showSplit() {
        val booking = bookings[selectedBooking]
        val price = fields[booking.field].price
        setLightBars()
        setContentView(R.layout.activity_split)
        setupTopBar(getString(R.string.split_title))

        findViewById<TextView>(R.id.tvTotal).text =
            getString(R.string.split_total, price, booking.players.size)
        findViewById<TextView>(R.id.tvEach).text =
            getString(R.string.split_each, shareText(price, booking.players.size))
        showPlayers()
    }

    // Lista de jugadores; al tocar uno cambia entre "Pagó" y "Pendiente"
    private fun showPlayers() {
        val players = bookings[selectedBooking].players
        findViewById<TextView>(R.id.tvPaidCount).text =
            getString(R.string.split_paid_count, players.count { it.paid }, players.size)

        val layoutPlayers = findViewById<LinearLayout>(R.id.layoutPlayers)
        layoutPlayers.removeAllViews()

        for (player in players) {
            val item = layoutInflater.inflate(R.layout.item_player, layoutPlayers, false)
            val tvPlayerNote = item.findViewById<TextView>(R.id.tvPlayerNote)
            val tvPlayerStatus = item.findViewById<TextView>(R.id.tvPlayerStatus)

            item.findViewById<TextView>(R.id.tvPlayerName).text =
                if (player.name.isEmpty()) getString(R.string.split_organizer, firstName()) else player.name
            if (player.note.isNotEmpty()) {
                tvPlayerNote.text = player.note
                tvPlayerNote.visibility = View.VISIBLE
            }
            if (player.paid) {
                paintTag(tvPlayerStatus, R.string.split_paid, R.drawable.ic_check_small, R.drawable.bg_tag_success, R.color.green_deep)
            } else {
                paintTag(tvPlayerStatus, R.string.split_pending, R.drawable.ic_clock, R.drawable.bg_tag_nearest, R.color.warning_text)
            }
            item.setOnClickListener {
                player.paid = !player.paid
                showPlayers()
            }
            layoutPlayers.addView(item)
        }
    }

    // Parte de cada jugador: 24 entre 8 -> "3"; 20 entre 8 -> "2.50"
    private fun shareText(price: Int, players: Int): String {
        return if (price % players == 0) {
            (price / players).toString()
        } else {
            String.format(Locale.US, "%.2f", price.toDouble() / players)
        }
    }

    // ---------- Barra de navegación ----------

    // Conecta la barra de abajo y pinta de verde la pestaña actual
    private fun setupBottomNav(selected: String) {
        val green = getColor(R.color.green_primary)
        when (selected) {
            "home" -> {
                findViewById<ImageView>(R.id.imgNavHome).setColorFilter(green)
                findViewById<TextView>(R.id.tvNavHome).setTextColor(green)
            }
            "bookings" -> {
                findViewById<ImageView>(R.id.imgNavBookings).setColorFilter(green)
                findViewById<TextView>(R.id.tvNavBookings).setTextColor(green)
            }
            "matches" -> {
                findViewById<ImageView>(R.id.imgNavMatches).setColorFilter(green)
                findViewById<TextView>(R.id.tvNavMatches).setTextColor(green)
            }
            "profile" -> {
                findViewById<ImageView>(R.id.imgNavProfile).setColorFilter(green)
                findViewById<TextView>(R.id.tvNavProfile).setTextColor(green)
            }
        }

        findViewById<LinearLayout>(R.id.navHome).setOnClickListener {
            if (selected != "home") goTo("home")
        }
        findViewById<LinearLayout>(R.id.navBookings).setOnClickListener {
            if (selected != "bookings") {
                bookingsTab = "next"
                goTo("bookings")
            }
        }
        findViewById<LinearLayout>(R.id.navMatches).setOnClickListener {
            if (selected != "matches") goTo("matches")
        }
        findViewById<LinearLayout>(R.id.navProfile).setOnClickListener {
            if (selected != "profile") goTo("profile")
        }
    }

    // ---------- Ayudas ----------

    // Barras del celular transparentes con íconos oscuros
    private fun setLightBars() {
        enableEdgeToEdge(
            SystemBarStyle.light(Color.TRANSPARENT, Color.BLACK),
            SystemBarStyle.light(Color.TRANSPARENT, Color.BLACK)
        )
    }

    // Pone el título y el botón Volver de top_bar.xml
    private fun setupTopBar(title: String) {
        setupInsets(findViewById<View>(R.id.topBar))
        findViewById<TextView>(R.id.tvTitle).text = title
        findViewById<ImageButton>(R.id.ibBack).setOnClickListener {
            goBack()
        }
    }

    // Deja espacio para las barras del celular y el teclado.
    // topView es la vista que queda debajo de la barra de estado (null = ninguna)
    private fun setupInsets(topView: View?) {
        val main = findViewById<View>(R.id.main)
        ViewCompat.setOnApplyWindowInsetsListener(main) { v, insets ->
            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom)
            topView?.setPadding(topView.paddingLeft, systemBars.top, topView.paddingRight, topView.paddingBottom)
            insets
        }
        main.requestApplyInsets()
    }

    private fun showMessage(text: String) {
        Toast.makeText(this, text, Toast.LENGTH_SHORT).show()
    }
}
