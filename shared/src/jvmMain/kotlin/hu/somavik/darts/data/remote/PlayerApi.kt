package hu.somavik.darts.data.remote

import hu.somavik.darts.data.model.PlayerEntity
import hu.somavik.darts.data.model.PlayerLegStats
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.Closeable

/**
 * A webes darts alkalmazás REST API-jának kliense.
 * Nem használ Android-specifikus osztályokat, így később a desktop változatba is átvihető.
 */
class PlayerApi(baseUrl: String) : Closeable { // a klienst le kell zárni, ha már nem kell. Ez a ViewModelben történik meg.

    private val baseUrl = baseUrl.trimEnd('/') // mindegy, hogy a cím perjellel vagy anélkül van megadva

    private val client = HttpClient(OkHttp) { // a kliens beállításai egy lambdában vannak
        // 2xx-től eltérő válasz esetén kivételt dob, így a hibát egy helyen kezelhetjük
        expectSuccess = true // ha a szerver például 500-at ad, kivétel keletkezik, és nem próbálja a hibaüzenetet játékoslistaként értelmezni.
        install(ContentNegotiation) {
            json(Json { ignoreUnknownKeys = true }) // ha később új mezők kerülnek a válaszba, attól nem romlik el az app
        }
        install(HttpTimeout) {
            requestTimeoutMillis = 10_000
        }
    }

    /** GET /api/players – az elmentett játékosok és statisztikáik. */
    suspend fun getPlayers(): List<PlayerEntity> = // a hálózati hívás coroutine-ban fut, így nem fagyasztja le a UI-t.
        client.get("$baseUrl/api/players").body() // a visszatérési típusból (List<PlayerEntity>) tudja, mivé kell alakítani a JSON-t.

    /** POST /api/player-stats/leg – egy befejezett leg statisztikáinak mentése. */
    suspend fun postLegStats(stats: List<PlayerLegStats>) {
        client.post("$baseUrl/api/player-stats/leg") {
            // A contentType(...) kötelező. Enélkül a Ktor nem tudja, hogy JSON-ná kell alakítania a setBody tartalmát.
            contentType(ContentType.Application.Json)
            setBody(LegStatsRequest(stats))
        }
    }

    override fun close() = client.close()
}

/**
 * A POST /api/player-stats/leg kérés törzse: { "players": [...] }
 * A LegStatsRequest private, mert csak az API belső részlete. A program többi része egyszerű listát ad át.
 */
@Serializable
private data class LegStatsRequest(val players: List<PlayerLegStats>)
