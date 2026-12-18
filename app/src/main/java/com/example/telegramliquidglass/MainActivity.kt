package com.example.telegramliquidglass

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

private val Bg = Color(0xFF080B12)
private val Panel = Color(0xFF171D29)
private val Muted = Color(0xFF8993A5)
private val Accent = Color(0xFF75B9FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = android.graphics.Color.TRANSPARENT
        window.navigationBarColor = android.graphics.Color.TRANSPARENT
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = false
        WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightNavigationBars = false
        setContent { TelegramGlassApp() }
    }
}

private data class Chat(
    val name: String, val message: String, val time: String,
    val initials: String, val color: Color, val unread: Int = 0,
    val pinned: Boolean = false, val verified: Boolean = false
)

@Composable
private fun TelegramGlassApp() {
    var selectedTab by remember { mutableStateOf("Чаты") }
    var selectedFolder by remember { mutableStateOf("Все чаты") }
    var search by remember { mutableStateOf("") }

    val chats = remember {
        listOf(
            Chat("Ульяна", "Хорошо, тогда до завтра ❤️", "23:18", "У", Color(0xFFB66D9B), 2, true),
            Chat("Избранное", "Фото", "22:54", "★", Color(0xFF438DCC), pinned = true),
            Chat("Telegram", "Вход выполнен с нового устройства", "21:37", "T", Color(0xFF398BD5), verified = true),
            Chat("Разработка", "Артём: залил новую версию", "20:46", "Р", Color(0xFF6D82C7), 5),
            Chat("Семья", "Мама: Не забудь позвонить", "19:32", "С", Color(0xFFB88A5C), 1),
            Chat("Новости технологий", "Новый релиз Android", "18:05", "N", Color(0xFF4E9D87), 12),
            Chat("Друзья", "Макс: ахахах", "Вчера", "Д", Color(0xFF9276C8))
        )
    }

    Box(Modifier.fillMaxSize().background(Bg)) {
        // Subtle ambient light behind the glass surfaces.
        Box(
            Modifier
                .offset(x = 210.dp, y = 90.dp)
                .size(220.dp)
                .blur(90.dp)
                .background(Color(0xFF173B69), CircleShape)
        )
        Box(
            Modifier
                .offset(x = (-90).dp, y = 430.dp)
                .size(190.dp)
                .blur(90.dp)
                .background(Color(0xFF45234F), CircleShape)
        )

        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets(0),
            bottomBar = {
                GlassBottomBar(selectedTab) { selectedTab = it }
            }
        ) { padding ->
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(bottom = padding.calculateBottomPadding())
                    .statusBarsPadding()
            ) {
                Header()
                SearchField(search, { search = it })
                StoriesRow()
                FolderRow(selectedFolder) { selectedFolder = it }
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (selectedFolder == "Все чаты") "Сообщения" else selectedFolder,
                        color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                    Text("Изменить", color = Accent, fontSize = 13.sp)
                }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(chats.filter {
                        (search.isBlank() || it.name.contains(search, true) || it.message.contains(search, true)) &&
                            (selectedFolder != "Личные" || it.name == "Ульяна" || it.name == "Избранное")
                    }) { chat ->
                        ChatRow(chat)
                    }
                }
            }
        }
    }
}

@Composable
private fun Header() {
    Row(
        Modifier.fillMaxWidth().padding(start = 20.dp, end = 16.dp, top = 7.dp, bottom = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text("TELEGRAM", color = Muted, fontSize = 10.sp, letterSpacing = 2.2.sp, fontWeight = FontWeight.SemiBold)
            Text("Чаты", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
        }
        GlassIconButton(Icons.Default.Edit, "Новое сообщение")
        Spacer(Modifier.width(9.dp))
        GlassIconButton(Icons.Default.MoreHoriz, "Ещё")
    }
}

@Composable
private fun GlassIconButton(icon: androidx.compose.ui.graphics.vector.ImageVector, description: String) {
    Box(
        Modifier.size(43.dp).clip(CircleShape)
            .background(Color.White.copy(alpha = 0.075f))
            .border(1.dp, Color.White.copy(alpha = 0.10f), CircleShape)
            .clickable { },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = Color.White, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun SearchField(value: String, onValueChange: (String) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(17.dp))
            .background(Color.White.copy(alpha = 0.075f))
            .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(17.dp))
            .padding(horizontal = 13.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Default.Search, null, tint = Muted, modifier = Modifier.size(20.dp))
        TextField(
            value = value, onValueChange = onValueChange,
            modifier = Modifier.weight(1f),
            placeholder = { Text("Поиск", color = Muted, fontSize = 15.sp) },
            singleLine = true,
            colors = TextFieldDefaults.colors(
                focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                focusedContainerColor = Color.Transparent, unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
                cursorColor = Accent
            )
        )
        Icon(Icons.Default.MicNone, null, tint = Muted, modifier = Modifier.size(19.dp))
    }
}

@Composable
private fun StoriesRow() {
    val stories = listOf("Ваша история", "Ульяна", "Макс", "Алина", "Друзья", "Новости")
    val colors = listOf(Color(0xFF3B82C4), Color(0xFFB66D9B), Color(0xFF6E8BC4), Color(0xFFB98263), Color(0xFF6D9B83), Color(0xFF9276C8))
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 17.dp, bottom = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Spacer(Modifier.width(4.dp))
        stories.forEachIndexed { index, name ->
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(58.dp)) {
                Box {
                    Box(
                        Modifier.size(55.dp).clip(CircleShape)
                            .background(Brush.linearGradient(listOf(colors[index], colors[index].copy(alpha = 0.45f))))
                            .border(2.dp, if (index == 0) Color.White.copy(alpha = 0.24f) else Accent, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (index == 0) Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(25.dp))
                        else Text(name.take(1), color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
                    }
                    if (index == 0) {
                        Box(Modifier.align(Alignment.BottomEnd).size(18.dp).clip(CircleShape).background(Accent).border(2.dp, Bg, CircleShape),
                            contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(12.dp))
                        }
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(name, color = if (index == 0) Muted else Color.White.copy(alpha = 0.86f), fontSize = 10.sp,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Spacer(Modifier.width(4.dp))
    }
}

@Composable
private fun FolderRow(selected: String, onSelect: (String) -> Unit) {
    val folders = listOf("Все чаты", "Личные", "Группы", "Каналы")
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 3.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        folders.forEach { folder ->
            val active = selected == folder
            Box(
                Modifier.clip(RoundedCornerShape(50))
                    .background(if (active) Color.White.copy(alpha = 0.17f) else Color.White.copy(alpha = 0.045f))
                    .border(1.dp, Color.White.copy(alpha = if (active) 0.16f else 0.055f), RoundedCornerShape(50))
                    .clickable { onSelect(folder) }
                    .padding(horizontal = 15.dp, vertical = 9.dp)
            ) {
                Text(folder, color = if (active) Color.White else Muted, fontSize = 12.sp,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal)
            }
        }
    }
}

@Composable
private fun ChatRow(chat: Chat) {
    Row(
        Modifier.fillMaxWidth().clickable { }.padding(horizontal = 18.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(54.dp).clip(CircleShape)
                .background(Brush.linearGradient(listOf(chat.color, chat.color.copy(alpha = 0.58f)))),
            contentAlignment = Alignment.Center
        ) {
            Text(chat.initials, color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(chat.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (chat.verified) {
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Default.Verified, null, tint = Accent, modifier = Modifier.size(14.dp))
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(chat.message, color = Muted, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.Center) {
            Text(chat.time, color = if (chat.unread > 0) Accent else Muted, fontSize = 10.sp)
            Spacer(Modifier.height(6.dp))
            if (chat.unread > 0) {
                Box(Modifier.defaultMinSize(minWidth = 19.dp, minHeight = 19.dp)
                    .clip(CircleShape).background(Accent).padding(horizontal = 5.dp),
                    contentAlignment = Alignment.Center) {
                    Text(chat.unread.toString(), color = Bg, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            } else if (chat.pinned) {
                Icon(Icons.Default.PushPin, null, tint = Muted, modifier = Modifier.size(13.dp))
            }
        }
    }
    HorizontalDivider(Modifier.padding(start = 84.dp, end = 18.dp), color = Color.White.copy(alpha = 0.055f))
}

@Composable
private fun GlassBottomBar(selected: String, onSelect: (String) -> Unit) {
    val tabs = listOf(
        Triple("Чаты", Icons.Default.ChatBubble, "Чаты"),
        Triple("Контакты", Icons.Default.PeopleAlt, "Контакты"),
        Triple("Звонки", Icons.Default.Call, "Звонки"),
        Triple("Настройки", Icons.Default.Settings, "Настройки")
    )
    Row(
        Modifier.fillMaxWidth().navigationBarsPadding()
            .padding(start = 14.dp, end = 14.dp, bottom = 8.dp)
            .clip(RoundedCornerShape(25.dp))
            .background(Color(0xE61B2230))
            .border(1.dp, Color.White.copy(alpha = 0.13f), RoundedCornerShape(25.dp))
            .padding(vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { (label, icon, key) ->
            val active = selected == key
            Column(
                Modifier.weight(1f).clip(RoundedCornerShape(17.dp)).clickable { onSelect(key) }
                    .padding(vertical = 3.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(icon, null, tint = if (active) Accent else Muted, modifier = Modifier.size(21.dp))
                Spacer(Modifier.height(3.dp))
                Text(label, color = if (active) Accent else Muted, fontSize = 9.sp,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal)
            }
        }
    }
}
