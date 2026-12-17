package app.goalwidgets.review

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ReviewPromptTest {
    private val day = 24L * 60 * 60 * 1000
    private val installed = 1_000_000_000_000L

    @Test
    fun `pas avant 7 jours d'utilisation`() {
        assertFalse(ReviewPrompt.shouldAsk(installed + 6 * day, installed, 0L, goalCount = 5))
        assertTrue(ReviewPrompt.shouldAsk(installed + 7 * day, installed, 0L, goalCount = 5))
    }

    @Test
    fun `au moins deux objectifs`() {
        assertFalse(ReviewPrompt.shouldAsk(installed + 30 * day, installed, 0L, goalCount = 1))
        assertTrue(ReviewPrompt.shouldAsk(installed + 30 * day, installed, 0L, goalCount = 2))
    }

    @Test
    fun `au plus une demande tous les 90 jours`() {
        val lastAsk = installed + 10 * day
        assertFalse(ReviewPrompt.shouldAsk(lastAsk + 89 * day, installed, lastAsk, goalCount = 3))
        assertTrue(ReviewPrompt.shouldAsk(lastAsk + 90 * day, installed, lastAsk, goalCount = 3))
    }
}
