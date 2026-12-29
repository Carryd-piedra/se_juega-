package com.example.se_juega

// Un partido publicado en "Nos falta uno".
// owner y joinedBy son correos: quién lo publicó y quién se unió desde la app.
// lineup son los 7 puestos: "" = libre, "me" = el organizador, "none" = no se usa
data class Match(
    val field: Int,
    val date: String,
    val hour: Int,
    var missing: Int,
    val position: String,
    val level: String,
    val owner: String = "",
    var joinedBy: String = "",
    val lineup: MutableList<String> = mutableListOf(),
    val requests: MutableList<Candidate> = mutableListOf(
        Candidate("Marco T.", "Delantero", 1),
        Candidate("Andrés P.", "Medio", 2),
        Candidate("Kevin S.", "Arquero", 1)
    ),
    val freePlayers: MutableList<Candidate> = mutableListOf(
        Candidate("Sergio L.", "Medio", 2),
        Candidate("Renzo V.", "Delantero", 3),
        Candidate("Paolo C.", "Defensa", 1)
    )
)
