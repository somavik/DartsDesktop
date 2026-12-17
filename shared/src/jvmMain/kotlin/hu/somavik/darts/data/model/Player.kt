package hu.somavik.darts.data.model

/**
 * Egy játékos állapotát és statisztikáit képviselő osztály egy meccs során.
 */
data class Player(
    val id: Long? = null,
    val name: String,
    val score: Int = START_SCORE,
    val legsWon: Int = 0,
    val dartsThrownInLeg: Int = 0,
    val first24Points: Int = 0          // az első 24 nyíllal szerzett pontok az aktuális legben
) {
    /** A legben eddig szerzett pontok (bust esetén a pontszám nem változik, így ez mindig pontos). */
    val pointsScoredInLeg: Int get() = START_SCORE - score

    /**
     * Háromnyilas átlag az aktuális legben.
     * A legAverage és a társai számított property-k (get()), nem tárolt mezők, így nem fordulhat elő, hogy elcsúsznak a score-hoz képest.
     */
    val legAverage: Double
        get() = if (dartsThrownInLeg == 0) 0.0 else pointsScoredInLeg * 3.0 / dartsThrownInLeg

    /** Ennyi nyíl számít bele az első 24 nyíl statisztikájába (rövid legnél kevesebb is lehet). */
    val first24Darts: Int get() = minOf(dartsThrownInLeg, FIRST_STATS_DARTS)

    /**
     * Egy lezárt kör hatása: pontszám, nyilak száma és az első 24 nyíl pontjai.
     * Az afterRound és a startNewLeg új példányt ad vissza copy-val, a régi Player nem változik. Erre épül a visszavonás is, ami a régi állapotokat tárolja.
     * A take(freeFirst24Slots) levágja a 24. nyíl utáni dobásokat. A coerceAtLeast(0) miatt 24 nyíl felett nem lesz negatív a szám.
     */
    fun afterRound(throwScores: List<Int>, isBust: Boolean): Player {
        // Hány nyíl fér még bele az első 24-be (pl. 22 nyíl után már csak 2)
        val freeFirst24Slots = (FIRST_STATS_DARTS - dartsThrownInLeg).coerceAtLeast(0)
        val first24Gain = if (isBust) 0 else throwScores.take(freeFirst24Slots).sum()

        return copy(
            score = if (isBust) score else score - throwScores.sum(),
            dartsThrownInLeg = dartsThrownInLeg + throwScores.size,
            first24Points = first24Points + first24Gain
        )
    }

    /** Új leg kezdése; a leg nyertese kap egy nyert leget. */
    fun startNewLeg(wonLastLeg: Boolean): Player = copy(
        score = START_SCORE,
        dartsThrownInLeg = 0,
        first24Points = 0,
        legsWon = if (wonLastLeg) legsWon + 1 else legsWon
    )

    /**
     * A szervernek küldendő statisztika; helyi (id nélküli) vagy nem dobott játékosnál null.
     * A toLegStats() láncában a takeIf null-t ad, ha a játékos nem dobott. Ha az id vagy a takeIf eredménye null, a ?.let nem fut le.
     */
    fun toLegStats(): PlayerLegStats? =
        id?.takeIf { dartsThrownInLeg > 0 }?.let { playerId ->
            PlayerLegStats(playerId, legAverage, first24Points, first24Darts)
        }

    companion object {
        const val START_SCORE = 501
        const val FIRST_STATS_DARTS = 24
    }
}
