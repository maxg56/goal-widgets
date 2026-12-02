package app.goalwidgets.review

import android.app.Activity
import android.content.Context
import com.google.android.play.core.review.ReviewManagerFactory

/**
 * Demande d'avis dans l'app (Play In-App Review), juste après une action positive (objectif créé).
 *
 * Conditions : app installée depuis au moins [MIN_INSTALL_DAYS] jours, au moins [MIN_GOALS] objectifs,
 * et pas de demande depuis [MIN_INTERVAL_DAYS] jours. Google décide ensuite seul d'afficher ou non la
 * boîte de dialogue (quota) ; aucun message de l'app avant ou après, pour ne pas orienter la note.
 * Hors Play Store, l'API échoue sans rien afficher.
 */
object ReviewPrompt {
    private const val PREFS = "review"
    private const val PREF_LAST_ASK = "last_ask_millis"
    private const val MIN_INSTALL_DAYS = 7L
    private const val MIN_GOALS = 2
    private const val MIN_INTERVAL_DAYS = 90L
    private const val DAY_MS = 24L * 60 * 60 * 1000

    /** Les conditions sont-elles réunies ? Fonction pure, testée sans appareil. */
    fun shouldAsk(nowMillis: Long, installedAtMillis: Long, lastAskMillis: Long, goalCount: Int): Boolean =
        goalCount >= MIN_GOALS &&
            nowMillis - installedAtMillis >= MIN_INSTALL_DAYS * DAY_MS &&
            (lastAskMillis <= 0L || nowMillis - lastAskMillis >= MIN_INTERVAL_DAYS * DAY_MS)

    /** À appeler après la création d'un objectif ; [goalCount] = nombre d'objectifs après l'ajout. */
    fun maybeAsk(activity: Activity, goalCount: Int, nowMillis: Long = System.currentTimeMillis()) {
        val prefs = activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val installedAt = runCatching {
            activity.packageManager.getPackageInfo(activity.packageName, 0).firstInstallTime
        }.getOrDefault(nowMillis)
        if (!shouldAsk(nowMillis, installedAt, prefs.getLong(PREF_LAST_ASK, 0L), goalCount)) return
        prefs.edit().putLong(PREF_LAST_ASK, nowMillis).apply()
        val manager = ReviewManagerFactory.create(activity)
        manager.requestReviewFlow().addOnSuccessListener { info ->
            if (!activity.isFinishing && !activity.isDestroyed) manager.launchReviewFlow(activity, info)
        }
    }
}
