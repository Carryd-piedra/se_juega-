package com.example.se_juega

// Una reserva. "field" es la posición de la cancha en la lista fields
// y "email" es el correo de quien reservó.
// Estados: "pending", "confirmed", "rejected", "waiting", "played" o "cancelled"
data class Booking(
    val field: Int,
    val date: String,
    val hour: Int,
    var status: String,
    val email: String,
    var reason: String = "El monto de la captura no coincide con el adelanto de $ 6",
    val players: List<Player> = listOf(
        // Sin nombre = el organizador
        Player("", "", true),
        Player("Juan", "", true),
        Player("Diego", "", true),
        Player("Ismael", "", false),
        Player("Jugador 5", "", false),
        Player("Jugador 6", "", false),
        Player("Jugador 7", "", false),
        Player("Jugador 8", "Se unió por «Nos falta uno»", false)
    )
)
