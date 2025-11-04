package com.example.juegomemoriaguarani.model

/**
 * Representa una tarjeta en el juego de memoria.
 * @param matchId: Identificador para el par (1 al 12). Clave para el match.
 * @param displayContent: Contenido visible (Guaraní o Español).
 * @param isFlipped: Estado de la tarjeta (volteada o no).
 * @param isMatched: Indica si el par ya ha sido encontrado.
 */
data class GuaraniCard(
    val matchId: Int,
    val displayContent: String,
    var isFlipped: Boolean = false,
    var isMatched: Boolean = false
)
