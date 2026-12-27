package com.instaplus.app

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.widget.Toast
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Purple = Color(0xFF8B5CF6)
private val Pink = Color(0xFFEC4899)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { InstaPlus(this) }
    }
}

private enum class Page(val title: String) { Home("خانه"), Explore("جستجو"), Reels("ریلز"), Save("دانلود"), Profile("پروفایل") }

@Composable
private fun InstaPlus(context: Context) {
    var page by remember { mutableStateOf(Page.Home) }
    var dark by remember { mutableStateOf(false) }
    var link by remember { mutableStateOf("") }
    var privacyNotice by remember { mutableStateOf(true) }
    val scheme = if (dark) darkColorScheme(primary = Color(0xFFB69CFF), secondary = Pink, background = Color(0xFF101014), surface = Color(0xFF1B1A21))
        else lightColorScheme(primary = Purple, secondary = Pink, background = Color(0xFFFAF9FC), surface = Color.White)
    MaterialTheme(colorScheme = scheme) {
        Scaffold(
            topBar = {
                Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("Insta", fontSize = 25.sp, fontWeight = FontWeight.Black)
                    Text("Plus", fontSize = 25.sp, fontWeight = FontWeight.Black, color = Purple)
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { page = Page.Save }) { Icon(Icons.Default.Download, "دانلود") }
                    IconButton(onClick = { dark = !dark }) { Icon(if (dark) Icons.Default.LightMode else Icons.Default.DarkMode, "پوسته") }
                }
            },
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    Page.values().forEach { item ->
                        val icon = when(item) {
                            Page.Home -> Icons.Default.Home
                            Page.Explore -> Icons.Default.Search
                            Page.Reels -> Icons.Default.PlayCircle
                            Page.Save -> Icons.Default.Download
                            Page.Profile -> Icons.Default.Person
                        }
                        NavigationBarItem(selected = page == item, onClick = { page = item }, icon = { Icon(icon, item.title) }, label = { Text(item.title, fontSize = 10.sp) })
                    }
                }
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { inset ->
            when(page) {
                Page.Home -> Feed(Modifier.padding(inset))
                Page.Explore -> Explore(Modifier.padding(inset))
                Page.Reels -> Reels(Modifier.padding(inset))
                Page.Save -> Downloads(Modifier.padding(inset), link, { link = it }) { startDownload(context, link) }
                Page.Profile -> Profile(Modifier.padding(inset), dark, { dark = it }, privacyNotice, { privacyNotice = it })
            }
        }
    }
}

@Composable
private fun Feed(modifier: Modifier) {
    val stories = listOf("داستان شما", "sara.art", "ali.dev", "niloofar", "travel", "mohsen")
    val swatches = listOf(Purple, Pink, Color(0xFF0EA5E9), Color(0xFFF59E0B), Color(0xFF10B981), Color(0xFF6366F1))
    LazyColumn(modifier.fillMaxSize()) {
        item {
            Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                stories.forEachIndexed { i, name ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(58.dp)) {
                        Box(Modifier.size(56.dp).background(Brush.linearGradient(listOf(swatches[i], Pink, Purple)), CircleShape).padding(3.dp).background(MaterialTheme.colorScheme.surface, CircleShape).padding(3.dp).background(swatches[i].copy(alpha = .18f), CircleShape), contentAlignment = Alignment.Center) {
                            Text(if (i == 0) "+" else name.take(1).uppercase(), color = swatches[i], fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        }
                        Text(name, fontSize = 10.sp, maxLines = 1)
                    }
                }
            }
            HorizontalDivider()
        }
        items(3) { index ->
            val users = listOf("sara.art", "ali.dev", "travel_diary")
            val captions = listOf("یک قاب ساده، یک روز قشنگ ✨", "در حال ساختن چیزهای تازه.", "گاهی باید مسیر را عوض کرد 🌿")
            Column(Modifier.fillMaxWidth().padding(bottom = 18.dp)) {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(38.dp).background(Brush.linearGradient(listOf(Purple, Pink)), CircleShape), contentAlignment = Alignment.Center) { Text(users[index].take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold) }
                    Text(users[index], Modifier.weight(1f).padding(start = 10.dp), fontWeight = FontWeight.SemiBold)
                    Icon(Icons.Default.MoreVert, "بیشتر")
                }
                Box(Modifier.fillMaxWidth().height(300.dp).background(Brush.linearGradient(listOf(Color(0xFF312E81), Color(0xFF7C3AED), Color(0xFFDB2777)))), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.AutoAwesome, null, tint = Color.White, modifier = Modifier.size(42.dp))
                        Text("InstaPlus", color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Black)
                        Text("پیش‌نمایش رابط کاربری", color = Color.White.copy(alpha = .8f), fontSize = 12.sp)
                    }
                }
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.FavoriteBorder, "پسندیدن"); Spacer(Modifier.width(16.dp))
                    Icon(Icons.Default.ModeComment, "دیدگاه"); Spacer(Modifier.width(16.dp))
                    Icon(Icons.Default.Send, "ارسال"); Spacer(Modifier.weight(1f))
                    Icon(Icons.Default.BookmarkBorder, "ذخیره")
                }
                Text("۱٬۲۴۸ پسندیدن", Modifier.padding(horizontal = 12.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(captions[index], Modifier.padding(horizontal = 12.dp, vertical = 5.dp), fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun Explore(modifier: Modifier) {
    var search by remember { mutableStateOf("") }
    Column(modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(search, { search = it }, Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(16.dp), placeholder = { Text("جستجو") }, leadingIcon = { Icon(Icons.Default.Search, null) })
        Spacer(Modifier.height(20.dp))
        Text("کاوش", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text("این بخش در حال حاضر نمایشی است و به API مجاز متصل نشده است.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(18.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(Purple, Pink, Color(0xFF0EA5E9)).forEach { color ->
                Box(Modifier.weight(1f).height(150.dp).background(color, RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) { Icon(Icons.Default.Explore, null, tint = Color.White, modifier = Modifier.size(36.dp)) }
            }
        }
    }
}

@Composable
private fun Reels(modifier: Modifier) {
    Box(modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF312E81), Color(0xFF6D28D9), Color(0xFF111827)))), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.PlayCircle, null, tint = Color.White, modifier = Modifier.size(80.dp))
            Text("Reels", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Black)
            Text("نمایشگر آماده اتصال به منبع محتوای مجاز", color = Color.White.copy(alpha = .8f))
        }
    }
}

@Composable
private fun Downloads(modifier: Modifier, link: String, onLink: (String) -> Unit, download: () -> Unit) {
    Column(modifier.fillMaxSize().padding(20.dp)) {
        Text("دانلود محتوا", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text("لینک مستقیم فایل عمومی را وارد کن. لینک خصوصی یا نیازمند ورود پشتیبانی نمی‌شود.", Modifier.padding(top = 6.dp, bottom = 18.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        OutlinedTextField(link, onLink, Modifier.fillMaxWidth(), label = { Text("آدرس مستقیم فایل") }, placeholder = { Text("https://example.com/video.mp4") }, leadingIcon = { Icon(Icons.Default.Link, null) }, shape = RoundedCornerShape(14.dp))
        Spacer(Modifier.height(14.dp))
        Button(onClick = download, Modifier.fillMaxWidth(), enabled = link.startsWith("https://") || link.startsWith("http://")) {
            Icon(Icons.Default.Download, null); Spacer(Modifier.width(8.dp)); Text("ذخیره در پوشه Downloads")
        }
        Spacer(Modifier.height(18.dp))
        Card { Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Info, null, tint = Purple); Spacer(Modifier.width(10.dp)); Text("فقط محتوایی را ذخیره کن که اجازه دانلود آن را داری.", fontSize = 12.sp) } }
    }
}

@Composable
private fun Profile(modifier: Modifier, dark: Boolean, setDark: (Boolean) -> Unit, privacy: Boolean, setPrivacy: (Boolean) -> Unit) {
    Column(modifier.fillMaxSize().padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(74.dp).background(Brush.linearGradient(listOf(Purple, Pink)), CircleShape), contentAlignment = Alignment.Center) { Text("IP", color = Color.White, fontWeight = FontWeight.Black, fontSize = 24.sp) }
            Column(Modifier.padding(start = 16.dp)) { Text("instaplus_user", fontWeight = FontWeight.Bold, fontSize = 18.sp); Text("حساب محلی برنامه", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp) }
        }
        Spacer(Modifier.height(24.dp)); Text("تنظیمات", fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Preference("حالت تاریک", "تغییر ظاهر برنامه", dark, setDark)
        Preference("یادآوری حریم خصوصی", "نمایش هشدار درباره محتوای خصوصی", privacy, setPrivacy)
        Spacer(Modifier.height(16.dp))
        Text("InstaPlus نسخه 1.0.0", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp)
        Text("برنامه‌ای مستقل و غیررسمی، بدون وابستگی یا تأییدیه Meta.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
    }
}

@Composable
private fun Preference(title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) { Text(title, fontWeight = FontWeight.SemiBold); Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 12.sp) }
        Switch(checked, onCheckedChange = onChange)
    }
}

private fun startDownload(context: Context, raw: String) {
    try {
        val uri = Uri.parse(raw.trim())
        require(uri.scheme == "https" || uri.scheme == "http")
        val request = DownloadManager.Request(uri)
            .setTitle("InstaPlus download")
            .setDescription("Downloading public file")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "InstaPlus_" + System.currentTimeMillis())
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(false)
        (context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
        Toast.makeText(context, "دانلود به صف اضافه شد.", Toast.LENGTH_LONG).show()
    } catch (_: Exception) {
        Toast.makeText(context, "آدرس معتبر نیست یا دانلود آغاز نشد.", Toast.LENGTH_LONG).show()
    }
}
