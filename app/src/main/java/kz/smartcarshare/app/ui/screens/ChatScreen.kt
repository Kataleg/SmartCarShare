package kz.smartcarshare.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import kotlinx.coroutines.delay
import kz.smartcarshare.app.data.Car
import kz.smartcarshare.app.data.Lang
import kz.smartcarshare.app.data.RentalViewModel
import kz.smartcarshare.app.data.formatTenge
import kz.smartcarshare.app.data.model.LocalUser
import kz.smartcarshare.app.data.repository.GeminiAiService
import kz.smartcarshare.app.ui.components.*
import kz.smartcarshare.app.ui.theme.*

private sealed class ChatItem {
    data class BotMsg(val text: String) : ChatItem()
    data class UserMsg(val text: String) : ChatItem()
    data class RecCard(val car: Car) : ChatItem()
    object TypingIndicator : ChatItem()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    vm: RentalViewModel,
    cars: List<Car>,
    currentUser: LocalUser? = null,
    lang: Lang = Lang.KZ,
    onCarChosen: (Int) -> Unit
) {
    val initialGreeting = if (lang == Lang.KZ) {
        "Сәлем! Мен Gemini ИИ-консультантымын. Көлік таңдау, шарттар, залог, тарифтер, филиалдар немесе брондау бойынша кез келген сұрағыңызға жауап беремін!"
    } else {
        "Привет! Я ИИ-консультант Gemini. Задайте мне любой вопрос по выбору авто, условиям аренды, залогу, филиалам или бронированию!"
    }

    var messages by remember(lang) {
        mutableStateOf<List<ChatItem>>(listOf(ChatItem.BotMsg(initialGreeting)))
    }

    var inputText by remember { mutableStateOf("") }
    var userApiKey by remember { mutableStateOf("") }
    var isApiKeyDialogVisible by remember { mutableStateOf(false) }

    val chips = remember(lang) {
        if (lang == Lang.KZ) {
            listOf("🚗 3000₸ дейінгі көліктер", "⭐ Эконом класс", "👨‍👩‍👧‍👦 7 орындық көліктер", "📄 Залог және құжаттар", "📍 2GIS мекенжайлар", "💎 Lux көліктер")
        } else {
            listOf("🚗 Машины до 3000₸", "⭐ Эконом класс", "👨‍👩‍👧‍👦 7-местные авто", "📄 Залог и документы", "📍 Адреса и 2GIS", "💎 Люкс авто")
        }
    }

    var pendingReply by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Surface1,
        unfocusedContainerColor = Surface1,
        focusedBorderColor = Ice,
        unfocusedBorderColor = BorderColor,
        focusedLabelColor = Ice,
        unfocusedLabelColor = TextMid,
        focusedTextColor = TextHi,
        unfocusedTextColor = TextHi
    )

    fun sendMessage(text: String) {
        if (text.isBlank()) return
        val userText = text.trim()
        messages = messages + ChatItem.UserMsg(userText) + ChatItem.TypingIndicator
        inputText = ""
        pendingReply = userText
    }

    LaunchedEffect(pendingReply) {
        val reply = pendingReply ?: return@LaunchedEffect
        delay(400)

        val historyPairs = messages
            .filter { it is ChatItem.UserMsg || it is ChatItem.BotMsg }
            .takeLast(10)
            .map {
                if (it is ChatItem.UserMsg) Pair(it.text, true) else Pair((it as ChatItem.BotMsg).text, false)
            }

        val activeFilters = mutableListOf<String>()
        if (vm.selectedCompanyFilter != "Барлығы" && vm.selectedCompanyFilter != "Все") activeFilters.add("Компания: ${vm.selectedCompanyFilter}")
        if (vm.selectedClass != "Барлығы" && vm.selectedClass != "Все") activeFilters.add("Класс: ${vm.selectedClass}")
        if (vm.selectedBrand != "Барлығы" && vm.selectedBrand != "Все") activeFilters.add("Марка: ${vm.selectedBrand}")
        if (vm.selectedBodyType != "Барлығы" && vm.selectedBodyType != "Все") activeFilters.add("Кузов: ${vm.selectedBodyType}")
        if (vm.selectedSeatsFilter != "Барлығы" && vm.selectedSeatsFilter != "Все") activeFilters.add("Места: ${vm.selectedSeatsFilter}")
        if (vm.selectedTransmission != "Барлығы" && vm.selectedTransmission != "Все") activeFilters.add("КПП: ${vm.selectedTransmission}")
        if (vm.selectedFuelType != "Барлығы" && vm.selectedFuelType != "Все") activeFilters.add("Топливо: ${vm.selectedFuelType}")
        val filtersSummary = if (activeFilters.isEmpty()) "Фильтры не выбраны (показан весь каталог)" else activeFilters.joinToString(", ")

        // Generate response using 100% Generative Gemini AI Model with full Live Application State
        val (botText, recommendedCars) = GeminiAiService.generateResponse(
            userQuery = reply,
            cars = cars,
            favoriteCars = vm.favoriteCars,
            activeFiltersSummary = filtersSummary,
            user = currentUser,
            lang = lang,
            customKey = userApiKey,
            chatHistory = historyPairs
        )

        messages = messages.filter { it !is ChatItem.TypingIndicator }

        val geminiResponses = mutableListOf<ChatItem>()
        geminiResponses.add(ChatItem.BotMsg(botText))
        recommendedCars.forEach { geminiResponses.add(ChatItem.RecCard(it)) }
        messages = messages + geminiResponses

        pendingReply = null
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconBadge(Icons.Filled.SmartToy, bg = Amber, tint = AmberOnDark, sizeDp = 42)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (lang == Lang.KZ) "Gemini ИИ Көмекші" else "ИИ-Помощник Gemini",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextHi,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    if (lang == Lang.KZ) "Генеративті ИИ 24/7" else "Генеративная нейросеть 24/7",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMid
                )
            }
            IconButton(
                onClick = { isApiKeyDialogVisible = true },
                modifier = Modifier
                    .padding(end = 6.dp)
                    .background(Surface1, RoundedCornerShape(12.dp))
                    .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
            ) {
                Icon(Icons.Filled.Key, contentDescription = "API Key", tint = Amber)
            }
            IconButton(
                onClick = {
                    messages = listOf(ChatItem.BotMsg(initialGreeting))
                },
                modifier = Modifier
                    .background(Surface1, RoundedCornerShape(12.dp))
                    .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
            ) {
                Icon(Icons.Filled.DeleteSweep, contentDescription = "Тазалау", tint = TextMid)
            }
        }

        // Messages List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages) { item ->
                when (item) {
                    is ChatItem.BotMsg -> Bubble(item.text, isUser = false)
                    is ChatItem.UserMsg -> Bubble(item.text, isUser = true)
                    is ChatItem.RecCard -> RecCardRow(item.car, lang) { onCarChosen(item.car.id) }
                    ChatItem.TypingIndicator -> TypingBubble(lang)
                }
            }
        }

        // Quick Suggestion Chips
        if (chips.isNotEmpty()) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(chips) { chipText ->
                    Box(
                        modifier = Modifier
                            .background(Surface1, RoundedCornerShape(100.dp))
                            .border(1.dp, BorderColor, RoundedCornerShape(100.dp))
                            .clickable { sendMessage(chipText) }
                            .padding(horizontal = 13.dp, vertical = 8.dp)
                    ) {
                        Text(chipText, style = MaterialTheme.typography.bodySmall, color = TextHi, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        // Input Field
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Navy800)
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = inputText,
                onValueChange = { inputText = it },
                placeholder = { Text(if (lang == Lang.KZ) "ИИ-ге кез келген сұрақ қойыңыз..." else "Спросите ИИ о чем угодно...", color = TextMid) },
                colors = textFieldColors,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            IconButton(
                onClick = { sendMessage(inputText) },
                modifier = Modifier
                    .size(48.dp)
                    .background(Amber, CircleShape)
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Жіберу", tint = AmberOnDark, modifier = Modifier.size(20.dp))
            }
        }
    }

    if (isApiKeyDialogVisible) {
        AlertDialog(
            onDismissRequest = { isApiKeyDialogVisible = false },
            containerColor = Surface1,
            title = {
                Text(
                    text = if (lang == Lang.KZ) "Google Gemini API Key" else "Настройка Google Gemini API Key",
                    color = TextHi,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (lang == Lang.KZ) {
                            "Google AI Studio-дан (aistudio.google.com) тегін API кілтін енгізіңіз:"
                        } else {
                            "Введите бесплатный Gemini API Key из Google AI Studio (aistudio.google.com) для прямых ответов нейросети:"
                        },
                        color = TextMid,
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = userApiKey,
                        onValueChange = { userApiKey = it },
                        placeholder = { Text("AIzaSy...", color = TextMid) },
                        colors = textFieldColors,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        GeminiAiService.setApiKey(userApiKey)
                        isApiKeyDialogVisible = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Amber)
                ) {
                    Text(if (lang == Lang.KZ) "Сақтау" else "Сохранить", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { isApiKeyDialogVisible = false }) {
                    Text(if (lang == Lang.KZ) "Жабу" else "Закрыть", color = TextMid)
                }
            }
        )
    }
}

@Composable
private fun Bubble(text: String, isUser: Boolean) {
    val context = LocalContext.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 290.dp)
                .background(
                    if (isUser) Amber else Surface1,
                    RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isUser) 16.dp else 4.dp,
                        bottomEnd = if (isUser) 4.dp else 16.dp
                    )
                )
                .border(
                    1.dp,
                    if (isUser) Amber else BorderColor,
                    RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isUser) 16.dp else 4.dp,
                        bottomEnd = if (isUser) 4.dp else 16.dp
                    )
                )
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            val isLink = text.contains("2gis.kz")
            if (isLink) {
                Column {
                    Text(
                        text = text,
                        color = if (isUser) AmberOnDark else TextHi,
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "👉 Open 2GIS Map",
                        color = Ice,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://2gis.kz/astana/geo/70000001054775158"))
                            context.startActivity(intent)
                        }
                    )
                }
            } else {
                Text(
                    text = text,
                    color = if (isUser) AmberOnDark else TextHi,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

@Composable
private fun TypingBubble(lang: Lang) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .background(Surface1, RoundedCornerShape(16.dp))
                .border(1.dp, BorderColor, RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CircularProgressIndicator(
                    color = Ice,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = if (lang == Lang.KZ) "Gemini ИИ жауап дайындап жатыр..." else "ИИ Gemini печатает ответ...",
                    color = TextMid,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun RecCardRow(car: Car, lang: Lang, onSelect: () -> Unit) {
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Surface1, RoundedCornerShape(18.dp))
            .border(1.dp, Ice.copy(alpha = 0.35f), RoundedCornerShape(18.dp))
            .clickable { onSelect() }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (car.displayImageUrl.isNotBlank()) {
            Box(
                modifier = Modifier
                    .size(width = 80.dp, height = 58.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Surface2, RoundedCornerShape(12.dp))
                    .border(1.dp, BorderColor, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(car.displayImageUrl)
                        .crossfade(true)
                        .setHeader("User-Agent", "Mozilla/5.0 (Linux; Android)")
                        .build(),
                    contentDescription = car.name,
                    contentScale = ContentScale.Crop,
                    error = rememberVectorPainter(if (car.isLux) Icons.Filled.Star else Icons.Filled.DirectionsCar),
                    placeholder = rememberVectorPainter(if (car.isLux) Icons.Filled.Star else Icons.Filled.DirectionsCar),
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = car.name,
                style = MaterialTheme.typography.titleMedium,
                color = TextHi,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = "${car.company} · ${car.transmission} · ${car.seats}",
                style = MaterialTheme.typography.bodySmall,
                color = TextMid,
                maxLines = 1
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "${formatTenge(car.pricePerHour)} ₸ / сағ",
                style = MaterialTheme.typography.bodyMedium,
                color = Amber,
                fontWeight = FontWeight.ExtraBold
            )
        }

        Surface(
            color = Ice.copy(alpha = 0.15f),
            shape = RoundedCornerShape(100.dp)
        ) {
            Text(
                text = if (lang == Lang.KZ) "Қарау" else "Перейти",
                color = Ice,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}
