package hu.somavik.darts.ui.setup

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import darts.shared.generated.resources.Res
import darts.shared.generated.resources.add_button
import darts.shared.generated.resources.delete_desc
import darts.shared.generated.resources.move_down_desc
import darts.shared.generated.resources.move_up_desc
import darts.shared.generated.resources.player_name_label
import darts.shared.generated.resources.player_order_label
import darts.shared.generated.resources.setup_title
import darts.shared.generated.resources.start_game_button
import darts.shared.generated.resources.stats_button
import darts.shared.generated.resources.winning_legs_label
import org.jetbrains.compose.resources.stringResource

@Composable
fun SetupScreen(
    modifier: Modifier = Modifier,
    setupViewModel: SetupViewModel,
    onStartGame: () -> Unit, // Callback a játék indításához
    onShowStats: () -> Unit  // Callback a statisztika képernyőhöz
) {
    // Figyeljük a ViewModel állapotát
    val uiState by setupViewModel.uiState.collectAsState()

    val profilesState by setupViewModel.profilesState.collectAsState()

    // Ideiglenes változó az új játékos nevének bevételéhez a TextField-ből
    var newPlayerName by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(Res.string.setup_title),
            style = MaterialTheme.typography.headlineMedium
        )

        // Új játékos hozzáadása
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = newPlayerName,
                onValueChange = { newPlayerName = it },
                label = { Text(stringResource(Res.string.player_name_label)) },
                modifier = Modifier.weight(1f)
            )

            Button(
                onClick = {
                    if (newPlayerName.isNotBlank()) {
                        setupViewModel.addPlayer(newPlayerName)
                        newPlayerName = "" // Mező kiürítése
                    }
                }
            ) {
                Text(stringResource(Res.string.add_button))
            }
        }
        // Szerverről betöltött játékosprofilok
        SavedProfilesSection(
            profilesState = profilesState,
            selectedPlayers = uiState.players,
            onProfileClick = setupViewModel::addProfile,
            onRefresh = setupViewModel::loadProfiles
        )

        // Játékosok listája és sorrendje
        Text(
            text = stringResource(Res.string.player_order_label),
            style = MaterialTheme.typography.titleMedium
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(uiState.players) { index, player ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Sorszám és név
                        Text(
                            text = "${index + 1}. ${player.name}",
                            style = MaterialTheme.typography.bodyLarge
                        )

                        // Műveleti gombok (Fel, Le, Törlés)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            // Felfelé mozgatás
                            IconButton(
                                onClick = { setupViewModel.swapPlayers(index, index - 1) },
                                enabled = index > 0 // Ha nem az első elem
                            ) {
                                Icon(Icons.Default.KeyboardArrowUp, contentDescription = stringResource(Res.string.move_up_desc))
                            }

                            // Lefelé mozgatás
                            IconButton(
                                onClick = { setupViewModel.swapPlayers(index, index + 1) },
                                enabled = index < uiState.players.size - 1 // Ha nem az utolsó elem
                            ) {
                                Icon(Icons.Default.KeyboardArrowDown, contentDescription = stringResource(Res.string.move_down_desc))
                            }

                            // Törlés (minimum 2 játékos maradhat)
                            IconButton(
                                onClick = { setupViewModel.removePlayer(index) },
                                enabled = uiState.players.size > 2
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = stringResource(Res.string.delete_desc))
                            }
                        }
                    }
                }
            }
        }

        HorizontalDivider()

        // Nyert legek száma
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(Res.string.winning_legs_label, uiState.winningLegs),
                style = MaterialTheme.typography.bodyLarge
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        if (uiState.winningLegs > 1) {
                            setupViewModel.setWinningLegs(uiState.winningLegs - 1)
                        }
                    }
                ) {
                    Text("-")
                }
                Button(
                    onClick = {
                        setupViewModel.setWinningLegs(uiState.winningLegs + 1)
                    }
                ) {
                    Text("+")
                }
            }
        }

        // Statisztikák megnyitása
        OutlinedButton(
            onClick = onShowStats,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(Res.string.stats_button))
        }

        // Játék indítása gomb
        Button(
            onClick = onStartGame,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(Res.string.start_game_button))
        }
    }
}
