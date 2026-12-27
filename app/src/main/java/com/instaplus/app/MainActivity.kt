package com.instaplus.app

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.net.URLDecoder
import java.util.Locale

private val Violet = Color(0xFF8155E8)
private val Magenta = Color(0xFFE45AAB)
private val PrefsName = "instaplus_preferences"
private const val KeyDark = "dark_mode"
private const val KeyDownloadIds = "download_ids"

class MainActivity : ComponentActivity() {
    private var sharedText by mutableStateOf("")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sharedText = extractSharedText(intent)
        setContent { InstaPlusApp(this, sharedText) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        sharedText = extractSharedText(intent)
    }

    private fun extractSharedText(source: Intent?): String {
        if (source?.action != Intent.ACTION_SEND) return ""
        return source.getStringExtra(Intent.EXTRA_TEXT)?.trim().orEmpty()
    }
}

private enum class Tab(val title: String) {
    Download("دانلود"), Library("فایل‌ها"), Settings("تنظیمات")
}

private data class DownloadItem(
    val id: Long,
    val title: String,
    val status: String,
    val detail: String
)

@Composable
private fun InstaPlusApp(context: Context, incomingShare: String) {
    val prefs = remember { context.getSharedPreferences(PrefsName, Context.MODE_PRIVATE) }
    var dark by remember { mutableStateOf(prefs.getBoolean(KeyDark, false)) }
    var tab by remember { mutableStateOf(Tab.Download) }
    var url by remember { mutableStateOf(incomingShare) }
    var message by remember { mutableStateOf(if (incomingShare.isNotBlank()) "لینک اشتراک‌گذاری‌شده دریافت شد." else "") }
    var error by remember { mutableStateOf(false) }
    var downloads by remember { mutableStateOf(readDownloads(context)) }

    LaunchedEffect(incomingShare) {
        if (incomingShare.isNotBlank()) {
            url = incomingShare
            tab = Tab.Download
            message = "لینک از برنامه دیگر دریافت شد. نوع لینک را بررسی کن."
            error = false
        }
    }

    val colors = if (dark) darkColorScheme(
        primary = Color(0xFFBDA5FF),
        secondary = Magenta,
        background = Color(0xFF111018),
        surface = Color(0xFF1D1A27)
    ) else lightColorScheme(
        primary = Violet,
        secondary = Magenta,
        background = Color(0xFFF8F6FC),
        surface = Color.White
    )

    MaterialTheme(colorScheme = colors) {
        Scaffold(
            topBar = {
                Row(
                    Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface).padding(horizontal = 20.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(38.dp).background(Brush.linearGradient(listOf(Violet, Magenta)), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.AutoAwesome, null, tint = Color.White)
                    }
                    Column(Modifier.padding(start = 11.dp)) {
                        Text("InstaPlus", fontSize = 21.sp, fontWeight = FontWeight.Black)
                        Text("مدیریت رسانه‌های مجاز", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.weight(1f))
                    IconButton(onClick = { downloads = readDownloads(context) }) {
                        Icon(Icons.Default.Refresh, contentDescription = "به‌روزرسانی")
                    }
                }
            },
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    Tab.values().forEach { item ->
                        val icon = when (item) {
                            Tab.Download -> Icons.Default.Download
                            Tab.Library -> Icons.Default.Folder
                            Tab.Settings -> Icons.Default.Tune
                        }
                        NavigationBarItem(
                            selected = tab == item,
                            onClick = {
                                tab = item
                                if (item == Tab.Library) downloads = readDownloads(context)
                            },
                            icon = { Icon(icon, contentDescription = item.title) },
                            label = { Text(item.title) }
                        )
                    }
                }
            },
            containerColor = MaterialTheme.colorScheme.background
        ) { padding ->
            when (tab) {
                Tab.Download -> DownloadScreen(
                    Modifier.padding(padding),
                    url,
                    { url = it; message = ""; error = false },
                    message,
                    error
                ) {
                    val result = enqueueDownload(context, url)
                    message = result.second
                    error = !result.first
                    if (result.first) {
                        downloads = readDownloads(context)
                        url = ""
                    }
                }
                Tab.Library -> LibraryScreen(Modifier.padding(padding), downloads) {
                    downloads = readDownloads(context)
                }
                Tab.Settings -> SettingsScreen(Modifier.padding(padding), dark) {
                    dark = it
                    prefs.edit().putBoolean(KeyDark, it).apply()
                }
            }
        }
    }
}

@Composable
private fun DownloadScreen(
    modifier: Modifier,
    url: String,
    onUrlChange: (String) -> Unit,
    message: String,
    isError: Boolean,
    onDownload: () -> Unit
) {
    LazyColumn(modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        item {
            Spacer(Modifier.height(18.dp))
            Text("مرکز دانلود", fontSize = 27.sp, fontWeight = FontWeight.Black)
            Text("لینک رسانه‌ای را از برنامه مبدأ به اشتراک بگذار یا اینجا وارد کن.", color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 13.sp)
            Spacer(Modifier.height(20.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Link, null, tint = Violet)
                        Spacer(Modifier.width(8.dp))
                        Text("آدرس رسانه", fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = url,
                        onValueChange = onUrlChange,
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3,
                        placeholder = { Text("https://example.com/video.mp4") },
                        shape = RoundedCornerShape(14.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onDownload,
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        enabled = url.isNotBlank(),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(Icons.Default.Download, null)
                        Spacer(Modifier.width(8.dp))
                        Text("دانلود فایل")
                    }
                    if (message.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Text(
                            message,
                            color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            Text("روش استفاده", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            StepCard("۱", "در برنامه مبدأ گزینه اشتراک‌گذاری را بزن.", Icons.Default.Share)
            StepCard("۲", "InstaPlus را از فهرست برنامه‌ها انتخاب کن.", Icons.Default.OpenInNew)
            StepCard("۳", "اگر آدرس، لینک مستقیم فایل باشد، دانلود در پوشه Downloads آغاز می‌شود.", Icons.Default.Folder)
            Spacer(Modifier.height(16.dp))
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.Info, null, tint = Violet)
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "لینک صفحه پست یا استوری اینستاگرام با لینک مستقیم فایل فرق دارد. این نسخه لینک‌های صفحه اینستاگرام را استخراج یا محدودیت دسترسی را دور نمی‌زند؛ برای چنین قابلیتی باید اتصال رسمی و مجاز جداگانه فراهم شود.",
                        fontSize = 12.sp,
                        lineHeight = 18.sp
                    )
                }
            }
            Spacer(Modifier.height(22.dp))
        }
    }
}

@Composable
private fun StepCard(number: String, description: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 5.dp).background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp)).padding(13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(34.dp).background(Violet.copy(alpha = .13f), CircleShape), contentAlignment = Alignment.Center) {
            Text(number, color = Violet, fontWeight = FontWeight.Bold)
        }
        Text(description, Modifier.weight(1f).padding(horizontal = 11.dp), fontSize = 12.sp)
        Icon(icon, null, tint = Violet)
    }
}

@Composable
private fun LibraryScreen(modifier: Modifier, items: List<DownloadItem>, onRefresh: () -> Unit) {
    Column(modifier.fillMaxSize().padding(18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("دانلودهای من", fontSize = 26.sp, fontWeight = FontWeight.Black)
                Text("وضعیت فایل‌هایی که با InstaPlus دریافت شده‌اند.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onRefresh) { Icon(Icons.Default.Refresh, "به‌روزرسانی") }
        }
        Spacer(Modifier.height(14.dp))
        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.FolderOpen, null, tint = Violet, modifier = Modifier.size(54.dp))
                    Spacer(Modifier.height(12.dp))
                    Text("هنوز دانلودی ثبت نشده", fontWeight = FontWeight.Bold)
                    Text("فایل‌های دانلودشده در این بخش نمایش داده می‌شوند.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                items(items, key = { it.id }) { item ->
                    Card(shape = RoundedCornerShape(15.dp)) {
                        Row(Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                if (item.status == "تکمیل شد") Icons.Default.CheckCircle else Icons.Default.Downloading,
                                null,
                                tint = if (item.status == "تکمیل شد") Color(0xFF16A36A) else Violet
                            )
                            Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                                Text(item.title, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                                Text(item.detail, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(item.status, fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(modifier: Modifier, dark: Boolean, onDarkChange: (Boolean) -> Unit) {
    Column(modifier.fillMaxSize().padding(18.dp)) {
        Text("تنظیمات", fontSize = 27.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(16.dp))
        Card(shape = RoundedCornerShape(18.dp)) {
            Row(Modifier.fillMaxWidth().clickable { onDarkChange(!dark) }.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(if (dark) Icons.Default.DarkMode else Icons.Default.LightMode, null, tint = Violet)
                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    Text("پوسته برنامه", fontWeight = FontWeight.Bold)
                    Text("حالت روشن یا تاریک", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = dark, onCheckedChange = onDarkChange)
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(shape = RoundedCornerShape(18.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text("درباره InstaPlus", fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Text("نسخه 0.2.0", fontSize = 12.sp)
                Text("یک ابزار مستقل برای مدیریت دانلود رسانه‌هایی که دریافت آن‌ها مجاز است. این برنامه محصول رسمی Meta یا Instagram نیست.", fontSize = 12.sp, lineHeight = 18.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

private fun enqueueDownload(context: Context, raw: String): Pair<Boolean, String> {
    val trimmed = raw.trim()
    val uri = try { Uri.parse(trimmed) } catch (_: Exception) {
        return Pair(false, "آدرس واردشده معتبر نیست.")
    }
    val scheme = uri.scheme?.lowercase(Locale.ROOT)
    val host = uri.host?.lowercase(Locale.ROOT).orEmpty()
    if ((scheme != "https" && scheme != "http") || host.isBlank()) {
        return Pair(false, "آدرس باید یک لینک کامل HTTP یا HTTPS باشد.")
    }
    if (host == "instagram.com" || host.endsWith(".instagram.com") || host == "www.instagram.com") {
        return Pair(false, "این آدرس صفحه اینستاگرام است، نه لینک مستقیم فایل. استخراج پست و استوری در این نسخه پیاده‌سازی نشده است.")
    }
    if (host == "facebook.com" || host.endsWith(".facebook.com")) {
        return Pair(false, "لینک صفحه شبکه اجتماعی، لینک مستقیم فایل نیست.")
    }
    return try {
        val rawName = uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
        val decoded = rawName?.let { URLDecoder.decode(it, "UTF-8") }
        val safeName = (decoded ?: "instaplus_" + System.currentTimeMillis())
            .replace(Regex("[^A-Za-z0-9._-]"), "_")
            .take(100)
            .let { if (it.contains('.')) it else it + ".media" }
        val request = DownloadManager.Request(uri)
            .setTitle(safeName)
            .setDescription("InstaPlus")
            .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            .setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, safeName)
            .setAllowedOverMetered(true)
            .setAllowedOverRoaming(false)
        val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
        val id = manager.enqueue(request)
        rememberDownloadId(context, id)
        Pair(true, "دانلود به صف سیستم اضافه شد. وضعیت آن را در بخش فایل‌ها ببین.")
    } catch (_: Exception) {
        Pair(false, "امکان شروع دانلود وجود نداشت. آدرس یا دسترسی شبکه را بررسی کن.")
    }
}

private fun rememberDownloadId(context: Context, id: Long) {
    val prefs = context.getSharedPreferences(PrefsName, Context.MODE_PRIVATE)
    val ids = prefs.getStringSet(KeyDownloadIds, emptySet())?.toMutableSet() ?: mutableSetOf()
    ids.add(id.toString())
    prefs.edit().putStringSet(KeyDownloadIds, ids).apply()
}

private fun readDownloads(context: Context): List<DownloadItem> {
    val prefs = context.getSharedPreferences(PrefsName, Context.MODE_PRIVATE)
    val ids = prefs.getStringSet(KeyDownloadIds, emptySet())?.mapNotNull { it.toLongOrNull() }.orEmpty()
    val manager = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
    return ids.mapNotNull { id ->
        var cursor: Cursor? = null
        try {
            cursor = manager.query(DownloadManager.Query().setFilterById(id))
            if (cursor == null || !cursor.moveToFirst()) return@mapNotNull null
            val title = cursor.getString(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_TITLE)) ?: "فایل"
            val statusCode = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_STATUS))
            val reason = cursor.getInt(cursor.getColumnIndexOrThrow(DownloadManager.COLUMN_REASON))
            val status = when (statusCode) {
                DownloadManager.STATUS_SUCCESSFUL -> "تکمیل شد"
                DownloadManager.STATUS_FAILED -> "ناموفق"
                DownloadManager.STATUS_RUNNING -> "در حال دانلود"
                DownloadManager.STATUS_PENDING -> "در صف"
                DownloadManager.STATUS_PAUSED -> "متوقف"
                else -> "نامشخص"
            }
            val detail = if (statusCode == DownloadManager.STATUS_FAILED) "کد خطا: " + reason else "شناسه: " + id
            DownloadItem(id, title, status, detail)
        } catch (_: Exception) {
            null
        } finally {
            cursor?.close()
        }
    }.sortedByDescending { it.id }
}
