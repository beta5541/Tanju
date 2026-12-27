package com.tanju.carhub

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.speech.RecognizerIntent
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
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
private val SurfaceSoft = Color(0xFF28211C)
private val Bronze = Color(0xFFD7B192)
private val BronzeSoft = Color(0xFF5A4535)
private val TextPrimary = Color(0xFFF6EFE9)
private val TextMuted = Color(0xFF9C8F85)

private const val PREFS_NAME = "tanju_auto_prefs"
private const val KEY_LAST_TV_NAME = "last_tv_name"
private const val KEY_LAST_TV_URL = "last_tv_url"
private const val KEY_FAV_RADIOS = "fav_radios"

enum class NavTab {
    HOME, RADIO, MUSIC, TV, YOUTUBE, MEDIA, WEB, SETTINGS
}

data class TvChannel(val name: String, val category: String, val url: String)
data class RadioStation(val id: String, val name: String, val subtitle: String, val webUrl: String)
data class LocalAudio(val id: Long, val title: String, val artist: String, val durationMs: Long, val uri: Uri)
data class HomeCardItem(val tab: NavTab, val category: String, val title: String, val icon: ImageVector)

private val TvChannels = listOf(
    TvChannel("TRT 1", "Ulusal", "https://www.trtizle.com/canli/tv/trt-1"),
    TvChannel("Kanal D", "Ulusal", "https://www.kanald.com.tr/canli-yayin"),
    TvChannel("ATV", "Ulusal", "https://www.atv.com.tr/canli-yayin"),
    TvChannel("Show TV", "Ulusal", "https://www.showtv.com.tr/canli-yayin"),
    TvChannel("Star TV", "Ulusal", "https://www.startv.com.tr/canli-yayin"),
    TvChannel("NOW", "Ulusal", "https://www.nowtv.com.tr/canli-yayin"),
    TvChannel("TV8", "Ulusal", "https://www.tv8.com.tr/canli-yayin"),
    TvChannel("TRT Haber", "Haber", "https://www.trtizle.com/canli/tv/trt-haber"),
    TvChannel("NTV", "Haber", "https://www.ntv.com.tr/canli-yayin/ntv"),
    TvChannel("Habertürk", "Haber", "https://www.haberturk.com/canliyayin"),
    TvChannel("CNN Türk", "Haber", "https://www.cnnturk.com/canli-yayin"),
    TvChannel("A Haber", "Haber", "https://www.ahaber.com.tr/webtv/canli-yayin")
)

private val RadioStations = listOf(
    RadioStation("r1", "Radyo-1", "TRT Radyo", "https://www.trt.net.tr/radyo/radyo-1"),
    RadioStation("r2", "TRT FM", "TRT Radyo", "https://www.trt.net.tr/radyo/trt-fm"),
    RadioStation("r3", "TRT Radyo 3", "TRT Radyo", "https://www.trt.net.tr/radyo/radyo-3"),
    RadioStation("r4", "TRT Nağme", "TRT Radyo", "https://www.trt.net.tr/radyo/trt-nagme"),
    RadioStation("r5", "TRT Türkü", "TRT Radyo", "https://www.trt.net.tr/radyo/trt-turku"),
    RadioStation("r6", "Kral Pop", "Pop", "https://www.kralmuzik.com.tr/radyo/kral-pop"),
    RadioStation("r7", "Kral FM", "Arabesk / Fantezi", "https://www.kralmuzik.com.tr/radyo/kral-fm"),
    RadioStation("r8", "PowerTürk", "Pop", "https://www.powerapp.com.tr/powerturk"),
    RadioStation("r9", "Süper FM", "Türkçe Pop", "https://karnaval.com/radyolar/superfm"),
    RadioStation("r10", "Metro FM", "Yabancı Pop", "https://karnaval.com/radyolar/metrofm"),
    RadioStation("r11", "JoyTürk", "Türkçe Slow", "https://karnaval.com/radyolar/joyturk")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).apply {
            hide(WindowInsetsCompat.Type.systemBars())
            systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }

        setContent {
            TanjuAutoApp()
        }
    }
}

@Composable
fun TanjuAutoApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }

    var activeTab by remember { mutableStateOf(NavTab.HOME) }
    var currentTime by remember { mutableStateOf(getClockString()) }

    var lastTvName by remember {
        mutableStateOf(prefs.getString(KEY_LAST_TV_NAME, "Canlı TV") ?: "Canlı TV")
    }
    var lastTvUrl by remember {
        mutableStateOf(prefs.getString(KEY_LAST_TV_URL, TvChannels.first().url) ?: TvChannels.first().url)
    }
    var favRadios by remember {
        mutableStateOf(prefs.getStringSet(KEY_FAV_RADIOS, emptySet())?.toSet() ?: emptySet())
    }
    var activeRadio by remember { mutableStateOf(RadioStations.first()) }
    var isRadioPlaying by remember { mutableStateOf(false) }

    var selectedMusicService by remember { mutableStateOf("ytmusic") }
    var webUrl by remember { mutableStateOf("https://www.google.com") }

    var currentSpeed by remember { mutableIntStateOf(0) }
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val audioPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, audioPermission) == PackageManager.PERMISSION_GRANTED
        )
    }

    var localTracks by remember { mutableStateOf<List<LocalAudio>>(emptyList()) }
    var activeTrack by remember { mutableStateOf<LocalAudio?>(null) }
    var isTrackPlaying by remember { mutableStateOf(false) }
    var trackPositionMs by remember { mutableIntStateOf(0) }
    var trackDurationMs by remember { mutableIntStateOf(0) }

    val mediaPlayer = remember { MediaPlayer() }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> hasLocationPermission = granted }

    val audioLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasAudioPermission = granted
        if (granted) {
            localTracks = loadLocalAudio(context)
            if (activeTrack == null) activeTrack = localTracks.firstOrNull()
        }
    }

    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
            locationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
        if (hasAudioPermission) {
            localTracks = loadLocalAudio(context)
            activeTrack = localTracks.firstOrNull()
        }
    }

    DisposableEffect(hasLocationPermission) {
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                currentSpeed = if (location.hasSpeed()) {
                    (location.speed * 3.6f).roundToInt().coerceIn(0, 240)
                } else 0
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
            if (isTrackPlaying) {
                try {
                    trackPositionMs = mediaPlayer.currentPosition
                    trackDurationMs = mediaPlayer.duration.coerceAtLeast(0)
                } catch (_: Exception) {
                }
            }
            delay(1_000L)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                mediaPlayer.release()
            } catch (_: Exception) {
            }
        }
    }

    fun playLocalTrack(track: LocalAudio) {
        try {
            mediaPlayer.reset()
            mediaPlayer.setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            mediaPlayer.setDataSource(context, track.uri)
            mediaPlayer.prepare()
            mediaPlayer.start()
            activeTrack = track
            trackDurationMs = mediaPlayer.duration.coerceAtLeast(0)
            trackPositionMs = 0
            isTrackPlaying = true
            isRadioPlaying = false
            mediaPlayer.setOnCompletionListener { isTrackPlaying = false }
        } catch (_: Exception) {
            Toast.makeText(context, "Ses dosyası oynatılamadı", Toast.LENGTH_SHORT).show()
        }
    }

    fun toggleTrackPlayback() {
        val current = activeTrack ?: return
        if (isTrackPlaying) {
            try {
                mediaPlayer.pause()
                isTrackPlaying = false
            } catch (_: Exception) {
            }
        } else {
            if (trackPositionMs > 0) {
                try {
                    mediaPlayer.start()
                    isTrackPlaying = true
                } catch (_: Exception) {
                    playLocalTrack(current)
                }
            } else {
                playLocalTrack(current)
            }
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
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            SidebarNav(
                activeTab = activeTab,
                onSelect = { tab ->
                    activeTab = tab
                    if (tab == NavTab.MEDIA && !hasAudioPermission) {
                        audioLauncher.launch(audioPermission)
                    }
                },
                onMicClick = { openVoiceCommand(context) }
            )

            Spacer(modifier = Modifier.width(12.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                when (activeTab) {
                    NavTab.HOME -> HomeDashboard(
                        lastTvName = lastTvName,
                        currentTime = currentTime,
                        speed = currentSpeed,
                        isPlaying = isTrackPlaying || isRadioPlaying,
                        onOpenTab = { tab ->
                            activeTab = tab
                            if (tab == NavTab.MEDIA && !hasAudioPermission) {
                                audioLauncher.launch(audioPermission)
                            }
                        },
                        onTogglePlay = {
                            if (activeTrack != null) {
                                toggleTrackPlayback()
                            } else {
                                activeTab = NavTab.TV
                            }
                        }
                    )

                    NavTab.RADIO -> RadioInAppScreen(
                        stations = RadioStations,
                        activeStation = activeRadio,
                        isPlaying = isRadioPlaying,
                        favorites = favRadios,
                        onSelectStation = { st ->
                            activeRadio = st
                            isRadioPlaying = true
                            if (isTrackPlaying) {
                                try {
                                    mediaPlayer.pause()
                                    isTrackPlaying = false
                                } catch (_: Exception) {
                                }
                            }
                        },
                        onTogglePlay = { isRadioPlaying = !isRadioPlaying },
                        onToggleFav = { id ->
                            val updated = if (favRadios.contains(id)) favRadios - id else favRadios + id
                            favRadios = updated
                            prefs.edit().putStringSet(KEY_FAV_RADIOS, updated).apply()
                        }
                    )

                    NavTab.MUSIC -> MusicInAppScreen(
                        selectedService = selectedMusicService,
                        onSelectService = { service -> selectedMusicService = service }
                    )

                    NavTab.TV -> TvInAppScreen(
                        selectedChannelName = lastTvName,
                        currentUrl = lastTvUrl,
                        onSelectChannel = { ch ->
                            lastTvName = ch.name
                            lastTvUrl = ch.url
                            prefs.edit()
                                .putString(KEY_LAST_TV_NAME, ch.name)
                                .putString(KEY_LAST_TV_URL, ch.url)
                                .apply()
                        }
                    )

                    NavTab.YOUTUBE -> EmbeddedWebScreen(
                        title = "YouTube",
                        url = "https://m.youtube.com",
                        showUrlBar = false
                    )

                    NavTab.MEDIA -> MediaInAppScreen(
                        hasPermission = hasAudioPermission,
                        tracks = localTracks,
                        activeTrack = activeTrack,
                        isPlaying = isTrackPlaying,
                        positionMs = trackPositionMs,
                        durationMs = trackDurationMs,
                        onRequestPermission = { audioLauncher.launch(audioPermission) },
                        onSelectTrack = { playLocalTrack(it) },
                        onTogglePlay = { toggleTrackPlayback() },
                        onPrev = {
                            val idx = localTracks.indexOfFirst { it.id == activeTrack?.id }
                            if (idx > 0) playLocalTrack(localTracks[idx - 1])
                        },
                        onNext = {
                            val idx = localTracks.indexOfFirst { it.id == activeTrack?.id }
                            if (idx >= 0 && idx < localTracks.lastIndex) playLocalTrack(localTracks[idx + 1])
                        },
                        onSeek = { ms ->
                            try {
                                mediaPlayer.seekTo(ms)
                                trackPositionMs = ms
                            } catch (_: Exception) {
                            }
                        }
                    )

                    NavTab.WEB -> EmbeddedWebScreen(
                        title = "Web Tarayıcı",
                        url = webUrl,
                        showUrlBar = true
                    )

                    NavTab.SETTINGS -> SettingsInAppScreen(
                        hasLocationPermission = hasLocationPermission,
                        hasAudioPermission = hasAudioPermission,
                        lastTvName = lastTvName,
                        favCount = favRadios.size,
                        onRequestLocation = { locationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) },
                        onRequestAudio = { audioLauncher.launch(audioPermission) },
                        onResetTv = {
                            lastTvName = "Canlı TV"
                            lastTvUrl = TvChannels.first().url
                            prefs.edit().remove(KEY_LAST_TV_NAME).remove(KEY_LAST_TV_URL).apply()
                            Toast.makeText(context, "Son TV kanalı sıfırlandı", Toast.LENGTH_SHORT).show()
                        },
                        onResetFavs = {
                            favRadios = emptySet()
                            prefs.edit().remove(KEY_FAV_RADIOS).apply()
                            Toast.makeText(context, "Radyo favorileri temizlendi", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun SidebarNav(
    activeTab: NavTab,
    onSelect: (NavTab) -> Unit,
    onMicClick: () -> Unit
) {
    val entries = listOf(
        NavTab.HOME to Icons.Filled.Home,
        NavTab.RADIO to Icons.Filled.GraphicEq,
        NavTab.MUSIC to Icons.Filled.MusicNote,
        NavTab.TV to Icons.Filled.LiveTv,
        NavTab.YOUTUBE to Icons.Filled.PlayArrow,
        NavTab.MEDIA to Icons.Filled.PermMedia,
        NavTab.WEB to Icons.Filled.Language,
        NavTab.SETTINGS to Icons.Filled.Settings
    )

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
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            entries.forEach { (tab, icon) ->
                val selected = activeTab == tab
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) Bronze.copy(alpha = 0.25f) else Color.Transparent)
                        .clickable { onSelect(tab) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (selected) Bronze else TextPrimary.copy(alpha = 0.85f),
                        modifier = Modifier.size(19.dp)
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
                .clickable { onMicClick() },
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
}

@Composable
private fun HomeDashboard(
    lastTvName: String,
    currentTime: String,
    speed: Int,
    isPlaying: Boolean,
    onOpenTab: (NavTab) -> Unit,
    onTogglePlay: () -> Unit
) {
    val cards = listOf(
        HomeCardItem(NavTab.RADIO, "Canlı", "Radyo", Icons.Filled.GraphicEq),
        HomeCardItem(NavTab.MUSIC, "Spotify / YT", "Müzik", Icons.Filled.MusicNote),
        HomeCardItem(NavTab.TV, "Ulusal", lastTvName, Icons.Filled.LiveTv),
        HomeCardItem(NavTab.YOUTUBE, "Video", "YouTube", Icons.Filled.PlayArrow),
        HomeCardItem(NavTab.MEDIA, "Telefon", "Medya", Icons.Filled.PermMedia)
    )

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "ULUSAL",
                    color = Bronze,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = lastTvName,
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
                    ControlCircle(Icons.Filled.SkipPrevious, 44, false) { onOpenTab(NavTab.RADIO) }
                    ControlCircle(if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow, 58, true) {
                        onTogglePlay()
                    }
                    ControlCircle(Icons.Filled.SkipNext, 44, false) { onOpenTab(NavTab.TV) }
                }
            }

            SpeedGauge(speed = speed, modifier = Modifier.size(175.dp))

            Spacer(modifier = Modifier.width(12.dp))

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
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("Arabada aç", color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(currentTime, color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Kaldığın yerden", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                cards.forEachIndexed { index, card ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .height(84.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(SurfaceCard)
                            .border(
                                width = if (index == 0) 1.5.dp else 1.dp,
                                color = if (index == 0) Bronze else Color(0xFF2D251F),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { onOpenTab(card.tab) }
                            .padding(10.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(card.icon, null, tint = Bronze, modifier = Modifier.size(22.dp))
                        Column {
                            Text(card.category, color = TextMuted, fontSize = 10.sp)
                            Text(
                                card.title,
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TvInAppScreen(
    selectedChannelName: String,
    currentUrl: String,
    onSelectChannel: (TvChannel) -> Unit
) {
    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(
            modifier = Modifier
                .width(175.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceCard)
                .border(1.dp, Color(0xFF2B231D), RoundedCornerShape(16.dp))
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "TV Kanalları",
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(TvChannels) { ch ->
                    val active = ch.name == selectedChannelName
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (active) Bronze else SurfaceSoft)
                            .clickable { onSelectChannel(ch) }
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ch.name,
                                color = if (active) BgDark else TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = ch.category,
                                color = if (active) BgDark.copy(alpha = 0.75f) else TextMuted,
                                fontSize = 10.sp
                            )
                        }
                        Icon(
                            imageVector = Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = if (active) BgDark else Bronze,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFF2B231D), RoundedCornerShape(16.dp))
        ) {
            EmbeddedWebView(url = currentUrl, modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun MusicInAppScreen(
    selectedService: String,
    onSelectService: (String) -> Unit
) {
    val activeUrl = if (selectedService == "spotify") {
        "https://open.spotify.com"
    } else {
        "https://music.youtube.com"
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Müzik",
                color = TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(end = 6.dp)
            )
            MusicServiceChip(
                label = "Spotify",
                icon = Icons.Filled.GraphicEq,
                selected = selectedService == "spotify",
                onClick = { onSelectService("spotify") },
                modifier = Modifier.weight(1f)
            )
            MusicServiceChip(
                label = "YouTube Music",
                icon = Icons.Filled.PlayArrow,
                selected = selectedService == "ytmusic",
                onClick = { onSelectService("ytmusic") },
                modifier = Modifier.weight(1f)
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFF2B231D), RoundedCornerShape(16.dp))
        ) {
            EmbeddedWebView(
                url = activeUrl,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun MusicServiceChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(44.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(if (selected) Bronze else SurfaceCard)
            .border(1.dp, if (selected) Bronze else Color(0xFF2E2620), RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) BgDark else Bronze,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            color = if (selected) BgDark else TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
    }
}

@Composable
private fun MediaInAppScreen(
    hasPermission: Boolean,
    tracks: List<LocalAudio>,
    activeTrack: LocalAudio?,
    isPlaying: Boolean,
    positionMs: Int,
    durationMs: Int,
    onRequestPermission: () -> Unit,
    onSelectTrack: (LocalAudio) -> Unit,
    onTogglePlay: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onSeek: (Int) -> Unit
) {
    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(modifier = Modifier.weight(1.3f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(Bronze.copy(alpha = 0.25f))
                        .border(1.dp, Bronze, RoundedCornerShape(18.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text("Telefonum", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
                if (!hasPermission) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(Bronze)
                            .clickable { onRequestPermission() }
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text("Ses İzni Ver", color = BgDark, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (tracks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(16.dp))
                        .background(SurfaceCard),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (hasPermission) "Telefonda ses dosyası bulunamadı" else "Şarkıları listelemek için Ses İzni verin",
                        color = TextMuted,
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(tracks) { track ->
                        val active = track.id == activeTrack?.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) SurfaceSoft else SurfaceCard)
                                .border(1.dp, if (active) Bronze else Color(0xFF2B231D), RoundedCornerShape(14.dp))
                                .clickable { onSelectTrack(track) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF2A221C)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.MusicNote, null, tint = Bronze, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    track.title,
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    track.artist,
                                    color = TextMuted,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(formatMs(track.durationMs), color = TextMuted, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(0.9f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(20.dp))
                .background(SurfaceCard)
                .border(1.dp, Color(0xFF2E2620), RoundedCornerShape(20.dp))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF2A2420)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.MusicNote, null, tint = TextPrimary, modifier = Modifier.size(34.dp))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    activeTrack?.title ?: "Bir şarkı seç",
                    color = TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    activeTrack?.artist ?: "Telefondaki müzik",
                    color = TextMuted,
                    fontSize = 12.sp
                )
            }
            Column(modifier = Modifier.fillMaxWidth()) {
                Slider(
                    value = if (durationMs > 0) positionMs.toFloat() / durationMs else 0f,
                    onValueChange = { frac -> onSeek((frac * durationMs).toInt()) },
                    colors = SliderDefaults.colors(
                        thumbColor = Bronze,
                        activeTrackColor = Bronze,
                        inactiveTrackColor = Color(0xFF3A3029)
                    )
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(formatMs(positionMs.toLong()), color = TextMuted, fontSize = 11.sp)
                    Text(formatMs(durationMs.toLong()), color = TextMuted, fontSize = 11.sp)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                ControlCircle(Icons.Filled.SkipPrevious, 42, false, onPrev)
                ControlCircle(if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow, 54, true, onTogglePlay)
                ControlCircle(Icons.Filled.SkipNext, 42, false, onNext)
            }
        }
    }
}

@Composable
private fun RadioInAppScreen(
    stations: List<RadioStation>,
    activeStation: RadioStation,
    isPlaying: Boolean,
    favorites: Set<String>,
    onSelectStation: (RadioStation) -> Unit,
    onTogglePlay: () -> Unit,
    onToggleFav: (String) -> Unit
) {
    var search by remember { mutableStateOf("") }
    var showFavsOnly by remember { mutableStateOf(false) }

    val filtered = stations.filter { st ->
        (!showFavsOnly || favorites.contains(st.id)) &&
            st.name.contains(search, ignoreCase = true)
    }

    Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(modifier = Modifier.weight(1.3f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Radyo ara", color = TextMuted, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Filled.Search, null, tint = TextMuted) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Bronze,
                    unfocusedBorderColor = Color(0xFF332B24),
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary
                ),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (!showFavsOnly) Bronze.copy(alpha = 0.25f) else SurfaceCard)
                        .border(1.dp, if (!showFavsOnly) Bronze else Color(0xFF2D251F), RoundedCornerShape(18.dp))
                        .clickable { showFavsOnly = false }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("Tümü", color = TextPrimary, fontSize = 12.sp)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (showFavsOnly) Bronze.copy(alpha = 0.25f) else SurfaceCard)
                        .border(1.dp, if (showFavsOnly) Bronze else Color(0xFF2D251F), RoundedCornerShape(18.dp))
                        .clickable { showFavsOnly = true }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Text("Favoriler", color = TextPrimary, fontSize = 12.sp)
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filtered) { st ->
                    val selected = st.id == activeStation.id
                    Column(
                        modifier = Modifier
                            .height(82.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) SurfaceSoft else SurfaceCard)
                            .border(1.dp, if (selected) Bronze else Color(0xFF2B231D), RoundedCornerShape(14.dp))
                            .clickable { onSelectStation(st) }
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Filled.Radio, null, tint = Bronze, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(st.name, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(0.9f)
                .fillMaxHeight()
                .clip(RoundedCornerShape(20.dp))
                .background(SurfaceCard)
                .border(1.dp, Color(0xFF2E2620), RoundedCornerShape(20.dp))
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = if (isPlaying) "● CANLI" else "HAZIR",
                    color = if (isPlaying) Color(0xFFD96A3A) else TextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = if (favorites.contains(activeStation.id)) Icons.Filled.Star else Icons.Filled.StarBorder,
                    contentDescription = null,
                    tint = Bronze,
                    modifier = Modifier.size(22.dp).clickable { onToggleFav(activeStation.id) }
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(activeStation.name, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(activeStation.subtitle, color = TextMuted, fontSize = 12.sp)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 6.dp)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                if (isPlaying) {
                    EmbeddedWebView(url = activeStation.webUrl, modifier = Modifier.fillMaxSize())
                } else {
                    Box(modifier = Modifier.fillMaxSize().background(Color(0xFF14110E)), contentAlignment = Alignment.Center) {
                        Text("Oynat'a basın", color = TextMuted, fontSize = 12.sp)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
                ControlCircle(Icons.Filled.SkipPrevious, 40, false) {
                    val idx = stations.indexOfFirst { it.id == activeStation.id }.coerceAtLeast(0)
                    onSelectStation(stations[(idx - 1 + stations.size) % stations.size])
                }
                ControlCircle(if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow, 50, true, onTogglePlay)
                ControlCircle(Icons.Filled.SkipNext, 40, false) {
                    val idx = stations.indexOfFirst { it.id == activeStation.id }.coerceAtLeast(0)
                    onSelectStation(stations[(idx + 1) % stations.size])
                }
            }
        }
    }
}

@Composable
private fun EmbeddedWebScreen(
    title: String,
    url: String,
    showUrlBar: Boolean
) {
    var inputUrl by remember(url) { mutableStateOf(url) }
    var currentUrl by remember(url) { mutableStateOf(url) }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (showUrlBar) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = inputUrl,
                    onValueChange = { inputUrl = it },
                    placeholder = { Text(title, color = TextMuted, fontSize = 12.sp) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Bronze,
                        unfocusedBorderColor = Color(0xFF332B24),
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Bronze)
                        .clickable {
                            currentUrl = if (inputUrl.startsWith("http")) inputUrl else "https://$inputUrl"
                        }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text("Git", color = BgDark, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .border(1.dp, Color(0xFF2B231D), RoundedCornerShape(16.dp))
        ) {
            EmbeddedWebView(url = currentUrl, modifier = Modifier.fillMaxSize())
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun EmbeddedWebView(url: String, modifier: Modifier = Modifier) {
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                settings.mediaPlaybackRequiresUserGesture = false
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true
                webChromeClient = WebChromeClient()
                webViewClient = object : WebViewClient() {
                    override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                        return false
                    }
                }
                loadUrl(url)
            }
        },
        update = { webView ->
            if (webView.url != url) {
                webView.loadUrl(url)
            }
        }
    )
}

@Composable
private fun SettingsInAppScreen(
    hasLocationPermission: Boolean,
    hasAudioPermission: Boolean,
    lastTvName: String,
    favCount: Int,
    onRequestLocation: () -> Unit,
    onRequestAudio: () -> Unit,
    onResetTv: () -> Unit,
    onResetFavs: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .clip(RoundedCornerShape(20.dp))
            .background(SurfaceCard)
            .border(1.dp, Color(0xFF2E2620), RoundedCornerShape(20.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Ayarlar", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        SettingRow("GPS Hız İzni", if (hasLocationPermission) "Aktif" else "Kapalı", "İzin Ver", !hasLocationPermission, onRequestLocation)
        SettingRow("Telefon Medya İzni", if (hasAudioPermission) "Aktif" else "Kapalı", "İzin Ver", !hasAudioPermission, onRequestAudio)
        SettingRow("Son TV Kanalı", lastTvName, "Sıfırla", true, onResetTv)
        SettingRow("Favori Radyo Sayısı", favCount.toString(), "Temizle", true, onResetFavs)
    }
}

@Composable
private fun SettingRow(
    title: String,
    value: String,
    actionLabel: String,
    showAction: Boolean,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(SurfaceSoft)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(title, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(value, color = TextMuted, fontSize = 12.sp)
        }
        if (showAction) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, Bronze, RoundedCornerShape(14.dp))
                    .clickable { onAction() }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(actionLabel, color = Bronze, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun ControlCircle(icon: ImageVector, size: Int, filled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(if (filled) Bronze else BronzeSoft.copy(alpha = 0.45f))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = if (filled) BgDark else TextPrimary, modifier = Modifier.size((size * 0.45f).dp))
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
                val angleRad = (135.0 + (270.0 / tickCount) * i) * PI / 180.0
                val inner = radius - if (i % 4 == 0) 9.dp.toPx() else 5.dp.toPx()
                drawLine(
                    color = if (i >= 20) Color(0xFFD96A3A) else Bronze.copy(alpha = 0.65f),
                    start = Offset(center.x + (inner * cos(angleRad)).toFloat(), center.y + (inner * sin(angleRad)).toFloat()),
                    end = Offset(center.x + (radius * cos(angleRad)).toFloat(), center.y + (radius * sin(angleRad)).toFloat()),
                    strokeWidth = if (i % 4 == 0) 2.dp.toPx() else 1.dp.toPx()
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(speed.toString(), color = TextPrimary, fontSize = 40.sp, fontWeight = FontWeight.Bold)
            Text("km/h", color = Bronze, fontSize = 12.sp)
        }
    }
}

@SuppressLint("MissingPermission")
private fun startGpsUpdates(locationManager: LocationManager, listener: LocationListener) {
    try {
        if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 500L, 0f, listener)
        }
        if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
            locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 1500L, 0f, listener)
        }
    } catch (_: Exception) {
    }
}

private fun loadLocalAudio(context: Context): List<LocalAudio> {
    val result = mutableListOf<LocalAudio>()
    val projection = arrayOf(
        MediaStore.Audio.Media._ID,
        MediaStore.Audio.Media.TITLE,
        MediaStore.Audio.Media.ARTIST,
        MediaStore.Audio.Media.DURATION
    )
    try {
        context.contentResolver.query(
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
            projection,
            "${MediaStore.Audio.Media.IS_MUSIC} != 0",
            null,
            "${MediaStore.Audio.Media.DATE_ADDED} DESC"
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val durCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val uri = Uri.withAppendedPath(MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id.toString())
                result.add(
                    LocalAudio(
                        id = id,
                        title = cursor.getString(titleCol) ?: "İsimsiz",
                        artist = cursor.getString(artistCol) ?: "Telefondaki müzik",
                        durationMs = cursor.getLong(durCol),
                        uri = uri
                    )
                )
            }
        }
    } catch (_: Exception) {
    }
    return result
}

private fun openVoiceCommand(context: Context) {
    try {
        val intent = Intent(RecognizerIntent.ACTION_WEB_SEARCH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    } catch (_: Exception) {
        Toast.makeText(context, "Sesli komut açılamadı", Toast.LENGTH_SHORT).show()
    }
}

private fun formatMs(ms: Long): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    return String.format(Locale.getDefault(), "%d:%02d", totalSec / 60, totalSec % 60)
}

private fun getClockString(): String {
    return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
}
