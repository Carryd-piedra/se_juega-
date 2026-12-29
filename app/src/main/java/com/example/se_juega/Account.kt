package com.example.se_juega

// Una cuenta. isOwner: false = jugador, true = dueño de cancha
data class Account(
    var name: String,
    val email: String,
    var phone: String,
    val password: String,
    val isOwner: Boolean
)
