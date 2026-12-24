package com.serbianapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val FacebookBlue = Color(0xFF1877F2)
private val PageBackground = Color(0xFFF0F2F5)
private val MainText = Color(0xFF1C1E21)
private val SecondaryText = Color(0xFF65676B)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { SerbianApp() }
    }
}

@Composable
private fun SerbianApp() {
    var selectedTab by remember { mutableStateOf(0) }
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = FacebookBlue,
            onPrimary = Color.White,
            background = PageBackground,
            surface = Color.White,
            onSurface = MainText
        )
    ) {
        Scaffold(
            containerColor = PageBackground,
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    val items = listOf("Главная", "Словарь", "Разговорник", "Профиль")
                    val icons = listOf(Icons.Default.Home, Icons.Default.Book, Icons.Default.Chat, Icons.Default.Person)
                    items.forEachIndexed { index, label ->
                        NavigationBarItem(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            icon = { Icon(icons[index], contentDescription = label) },
                            label = { Text(label, maxLines = 1) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = FacebookBlue,
                                selectedTextColor = FacebookBlue,
                                indicatorColor = Color(0xFFE7F3FF),
                                unselectedIconColor = SecondaryText,
                                unselectedTextColor = SecondaryText
                            )
                        )
                    }
                }
            }
        ) { padding ->
            when (selectedTab) {
                0 -> HomeScreen(Modifier.padding(padding))
                1 -> SimpleScreen("Словарь", "Здесь появится база сербских слов")
                2 -> SimpleScreen("Разговорник", "Здесь появятся тематические диалоги")
                else -> SimpleScreen("Профиль", "Твой прогресс обучения")
            }
        }
    }
}

@Composable
private fun HomeScreen(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Serbian", color = FacebookBlue, fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Text("Учить сербский каждый день", color = SecondaryText, fontSize = 14.sp)
        }
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = FacebookBlue),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Продолжить обучение", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Короткие уроки и практика слов", color = Color.White.copy(alpha = .9f))
                    Button(
                        onClick = { },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = FacebookBlue)
                    ) { Text("Начать") }
                }
            }
        }
        item { SectionCard("Алфавит", "Сербская кириллица и латиница") }
        item { SectionCard("Уроки", "Слова, упражнения и короткие задания") }
        item { SectionCard("Повторение", "Карточки и работа над ошибками") }
    }
}

@Composable
private fun SectionCard(title: String, subtitle: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = MainText, fontWeight = FontWeight.SemiBold, fontSize = 17.sp)
            Text(subtitle, color = SecondaryText, fontSize = 14.sp)
        }
    }
}

@Composable
private fun SimpleScreen(title: String, subtitle: String) {
    Column(
        Modifier.fillMaxSize().background(PageBackground).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, color = MainText, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = SecondaryText)
    }
}
