package hu.somavik.darts.data.model

import kotlinx.serialization.Serializable

/** Egy játékos statisztikája egy befejezett legből, ahogy a szerver várja. */
@Serializable
data class PlayerLegStats(
    val playerId: Long,
    val legAverage: Double,
    val first24Points: Int,
    val first24Darts: Int,
)
