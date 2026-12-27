package com.tanju.carhub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val BgDark = Color(0xFF0E0B09)
private val SurfaceCard = Color(0xFF1E1916)
private val Bronze = Color(0xFFD7B192)
private val BronzeSoft = Color(0xFF5A4535)
private val TextPrimary = Color(0xFFF6EFE9)
private val TextMuted = Color(0xFF9C8F85)

data class MediaItem(
    val id: String,
    val category: String,
    val title: String,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TanjuAutoScreen()
        }
    }
}

@Composable
fun TanjuAutoScreen() {
    val items = remember {
        listOf(
            MediaItem("tv", "Ulusal", "STAR TV", Icons.Filled.LiveTv),
            MediaItem("yt", "YouTube", "YouTube", Icons.Filled.PlayArrow),
            MediaItem("music", "Türkçe", "Müzik", Icons.Filled.MusicNote),
            MediaItem("phone", "Telefon", "Medya", Icons.Filled.PermMedia),
            MediaItem("radio", "Canlı", "Radyo", Icons.Filled.GraphicEq)
        )
    }

    var selectedMenu by remember { mutableIntStateOf(0) }
    var activeItem by remember { mutableStateOf(items.first()) }
    var isPlaying by remember { mutableStateOf(false) }
    var currentTime by remember { mutableStateOf(getClockString()) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = getClockString()
            delay(15_000L)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF0B0907), Color(0xFF18130F), Color(0xFF0B0907))
                )
            )
            .padding(14.dp)
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            // Sol Menü Çubuğu
            Column(
                modifier = Modifier
                    .width(56.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(28.dp))
                    .background(Color(0xFF16120F))
                    .border(1.dp, Color(0xFF2B231D), RoundedCornerShape(28.dp))
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                val menuIcons = listOf(
                    Icons.Filled.Home,
                    Icons.Filled.LiveTv,
                    Icons.Filled.PlayArrow,
                    Icons.Filled.MusicNote,
                    Icons.Filled.PermMedia,
                    Icons.Filled.GraphicEq,
                    Icons.Filled.Language,
                    Icons.Filled.Settings
                )
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    menuIcons.forEachIndexed { index, icon ->
                        val active = selectedMenu == index
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (active) Bronze.copy(alpha = 0.25f) else Color.Transparent)
                                .clickable { selectedMenu = index },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (active) Bronze else TextPrimary.copy(alpha = 0.8f),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Bronze)
                        .clickable { },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = null,
                        tint = BgDark,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(20.dp))

            // Ana İçerik Alanı
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Üst Bölüm: Aktif Medya + Hız Kadranı + Saat
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Sol-Orta: Kaynak Bilgisi ve Kontroller
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = activeItem.category.uppercase(Locale("tr", "TR")),
                            color = Bronze,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.5.sp
                        )
                        Text(
                            text = activeItem.title,
                            color = TextPrimary,
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (isPlaying) Bronze else TextMuted)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isPlaying) "OYNATILIYOR" else "HAZIR",
                                color = TextMuted,
                                fontSize = 13.sp,
                                letterSpacing = 1.2.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            ControlCircle(Icons.Filled.SkipPrevious, size = 48, filled = false) {
                                val idx = items.indexOf(activeItem)
                                activeItem = items[(idx - 1 + items.size) % items.size]
                            }
                            ControlCircle(
                                icon = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                size = 64,
                                filled = true
                            ) { isPlaying = !isPlaying }
                            ControlCircle(Icons.Filled.SkipNext, size = 48, filled = false) {
                                val idx = items.indexOf(activeItem)
                                activeItem = items[(idx + 1) % items.size]
                            }
                        }
                    }

                    // Sağ: Hız Kadranı
                    SpeedGauge(
                        speed = 0,
                        modifier = Modifier.size(185.dp)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    // En Sağ Üst: Arabada aç & Saat
                    Column(
                        modifier = Modifier.fillMaxHeight(),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .border(1.dp, TextPrimary.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
                                .background(Color(0xFF1A1512))
                                .clickable { }
                                .padding(horizontal = 16.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = "Arabada aç",
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = currentTime,
                            color = TextPrimary,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Alt Bölüm: Kaldığın Yerden Kartları
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Kaldığın yerden",
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(items) { item ->
                            val selected = item.id == activeItem.id
                            MediaCard(item = item, selected = selected) {
                                activeItem = item
                                isPlaying = true
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ControlCircle(
    icon: ImageVector,
    size: Int,
    filled: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(if (filled) Bronze else BronzeSoft.copy(alpha = 0.45f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (filled) BgDark else TextPrimary,
            modifier = Modifier.size((size * 0.45f).dp)
        )
    }
}

@Composable
private fun MediaCard(
    item: MediaItem,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(142.dp)
            .height(92.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceCard)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) Bronze else Color(0xFF2D251F),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = null,
            tint = Bronze,
            modifier = Modifier.size(24.dp)
        )
        Column {
            Text(text = item.category, color = TextMuted, fontSize = 11.sp)
            Text(
                text = item.title,
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun SpeedGauge(speed: Int, modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 4.dp.toPx()
            val radius = size.minDimension / 2f - 12.dp.toPx()
            val center = Offset(size.width / 2f, size.height / 2f)

            drawArc(
                color = Color(0xFF3A3029),
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            val tickCount = 24
            for (i in 0..tickCount) {
                val angleDeg = 135.0 + (270.0 / tickCount) * i
                val angleRad = angleDeg * PI / 180.0
                val inner = radius - if (i % 4 == 0) 10.dp.toPx() else 6.dp.toPx()
                val start = Offset(
                    center.x + (inner * cos(angleRad)).toFloat(),
                    center.y + (inner * sin(angleRad)).toFloat()
                )
                val end = Offset(
                    center.x + (radius * cos(angleRad)).toFloat(),
                    center.y + (radius * sin(angleRad)).toFloat()
                )
                drawLine(
                    color = if (i >= 20) Color(0xFFD96A3A) else Bronze.copy(alpha = 0.65f),
                    start = start,
                    end = end,
                    strokeWidth = if (i % 4 == 0) 2.dp.toPx() else 1.dp.toPx()
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = speed.toString(),
                color = TextPrimary,
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "km/h",
                color = Bronze,
                fontSize = 13.sp
            )
        }
    }
}

private fun getClockString(): String {
    return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
}
