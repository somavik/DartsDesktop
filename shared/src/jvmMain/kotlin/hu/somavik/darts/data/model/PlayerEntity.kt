package hu.somavik.darts.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Egy játékosprofil. A szerverről betöltött profiloknak van [id]-ja,
 * a helyben, kézzel felvett játékosoknál az [id] null.
 */
@Serializable
data class PlayerEntity(
    val id: Long? = null,
    val name: String,
    @SerialName("leg_count") val legCount: Int = 0,
    @SerialName("leg_average") val legAverage: Double = 0.0,
    @SerialName("first24_average") val first24Average: Double = 0.0,
)

/**

A @Serializable miatt a fordító plugin generálja a JSON-átalakítót, nem kell kézzel parse-olni.
A @SerialName köti össze a szerver snake_case mezőnevét a Kotlin camelCase property-vel.
Az alapértékek miatt a helyi játékost elég így létrehozni: PlayerEntity(name = "Béla").
Az id: Long? nullable, mert a kézzel felvett játékosnak nincs szerveres azonosítója.

*/
