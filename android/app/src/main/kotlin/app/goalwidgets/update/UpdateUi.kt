package app.goalwidgets.update

import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.goalwidgets.BuildConfig
import app.goalwidgets.GoalWidgetsApplication
import app.goalwidgets.R
import kotlinx.coroutines.launch

@Composable
private fun rememberUpdates(): PlayUpdates {
    val context = LocalContext.current
    return remember(context) { (context.applicationContext as GoalWidgetsApplication).updates }
}

/**
 * Petite pastille en haut de l'écran, au-dessus de tous les écrans : mise à jour disponible,
 * téléchargement en cours, prête à installer, échec. Rien sinon (recherche silencieuse).
 */
@Composable
fun UpdateIndicator(launcher: ActivityResultLauncher<IntentSenderRequest>, modifier: Modifier = Modifier) {
    val updates = rememberUpdates()
    val state by updates.state.collectAsStateWithLifecycle()
    val pill: Pair<Int, () -> Unit>? = when (state) {
        is UpdateState.Available -> R.string.update_available_install to { updates.startFlexible(launcher) }
        is UpdateState.Downloading -> R.string.update_in_progress to {}
        UpdateState.ReadyToInstall -> R.string.update_ready_restart to updates::completeUpdate
        UpdateState.Failed -> R.string.update_failed to updates::dismiss
        else -> null
    }
    AnimatedVisibility(
        visible = pill != null,
        modifier = modifier.statusBarsPadding().padding(top = 8.dp, start = 16.dp, end = 16.dp),
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
    ) {
        val (text, onClick) = pill ?: return@AnimatedVisibility
        val busy = state is UpdateState.Downloading
        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.inverseSurface,
            contentColor = MaterialTheme.colorScheme.inverseOnSurface,
            shadowElevation = 4.dp,
            modifier = Modifier
                .semantics { liveRegion = LiveRegionMode.Polite }
                .clickable(enabled = !busy, onClick = onClick),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (busy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.inverseOnSurface,
                    )
                }
                Text(stringResource(text), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

/** Ligne « Version x · Rechercher une mise à jour » (réglages), avec le résultat de la recherche. */
@Composable
fun UpdateSettingsRow() {
    val updates = rememberUpdates()
    val scope = rememberCoroutineScope()
    val state by updates.state.collectAsStateWithLifecycle()
    val status: Int? = when (state) {
        UpdateState.Checking -> R.string.update_checking
        UpdateState.UpToDate -> R.string.update_up_to_date
        UpdateState.CheckFailed -> R.string.update_check_failed
        is UpdateState.Available -> R.string.update_available_install
        is UpdateState.Downloading -> R.string.update_in_progress
        UpdateState.ReadyToInstall -> R.string.update_ready_restart
        UpdateState.Failed -> R.string.update_failed
        UpdateState.Idle -> null
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                if (state == UpdateState.ReadyToInstall) updates.completeUpdate()
                else scope.launch { updates.check(launcher = null, manual = true) }
            }
            .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(stringResource(R.string.update_version_check, BuildConfig.VERSION_NAME))
        if (status != null) {
            Text(
                stringResource(status),
                style = MaterialTheme.typography.bodySmall,
                color = if (state == UpdateState.Failed || state == UpdateState.CheckFailed) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
    }
}
