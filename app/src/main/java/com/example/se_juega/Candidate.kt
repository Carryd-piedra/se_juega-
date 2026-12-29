package com.example.se_juega

// Un jugador que pide unirse a tu partido o que está libre para invitarlo
data class Candidate(
    val name: String,
    val position: String,
    val distance: Int,
    var invited: Boolean = false
)
