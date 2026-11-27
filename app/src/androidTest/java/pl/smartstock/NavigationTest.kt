package pl.smartstock

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test

class NavigationTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Test fun openSettings() {
        rule.waitUntil(10000) {
            rule.onAllNodes(hasText("Ustawienia") and isEnabled()).fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText("Ustawienia").performClick()
        rule.onNodeWithText("SmartStock 1.0").assertIsDisplayed()
    }

    @Test fun emptyProductShowsError() {
        rule.waitUntil(10000) {
            rule.onAllNodes(hasText("+ Dodaj produkt") and isEnabled()).fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText("+ Dodaj produkt").performClick()
        rule.onNodeWithText("Zapisz").performClick()
        rule.onNodeWithText("Podaj nazwę produktu").assertExists()
    }
    @Test fun lowStockShortcut() {
        rule.waitUntil(10000) {
            rule.onAllNodes(hasText("+ Dodaj produkt") and isEnabled()).fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText("Niski stan").performClick()
        rule.onNode(hasText("Niski stan") and isSelected()).assertExists()
    }
}
