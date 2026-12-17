package hu.somavik.darts.data

import hu.somavik.darts.data.model.Checkout

object CheckoutLoader {
    private var checkoutMap = emptyMap<Int, Checkout>()

    /** A kiszálló táblázat betöltése CSV szövegből (az első sor a fejléc). */
    fun load(csv: String) {
        checkoutMap = csv.lineSequence().drop(1).mapNotNull { line ->
            val tokens = line.split(",")
            val score = tokens.firstOrNull()?.trim()?.toIntOrNull() ?: return@mapNotNull null
            val d1 = tokens.getOrNull(1)?.trim()?.takeIf { it.isNotBlank() && it != "Bogie" } ?: return@mapNotNull null
            val d2 = tokens.getOrNull(2)?.trim()?.takeIf { it.isNotBlank() }
            val d3 = tokens.getOrNull(3)?.trim()?.takeIf { it.isNotBlank() }

            score to Checkout(d1, d2, d3)
        }.toMap()
    }

    fun getRecommendation(score: Int): Checkout? = checkoutMap[score]
}
