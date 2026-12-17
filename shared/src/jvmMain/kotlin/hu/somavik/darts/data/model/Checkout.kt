package hu.somavik.darts.data.model

data class Checkout(
    val dart1: String,
    val dart2: String?,
    val dart3: String?
) {
    override fun toString(): String {
        return listOfNotNull(dart1, dart2, dart3).joinToString(", ")
    }

    fun size() : Int {
        return listOfNotNull(dart1, dart2, dart3).size
    }
}
