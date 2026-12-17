package hu.somavik.darts.ui.stats

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import darts.shared.generated.resources.Res
import darts.shared.generated.resources.back_desc
import darts.shared.generated.resources.no_saved_players
import darts.shared.generated.resources.players_load_error
import darts.shared.generated.resources.refresh_desc
import darts.shared.generated.resources.retry_button
import darts.shared.generated.resources.sort_name
import darts.shared.generated.resources.stat_average
import darts.shared.generated.resources.stat_first24
import darts.shared.generated.resources.stat_legs
import darts.shared.generated.resources.stats_not_configured
import darts.shared.generated.resources.stats_title
import hu.somavik.darts.data.model.PlayerEntity
import hu.somavik.darts.data.model.ProfilesState
import org.jetbrains.compose.resources.stringResource

/** A statisztikák lehetséges rendezései, mindegyikhez tartozik egy összehasonlító. */
enum class StatsSortOrder(val comparator: Comparator<PlayerEntity>) {
    AVERAGE(compareByDescending<PlayerEntity> { it.legAverage }.thenBy { it.name.lowercase() }),
    FIRST24(compareByDescending<PlayerEntity> { it.first24Average }.thenBy { it.name.lowercase() }),
    LEGS(compareByDescending<PlayerEntity> { it.legCount }.thenBy { it.name.lowercase() }),
    NAME(compareBy { it.name.lowercase() }),
}

@Composable
fun StatsScreen(
    profilesState: ProfilesState,
    onRefresh: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var sortOrder by remember { mutableStateOf(StatsSortOrder.AVERAGE) }

    // Belépéskor frissítjük az adatokat, hogy a webes kliensben történt változások is látszódjanak
    LaunchedEffect(Unit) { onRefresh() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Fejléc: vissza gomb, cím, frissítés
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(Res.string.back_desc))
            }
            Text(
                text = stringResource(Res.string.stats_title),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.weight(1f)
            )
            if (profilesState != ProfilesState.NotConfigured) {
                IconButton(onClick = onRefresh, enabled = profilesState != ProfilesState.Loading) {
                    Icon(Icons.Default.Refresh, contentDescription = stringResource(Res.string.refresh_desc))
                }
            }
        }

        when (profilesState) {
            ProfilesState.NotConfigured -> Text(stringResource(Res.string.stats_not_configured))

            ProfilesState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }

            ProfilesState.Error -> Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(Res.string.players_load_error),
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onRefresh) {
                    Text(stringResource(Res.string.retry_button))
                }
            }

            is ProfilesState.Loaded -> {
                SortSelector(selected = sortOrder, onSelect = { sortOrder = it })

                // Csak akkor rendezünk újra, ha a lista vagy a rendezés megváltozott
                val sortedProfiles = remember(profilesState.profiles, sortOrder) {
                    profilesState.profiles.sortedWith(sortOrder.comparator)
                }

                if (sortedProfiles.isEmpty()) {
                    Text(stringResource(Res.string.no_saved_players))
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(sortedProfiles, key = { it.id ?: it.name }) { profile ->
                            PlayerStatsCard(profile)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SortSelector(selected: StatsSortOrder, onSelect: (StatsSortOrder) -> Unit) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatsSortOrder.entries.forEach { order ->
            FilterChip(
                selected = order == selected,
                onClick = { onSelect(order) },
                label = { Text(order.label()) }
            )
        }
    }
}

/** A rendezés felirata. A szöveg a UI-ban dől el, így az enum platformfüggetlen marad. */
@Composable
private fun StatsSortOrder.label(): String = stringResource(
    when (this) {
        StatsSortOrder.AVERAGE -> Res.string.stat_average
        StatsSortOrder.FIRST24 -> Res.string.stat_first24
        StatsSortOrder.LEGS -> Res.string.stat_legs
        StatsSortOrder.NAME -> Res.string.sort_name
    }
)

@Composable
private fun PlayerStatsCard(profile: PlayerEntity) {
    val hasStats = profile.legCount > 0

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(text = profile.name, style = MaterialTheme.typography.titleMedium)

            Row(modifier = Modifier.fillMaxWidth()) {
                StatValue(
                    label = stringResource(Res.string.stat_average),
                    value = profile.legAverage.formatAverage(hasStats),
                    modifier = Modifier.weight(1f)
                )
                StatValue(
                    label = stringResource(Res.string.stat_first24),
                    value = profile.first24Average.formatAverage(hasStats),
                    modifier = Modifier.weight(1f)
                )
                StatValue(
                    label = stringResource(Res.string.stat_legs),
                    value = profile.legCount.toString(),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun StatValue(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(text = value, style = MaterialTheme.typography.titleLarge)
    }
}

/** Két tizedesjegyre kerekített átlag; ha még nincs lejátszott leg, gondolatjel. */
private fun Double.formatAverage(hasStats: Boolean): String =
    if (hasStats) "%.2f".format(this) else "–"
