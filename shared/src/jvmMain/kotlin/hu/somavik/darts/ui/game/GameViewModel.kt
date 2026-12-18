package hu.somavik.darts.ui.game

import androidx.lifecycle.ViewModel
import hu.somavik.darts.data.model.GameSetupState
import hu.somavik.darts.data.model.Player
import hu.somavik.darts.data.model.PlayerLegStats
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class GameViewModel(
    gameSetupState: GameSetupState,
    // Egy leg végén hívódik meg a szervernek küldendő statisztikákkal
    private val onLegFinished: (List<PlayerLegStats>) -> Unit = {}
) : ViewModel() {

    // Jelzi, hogy vége van-e a meccsnek
    private val _isMatchOver = MutableStateFlow(false)
    val isMatchOver = _isMatchOver.asStateFlow()

    // A győztes játékos neve (a győzelmi képernyőhöz)
    private val _winnerName = MutableStateFlow<String?>(null)
    val winnerName = _winnerName.asStateFlow()

    private val setupPlayers = gameSetupState.players
    val winningLegs = gameSetupState.winningLegs

    // Segéd-adatszerkezet az időutazáshoz (egy pillanatkép a játék állásáról)
    private data class GameStateSnapshot(
        val players: List<Player>,
        val activePlayerIndex: Int,
        val startingPlayerIndex: Int,
        val currentRoundThrows: List<DartThrow>
    )

    // Segéd-adatstruktúra a dobáshoz
    data class DartThrow(
        val score: Int,
        val wasDouble: Boolean
    )

    // A történet, amiben tároljuk az elmentett köröket
    private val _history = mutableListOf<GameStateSnapshot>()

    // A játékosok listája a memóriában (először hardkódolt 2 játékos)
    private val _players = MutableStateFlow(
        setupPlayers.map { profile ->
            // A szerveres profilok id-ja megmarad (a statisztikák mentéséhez kell), a helyi játékosoké null
            Player(id = profile.id, name = profile.name, score = 501)
        }
    )
    val players = _players.asStateFlow()

    // Opcionális: nyomon követhetjük, hogy van-e mit visszavonni (a gomb inaktívvá tételéhez)
    private val _canUndo = MutableStateFlow(false)
    val canUndo = _canUndo.asStateFlow()

    private val _canConfirmRound = MutableStateFlow(false)
    val canConfirmRound = _canConfirmRound.asStateFlow()

    // Éppen melyik játékos következik (index a listában)
    private val _startingPlayerIndex = MutableStateFlow(0)
    val startingPlayerIndex = _startingPlayerIndex.asStateFlow()

    private val _activePlayerIndex = MutableStateFlow(_startingPlayerIndex.value)
    val activePlayerIndex = _activePlayerIndex.asStateFlow()

    // Az aktuális körben eddig dobott pontok (maximum 3 darab)
    private val _currentRoundThrows = MutableStateFlow<List<DartThrow>>(emptyList())
    val currentRoundThrows = _currentRoundThrows.asStateFlow()

    // Ezt hívjuk meg, amikor a felhasználó rábök a táblára (1 dobás)
    fun onSingleDartThrown(scoredPoints: Int, wasDouble: Boolean) {
        val currentThrows = _currentRoundThrows.value.toMutableList()
        if (currentThrows.size >= 3) return

        // Hozzáadjuk a dobást az aktuális körhöz
        currentThrows.add(DartThrow(scoredPoints, wasDouble))
        _currentRoundThrows.value = currentThrows
    }

    // Visszavonhatja az utolsó nyilat a körön belül, ha mellébökött
    fun onUndoLastThrow() {
        val currentThrows = _currentRoundThrows.value.toMutableList()
        if (currentThrows.isNotEmpty()) {
            currentThrows.removeAt(currentThrows.size - 1)
            _currentRoundThrows.value = currentThrows
        }
    }

    // Akkor hívjuk meg, amikor a játékos rákattint a kör lezárására (ha legalább egyet dobott)
    fun onConfirmRound() {
        val throws = _currentRoundThrows.value
        if (throws.isEmpty()) return

        _history.add(GameStateSnapshot(
            _players.value.map { it.copy() },
            _activePlayerIndex.value,
            _startingPlayerIndex.value,
            _currentRoundThrows.value ))

        _canUndo.value = true

        val roundTotal = throws.sumOf { it.score }
        val currentList = _players.value.toMutableList()
        val index = _activePlayerIndex.value
        val player = currentList[index]
        val newScore = player.score - roundTotal

        //  ViewModel is ellenőrzi, hogy az utolsó nyíl dupla volt-e
        val lastThrowWasDouble = throws.lastOrNull()?.wasDouble ?: false
        val throwScores = throws.map { it.score }

        if (newScore > 1) {
            currentList[index] = player.afterRound(throwScores, isBust = false)
            _players.value = currentList
            _activePlayerIndex.value = (_activePlayerIndex.value + 1) % currentList.size
        }
        else if (newScore == 0 && lastThrowWasDouble) {
            // Csak akkor győzelem, ha 0 ÉS az utolsó dupla volt
            currentList[index] = player.afterRound(throwScores, isBust = false)

            // A statisztikákat még a nullázás előtt kell kiszámolni
            onLegFinished(currentList.mapNotNull { it.toLegStats() })

            val newLegPlayers = currentList.mapIndexed { i, p -> p.startNewLeg(wonLastLeg = i == index) }
            _players.value = newLegPlayers

            // Ellenőrizzük, hogy valaki elérte-e a winningLegs-et
            val winner = newLegPlayers.find { it.legsWon >= winningLegs }
            if (winner != null) {
                // Meccs vége! Beállítjuk az eseményt és a győztest
                _isMatchOver.value = true
                _winnerName.value = winner.name
            } else {
                // Ha még nincs vége a meccsnek, jöhet a következő leg és a következő kezdő
                _startingPlayerIndex.value = (_startingPlayerIndex.value + 1) % newLegPlayers.size
                _activePlayerIndex.value = _startingPlayerIndex.value
            }
        }
        else {
            // Bust / Hiba vagy szabálytalan kiszállási kísérlet (pl. simával érte el a 0-t)
            currentList[index] = player.afterRound(throwScores, isBust = true)
            _players.value = currentList
            _activePlayerIndex.value = (_activePlayerIndex.value + 1) % currentList.size
        }

        _currentRoundThrows.value = emptyList()
    }

    fun undoLastRound() {
        if (_history.isNotEmpty()) {
            // Kivesszük az utolsó mentett állapotot a listából
            val previousState = _history.removeAt(_history.size - 1)

            // Visszaállítjuk a játékosokat és az aktív indexet
            _players.value = previousState.players
            _activePlayerIndex.value = previousState.activePlayerIndex
            _startingPlayerIndex.value = previousState.startingPlayerIndex
            _currentRoundThrows.value = previousState.currentRoundThrows

            // Frissítjük, hogy van-e még mit visszavonni
            _canUndo.value = _history.isNotEmpty()
        }
    }
}
