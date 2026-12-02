package app.goalwidgets.update

import android.content.Context
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.google.android.gms.tasks.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/** Où en est la mise à jour ; l'UI n'affiche rien pour [Idle]. */
sealed interface UpdateState {
    data object Idle : UpdateState

    /** Recherche manuelle en cours (la recherche automatique reste invisible). */
    data object Checking : UpdateState

    /** Recherche manuelle : aucune version plus récente. */
    data object UpToDate : UpdateState

    /** Recherche manuelle : Play Store indisponible (app installée hors Play Store, pas de réseau…). */
    data object CheckFailed : UpdateState

    /** Nouvelle version sur le Play Store : proposée d'un appui, jamais imposée. */
    data class Available(val info: AppUpdateInfo) : UpdateState

    /** Téléchargement en arrière-plan ; [progress] entre 0 et 1, `null` si inconnu. */
    data class Downloading(val progress: Float?) : UpdateState

    /** Téléchargée : un appui redémarre l'app sur la nouvelle version. */
    data object ReadyToInstall : UpdateState

    data object Failed : UpdateState
}

/**
 * Mises à jour proposées par le Play Store (Play In-App Updates), **seulement app ouverte** : [check]
 * est appelé au retour au premier plan (MainActivity).
 *
 * Mode « flexible » : la pastille propose la mise à jour, le Play Store la télécharge pendant qu'on
 * continue d'utiliser l'app, puis un appui redémarre l'app. Mode « immédiat » (écran plein du Play
 * Store) réservé aux versions publiées avec une priorité ≥ [IMMEDIATE_PRIORITY]
 * (`inAppUpdatePriority`). Hors Play Store (build de debug, preview), l'API échoue : rien n'est affiché.
 */
class PlayUpdates(context: Context) {
    private val manager: AppUpdateManager = AppUpdateManagerFactory.create(context.applicationContext)
    private val _state = MutableStateFlow<UpdateState>(UpdateState.Idle)
    val state: StateFlow<UpdateState> = _state.asStateFlow()

    private val listener = InstallStateUpdatedListener { install ->
        _state.value = when (install.installStatus()) {
            InstallStatus.PENDING, InstallStatus.DOWNLOADING -> {
                val total = install.totalBytesToDownload()
                UpdateState.Downloading(if (total > 0) install.bytesDownloaded().toFloat() / total else null)
            }
            InstallStatus.DOWNLOADED -> UpdateState.ReadyToInstall
            InstallStatus.FAILED -> UpdateState.Failed
            InstallStatus.CANCELED -> UpdateState.Idle
            else -> _state.value
        }
    }

    init {
        manager.registerListener(listener)
    }

    /**
     * Interroge le Play Store. [manual] : bouton des réglages — affiche aussi « à jour » / l'échec.
     * [launcher] sert à reprendre une mise à jour immédiate interrompue ou à lancer une mise à jour
     * prioritaire.
     */
    suspend fun check(launcher: ActivityResultLauncher<IntentSenderRequest>?, manual: Boolean = false) {
        if (manual) _state.value = UpdateState.Checking
        val info = manager.appUpdateInfo.await()
        if (info == null) {
            _state.value = if (manual) UpdateState.CheckFailed else idleUnlessBusy()
            return
        }
        when {
            info.installStatus() == InstallStatus.DOWNLOADED -> _state.value = UpdateState.ReadyToInstall
            info.installStatus() == InstallStatus.DOWNLOADING || info.installStatus() == InstallStatus.PENDING ->
                _state.value = UpdateState.Downloading(null)
            info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS && launcher != null ->
                start(info, AppUpdateType.IMMEDIATE, launcher)
            info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE -> {
                val urgent = info.updatePriority() >= IMMEDIATE_PRIORITY && info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
                if (urgent && launcher != null) {
                    start(info, AppUpdateType.IMMEDIATE, launcher)
                } else if (info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)) {
                    _state.value = UpdateState.Available(info)
                }
            }
            else -> _state.value = if (manual) UpdateState.UpToDate else idleUnlessBusy()
        }
    }

    /** Appui sur « Mise à jour disponible » : boîte de dialogue du Play Store (mode flexible). */
    fun startFlexible(launcher: ActivityResultLauncher<IntentSenderRequest>) {
        val available = _state.value as? UpdateState.Available ?: return
        start(available.info, AppUpdateType.FLEXIBLE, launcher)
    }

    /** Appui sur « Redémarrer pour mettre à jour ». */
    fun completeUpdate() {
        if (_state.value == UpdateState.ReadyToInstall) manager.completeUpdate()
    }

    /** Ferme le message affiché (échec, « à jour »). */
    fun dismiss() {
        when (_state.value) {
            UpdateState.Failed, UpdateState.UpToDate, UpdateState.CheckFailed -> _state.value = UpdateState.Idle
            else -> Unit
        }
    }

    /** Refus dans la boîte de dialogue du Play Store : la pastille reste, sans insister. */
    fun onFlowResult(accepted: Boolean) {
        if (!accepted && _state.value is UpdateState.Downloading) _state.value = UpdateState.Idle
    }

    private fun start(info: AppUpdateInfo, type: Int, launcher: ActivityResultLauncher<IntentSenderRequest>) {
        val started = runCatching {
            manager.startUpdateFlowForResult(info, launcher, AppUpdateOptions.newBuilder(type).build())
        }.getOrDefault(false)
        if (!started) _state.value = UpdateState.Failed
    }

    private fun idleUnlessBusy(): UpdateState = when (val s = _state.value) {
        is UpdateState.Downloading, UpdateState.ReadyToInstall, is UpdateState.Available -> s
        else -> UpdateState.Idle
    }

    private companion object {
        const val IMMEDIATE_PRIORITY = 4

        /** Résultat de la tâche Play, ou `null` en cas d'échec (jamais d'exception). */
        suspend fun <T> Task<T>.await(): T? = suspendCancellableCoroutine { cont ->
            addOnSuccessListener { cont.resume(it) }
            addOnFailureListener { cont.resume(null) }
            addOnCanceledListener { cont.resume(null) }
        }
    }
}
