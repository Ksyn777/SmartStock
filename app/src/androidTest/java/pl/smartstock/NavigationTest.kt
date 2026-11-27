package pl.smartstock

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class NavigationTest {
    @get:Rule val rule = createAndroidComposeRule<MainActivity>()

    @Before fun enterApp() {
        rule.waitUntil(10000) {
            rule.onAllNodes(hasText("Zacznij używać")).fetchSemanticsNodes().isNotEmpty() ||
                rule.onAllNodes(hasText("+ Dodaj produkt")).fetchSemanticsNodes().isNotEmpty()
        }
        if (rule.onAllNodes(hasText("Zacznij używać")).fetchSemanticsNodes().isNotEmpty()) {
            rule.onNodeWithText("Zacznij używać").performClick()
        }
    }

    @Test fun welcomeCanBeOpenedAgain() {
        rule.waitUntil(10000) {
            rule.onAllNodes(hasText("Ustawienia") and isEnabled()).fetchSemanticsNodes().isNotEmpty()
        }
        rule.onNodeWithText("Ustawienia").performClick()
        rule.onNode(hasScrollAction()).performScrollToNode(hasText("Pokaż ponownie"))
        rule.onNodeWithText("Pokaż ponownie").performClick()
        rule.onNodeWithText("Zacznij używać").assertIsDisplayed().performClick()
        rule.onNodeWithText("+ Dodaj produkt").assertExists()
    }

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
