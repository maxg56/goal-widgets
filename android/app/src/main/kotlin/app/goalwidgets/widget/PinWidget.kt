package app.goalwidgets.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import app.goalwidgets.GoalWidgetsApplication
import kotlinx.coroutines.launch

/**
 * « Ajouter à l'écran d'accueil » depuis l'app : le lanceur propose de poser un widget déjà lié à
 * l'objectif, sans passer par le sélecteur de widgets ni par l'écran de configuration.
 *
 * Le lanceur crée le widget puis appelle [PinWidgetReceiver] avec son identifiant : l'objectif y est
 * associé (habillage et graphique par défaut, comme un widget configuré sans rien changer).
 */
object PinWidget {
    enum class Kind { GOAL, GRID }

    /** Lanceur compatible (Android 8+, la plupart des lanceurs ; pas tous). */
    fun isSupported(context: Context): Boolean =
        AppWidgetManager.getInstance(context).isRequestPinAppWidgetSupported

    /** Demande au lanceur de poser le widget ; `false` si le lanceur refuse ou ne sait pas faire. */
    fun request(context: Context, goalId: Long, kind: Kind): Boolean {
        val manager = AppWidgetManager.getInstance(context)
        if (!manager.isRequestPinAppWidgetSupported) return false
        val provider = ComponentName(
            context,
            if (kind == Kind.GRID) DotGridWidgetReceiver::class.java else GoalWidgetReceiver::class.java,
        )
        val callback = Intent(context, PinWidgetReceiver::class.java)
            .setPackage(context.packageName)
            .putExtra(EXTRA_GOAL_ID, goalId)
        // Mutable : le lanceur y ajoute EXTRA_APPWIDGET_ID. Un request code par objectif.
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or
            (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) PendingIntent.FLAG_MUTABLE else 0)
        val pending = PendingIntent.getBroadcast(context, goalId.toInt(), callback, flags)
        return runCatching { manager.requestPinAppWidget(provider, null, pending) }.getOrDefault(false)
    }

    internal const val EXTRA_GOAL_ID = "app.goalwidgets.extra.PIN_GOAL_ID"
}

/** Widget posé par [PinWidget.request] : association à l'objectif choisi dans l'app. */
class PinWidgetReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val appWidgetId = intent.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        val goalId = intent.getLongExtra(PinWidget.EXTRA_GOAL_ID, -1L)
        if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID || goalId < 0) return
        val app = context.applicationContext as GoalWidgetsApplication
        val pending = goAsync()
        app.scope.launch {
            try {
                GoalWidgets.assign(context, appWidgetId, goalId)
                MidnightRefresh.schedule(context)
            } finally {
                pending.finish()
            }
        }
    }
}
