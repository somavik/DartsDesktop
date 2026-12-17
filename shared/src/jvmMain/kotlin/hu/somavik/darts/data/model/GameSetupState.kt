package hu.somavik.darts.data.model

data class GameSetupState(
    val players: List<PlayerEntity> = listOf(PlayerEntity(name = "Player 1"), PlayerEntity(name = "Player 2")), // Alapból 2 játékos
    val winningLegs: Int = 3,                                      // Hány nyert leg kell a győzelemhez
)

/** A szerverről betöltött játékosprofilok állapota a kezdőképernyőn. */
sealed interface ProfilesState {
    /** Nincs megadva szervercím, csak kézzel felvett játékosokkal lehet játszani. */
    data object NotConfigured : ProfilesState
    data object Loading : ProfilesState
    data class Loaded(val profiles: List<PlayerEntity>) : ProfilesState
    data object Error : ProfilesState
}

//  Négy állapot lehetséges, és a fordító tudja, hogy nincs több.
