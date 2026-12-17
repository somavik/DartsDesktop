package hu.somavik.darts.ui.setup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import darts.shared.generated.resources.Res
import darts.shared.generated.resources.no_saved_players
import darts.shared.generated.resources.players_load_error
import darts.shared.generated.resources.refresh_desc
import darts.shared.generated.resources.retry_button
import darts.shared.generated.resources.saved_players_label
import darts.shared.generated.resources.server_not_configured
import hu.somavik.darts.data.model.PlayerEntity
import hu.somavik.darts.data.model.ProfilesState
import org.jetbrains.compose.resources.stringResource

@Composable
fun SavedProfilesSection(
    profilesState: ProfilesState,
    selectedPlayers: List<PlayerEntity>,
    onProfileClick: (PlayerEntity) -> Unit,
    onRefresh: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(Res.string.saved_players_label),
                style = MaterialTheme.typography.titleMedium
            )
            if (profilesState != ProfilesState.NotConfigured) {
                IconButton(onClick = onRefresh, enabled = profilesState != ProfilesState.Loading) {
                    Icon(Icons.Default.Refresh, contentDescription = stringResource(Res.string.refresh_desc))
                }
            }
        }

        when (profilesState) { //  Nincs else ága, mert a sealed interface miatt a fordító tudja, hogy mind a négy eset le van fedve.
            ProfilesState.NotConfigured -> Text(stringResource(Res.string.server_not_configured))

            ProfilesState.Loading -> CircularProgressIndicator(modifier = Modifier.size(24.dp))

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

            is ProfilesState.Loaded -> if (profilesState.profiles.isEmpty()) { //smart cast történik. Ott a fordító már tudja, hogy van profiles mező, cast nélkül elérhető.
                Text(stringResource(Res.string.no_saved_players))
            } else {
                val selectedIds = selectedPlayers.mapNotNull { it.id }.toSet() //a helyi játékosok null id-ját kihagyja. A toSet() miatt az in ellenőrzés gyors.
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(profilesState.profiles, key = { it.id ?: it.name }) { profile -> //A key a LazyRow-ban segít a Compose-nak felismerni, melyik chip melyik profilhoz tartozik.
                        val isSelected = profile.id in selectedIds
                        FilterChip(
                            selected = isSelected,
                            enabled = !isSelected,
                            onClick = { onProfileClick(profile) },
                            label = { Text(profile.name) }
                        )
                    }
                }
            }
        }
    }
}
