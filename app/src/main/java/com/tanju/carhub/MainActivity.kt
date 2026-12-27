package com.tanju.carhub

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

private val BgDark = Color(0xFF0E0B09)
private val SurfaceCard = Color(0xFF1E1916)
private val Bronze = Color(0xFFD7B192)
private val BronzeSoft = Color(0xFF5A4535)
private val TextPrimary = Color(0xFFF6EFE9)
private val TextMuted = Color(0xFF9C8F85)

private const val PREFS_NAME = "tanju_auto_prefs"
private const val KEY_LAST_TV_NAME = "last_tv_name"
private const val KEY_LAST_TV_URL = "last_tv_url"

data class TvChannel(
    val name: String,
    val url: String
)

private val TvChannels = listOf(
    TvChannel("TRT 1", "https://www.trtizle.com/canli/tv/trt-1"),
    TvChannel("Kanal D", "https://www.kanald.com.tr/canli-yayin"),
    TvChannel("ATV", "https://www.atv.com.tr/canli-yayin"),
    TvChannel("Show TV", "https://www.showtv.com.tr/canli-yayin"),
    TvChannel("Star TV", "https://www.startv.com.tr/canli-yayin"),
    TvChannel("NOW", "https://www.nowtv.com.tr/canli-yayin"),
    TvChannel("TV8", "https://www.tv8.com.tr/canli-yayin"),
    TvChannel("NTV", "https://www.ntv.com.tr/canli-yayin/ntv"),
    TvChannel("Habertürk", "https://www.haberturk.com/canliyayin")
)

data class MediaItem(
    val id: String,
    val category: String,
    val title: String,
    val icon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Tam ekran araç görünümü (durum çubuğu ve gezinme çubuğunu gizle)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        setContent {
            TanjuAutoScreen()
        }
    }
}

@Composable
fun TanjuAutoScreen() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }

    var lastTvName by remember {
        mutableStateOf(prefs.getString(KEY_LAST_TV_NAME, "Canlı TV") ?: "Canlı TV")
    }
    var lastTvUrl by remember {
        mutableStateOf(prefs.getString(KEY_LAST_TV_URL, "") ?: "")
    }

    val items = remember(lastTvName) {
        listOf(
            MediaItem("tv", "Ulusal", lastTvName, Icons.Filled.LiveTv),
            MediaItem("yt", "YouTube", "YouTube", Icons.Filled.PlayArrow),
            MediaItem("music", "Türkçe", "Müzik", Icons.Filled.MusicNote),
            MediaItem("phone", "Telefon", "Medya", Icons.Filled.PermMedia),
            MediaItem("radio", "Canlı", "Radyo", Icons.Filled.GraphicEq)
        )
    }

    var selectedMenu by remember { mutableIntStateOf(0) }
    var activeId by remember { mutableStateOf("tv") }
    val activeItem = items.find { it.id == activeId } ?: items.first()
    var isPlaying by remember { mutableStateOf(false) }
    var currentTime by remember { mutableStateOf(getClockString()) }

    var showTvPicker by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }

    var currentSpeed by remember { mutableIntStateOf(0) }
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasLocationPermission = granted
    }

    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    // Canlı GPS hız takibi
    DisposableEffect(hasLocationPermission) {
        val locationManager =
            context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                val kmh = if (location.hasSpeed()) {
                    (location.speed * 3.6f).roundToInt().coerceIn(0, 240)
                } else {
                    0
                }
                currentSpeed = kmh
            }
        }

        if (hasLocationPermission) {
            startGpsUpdates(locationManager, listener)
        }

        onDispose {
            try {
                locationManager.removeUpdates(listener)
            } catch (_: Exception) {
            }
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = getClockString()
            delay(15_000L)
        }
    }

    fun launchItem(item: MediaItem) {
        when (item.id) {
            "tv" -> {
                if (lastTvUrl.isNotBlank()) {
                    openUrl(context, lastTvUrl)
                } else {
                    showTvPicker = true
                }
            }
            "yt" -> openYouTube(context)
            "music" -> openMusic(context)
            "phone" -> openGallery(context)
            "radio" -> openUrl(context, "https://www.kralmuzik.com.tr/radyo/kral-pop")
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
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            // Sol Menü Çubuğu
            Column(
                modifier = Modifier
                    .width(50.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(25.dp))
                    .background(Color(0xFF16120F))
                    .border(1.dp, Color(0xFF2B231D), RoundedCornerShape(25.dp))
                    .padding(vertical = 8.dp),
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
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceEvenly
                ) {
                    menuIcons.forEachIndexed { index, icon ->
                        val active = selectedMenu == index
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) Bronze.copy(alpha = 0.25f) else Color.Transparent)
                                .clickable {
                                    selectedMenu = index
                                    when (index) {
                                        0 -> Unit
                                        1 -> {
                                            activeId = "tv"
                                            showTvPicker = true
                                        }
                                        2 -> {
                                            activeId = "yt"
                                            openYouTube(context)
                                        }
                                        3 -> {
                                            activeId = "music"
                                            openMusic(context)
                                        }
                                        4 -> {
                                            activeId = "phone"
                                            openGallery(context)
                                        }
                                        5 -> {
                                            activeId = "radio"
                                            openUrl(context, "https://www.kralmuzik.com.tr/radyo/kral-pop")
                                        }
                                        6 -> openUrl(context, "https://www.google.com")
                                        7 -> showSettings = true
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (active) Bronze else TextPrimary.copy(alpha = 0.85f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Bronze)
                        .clickable { openVoiceCommand(context) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Mic,
                        contentDescription = null,
                        tint = BgDark,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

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
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = activeItem.category.uppercase(Locale("tr", "TR")),
                            color = Bronze,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 1.5.sp
                        )
                        Text(
                            text = activeItem.title,
                            color = TextPrimary,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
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
                                fontSize = 12.sp,
                                letterSpacing = 1.2.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            ControlCircle(Icons.Filled.SkipPrevious, size = 44, filled = false) {
                                val idx = items.indexOfFirst { it.id == activeId }.coerceAtLeast(0)
                                activeId = items[(idx - 1 + items.size) % items.size].id
                            }
                            ControlCircle(
                                icon = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                size = 58,
                                filled = true
                            ) {
                                isPlaying = !isPlaying
                                if (isPlaying) launchItem(activeItem)
                            }
                            ControlCircle(Icons.Filled.SkipNext, size = 44, filled = false) {
                                val idx = items.indexOfFirst { it.id == activeId }.coerceAtLeast(0)
                                activeId = items[(idx + 1) % items.size].id
                            }
                        }
                    }

                    // Sağ: Canlı GPS Hız Kadranı
                    SpeedGauge(
                        speed = currentSpeed,
                        modifier = Modifier.size(175.dp)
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
                                .clickable {
                                    Toast.makeText(
                                        context,
                                        "Android Auto için telefonu araca bağlayın",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = "Arabada aç",
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = currentTime,
                            color = TextPrimary,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Alt Bölüm: 5 Kartın Tamamı
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Kaldığın yerden",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items.forEach { item ->
                            val selected = item.id == activeId
                            MediaCard(
                                item = item,
                                selected = selected,
                                modifier = Modifier.weight(1f)
                            ) {
                                activeId = item.id
                                isPlaying = true
                                launchItem(item)
                            }
                        }
                    }
                }
            }
        }
    }

    // TV Kanal Seçim Penceresi
    if (showTvPicker) {
        AlertDialog(
            onDismissRequest = { showTvPicker = false },
            containerColor = SurfaceCard,
            titleContentColor = TextPrimary,
            title = {
                Text(
                    text = "Canlı TV Kanalı Seç",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(170.dp)
                ) {
                    items(TvChannels) { channel ->
                        val isCurrent = channel.name == lastTvName
                        Box(
                            modifier = Modifier
                                .height(46.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isCurrent) Bronze else Color(0xFF2B231D))
                                .clickable {
                                    lastTvName = channel.name
                                    lastTvUrl = channel.url
                                    prefs.edit()
                                        .putString(KEY_LAST_TV_NAME, channel.name)
                                        .putString(KEY_LAST_TV_URL, channel.url)
                                        .apply()
                                    activeId = "tv"
                                    isPlaying = true
                                    showTvPicker = false
                                    openUrl(context, channel.url)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = channel.name,
                                color = if (isCurrent) BgDark else TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTvPicker = false }) {
                    Text("Kapat", color = Bronze)
                }
            }
        )
    }

    // Ayarlar Penceresi
    if (showSettings) {
        AlertDialog(
            onDismissRequest = { showSettings = false },
            containerColor = SurfaceCard,
            titleContentColor = TextPrimary,
            textContentColor = TextMuted,
            title = {
                Text(
                    text = "Tanju Auto Ayarları",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "GPS Durumu: ${if (hasLocationPermission) "Aktif" else "İzin Bekleniyor"}",
                        color = TextPrimary,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Son TV Kanalı: $lastTvName",
                        color = TextPrimary,
                        fontSize = 14.sp
                    )
                    if (!hasLocationPermission) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Bronze)
                                .clickable {
                                    permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                                }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text("GPS İzni Ver", color = BgDark, fontWeight = FontWeight.Bold)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .border(1.dp, Bronze, RoundedCornerShape(10.dp))
                            .clickable {
                                lastTvName = "Canlı TV"
                                lastTvUrl = ""
                                prefs.edit().clear().apply()
                                Toast.makeText(context, "Son TV kanalı sıfırlandı", Toast.LENGTH_SHORT).show()
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text("Son TV Kanalını Sıfırla", color = Bronze, fontSize = 13.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSettings = false }) {
                    Text("Tamam", color = Bronze)
                }
            }
        )
    }
}

@SuppressLint("MissingPermission")
private fun startGpsUpdates(locationManager: LocationManager, listener: LocationListener) {
    try {
        if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            locationManager.requestLocationUpdates(
                LocationManager.GPS_PROVIDER,
                500L,
                0f,
                listener
            )
        }
        if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
            locationManager.requestLocationUpdates(
                LocationManager.NETWORK_PROVIDER,
                1500L,
                0f,
                listener
            )
        }
    } catch (_: Exception) {
    }
}

private fun openUrl(context: Context, url: String) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "Bağlantı açılamadı", Toast.LENGTH_SHORT).show()
    }
}

private fun openYouTube(context: Context) {
    val pm = context.packageManager
    val candidates = listOf(
        "app.revanced.android.youtube",
        "com.google.android.youtube"
    )
    for (pkg in candidates) {
        val launchIntent = pm.getLaunchIntentForPackage(pkg)
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
            return
        }
    }
    openUrl(context, "https://m.youtube.com")
}

private fun openMusic(context: Context) {
    try {
        val intent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_APP_MUSIC)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        openUrl(context, "https://music.youtube.com")
    }
}

private fun openGallery(context: Context) {
    try {
        val intent = Intent(Intent.ACTION_VIEW, MediaStore.Images.Media.EXTERNAL_CONTENT_URI).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "Medya uygulaması bulunamadı", Toast.LENGTH_SHORT).show()
    }
}

private fun openVoiceCommand(context: Context) {
    try {
        val intent = Intent(RecognizerIntent.ACTION_WEB_SEARCH).apply {
            putExtra(
                RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
            )
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "Sesli komut açılamadı", Toast.LENGTH_SHORT).show()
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
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .height(84.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceCard)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) Bronze else Color(0xFF2D251F),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable { onClick() }
            .padding(10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = null,
            tint = Bronze,
            modifier = Modifier.size(22.dp)
        )
        Column {
            Text(text = item.category, color = TextMuted, fontSize = 10.sp)
            Text(
                text = item.title,
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SpeedGauge(speed: Int, modifier: Modifier = Modifier) {
    val progress = (speed / 240f).coerceIn(0f, 1f)
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 5.dp.toPx()
            val radius = size.minDimension / 2f - 10.dp.toPx()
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

            if (progress > 0f) {
                drawArc(
                    color = Bronze,
                    startAngle = 135f,
                    sweepAngle = 270f * progress,
                    useCenter = false,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2, radius * 2),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }

            val tickCount = 24
            for (i in 0..tickCount) {
                val angleDeg = 135.0 + (270.0 / tickCount) * i
                val angleRad = angleDeg * PI / 180.0
                val inner = radius - if (i % 4 == 0) 9.dp.toPx() else 5.dp.toPx()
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
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "km/h",
                color = Bronze,
                fontSize = 12.sp
            )
        }
    }
}

private fun getClockString(): String {
    return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
}
