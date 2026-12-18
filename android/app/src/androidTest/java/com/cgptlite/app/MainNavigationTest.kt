package com.cgptlite.app

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import org.junit.Rule
import org.junit.Test

class MainNavigationTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun allFiveNavigationDestinationsOpen() {
        composeRule.onNodeWithTag("nav_ai_hub").performClick()
        composeRule.onNodeWithText("Provider preferences and connection readiness.").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_r_and_d").performClick()
        composeRule.onNodeWithText("R&D Laboratory").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_knowledge").performClick()
        composeRule.onNodeWithText("Create and keep private notes locally. No cloud indexing is active.").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.onNodeWithText("Storage & privacy").assertIsDisplayed()
        composeRule.onNodeWithTag("export_local_data").assertIsDisplayed()
        composeRule.onNodeWithTag("restore_local_data").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_home").performClick()
        composeRule.onNodeWithText("Your daily workspace").assertIsDisplayed()
    }

    @Test
    fun preferredProviderSelectionIsSavedLocally() {
        composeRule.onNodeWithTag("nav_ai_hub").performClick()
        composeRule.onNodeWithTag("provider_gemini").performClick()
        composeRule.onNodeWithTag("provider_gemini").assertIsSelected()
        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.onNodeWithTag("nav_ai_hub").performClick()
        composeRule.onNodeWithTag("provider_gemini").assertIsSelected()
    }

    @Test
    fun homeTaskCanBeSaved() {
        val task = "UI test task ${System.currentTimeMillis()}"
        composeRule.onNodeWithTag("home_task_input").performTextInput(task)
        composeRule.onNodeWithTag("home_task_save").performClick()
        composeRule.waitUntil(5_000) { composeRule.onAllNodesWithText(task).fetchSemanticsNodes().isNotEmpty() }
        composeRule.onNodeWithText(task).assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Mark ${task} complete").performClick()
        composeRule.waitUntil(5_000) {
            composeRule.onAllNodesWithContentDescription("Task completed: ${task}").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithContentDescription("Task completed: ${task}").assertIsDisplayed()
    }

    @Test
    fun researchMissionCanBeCreatedFromRAndDTab() {
        val mission = "UI test mission ${System.currentTimeMillis()}"
        composeRule.onNodeWithTag("nav_r_and_d").performClick()
        composeRule.onNodeWithTag("mission_input").performTextInput(mission)
        composeRule.onNodeWithTag("mission_save").performClick()
        composeRule.waitUntil(5_000) { composeRule.onAllNodesWithText(mission).fetchSemanticsNodes().isNotEmpty() }
        composeRule.onNodeWithText(mission).assertIsDisplayed()
        composeRule.onNodeWithText("PLANNED · Local only").assertIsDisplayed()
    }

    @Test
    fun knowledgeNoteCanBeSavedFromKnowledgeTab() {
        val title = "UI test note ${System.currentTimeMillis()}"
        composeRule.onNodeWithTag("nav_knowledge").performClick()
        composeRule.onNodeWithTag("knowledge_title").performTextInput(title)
        composeRule.onNodeWithTag("knowledge_body").performTextInput("Saved locally by Compose UI test.")
        composeRule.onNodeWithTag("knowledge_save").performClick()
        composeRule.waitUntil(5_000) { composeRule.onAllNodesWithText(title).fetchSemanticsNodes().isNotEmpty() }
        composeRule.onNodeWithText(title).assertIsDisplayed()
        composeRule.onNodeWithText("Saved locally by Compose UI test.").assertIsDisplayed()
    }
}
