package pl.smartstock.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.smartstock.R
import pl.smartstock.StockViewModel

@Composable
fun WelcomeScreen(model: StockViewModel) {
    Column(Modifier.fillMaxSize().widthIn(max = 480.dp),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(20.dp))
            Image(painterResource(R.drawable.smartstock_logo), contentDescription = "Logo SmartStock",
                modifier = Modifier.size(88.dp))
            Spacer(Modifier.height(16.dp))
            Text("SmartStock", fontSize = 32.sp, lineHeight = 38.sp,
                letterSpacing = (-1).sp, fontWeight = FontWeight.SemiBold)
            Text("Twój magazyn. Pod kontrolą.", color = Muted, fontSize = 15.sp,
                textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))
            StockCard(Color.White, padding = 16) {
                Text("Wszystkie zapasy", fontWeight = FontWeight.Bold, fontSize = 23.sp)
                Text("W jednym miejscu.", fontSize = 23.sp, color = Ink)
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.weight(1f)) {
                        WelcomeTile("Produkty", "Zarządzaj", Icons.Default.List, Color.White)
                    }
                    Box(Modifier.weight(1f)) {
                        WelcomeTile("Terminy", "Kontroluj", Icons.Default.DateRange, Paper)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            WelcomeFeature(Icons.Default.List, Paper, "Dodawaj produkty",
                "Ręcznie lub za pomocą kodu kreskowego.")
            HorizontalDivider(color = Line)
            WelcomeFeature(Icons.Default.CheckCircle, Paper, "Kontroluj zapasy",
                "Sprawdzaj ilości i niski stan magazynowy.")
            HorizontalDivider(color = Line)
            WelcomeFeature(Icons.Default.DateRange, Paper, "Pilnuj terminów",
                "Wiesz, co niedługo straci ważność.")
            Spacer(Modifier.height(12.dp))
        }
        Button(onClick = model::finishWelcome,
            modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            shape = RoundedCornerShape(8.dp)) {
            Spacer(Modifier.weight(1f))
            Text("Zacznij używać", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Default.ArrowForward, contentDescription = null)
        }
        Text("Bez konta • Dane na Twoim urządzeniu",
            modifier = Modifier.padding(vertical = 12.dp), color = Muted,
            fontSize = 12.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun WelcomeTile(title: String, subtitle: String, icon: ImageVector, color: Color) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(color).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Icon(icon, contentDescription = null, tint = Ink)
        Text(title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        Text(subtitle, color = Muted, fontSize = 12.sp)
    }
}

@Composable
fun WelcomeFeature(icon: ImageVector, color: Color, title: String, description: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically) {
        RoundIcon(icon, color, 42)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text(description, color = Muted, fontSize = 13.sp)
        }
    }
}
