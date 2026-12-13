package es.lasalle.endterm

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import es.lasalle.endterm.data.series.ShowDatabase
import es.lasalle.endterm.data.series.ShowEntity
import es.lasalle.endterm.data.session.SessionManager
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test

class ShowNavigationUiTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    @Test
    fun tappingShowOpensItsDetail() {
        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        val sessionManager = SessionManager(context)
        val showDao = ShowDatabase.getInstance(context).showDao()

        runBlocking {
            showDao.deleteAll()
            showDao.insertAll(
                listOf(
                    ShowEntity(
                        id = 999_999_999,
                        name = "Serie de prueba",
                        premiered = "2020-01-01",
                        status = "Running",
                        ratingAverage = 8.5,
                        genres = listOf("Drama"),
                        language = "Spanish",
                        networkName = "Test",
                        imageMedium = null,
                        imageOriginal = null,
                        summary = "<p>Resumen de prueba</p>",
                        officialSite = null
                    )
                )
            )
            sessionManager.saveSession("prueba@example.com")
        }

        val scenario = ActivityScenario.launch(MainActivity::class.java)

        try {
            composeRule.waitUntil(timeoutMillis = 15_000) {
                composeRule
                    .onAllNodesWithText("Serie de prueba")
                    .fetchSemanticsNodes()
                    .isNotEmpty()
            }

            composeRule
                .onNodeWithText("Serie de prueba")
                .performClick()

            composeRule
                .onNodeWithText("Géneros: Drama")
                .assertExists()
        } finally {
            scenario.close()

            runBlocking {
                showDao.deleteAll()
                sessionManager.clearSession()
            }
        }
    }
}