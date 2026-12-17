package hu.somavik.darts.ui.setup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import hu.somavik.darts.data.model.GameSetupState
import hu.somavik.darts.data.model.PlayerEntity
import hu.somavik.darts.data.model.PlayerLegStats
import hu.somavik.darts.data.model.ProfilesState
import hu.somavik.darts.data.remote.PlayerApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Collections

class SetupViewModel(
    private val playerApi: PlayerApi? = null
) : ViewModel(){
    private val _uiState = MutableStateFlow(GameSetupState())
    val uiState = _uiState.asStateFlow()

    private val _profilesState = MutableStateFlow<ProfilesState>(ProfilesState.NotConfigured)
    val profilesState = _profilesState.asStateFlow()

    init {
        loadProfiles()
    }

    fun loadProfiles() {
        val api = playerApi ?: return // ha nincs szerver, kilép, és az állapot NotConfigured marad.
        _profilesState.value = ProfilesState.Loading

        viewModelScope.launch { // coroutine indul, ami magától leáll, ha a ViewModel megszűnik.
            _profilesState.value = try { // kifejezés, ezért az eredményét közvetlenül értékül lehet adni.
                ProfilesState.Loaded(api.getPlayers().sortedBy { it.name.lowercase() })
            } catch (e: CancellationException) {
                throw e // újradobás fontos, a coroutine leállítása ilyen kivétellel történik, és ha a második catch elnyelné, a leállítás nem működne rendesen.
            } catch (e: Exception) {
                ProfilesState.Error
            }
        }
    }

    // Profil hozzáadása, ugyanaz a profil nem kerülhet be kétszer:
    fun addProfile(profile: PlayerEntity) {
        _uiState.update { state ->
            if (state.players.any { it.id != null && it.id == profile.id }) state // helyi (null id-jú) játékost ne tekintsen azonosnak
            else state.copy(players = state.players + profile)
        }
    }

    // Egy befejezett leg statisztikáinak mentése a szerverre
    fun saveLegStats(stats: List<PlayerLegStats>) {
        val api = playerApi ?: return       // nincs szerver: nincs mit menteni
        if (stats.isEmpty()) return         // csak helyi játékosok játszottak

        viewModelScope.launch {
            try {
                api.postLegStats(stats)
                loadProfiles()              // a kezdőképernyőn már a frissített statisztikák látszanak
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // A mentés nem sikerült; a játék ettől még zavartalanul folytatódik
            }
        }
    }

    override fun onCleared() {
        playerApi?.close()
    }

    // Új játékos hozzáadása a listához
    fun addPlayer(name: String) {
        if (name.isBlank()) return
        _uiState.update { state ->
            state.copy(players = state.players + PlayerEntity(name = name.trim()))
        }
    }

    // Játékos törlése index alapján
    fun removePlayer(index: Int) {
        _uiState.update { state ->
            if (state.players.size > 2 && index in state.players.indices) {
                state.copy(players = state.players.toMutableList().apply { removeAt(index) })
            } else state
        }
    }

    // Játékosok átsorrendezése
    fun swapPlayers(fromIndex: Int, toIndex: Int) {
        _uiState.update { state ->
            val indices = state.players.indices
            if (fromIndex in indices && toIndex in indices) {
                state.copy(players = state.players.toMutableList().apply { Collections.swap(this, fromIndex, toIndex) })
            } else state
        }
    }

    // Nyert legek számának beállítása
    fun setWinningLegs(legs: Int) {
        _uiState.update { it.copy(winningLegs = legs) }
    }
}
