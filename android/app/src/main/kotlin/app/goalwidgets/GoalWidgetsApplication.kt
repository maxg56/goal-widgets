package app.goalwidgets

import android.app.Application
import android.os.StrictMode
import app.goalwidgets.core.ChartUnit
import app.goalwidgets.data.GoalDatabase
import app.goalwidgets.notifications.DailyRescheduleWorker
import app.goalwidgets.notifications.MilestoneNotifications
import app.goalwidgets.notifications.WeeklySummary
import app.goalwidgets.shortcuts.AppShortcuts
import app.goalwidgets.ui.ChartSettings
import app.goalwidgets.update.PlayUpdates
import app.goalwidgets.widget.GoalWidgets
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.time.LocalDate

class GoalWidgetsApplication : Application() {
    val database: GoalDatabase by lazy { GoalDatabase.create(this) }

    /** Travail de fond lié au processus (reprogrammation des notifications). */
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /** Mises à jour proposées par le Play Store, vérifiées par MainActivity quand l'app est ouverte. */
    val updates: PlayUpdates by lazy { PlayUpdates(this) }

    /** Réglage général de l'unité des graphiques (jour / semaine / mois / auto). */
    val chartSettings: ChartSettings by lazy { ChartSettings(this) }

    /** Change le réglage général et redessine les widgets qui en héritent. */
    fun setGlobalChartUnit(unit: ChartUnit) {
        chartSettings.setGlobal(unit)
        scope.launch { GoalWidgets.refreshAll(this@GoalWidgetsApplication) }
    }

    override fun onCreate() {
        super.onCreate()
        // Builds de debug : accès disque/réseau sur le thread principal et fuites signalés dans logcat
        // (aucun effet en release). Cible : aucun ANR dans Android Vitals.
        if (BuildConfig.DEBUG) {
            StrictMode.setThreadPolicy(StrictMode.ThreadPolicy.Builder().detectAll().penaltyLog().build())
            StrictMode.setVmPolicy(StrictMode.VmPolicy.Builder().detectAll().penaltyLog().build())
        }
        // Démarrage de l'app : canal, tâche quotidienne et reprogrammation de l'horizon.
        MilestoneNotifications.createChannel(this)
        WeeklySummary.createChannel(this)
        DailyRescheduleWorker.enqueue(this)
        rescheduleNotifications()
        scope.launch {
            rollYearly()
            AppShortcuts.update(this@GoalWidgetsApplication)
        }
    }

    /**
     * Après toute écriture d'objectifs (ajout, modification, suppression, import, objectif partagé
     * reçu) : widgets redessinés et notifications reprogrammées.
     */
    suspend fun onGoalsChanged() {
        GoalWidgets.refreshAll(this)
        AppShortcuts.update(this)
        rescheduleNotifications()
    }

    /**
     * Comptes à rebours « chaque année » dont la cible est passée : avancés à l'occurrence suivante
     * (démarrage, minuit, tâche quotidienne), puis widgets et notifications mis à jour.
     */
    suspend fun rollYearly(today: LocalDate = LocalDate.now()) {
        if (database.goalDao().rollYearly(today) > 0) onGoalsChanged()
    }

    /** À appeler après toute modification d'objectif ou de l'heure d'envoi. */
    fun rescheduleNotifications() {
        scope.launch { MilestoneNotifications.reschedule(this@GoalWidgetsApplication) }
    }
}
