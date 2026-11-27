package pl.smartstock.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.BorderStroke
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
val Green = Color(0xFFDCECE2)
val Lilac = Color(0xFFECEBFA)
val Pink = Color(0xFFF9E5EB)
val Paper = Color(0xFFF5F6F5)
val Muted = Color(0xFF59635E)
val Line = Color(0xFFDEE3DF)
val Blue = Color(0xFFE4EFF3)
val Forest = Color(0xFF32654D)
val Purple = Color(0xFF8886C5)
val Rose = Color(0xFFC77991)

@Composable
fun StockApp(model: StockViewModel) {
    val products by model.products.collectAsStateWithLifecycle()
    val history by model.history.collectAsStateWithLifecycle()
    BackHandler(!model.showWelcome && model.screen != "home") {
        model.navigate(if (model.screen == "form") "products" else "home")
    }
    MaterialTheme(typography = SmartStockTypography, colorScheme = lightColorScheme(
        primary = Ink, onPrimary = Color.White, secondaryContainer = Green,
        background = Color.White, surface = Color.White, onSurface = Ink,
        surfaceVariant = Paper, onSurfaceVariant = Muted, outline = Color(0xFF8A948E),
        outlineVariant = Line, tertiary = Color(0xFF426452)
    )) {
        Scaffold(
            containerColor = Color.White,
            bottomBar = {
                if (model.screen != "form" && !model.showWelcome) {
                    Column {
                    HorizontalDivider(color = Line)
                    NavigationBar(containerColor = Color.White, tonalElevation = 0.dp) {
                        val screens = listOf("home", "products", "history", "settings")
                        val labels = listOf("Start", "Produkty", "Historia", "Ustawienia")
                        val icons = listOf(Icons.Default.Home, Icons.Default.List,
                            Icons.Default.DateRange, Icons.Default.Settings)
                        screens.forEachIndexed { index, screen ->
                            NavigationBarItem(
                                selected = model.screen == screen,
                                onClick = { if (screen == "products") model.openProducts() else model.navigate(screen) },
                                icon = { Icon(icons[index], contentDescription = null) },
                                label = { Text(labels[index], fontSize = 12.sp) },
                                colors = NavigationBarItemDefaults.colors(indicatorColor = Green, selectedIconColor = Ink, selectedTextColor = Ink, unselectedIconColor = Muted, unselectedTextColor = Muted),
                                enabled = !model.busy
                            )
                        }
                    }
                    }
                }
            }
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding).imePadding(),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Column(Modifier.widthIn(max = if (model.showWelcome) 520.dp else if (model.screen == "form") 720.dp else 960.dp).fillMaxWidth().weight(1f)
                    .padding(horizontal = 20.dp)) {
                    Spacer(Modifier.height(14.dp))
                    if (model.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                    if (model.message.isNotBlank()) {
                        StockCard(Paper) { Text(model.message, color = Ink) }
                        Spacer(Modifier.height(10.dp))
                    }
                    if (model.showWelcome) {
                        WelcomeScreen(model)
                    } else when (model.screen) {
                        "home" -> HomeScreen(products, history, model)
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
fun PageTitle(title: String, subtitle: String, bottomSpace: Int = 18) {
    Text(title, fontSize = 32.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.8).sp)
    Spacer(Modifier.height(4.dp))
    Text(subtitle, color = Muted, fontSize = 14.sp, lineHeight = 20.sp)
    Spacer(Modifier.height(bottomSpace.dp))
}

@Composable
fun StockCard(color: Color, padding: Int = 16, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        border = if (color == Color.White) BorderStroke(1.dp, Line) else null,
        colors = CardDefaults.cardColors(containerColor = color, contentColor = Ink)
    ) {
        Column(Modifier.padding(padding.dp), verticalArrangement = Arrangement.spacedBy(6.dp),
            content = content)
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(title, fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold)
}

@Composable
fun SmallLabel(label: String, color: Color = Paper) {
    Surface(color = color, shape = RoundedCornerShape(50)) {
        Text(label, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}
