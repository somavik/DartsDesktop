package hu.somavik.darts.ui.game

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import darts.shared.generated.resources.Res
import darts.shared.generated.resources.app_title
import darts.shared.generated.resources.back_to_menu
import darts.shared.generated.resources.confirm_round_desc
import darts.shared.generated.resources.current_player_label
import darts.shared.generated.resources.leg_average_label
import darts.shared.generated.resources.match_over_title
import darts.shared.generated.resources.recommended_prefix
import darts.shared.generated.resources.throws_label
import darts.shared.generated.resources.undo_round_desc
import darts.shared.generated.resources.undo_throw_desc
import darts.shared.generated.resources.winner_message
import hu.somavik.darts.data.CheckoutLoader
import hu.somavik.darts.data.model.GameSetupState
import hu.somavik.darts.ui.setup.SetupViewModel
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    modifier: Modifier = Modifier,
    setupViewModel: SetupViewModel, // Megkapja a megosztott ViewModel-t
    onGameEnd: () -> Unit = {}
) {
    // Kiolvassuk a mentett state-et a SetupViewModel-ből
    val setupState by setupViewModel.uiState.collectAsState()

    // A gyárnak átadjuk a fixen megkapott listát
    val gameViewModel: GameViewModel = remember {
        GameViewModel(
            gameSetupState = GameSetupState(
                players = setupState.players,
                winningLegs = setupState.winningLegs
            ),
            onLegFinished = setupViewModel::saveLegStats
        )
    }

    val players by gameViewModel.players.collectAsState()

    val activeIndex by gameViewModel.activePlayerIndex.collectAsState()
    val currentThrows by gameViewModel.currentRoundThrows.collectAsState()

    // Az aktív játékos objektum lekérése
    val activePlayer = players.getOrNull(activeIndex)

    val canUndo by gameViewModel.canUndo.collectAsState()

    val isMatchOver by gameViewModel.isMatchOver.collectAsState()
    val winnerName by gameViewModel.winnerName.collectAsState()

    val currentRoundThrows by gameViewModel.currentRoundThrows.collectAsState()

    // Meccs vége: a győztes kiírása, a gombbal vissza a beállító képernyőre
    if (isMatchOver) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text(stringResource(Res.string.match_over_title)) },
            text = { Text(stringResource(Res.string.winner_message, winnerName.orEmpty())) },
            confirmButton = {
                TextButton(onClick = onGameEnd) {
                    Text(stringResource(Res.string.back_to_menu))
                }
            }
        )
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(Res.string.app_title)) },
                actions = {
                    IconButton(
                        onClick = { gameViewModel.undoLastRound() },
                        enabled = canUndo
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(Res.string.undo_round_desc),
                            tint = if (canUndo) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        )
                    }
                    IconButton(
                        onClick = { gameViewModel.onConfirmRound() },
                        enabled = currentRoundThrows.isNotEmpty()
                    ) {
                        Icon(Icons.Default.Check,
                            contentDescription = stringResource(Res.string.confirm_round_desc),
                            tint = if (currentRoundThrows.isNotEmpty()) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { gameViewModel.onUndoLastThrow() }) {
                Icon(Icons.Default.Refresh, contentDescription = stringResource(Res.string.undo_throw_desc))
            }
        },
        bottomBar = {
            BottomAppBar(
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    val roundTotal = currentRoundThrows.sumOf { it.score }
                    val fontSize = 20 + 0.3 * roundTotal
                    Text(
                        text = roundTotal.toString(),
                        fontSize = fontSize.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    ) { innerPadding ->
        // A Scaffold belső paddingjét átadjuk a tartalomnak
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Pontszámok mutatása
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                itemsIndexed(players) { index, player ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    ) {
                        // Megnézzük, hogy ez a játékos dob-e éppen
                        val isCurrentPlayer = (index == activeIndex)

                        // Ha ő dob, levonjuk a körbeli dobásokat az előnézethez, különben marad a sima pontja
                        val displayedScore = if (isCurrentPlayer) {
                            player.score - currentRoundThrows.sumOf { it.score }
                        } else {
                            player.score
                        }

                        Text(
                            text = player.name,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (index == activeIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = displayedScore.toString(),
                            style = MaterialTheme.typography.headlineSmall,
                            color = if (index == activeIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )

                        // Az aktuális leg háromnyilas átlaga (csak a lezárt körök alapján)
                        Text(
                            text = stringResource(
                                Res.string.leg_average_label,
                                if (player.dartsThrownInLeg > 0) "%.2f".format(player.legAverage) else "–"
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isCurrentPlayer) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        val recommendation = CheckoutLoader.getRecommendation(displayedScore)
                        val dartsLeft = 3 - currentThrows.size

                        if (recommendation != null && dartsLeft >= recommendation.size() && isCurrentPlayer) {
                            Text(
                                text = stringResource(Res.string.recommended_prefix, recommendation.toString()),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }

                        Text(
                            text = if (player.legsWon > 0) player.legsWon.toString() else "",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (index == activeIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = stringResource(Res.string.current_player_label, activePlayer?.name ?: ""),
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = stringResource(Res.string.throws_label, currentThrows.joinToString(" - ") { it.score.toString() }),
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            DartsTable(
                onDartThrown = { score, isDouble -> gameViewModel.onSingleDartThrown(score, isDouble) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
