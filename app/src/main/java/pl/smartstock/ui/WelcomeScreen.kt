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
    val wide = LocalWideLayout.current
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(if (wide) 48.dp else 20.dp))
            if (wide) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(28.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        WelcomeBrand(true)
                    }
                    Column(Modifier.weight(1f)) { WelcomeDetails() }
                }
            } else {
                WelcomeBrand(false)
                Spacer(Modifier.height(24.dp))
                WelcomeDetails()
            }
            Spacer(Modifier.height(24.dp))
        }
        Spacer(Modifier.height(12.dp))
        Button(onClick = model::finishWelcome,
            modifier = Modifier.widthIn(max = if (wide) 380.dp else 720.dp).fillMaxWidth().heightIn(min = 56.dp),
            shape = ActionShape) {
            Spacer(Modifier.weight(1f))
            Text("Zacznij używać", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Default.ArrowForward, contentDescription = null)
        }
        Text("Bez konta • Dane na Twoim urządzeniu",
            modifier = Modifier.padding(vertical = 16.dp), color = Muted,
            fontSize = 13.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun WelcomeBrand(wide: Boolean) {
    Image(painterResource(R.drawable.smartstock_logo), contentDescription = "Logo SmartStock",
        modifier = Modifier.size(if (wide) 116.dp else 88.dp))
    Spacer(Modifier.height(20.dp))
    Text("SmartStock", fontSize = if (wide) 42.sp else 36.sp,
        lineHeight = if (wide) 52.sp else 44.sp,
        letterSpacing = (-1).sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    Text("Twój magazyn. Pod kontrolą.", color = Muted, fontSize = 16.sp,
        textAlign = TextAlign.Center)
}

@Composable
fun WelcomeDetails() {
    StockCard(Green, padding = 20) {
        Text("Wszystkie zapasy", fontWeight = FontWeight.Bold, fontSize = 23.sp)
        Text("W jednym miejscu.", fontSize = 23.sp, color = Forest)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.weight(1f)) {
                WelcomeTile("Produkty", "Zarządzaj", Icons.Default.List, Color.White)
            }
            Box(Modifier.weight(1f)) {
                WelcomeTile("Terminy", "Kontroluj", Icons.Default.DateRange, Lilac)
            }
        }
    }
    Spacer(Modifier.height(20.dp))
    WelcomeFeature(Icons.Default.List, Green, "Dodawaj produkty",
        "Ręcznie lub za pomocą kodu kreskowego.")
    HorizontalDivider(color = Line)
    WelcomeFeature(Icons.Default.CheckCircle, Lilac, "Kontroluj zapasy",
        "Sprawdzaj ilości i niski stan magazynowy.")
    HorizontalDivider(color = Line)
    WelcomeFeature(Icons.Default.DateRange, Pink, "Pilnuj terminów",
        "Wiesz, co niedługo straci ważność.")
}

@Composable
fun WelcomeTile(title: String, subtitle: String, icon: ImageVector, color: Color) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(color).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Icon(icon, contentDescription = null, tint = Forest)
        Text(title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        Text(subtitle, color = Muted, fontSize = 12.sp)
    }
}

@Composable
fun WelcomeFeature(icon: ImageVector, color: Color, title: String, description: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically) {
        RoundIcon(icon, color, 42)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text(description, color = Muted, fontSize = 14.sp, lineHeight = 20.sp)
        }
    }
}
