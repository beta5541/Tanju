package com.tanju.carhub

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Uygulamanın tüm kişiselleştirme ayarlarını tutan veri modeli
data class MolaSettings(
    // Android Auto & Başlangıç
    val autoOpenOnCarConnect: Boolean = true,
    
    // Sürüş Güvenliği (Tamamen kapalı/serbest bırakıldı)
    val allowVideoWhileDriving: Boolean = true,
    
    // Ana Sayfa Düzeni (Mini oynatıcı, Kadran, Rüzgar, Çalanlar, Yağmurlu cam, Harita, Boş)
    val homeLayout: String = "Harita",
    val speedOffsetKmh: Int = 0, // Arabanın göstergesine uydurma (+ / -)
    
    // Ekran ve Boyutlar (Araba ve Telefon birbirinden tamamen bağımsız)
    val carSidebarScale: Int = 100,
    val carControlsScale: Int = 100,
    val phoneSidebarScale: Int = 100,
    val phoneControlsScale: Int = 100,
    
    // Tema & Renkler
    val accentColorHex: Int = Color(0xFFD4A373).toArgb(), // Varsayılan bakır tonu
    val brightness: Float = 1.0f,
    
    // TV Listeleri
    val showPresetChannels: Boolean = true,
    val showEpg: Boolean = true,
    
    // Asistan ve Direksiyon
    val voiceGreeting: Boolean = true,
    val voiceAnswer: Boolean = true,
    val steeringAction: String = "Önceki",
    val steeringPressCount: Int = 2, // 1 veya 2 kez bas
    
    // Yolculuk (Almanca anlatıcı, ezan vakti ve mil kaldırıldı)
    val journeyNarrator: Boolean = false,
    val journeyMemory: Boolean = true,
    val welcomeWeather: Boolean = true,
    val drivingAlerts: Boolean = true,
    val speedAlertLimit: Int = 110 // 110, 130, 150 km/s
)

// Ayarları cihazda saklayan ve sıfırlama/yedekleme işlemlerini yöneten sınıf
class SettingsManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("mola_plus_prefs", Context.MODE_PRIVATE)

    fun loadSettings(): MolaSettings {
        return MolaSettings(
            autoOpenOnCarConnect = prefs.getBoolean("auto_open", true),
            allowVideoWhileDriving = true, // İsteğin üzerine her zaman açık/serbest
            homeLayout = prefs.getString("home_layout", "Harita") ?: "Harita",
            speedOffsetKmh = prefs.getInt("speed_offset", 0),
            carSidebarScale = prefs.getInt("car_sidebar", 100),
            carControlsScale = prefs.getInt("car_controls", 100),
            phoneSidebarScale = prefs.getInt("phone_sidebar", 100),
            phoneControlsScale = prefs.getInt("phone_controls", 100),
            accentColorHex = prefs.getInt("accent_color", Color(0xFFD4A373).toArgb()),
            brightness = prefs.getFloat("brightness", 1.0f),
            showPresetChannels = prefs.getBoolean("preset_channels", true),
            showEpg = prefs.getBoolean("show_epg", true),
            voiceGreeting = prefs.getBoolean("voice_greeting", true),
            voiceAnswer = prefs.getBoolean("voice_answer", true),
            steeringAction = prefs.getString("steering_action", "Önceki") ?: "Önceki",
            steeringPressCount = prefs.getInt("steering_press", 2),
            journeyNarrator = prefs.getBoolean("journey_narrator", false),
            journeyMemory = prefs.getBoolean("journey_memory", true),
            welcomeWeather = prefs.getBoolean("welcome_weather", true),
            drivingAlerts = prefs.getBoolean("driving_alerts", true),
            speedAlertLimit = prefs.getInt("speed_limit", 110)
        )
    }

    fun saveSettings(s: MolaSettings) {
        prefs.edit().apply {
            putBoolean("auto_open", s.autoOpenOnCarConnect)
            putString("home_layout", s.homeLayout)
            putInt("speed_offset", s.speedOffsetKmh)
            putInt("car_sidebar", s.carSidebarScale)
            putInt("car_controls", s.carControlsScale)
            putInt("phone_sidebar", s.phoneSidebarScale)
            putInt("phone_controls", s.phoneControlsScale)
            putInt("accent_color", s.accentColorHex)
            putFloat("brightness", s.brightness)
            putBoolean("preset_channels", s.showPresetChannels)
            putBoolean("show_epg", s.showEpg)
            putBoolean("voice_greeting", s.voiceGreeting)
            putBoolean("voice_answer", s.voiceAnswer)
            putString("steering_action", s.steeringAction)
            putInt("steering_press", s.steeringPressCount)
            putBoolean("journey_narrator", s.journeyNarrator)
            putBoolean("journey_memory", s.journeyMemory)
            putBoolean("welcome_weather", s.welcomeWeather)
            putBoolean("driving_alerts", s.drivingAlerts)
            putInt("speed_limit", s.speedAlertLimit)
            apply()
        }
    }

    // "Beni unut" - Her şeyi en başa döndürür
    fun resetAll(): MolaSettings {
        prefs.edit().clear().apply()
        return MolaSettings()
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current
            val settingsManager = remember { SettingsManager(context) }
            var settings by remember { mutableStateOf(settingsManager.loadSettings()) }
            val accentColor = Color(settings.accentColorHex)

            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = accentColor,
                    background = Color(0xFF120F0E),
                    surface = Color(0xFF1E1A18),
                    onPrimary = Color.Black,
                    onBackground = Color.White,
                    onSurface = Color.White
                )
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    // 2. Parçada buraya ana uygulama arayüzü çağrılacak
                    MolaPlusApp(
                        settings = settings,
                        onSettingsChange = { newSettings ->
                            settings = newSettings
                            settingsManager.saveSettings(newSettings)
                        },
                        onResetAll = {
                            settings = settingsManager.resetAll()
                        }
                    )
                }
            }
        }
    }
}
// ================= 2. PARÇA: ARAYÜZ, SOL MENÜ VE AYARLAR =================

@Composable
fun MolaPlusApp(
    settings: MolaSettings,
    onSettingsChange: (MolaSettings) -> Unit,
    onResetAll: () -> Unit
) {
    var currentTab by remember { mutableStateOf("Web") }
    var showSettings by remember { mutableStateOf(false) }
    var settingsPage by remember { mutableStateOf("main") } // main, screen_size, color, tv_lists, assistant, examples, memory, journey, backup

    Row(modifier = Modifier.fillMaxSize().background(Color(0xFF120F0E))) {
        // Sol Kenar Çubuğu (Ölçeklendirilebilir)
        val sidebarWidth = (64 * (settings.phoneSidebarScale / 100f)).dp
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .width(sidebarWidth)
                .background(Color(0xFF1A1614))
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                IconButton(onClick = { currentTab = "Ana Sayfa" }) {
                    Icon(Icons.Default.Home, contentDescription = "Ana Sayfa", tint = if (currentTab == "Ana Sayfa") MaterialTheme.colorScheme.primary else Color.Gray)
                }
                IconButton(onClick = { currentTab = "Web" }) {
                    Icon(Icons.Default.Language, contentDescription = "Web", tint = if (currentTab == "Web") MaterialTheme.colorScheme.primary else Color.Gray)
                }
                IconButton(onClick = { currentTab = "TV" }) {
                    Icon(Icons.Default.Tv, contentDescription = "TV", tint = if (currentTab == "TV") MaterialTheme.colorScheme.primary else Color.Gray)
                }
                IconButton(onClick = { currentTab = "Müzik" }) {
                    Icon(Icons.Default.MusicNote, contentDescription = "Müzik", tint = if (currentTab == "Müzik") MaterialTheme.colorScheme.primary else Color.Gray)
                }
                IconButton(onClick = { currentTab = "Asistan" }) {
                    Icon(Icons.Default.Mic, contentDescription = "Asistan", tint = if (currentTab == "Asistan") MaterialTheme.colorScheme.primary else Color.Gray)
                }
            }
            IconButton(onClick = {
                settingsPage = "main"
                showSettings = true
            }) {
                Icon(Icons.Default.Settings, contentDescription = "Ayarlar", tint = Color.White)
            }
        }

        // Ana İçerik Alanı
        Box(modifier = Modifier.weight(1f).fillMaxHeight().padding(16.dp)) {
            when (currentTab) {
                "Web" -> WebHomeScreen(settings)
                "Ana Sayfa" -> DashboardHomeScreen(settings)
                else -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(text = "$currentTab Ekranı (Mola+)", color = Color.White, fontSize = 20.sp)
                    }
                }
            }

            // Ayarlar Penceresi (Overlay)
            if (showSettings) {
                SettingsOverlay(
                    settings = settings,
                    currentPage = settingsPage,
                    onPageChange = { settingsPage = it },
                    onSettingsChange = onSettingsChange,
                    onResetAll = {
                        onResetAll()
                        settingsPage = "main"
                    },
                    onClose = { showSettings = false }
                )
            }
        }
    }
}

@Composable
fun WebHomeScreen(settings: MolaSettings) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text("Web", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        Text("Hızlı siteler", color = Color.Gray, fontSize = 14.sp)
        Spacer(modifier = Modifier.height(8.dp))
        val sites = listOf("Google", "Haberler", "Haritalar", "Çeviri", "Vikipedi", "Hava", "NTV Spor", "Ekşi")
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            sites.take(6).forEach { site ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier.size(48.dp).clip(CircleShape).background(Color(0xFF2C2520)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(site.take(1), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(site, color = Color.White, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun DashboardHomeScreen(settings: MolaSettings) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Düzen: ${settings.homeLayout}", color = MaterialTheme.colorScheme.primary, fontSize = 18.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text("Sürüşte Görüntü: Serbest", color = Color.Green, fontSize = 14.sp)
        Text("Hız Sınırı Uyarısı: ${settings.speedAlertLimit} km/s", color = Color.Gray, fontSize = 14.sp)
    }
}

@Composable
fun SettingsOverlay(
    settings: MolaSettings,
    currentPage: String,
    onPageChange: (String) -> Unit,
    onSettingsChange: (MolaSettings) -> Unit,
    onResetAll: () -> Unit,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f)),
        contentAlignment = Alignment.CenterEnd
    ) {
        Card(
            modifier = Modifier.fillMaxHeight().width(380.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1A18))
        ) {
            Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
                // Üst Başlık
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentPage != "main") {
                        IconButton(onClick = { onPageChange("main") }) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Geri", tint = Color.White)
                        }
                    }
                    val title = when (currentPage) {
                        "main" -> "Ayarlar"
                        "screen_size" -> "Ekran ve boyutlar"
                        "color" -> "Renk"
                        "tv_lists" -> "TV listelerim"
                        "assistant" -> "Asistan"
                        "examples" -> "Neler söyleyebilirsin"
                        "memory" -> "Hafızası"
                        "journey" -> "Yolculuk"
                        "backup" -> "Yedekle ve geri yükle"
                        else -> "Ayarlar"
                    }
                    Text(title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Close, contentDescription = "Kapat", tint = Color.White)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    when (currentPage) {
                        "main" -> {
                            item {
                                SettingsSectionTitle("SÜRÜŞ GÜVENLİĞİ")
                                SettingsInfoCard("Sürerken görüntü", "Sınır kaldırıldı — Her hızda açık", Icons.Default.VerifiedUser)
                            }
                            item {
                                SettingsSectionTitle("EKRAN")
                                SettingsMenuItem("Ekran ve boyutlar", "Araba: %${settings.carSidebarScale} • Telefon: %${settings.phoneSidebarScale}", Icons.Default.AspectRatio) { onPageChange("screen_size") }
                                SettingsMenuItem("Renk", "Vurgu rengi ve parlaklık", Icons.Default.Palette) { onPageChange("color") }
                            }
                            item {
                                SettingsSectionTitle("TELEVİZYON")
                                SettingsMenuItem("TV listelerim", "M3U, Xtream ve yayın akışı", Icons.Default.Tv) { onPageChange("tv_lists") }
                            }
                            item {
                                SettingsSectionTitle("ASİSTAN VE YOL")
                                SettingsMenuItem("Asistan", "Merhaba Tanju - sesli cevap açık", Icons.Default.Mic) { onPageChange("assistant") }
                                SettingsMenuItem("Neler söyleyebilirsin", "Örnek cümleler", Icons.Default.Chat) { onPageChange("examples") }
                                SettingsMenuItem("Hafızası", "Beni unut / Sıfırla", Icons.Default.Memory) { onPageChange("memory") }
                                SettingsMenuItem("Yolculuk", "Hatıra, hava durumu ve ${settings.speedAlertLimit} km/s uyarısı", Icons.Default.Route) { onPageChange("journey") }
                            }
                            item {
                                SettingsSectionTitle("YEDEK")
                                SettingsMenuItem("Yedekle ve geri yükle", "Ayarlar, TV listeleri ve yol kayıtları", Icons.Default.Save) { onPageChange("backup") }
                            }
                        }

                        "screen_size" -> {
                            item {
                                var isCarMode by remember { mutableStateOf(false) }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(selected = isCarMode, onClick = { isCarMode = true }, label = { Text("Araba ekranı") })
                                    FilterChip(selected = !isCarMode, onClick = { isCarMode = false }, label = { Text("Telefon") })
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                if (isCarMode) {
                                    ScaleControlRow("Araba Kenar Çubuğu", settings.carSidebarScale) { onSettingsChange(settings.copy(carSidebarScale = it)) }
                                    ScaleControlRow("Araba Oynatma Tuşları", settings.carControlsScale) { onSettingsChange(settings.copy(carControlsScale = it)) }
                                } else {
                                    ScaleControlRow("Telefon Kenar Çubuğu", settings.phoneSidebarScale) { onSettingsChange(settings.copy(phoneSidebarScale = it)) }
                                    ScaleControlRow("Telefon Oynatma Tuşları", settings.phoneControlsScale) { onSettingsChange(settings.copy(phoneControlsScale = it)) }
                                }
                            }
                        }

                        "color" -> {
                            item {
                                Text("Hazır Renkler", color = Color.Gray, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                val colors = listOf(Color(0xFFD4A373), Color(0xFFE07A5F), Color(0xFF81B29A), Color(0xFF3D5A80), Color(0xFFF2CC8F), Color(0xFF9B5DE5))
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    colors.forEach { c ->
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(c)
                                                .clickable { onSettingsChange(settings.copy(accentColorHex = c.toArgb())) }
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Text("Parlaklık: %${(settings.brightness * 100).toInt()}", color = Color.White)
                                Slider(
                                    value = settings.brightness,
                                    onValueChange = { onSettingsChange(settings.copy(brightness = it)) },
                                    valueRange = 0.2f..1.0f
                                )
                            }
                        }

                        "tv_lists" -> {
                            item {
                                Button(onClick = { /* Liste ekleme diyaloğu */ }, modifier = Modifier.fillMaxWidth()) {
                                    Text("Liste ekle (M3U / Xtream / Stalker)")
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                SettingsToggleRow("Hazır kanallar", "Kapatınca yalnızca senin listelerin görünür", settings.showPresetChannels) {
                                    onSettingsChange(settings.copy(showPresetChannels = it))
                                }
                                SettingsToggleRow("Yayın akışı (EPG)", "Kanal altında şimdi ne olduğunu göster", settings.showEpg) {
                                    onSettingsChange(settings.copy(showEpg = it))
                                }
                            }
                        }

                        "assistant" -> {
                            item {
                                SettingsToggleRow("Sesli karşılama", "Arabaya bağlanınca adınla karşılar", settings.voiceGreeting) {
                                    onSettingsChange(settings.copy(voiceGreeting = it))
                                }
                                SettingsToggleRow("Sesli cevap", "Kapalıyken cevaplar sadece ekranda yazar", settings.voiceAnswer) {
                                    onSettingsChange(settings.copy(voiceAnswer = it))
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("Direksiyonla Asistan", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Kapalı", "Sonraki", "Önceki", "Oynat").forEach { action ->
                                        FilterChip(selected = settings.steeringAction == action, onClick = { onSettingsChange(settings.copy(steeringAction = action)) }, label = { Text(action) })
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(selected = settings.steeringPressCount == 1, onClick = { onSettingsChange(settings.copy(steeringPressCount = 1)) }, label = { Text("Bir kez bas") })
                                    FilterChip(selected = settings.steeringPressCount == 2, onClick = { onSettingsChange(settings.copy(steeringPressCount = 2)) }, label = { Text("İki kez bas") })
                                }
                                Button(onClick = { /* Tuş tanıtma */ }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                                    Text("Tuşu tanıt")
                                }
                                OutlinedButton(onClick = { /* Test et */ }, modifier = Modifier.fillMaxWidth()) {
                                    Text("Asistanı dene")
                                }
                            }
                        }

                        "examples" -> {
                            item {
                                Text("• Aç: \"Kanal D'yi aç\", \"Kral FM aç\"", color = Color.White, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("• Yönet: \"Durdur\", \"Sonraki şarkı\", \"Sesi kıs\"", color = Color.White, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("• Ayarla: \"Kenar çubuğunu büyüt\", \"Kadranı sola al\"", color = Color.White, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("• Yolda: \"Burası neresi?\", \"Yolculukları göster\"", color = Color.White, fontSize = 14.sp)
                            }
                        }

                        "memory" -> {
                            item {
                                Text("Adın, alışkanlıkların ve öğrettiğin sözler yalnızca bu telefonda tutulur.", color = Color.Gray, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(16.dp))
                                Button(
                                    onClick = onResetAll,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9B2226)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Beni unut (Her şeyi sıfırla)", color = Color.White)
                                }
                            }
                        }

                        "journey" -> {
                            item {
                                SettingsToggleRow("Yolun hatırası", "Geçtiğin yollar ve dinlediklerin", settings.journeyMemory) {
                                    onSettingsChange(settings.copy(journeyMemory = it))
                                }
                                SettingsToggleRow("Karşılamada hava durumu", "Arabaya bağlanınca dereceyi söyler", settings.welcomeWeather) {
                                    onSettingsChange(settings.copy(welcomeWeather = it))
                                }
                                SettingsToggleRow("Sürüş uyarıları", "Seçtiğin hızın üstünde uyarır", settings.drivingAlerts) {
                                    onSettingsChange(settings.copy(drivingAlerts = it))
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Hız Uyarısı (km/s)", color = Color.Gray, fontSize = 13.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(110, 130, 150).forEach { limit ->
                                        FilterChip(
                                            selected = settings.speedAlertLimit == limit,
                                            onClick = { onSettingsChange(settings.copy(speedAlertLimit = limit)) },
                                            label = { Text("$limit km/s") }
                                        )
                                    }
                                }
                            }
                        }

                        "backup" -> {
                            item {
                                Text("Ayarlar, TV listeleri ve yol kayıtları tek dosyaya yedeklenir.", color = Color.Gray, fontSize = 14.sp)
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(onClick = { /* Yedek oluştur */ }, modifier = Modifier.fillMaxWidth()) {
                                    Text("Yedek dosyası oluştur")
                                }
                                OutlinedButton(onClick = { /* Geri yükle */ }, modifier = Modifier.fillMaxWidth()) {
                                    Text("Yedekten geri yükle")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsSectionTitle(title: String) {
    Text(title, color = Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp, bottom = 4.dp))
}

@Composable
fun SettingsMenuItem(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF28221E))
            .clickable { onClick() }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text(subtitle, color = Color.Gray, fontSize = 12.sp)
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
    }
}

@Composable
fun SettingsInfoCard(title: String, subtitle: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF1F2A22))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Color(0xFF81B29A))
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            Text(subtitle, color = Color(0xFF81B29A), fontSize = 12.sp)
        }
    }
}

@Composable
fun SettingsToggleRow(title: String, subtitle: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 15.sp)
            Text(subtitle, color = Color.Gray, fontSize = 12.sp)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun ScaleControlRow(label: String, value: Int, onValueChange: (Int) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = Color.White, fontSize = 14.sp)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalIconButton(onClick = { if (value > 60) onValueChange(value - 10) }) { Text("-") }
            Text("%$value", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            FilledTonalIconButton(onClick = { if (value < 150) onValueChange(value + 10) }) { Text("+") }
        }
    }
}
