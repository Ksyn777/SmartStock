package pl.smartstock.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import pl.smartstock.StockViewModel

val Ink = Color(0xFF202321)
val Green = Color(0xFFDCECE1)
val Lilac = Color(0xFFE8E9F9)
val Pink = Color(0xFFF8E6EC)
val Paper = Color(0xFFF5F6F5)

@Composable
fun StockApp(model: StockViewModel) {
    val products by model.products.collectAsStateWithLifecycle()
    val history by model.history.collectAsStateWithLifecycle()
    BackHandler(model.screen != "home") {
        model.navigate(if (model.screen == "form") "products" else "home")
    }
    MaterialTheme(colorScheme = lightColorScheme(
        primary = Ink, onPrimary = Color.White, secondaryContainer = Green,
        background = Color.White, surface = Color.White, onSurface = Ink
    )) {
        Scaffold(
            containerColor = Color.White,
            bottomBar = {
                if (model.screen != "form") {
                    NavigationBar(containerColor = Paper) {
                        val screens = listOf("home", "products", "history", "settings")
                        val labels = listOf("Start", "Produkty", "Historia", "Ustawienia")
                        val icons = listOf(Icons.Default.Home, Icons.Default.List,
                            Icons.Default.DateRange, Icons.Default.Settings)
                        screens.forEachIndexed { index, screen ->
                            NavigationBarItem(
                                selected = model.screen == screen,
                                onClick = { model.navigate(screen) },
                                icon = { Icon(icons[index], contentDescription = null) },
                                label = { Text(labels[index]) },
                                enabled = !model.busy
                            )
                        }
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).imePadding(),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Column(Modifier.widthIn(max = 650.dp).fillMaxWidth().weight(1f)
                    .padding(horizontal = 20.dp)) {
                    Spacer(Modifier.height(14.dp))
                    if (model.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                    if (model.message.isNotBlank()) {
                        Text(model.message, modifier = Modifier.padding(vertical = 8.dp),
                            color = Ink)
                    }
                    when (model.screen) {
                        "home" -> HomeScreen(products, model)
                        "products" -> ProductsScreen(products, model)
                        "form" -> ProductForm(model, products)
                        "history" -> HistoryScreen(history)
                        "settings" -> SettingsScreen(model)
                    }
                }
            }
        }
    }
}

@Composable
fun PageTitle(title: String, subtitle: String) {
    Text(title, fontSize = 30.sp, fontWeight = FontWeight.SemiBold)
    Text(subtitle, color = Color(0xFF5C625F), fontSize = 14.sp)
    Spacer(Modifier.height(20.dp))
}

@Composable
fun StockCard(color: Color, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = color, contentColor = Ink)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp),
            content = content)
    }
}
