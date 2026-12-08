package com.beity.tv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Night = Color(0xFF071713)
private val Panel = Color(0xFF10251F)
private val Green = Color(0xFFB8E6C5)
private val Gold = Color(0xFFD7B878)
private val Muted = Color(0xFF9CB2A8)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.layoutDirection = android.view.View.LAYOUT_DIRECTION_RTL
        setContent { BeityApp() }
    }
}

private enum class Page(val title: String) {
    HOME("الرئيسية"), PRAYERS("مواقيت الصلاة"), ADHKAR("الأذكار"),
    WALLPAPER("الخلفيات"), MESSAGE("رسالة ترحيب")
}

@Composable
private fun BeityApp() {
    var page by remember { mutableStateOf(Page.HOME) }
    MaterialTheme(colorScheme = darkColorScheme(
        background = Night, surface = Panel, primary = Green,
        onBackground = Color.White, onSurface = Color.White
    )) {
        Row(Modifier.fillMaxSize().background(Night).padding(28.dp)) {
            Column(Modifier.width(205.dp).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("بيتي", color = Green, fontSize = 34.sp, fontWeight = FontWeight.Bold)
                Text("شاشة البيت الذكية", color = Muted, fontSize = 14.sp)
                Spacer(Modifier.height(18.dp))
                Page.values().forEach { item ->
                    TvNavButton(item.title, page == item) { page = item }
                }
                Spacer(Modifier.weight(1f))
                Text("الإصدار التجريبي 0.1", color = Muted, fontSize = 12.sp)
            }
            Spacer(Modifier.width(24.dp))
            Box(Modifier.weight(1f).fillMaxHeight()) {
                when (page) {
                    Page.HOME -> HomeScreen(onNavigate = { page = it })
                    Page.PRAYERS -> PrayersScreen()
                    Page.ADHKAR -> AdhkarScreen()
                    Page.WALLPAPER -> WallpaperScreen()
                    Page.MESSAGE -> MessageScreen()
                }
            }
        }
    }
}

@Composable
private fun TvNavButton(title: String, selected: Boolean, onClick: () -> Unit) {
    var focused by remember { mutableStateOf(false) }
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(52.dp)
            .onFocusChanged { focused = it.isFocused },
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) Color(0xFF244B3C) else Panel,
            contentColor = Color.White
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Text(title, fontSize = 16.sp, fontWeight = if (selected || focused) FontWeight.Bold else FontWeight.Normal)
    }
}

@Composable
private fun HomeScreen(onNavigate: (Page) -> Unit) {
    var now by remember { mutableStateOf(Date()) }
    LaunchedEffect(Unit) {
        while (true) { now = Date(); delay(1000) }
    }
    val time = SimpleDateFormat("h:mm", Locale("ar")).format(now)
    val date = SimpleDateFormat("EEEE، d MMMM yyyy", Locale("ar")).format(now)

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("السلام عليكم ورحمة الله", color = Green, fontSize = 18.sp)
                Text("أهلاً بكم في بيتكم", color = Muted, fontSize = 14.sp)
            }
            Text("● متصل", color = Green, fontSize = 14.sp)
        }
        Card(
            Modifier.fillMaxWidth().weight(1f),
            colors = CardDefaults.cardColors(containerColor = Panel),
            shape = RoundedCornerShape(24.dp)
        ) {
            Row(Modifier.fillMaxSize().padding(28.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.Center) {
                    Text(time, color = Color.White, fontSize = 76.sp, fontWeight = FontWeight.Light)
                    Text(date, color = Muted, fontSize = 18.sp)
                    Spacer(Modifier.height(18.dp))
                    Text("التاريخ الهجري سيظهر بعد ربط مصدر التقويم", color = Gold, fontSize = 13.sp)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("الصلاة القادمة", color = Muted, fontSize = 16.sp)
                    Text("المغرب", color = Green, fontSize = 30.sp, fontWeight = FontWeight.Bold)
                    Text("متبقي —", color = Gold, fontSize = 17.sp)
                    Text("تُضبط مواقيت الصلاة حسب المدينة", color = Muted, fontSize = 12.sp)
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("الفجر  —:—", "الظهر  —:—", "العصر  —:—", "المغرب  —:—", "العشاء  —:—").forEach {
                Card(Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = Panel)) {
                    Text(it, Modifier.padding(vertical = 16.dp, horizontal = 8.dp).fillMaxWidth(),
                        color = Color.White, fontSize = 14.sp, textAlign = TextAlign.Center)
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("مواقيت الصلاة" to Page.PRAYERS, "أذكار الصباح والمساء" to Page.ADHKAR,
                "الخلفيات الجدارية" to Page.WALLPAPER, "رسالة ترحيب" to Page.MESSAGE).forEach { (label, target) ->
                Button(onClick = { onNavigate(target) }, modifier = Modifier.weight(1f).height(54.dp)) {
                    Text(label, fontSize = 14.sp)
                }
            }
        }
        Text("التطبيقات المفضلة: ستُعرض هنا التطبيقات المثبتة والمتوافقة مع التلفزيون", color = Muted, fontSize = 13.sp)
    }
}


private data class PrayerTimes(
    val fajr: String, val sunrise: String, val dhuhr: String,
    val asr: String, val maghrib: String, val isha: String, val hijri: String
)

private suspend fun loadJazanPrayerTimes(): PrayerTimes = withContext(Dispatchers.IO) {
    // Jazan city centre coordinates. AlAdhan method 4 = Umm Al-Qura.
    val url = URL("https://api.aladhan.com/v1/timings?latitude=16.88917&longitude=42.55111&method=4&school=0")
    val connection = url.openConnection() as HttpURLConnection
    connection.connectTimeout = 12000
    connection.readTimeout = 12000
    connection.setRequestProperty("Accept", "application/json")
    try {
        val body = connection.getInputStream().bufferedReader().use { it.readText() }
        val data = JSONObject(body).getJSONObject("data")
        val timings = data.getJSONObject("timings")
        val hijriDate = data.getJSONObject("date").getJSONObject("hijri")
        fun time(key: String) = timings.getString(key).substringBefore(" ")
        val hijri = "${hijriDate.getString("day")} ${hijriDate.getJSONObject("month").getString("ar")} ${hijriDate.getString("year")} هـ"
        PrayerTimes(time("Fajr"), time("Sunrise"), time("Dhuhr"), time("Asr"),
            time("Maghrib"), time("Isha"), hijri)
    } finally {
        connection.disconnect()
    }
}

@Composable
private fun PrayersScreen() {
    var prayers by remember { mutableStateOf<PrayerTimes?>(null) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var refresh by remember { mutableIntStateOf(0) }

    LaunchedEffect(refresh) {
        loading = true
        error = null
        try { prayers = loadJazanPrayerTimes() }
        catch (e: Exception) { error = "تعذر جلب المواقيت. تحقق من الإنترنت ثم أعد المحاولة." }
        finally { loading = false }
    }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("مواقيت الصلاة", color = Green, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Text("جازان، المملكة العربية السعودية", color = Muted, fontSize = 16.sp)
        if (loading) {
            CircularProgressIndicator(color = Green)
            Text("جارٍ تحديث مواقيت الصلاة…", color = Muted)
        } else if (error != null) {
            Text(error!!, color = Gold, fontSize = 16.sp)
            Button(onClick = { refresh++ }) { Text("إعادة المحاولة") }
        } else {
            val p = prayers!!
            Text("التاريخ الهجري: ${p.hijri}", color = Gold, fontSize = 16.sp)
            listOf("الفجر" to p.fajr, "الشروق" to p.sunrise, "الظهر" to p.dhuhr,
                "العصر" to p.asr, "المغرب" to p.maghrib, "العشاء" to p.isha).forEach { (name, time) ->
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Panel)) {
                    Row(Modifier.fillMaxWidth().padding(15.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(name, fontSize = 19.sp)
                        Text(time, color = Gold, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            Button(onClick = { refresh++ }) { Text("تحديث المواقيت") }
            Text("المصدر: AlAdhan API · طريقة الحساب: أم القرى (4)", color = Muted, fontSize = 12.sp)
            Text("قد تختلف المواقيت قليلًا عن تقويم المسجد المحلي.", color = Muted, fontSize = 12.sp)
        }
    }
}

private val adhkar = listOf(
    "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
    "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ",
    "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ"
)

@Composable
private fun AdhkarScreen() {
    var index by remember { mutableIntStateOf(0) }
    var count by remember { mutableIntStateOf(0) }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text("أذكار الصباح والمساء", color = Green, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Card(Modifier.fillMaxWidth().weight(1f), colors = CardDefaults.cardColors(containerColor = Panel)) {
            Column(Modifier.fillMaxSize().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text(adhkar[index], color = Color.White, fontSize = 28.sp, textAlign = TextAlign.Center, lineHeight = 44.sp)
                Spacer(Modifier.height(28.dp))
                Text("التكرار: $count", color = Gold, fontSize = 20.sp)
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Button(onClick = { count++ }) { Text("تسبيح") }
                    OutlinedButton(onClick = { index = (index + 1) % adhkar.size; count = 0 }) { Text("الذكر التالي") }
                }
            }
        }
        Text("ملاحظة: ستُراجع نصوص الأذكار ومصادرها قبل إصدار النسخة النهائية.", color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun WallpaperScreen() {
    var selected by remember { mutableIntStateOf(0) }
    val choices = listOf("زخارف نجدية", "هندسي إسلامي", "ألوان هادئة")
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text("الخلفيات الجدارية", color = Green, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Text("اختر نمط العرض الذي يظهر على الشاشة.", color = Muted, fontSize = 16.sp)
        choices.forEachIndexed { i, name ->
            TvNavButton(name, selected == i) { selected = i }
        }
        Text("النمط المختار: ${choices[selected]}", color = Gold, fontSize = 18.sp)
        Text("معرض الصور الفعلي ووضع العرض المحيطي سيُضافان في المرحلة التالية.", color = Muted, fontSize = 13.sp)
    }
}

@Composable
private fun MessageScreen() {
    var message by remember { mutableStateOf("حياكم الله في بيتنا") }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        Text("رسالة ترحيب", color = Green, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Text("اكتب رسالة تظهر على شاشة التلفزيون.", color = Muted, fontSize = 16.sp)
        OutlinedTextField(value = message, onValueChange = { message = it }, modifier = Modifier.fillMaxWidth(),
            label = { Text("نص الرسالة") }, minLines = 2)
        Text("معاينة الرسالة", color = Gold, fontSize = 16.sp)
        Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Panel)) {
            Text(message, Modifier.fillMaxWidth().padding(28.dp), fontSize = 28.sp, textAlign = TextAlign.Center)
        }
    }
}
