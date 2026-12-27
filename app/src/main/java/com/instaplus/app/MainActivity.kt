package com.instaplus.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Purple = Color(0xFF8B5CF6)
private val PurpleDark = Color(0xFF6D28D9)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { InstaPlusApp() }
    }
}

@Composable
fun InstaPlusApp() {
    var dark by remember { mutableStateOf(true) }
    var tab by remember { mutableIntStateOf(0) }
    val scheme = if (dark) darkColorScheme(
        primary = Purple, secondary = Color(0xFFC4B5FD),
        background = Color(0xFF101014), surface = Color(0xFF1B1A22)
    ) else lightColorScheme(
        primary = PurpleDark, secondary = Purple,
        background = Color(0xFFFAF9FF), surface = Color.White
    )
    MaterialTheme(colorScheme = scheme) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    val icons = listOf(Icons.Default.Home, Icons.Default.Search, Icons.Default.VideoLibrary, Icons.Default.FavoriteBorder, Icons.Default.Person)
                    val labels = listOf("خانه", "جستجو", "ریلز", "فعالیت", "پروفایل")
                    icons.forEachIndexed { i, icon ->
                        NavigationBarItem(
                            selected = tab == i,
                            onClick = { tab = i },
                            icon = { Icon(icon, contentDescription = labels[i]) },
                            label = { Text(labels[i], fontSize = 10.sp) }
                        )
                    }
                }
            }
        ) { padding ->
            when (tab) {
                0 -> HomeScreen(Modifier.padding(padding), dark, { dark = it })
                1 -> PlaceholderScreen("جستجو", "جستجوی محتوا و حساب‌ها")
                2 -> PlaceholderScreen("ریلز", "بخش ویدیوهای کوتاه")
                3 -> PlaceholderScreen("فعالیت‌ها", "اعلان‌ها و تعاملات")
                else -> ProfileScreen()
            }
        }
    }
}

@Composable
fun HomeScreen(modifier: Modifier = Modifier, dark: Boolean, onDarkChange: (Boolean) -> Unit) {
    val stories = listOf("داستان شما", "sara", "ali", "nilo", "armin", "mina")
    LazyColumn(modifier.fillMaxSize()) {
        item {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("InstaPlus", fontSize = 27.sp, fontWeight = FontWeight.ExtraBold, color = Purple)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onDarkChange(!dark) }) {
                        Icon(if (dark) Icons.Default.LightMode else Icons.Default.DarkMode, "تغییر پوسته")
                    }
                    IconButton(onClick = {}) { Icon(Icons.Default.Send, "پیام‌ها") }
                }
            }
        }
        item {
            LazyRow(contentPadding = PaddingValues(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(stories) { name ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(66.dp)) {
                        Box(
                            Modifier.size(62.dp).clip(CircleShape).background(Purple.copy(alpha = .18f))
                                .padding(3.dp).clip(CircleShape).background(Purple),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                        }
                        Text(name, fontSize = 11.sp, maxLines = 1)
                    }
                }
            }
            HorizontalDivider(Modifier.padding(top = 12.dp), color = MaterialTheme.colorScheme.outlineVariant)
        }
        items(listOf("sara.daily", "ali.photo", "nilo_art")) { user ->
            PostCard(user)
        }
    }
}

@Composable
fun PostCard(user: String) {
    var liked by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxWidth().padding(bottom = 18.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(36.dp).clip(CircleShape).background(Purple.copy(alpha = .25f)), contentAlignment = Alignment.Center) {
                Text(user.take(1).uppercase(), color = Purple, fontWeight = FontWeight.Bold)
            }
            Text(user, Modifier.weight(1f).padding(start = 10.dp), fontWeight = FontWeight.SemiBold)
            IconButton(onClick = {}) { Icon(Icons.Default.MoreVert, "بیشتر") }
        }
        Box(
            Modifier.fillMaxWidth().height(300.dp).padding(horizontal = 10.dp)
                .clip(RoundedCornerShape(14.dp)).background(
                    MaterialTheme.colorScheme.surfaceVariant
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.Image, null, Modifier.size(52.dp), tint = Purple.copy(alpha = .8f))
                Text("پیش‌نمایش محتوای پست", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Row(Modifier.padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { liked = !liked }) {
                Icon(if (liked) Icons.Default.Favorite else Icons.Default.FavoriteBorder, "پسندیدن",
                    tint = if (liked) Color(0xFFE85D75) else MaterialTheme.colorScheme.onSurface)
            }
            IconButton(onClick = {}) { Icon(Icons.Default.ChatBubbleOutline, "دیدگاه") }
            IconButton(onClick = {}) { Icon(Icons.Default.Send, "اشتراک‌گذاری") }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = {}) { Icon(Icons.Default.BookmarkBorder, "ذخیره") }
        }
        Text(if (liked) "شما و دیگران پسندیده‌اید" else "مشاهده پسندها", Modifier.padding(horizontal = 16.dp), fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Text("یک کپشن نمونه برای نمایش چیدمان فید InstaPlus.", Modifier.padding(horizontal = 16.dp, vertical = 4.dp), fontSize = 13.sp)
    }
}

@Composable
fun PlaceholderScreen(title: String, subtitle: String) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.AutoAwesome, null, Modifier.size(54.dp), tint = Purple)
        Spacer(Modifier.height(12.dp))
        Text(title, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(12.dp))
        Text("این بخش در نسخه بعدی توسعه داده می‌شود.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun ProfileScreen() {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("پروفایل", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(20.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(76.dp).clip(CircleShape).background(Purple.copy(alpha = .2f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Person, null, tint = Purple, modifier = Modifier.size(42.dp))
            }
            Column(Modifier.padding(start = 18.dp)) {
                Text("instaplus_user", fontWeight = FontWeight.Bold)
                Text("پروفایل نمایشی", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(28.dp))
        Text("تنظیمات سریع", fontWeight = FontWeight.Bold)
        listOf("دانلودهای من", "حریم خصوصی", "شخصی‌سازی", "درباره InstaPlus").forEach {
            ListItem(
                headlineContent = { Text(it) },
                leadingContent = { Icon(Icons.Default.Settings, null, tint = Purple) },
                trailingContent = { Icon(Icons.Default.ChevronRight, null) },
                modifier = Modifier.clickable { }
            )
        }
    }
}
