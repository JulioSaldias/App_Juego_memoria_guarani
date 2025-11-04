package com.example.juegomemoriaguarani.data

import com.example.juegomemoriaguarani.model.GuaraniCard

/**
 * Genera la lista inicial de 24 tarjetas mezcladas para el juego.
 */
fun getInitialCards(): List<GuaraniCard> {
    // Definición de los 12 pares Guaraní-Español (Id del match)
    val dictionary = listOf(
        Pair("Mbarakaja", "Gato"),
        Pair("Yvy", "Tierra"),
        Pair("Jasy", "Luna"),
        Pair("Kuña", "Mujer"),
        Pair("Mainumby", "Picaflor"),
        Pair("Tupã", "Dios / Creador"),
        Pair("Ka'aguy", "Bosque / Selva"),
        Pair("Yvoty", "Flor"),
        Pair("Peteĩ", "Uno"),
        Pair("Tembi'u", "Comida"),
        Pair("Añá", "Diablo / Espíritu Maligno"),
        Pair("Guata", "Caminar / Viajar")
    )

    val allCards = mutableListOf<GuaraniCard>()

    // Creación de las 24 tarjetas (dos por cada matchId)
    dictionary.forEachIndexed { index, pair ->
        val cardId = index + 1

        // Tarjeta 1: Palabra en Guaraní
        allCards.add(GuaraniCard(matchId = cardId, displayContent = pair.first))

        // Tarjeta 2: Traducción en Español
        allCards.add(GuaraniCard(matchId = cardId, displayContent = pair.second))
    }

    return allCards.shuffled() // Mezcla las tarjetas
}
