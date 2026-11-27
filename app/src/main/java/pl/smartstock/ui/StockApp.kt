package pl.smartstock.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontFamily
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

val Ink = Color(0xFF111827)
val Background = Color(0xFFF6F7F9)
val Paper = Color(0xFFF3F4F6)
val Muted = Color(0xFF6B7280)
val Line = Color(0xFFE5E7EB)
val Inactive = Color(0xFF9CA3AF)
val Amber = Color(0xFFD97706)
val AmberBg = Color(0xFFFEF3C7)
val Red = Color(0xFFDC2626)
val RedBg = Color(0xFFFEE2E2)
val Action = Color(0xFF2563EB)

@Composable
fun StockApp(model: StockViewModel) {
    val products by model.products.collectAsStateWithLifecycle()
    val history by model.history.collectAsStateWithLifecycle()
    BackHandler(!model.showWelcome && model.screen != "home") {
        model.navigate(if (model.screen == "form") "products" else "home")
    }
    MaterialTheme(typography = SmartStockTypography,
        shapes = Shapes(extraSmall = RoundedCornerShape(6.dp), small = RoundedCornerShape(8.dp), medium = RoundedCornerShape(10.dp), large = RoundedCornerShape(12.dp), extraLarge = RoundedCornerShape(12.dp)),
        colorScheme = lightColorScheme(
        primary = Ink, onPrimary = Color.White, secondaryContainer = Paper, onSecondaryContainer = Ink,
        background = Background, surface = Color.White, onSurface = Ink,
        surfaceVariant = Paper, onSurfaceVariant = Muted, outline = Color(0xFF9CA3AF),
        outlineVariant = Line, tertiary = Action, error = Red, errorContainer = RedBg
    )) {
        Scaffold(
            containerColor = Background,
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
                                label = { Text(labels[index], fontSize = 12.sp, fontWeight = if (model.screen == screen) FontWeight.SemiBold else FontWeight.Normal) },
                                colors = NavigationBarItemDefaults.colors(indicatorColor = Color.Transparent, selectedIconColor = Ink, selectedTextColor = Ink, unselectedIconColor = Inactive, unselectedTextColor = Inactive),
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
                    .padding(horizontal = 16.dp)) {
                    Spacer(Modifier.height(14.dp))
                    if (model.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                    if (model.message.isNotBlank()) {
                        StockCard(Color.White) { Text(model.message, color = Ink) }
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
fun PageTitle(title: String, subtitle: String, bottomSpace: Int = 14) {
    Text(title, fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.56).sp)
    Spacer(Modifier.height(4.dp))
    Text(subtitle, color = Muted, fontSize = 14.sp, lineHeight = 20.sp)
    Spacer(Modifier.height(bottomSpace.dp))
}

@Composable
fun StockCard(color: Color, padding: Int = 12, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Line),
        colors = CardDefaults.cardColors(containerColor = color, contentColor = Ink)
    ) {
        Column(Modifier.padding(padding.dp), verticalArrangement = Arrangement.spacedBy(6.dp),
            content = content)
    }
}

@Composable
fun SectionTitle(title: String) {
    Text(title, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold)
}

@Composable
fun SmallLabel(label: String, color: Color = Paper, textColor: Color = Ink) {
    Surface(color = color, shape = RoundedCornerShape(6.dp)) {
        Text(label, modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
            color = textColor, fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun DataText(value: String, modifier: Modifier = Modifier, color: Color = Ink,
    size: Int = 13, weight: FontWeight = FontWeight.Normal) {
    Text(value, modifier = modifier, color = color, fontSize = size.sp,
        fontWeight = weight, fontFamily = FontFamily.Monospace,
        letterSpacing = 0.sp)
}
