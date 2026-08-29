package com.example

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onRoot
import com.example.ui.theme.MyApplicationTheme
import com.spatialquiz.app.quiz.QuestionRepository
import com.spatialquiz.app.quiz.QuizManager
import com.spatialquiz.app.quiz.ScoreManager
import com.spatialquiz.app.spatial.PanelManager
import com.spatialquiz.app.spatial.SpatialCursorManager
import com.spatialquiz.app.spatial.SpatialInteractionController
import com.spatialquiz.app.ui.HomeScreen
import com.github.takahirom.roborazzi.RobolectricDeviceQualifiers
import com.github.takahirom.roborazzi.captureRoboImage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import androidx.test.core.app.ApplicationProvider
import android.content.Context

@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = RobolectricDeviceQualifiers.Pixel8, sdk = [36])
class GreetingScreenshotTest {

  @get:Rule val composeTestRule = createComposeRule()

  @Test
  fun greeting_screenshot() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val panelManager = PanelManager()
    val cursorManager = SpatialCursorManager()
    val interactionController = SpatialInteractionController(context, panelManager, cursorManager)
    val questionRepo = QuestionRepository()
    val scoreManager = ScoreManager()
    val quizManager = QuizManager(questionRepo, scoreManager, CoroutineScope(Dispatchers.Main))

    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = true) {
        HomeScreen(
          quizManager = quizManager,
          panelManager = panelManager,
          interactionController = interactionController,
          screenWidth = 1080f,
          screenHeight = 2400f
        )
      }
    }

    composeTestRule.onRoot().captureRoboImage(filePath = "src/test/screenshots/greeting.png")
  }
}
