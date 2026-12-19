package com.rpgturk.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

private val Bg = Color(0xFF11101A)
private val Panel = Color(0xFF1D1A2A)
private val Purple = Color(0xFFB89BFF)
private val Muted = Color(0xFFAAA4B8)
private data class ChatLine(val who: String, val text: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = darkColorScheme(primary = Purple, background = Bg, surface = Panel)) { RpgApp(this) } }
    }
}

@Composable
private fun RpgApp(context: Context) {
    val prefs = remember { context.getSharedPreferences("rpg_turk", Context.MODE_PRIVATE) }
    var tab by remember { mutableStateOf("Keşfet") }
    var hero by remember { mutableStateOf(prefs.getString("hero", "Gezgin") ?: "Gezgin") }
    var xp by remember { mutableIntStateOf(prefs.getInt("xp", 20)) }
    var level by remember { mutableIntStateOf(prefs.getInt("level", 1)) }
    var gold by remember { mutableIntStateOf(prefs.getInt("gold", 50)) }
    var character by remember { mutableStateOf("Luna") }
    var draft by remember { mutableStateOf("") }
    var messages by remember { mutableStateOf(loadMessages(prefs)) }
    var completed by remember { mutableStateOf(prefs.getBoolean("quest_done", false)) }
    fun saveProgress() { prefs.edit().putString("hero", hero).putInt("xp", xp).putInt("level", level).putInt("gold", gold).putBoolean("quest_done", completed).apply() }

    Column(Modifier.fillMaxSize().background(Bg)) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("RPG TÜRK", color = Purple, fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                    Text("Kendi hikâyeni yaşa.", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
                }
                Surface(color = Panel, shape = RoundedCornerShape(14.dp)) { Text("⚔  Seviye $level", color = Purple, modifier = Modifier.padding(12.dp), fontWeight = FontWeight.Bold) }
            }
            Spacer(Modifier.height(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatPill("⭐ XP", "$xp / 100", Modifier.weight(1f))
                StatPill("🪙 Altın", "$gold", Modifier.weight(1f))
                StatPill("🧙 Kahraman", hero, Modifier.weight(1f))
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth()) {
            when (tab) {
                "Keşfet" -> ExploreScreen(onChat = { character = it; tab = "Sohbet" }, onQuest = { tab = "Görevler" })
                "Sohbet" -> ChatScreen(character, messages, draft, { draft = it }, {
                    val input = draft.trim()
                    if (input.isNotEmpty()) {
                        val next = messages + ChatLine("Sen", input) + ChatLine(character, replyFor(input, character))
                        messages = next; saveMessages(prefs, next); draft = ""
                    }
                })
                "Karakter" -> CharacterScreen(hero, { hero = it; saveProgress() }, level, xp)
                "Görevler" -> QuestScreen(completed, {
                    if (!completed) { completed = true; xp += 80; gold += 25; if (xp >= 100) { level += 1; xp -= 100 }; saveProgress() }
                })
                else -> InventoryScreen(gold)
            }
        }
        Row(Modifier.fillMaxWidth().background(Panel).padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            listOf("Keşfet", "Sohbet", "Karakter", "Görevler", "Çanta").forEach { item ->
                Column(Modifier.clickable { tab = item }.padding(horizontal = 5.dp, vertical = 5.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(when(item) { "Keşfet" -> "⌂"; "Sohbet" -> "✉"; "Karakter" -> "♙"; "Görevler" -> "⚑"; else -> "▣" }, color = if (tab == item) Purple else Muted, fontSize = 20.sp)
                    Text(item, color = if (tab == item) Purple else Muted, fontSize = 10.sp)
                }
            }
        }
    }
}

@Composable private fun StatPill(title: String, value: String, modifier: Modifier = Modifier) {
    Surface(modifier, color = Panel, shape = RoundedCornerShape(12.dp)) { Column(Modifier.padding(10.dp)) { Text(title, color = Muted, fontSize = 10.sp); Text(value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1) } }
}

@Composable private fun ExploreScreen(onChat: (String) -> Unit, onQuest: () -> Unit) {
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("ÖNE ÇIKAN MACERA", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold); Surface(color = Panel, shape = RoundedCornerShape(20.dp)) { Column(Modifier.padding(18.dp)) { Text("🌙  EŞİĞİN ÖTESİNDE", color = Purple, fontSize = 12.sp, fontWeight = FontWeight.Bold); Text("Sisli Orman", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold); Text("Unutulmuş bir ormanda uyanıyorsun. Ağaçların arasından bir ses sana sesleniyor.", color = Muted, fontSize = 14.sp); Spacer(Modifier.height(12.dp)); Button(onClick = onQuest, colors = ButtonDefaults.buttonColors(containerColor = Purple)) { Text("Maceraya başla", color = Bg) } } } }
        item { Text("TANIŞABİLECEĞİN KARAKTERLER", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
        items(listOf("Luna" to "🌙 Gizemli büyücü · Sakin ve meraklı", "Kael" to "⚔️ Gezgin savaşçı · Cesur ve dobra", "Mira" to "🦊 Orman ruhu · Şakacı ve bilge")) { (name, desc) -> Surface(color = Panel, shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().clickable { onChat(name) }) { Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) { Column(Modifier.weight(1f)) { Text(name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp); Text(desc, color = Muted, fontSize = 12.sp) }; Text("Sohbet et  ›", color = Purple, fontSize = 12.sp) } } }
    }
}

@Composable private fun ChatScreen(character: String, messages: List<ChatLine>, draft: String, onDraft: (String) -> Unit, send: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 14.dp)) {
        Text("✦  $character ile rol yapma", color = Purple, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(8.dp))
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(9.dp), contentPadding = PaddingValues(vertical = 8.dp)) {
            items(messages) { line ->
                val mine = line.who == "Sen"
                Column(Modifier.fillMaxWidth(), horizontalAlignment = if (mine) Alignment.End else Alignment.Start) {
                    Text(line.who, color = Muted, fontSize = 10.sp)
                    Surface(color = if (mine) Color(0xFF40345D) else Panel, shape = RoundedCornerShape(14.dp)) { Text(line.text, color = Color.White, modifier = Modifier.padding(12.dp), fontSize = 14.sp) }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(Modifier.weight(1f), color = Panel, shape = RoundedCornerShape(18.dp)) { BasicTextField(value = draft, onValueChange = onDraft, modifier = Modifier.fillMaxWidth().padding(14.dp), textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp), decorationBox = { inner -> if (draft.isEmpty()) Text("Ne yapmak veya söylemek istersin?", color = Muted, fontSize = 13.sp); inner() }) }
            Spacer(Modifier.width(8.dp)); Button(onClick = send, colors = ButtonDefaults.buttonColors(containerColor = Purple), contentPadding = PaddingValues(horizontal = 18.dp, vertical = 13.dp)) { Text("Gönder", color = Bg) }
        }
    }
}

@Composable private fun CharacterScreen(hero: String, onHero: (String) -> Unit, level: Int, xp: Int) {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("KARAKTERİN", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Surface(color = Panel, shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) { Column(Modifier.padding(20.dp)) { Text("🧙", fontSize = 42.sp); Text(hero, color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold); Text("Seviye $level  ·  $xp XP", color = Purple); Text("Sınıf: Gezgin", color = Muted) } }
        Text("Kahramanının adını seç", color = Color.White, fontWeight = FontWeight.Bold)
        listOf("Gezgin", "Gölge", "Alev", "Yıldız").forEach { name -> OutlinedButton(onClick = { onHero(name) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors(contentColor = if (hero == name) Purple else Color.White)) { Text(if (hero == name) "✓  $name" else name) } }
        Text("İsim ve ilerleme bu cihazda saklanır.", color = Muted, fontSize = 12.sp)
    }
}

@Composable private fun QuestScreen(done: Boolean, complete: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("GÖREV PANOSU", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Surface(color = Panel, shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) { Column(Modifier.padding(18.dp)) { Text("🌲  Ormandaki fısıltı", color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold); Text("Ormanın derinliklerinden gelen gizemli sesi araştır.", color = Muted); Spacer(Modifier.height(12.dp)); Text(if (done) "✓ Tamamlandı · +80 XP · +25 altın" else "Ödül: 80 XP · 25 altın", color = Purple); Spacer(Modifier.height(10.dp)); Button(onClick = complete, enabled = !done, colors = ButtonDefaults.buttonColors(containerColor = Purple)) { Text(if (done) "Tamamlandı" else "Görevi tamamla", color = Bg) } } }
    }
}

@Composable private fun InventoryScreen(gold: Int) {
    Column(Modifier.fillMaxSize().padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("ENVANTER", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold); Text("🪙  $gold altın", color = Purple, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        listOf("🗡️  Paslı kısa kılıç" to "Saldırı +2", "🧪  Küçük sağlık iksiri" to "1 adet", "🧭  Eski pusula" to "Yön gösterir").forEach { (name, detail) -> Surface(color = Panel, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) { Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) { Text(name, color = Color.White, modifier = Modifier.weight(1f)); Text(detail, color = Muted, fontSize = 12.sp) } } }
    }
}

private fun replyFor(input: String, character: String): String {
    val s = input.lowercase()
    return when {
        s.contains("merhaba") || s.contains("selam") -> "$character gülümseyerek sana döner. ‘Selam yolcu. Seni bu diyarlara hangi rüzgâr sürükledi?’"
        s.contains("saldır") || s.contains("kılıç") -> "$character tetikte bir şekilde geri çekilir. ‘Dikkatli ol! Önce etrafı gözlemlemeliyiz.’"
        s.contains("kim") -> "$character gözlerini kısar. ‘Ben $character. Ama asıl soru şu: Sen kimsin ve bu hikâyede ne arıyorsun?’"
        else -> "$character söylediklerini dikkatle dinler. ‘İlginç... Biraz daha anlat. Bu kararımız yolculuğumuzun gidişatını değiştirebilir.’"
    }
}

private fun loadMessages(prefs: android.content.SharedPreferences): List<ChatLine> {
    val raw = prefs.getString("messages", null) ?: return listOf(ChatLine("Luna", "🌙 Sisli ormana hoş geldin, yolcu. Burada her fısıltının bir sırrı vardır. Bana, buraya neden geldiğini anlatır mısın?"))
    return try { val arr = JSONArray(raw); (0 until arr.length()).map { val o = arr.getJSONObject(it); ChatLine(o.getString("who"), o.getString("text")) } } catch (_: Exception) { emptyList() }
}
private fun saveMessages(prefs: android.content.SharedPreferences, messages: List<ChatLine>) {
    val arr = JSONArray(); messages.takeLast(100).forEach { val o = JSONObject(); o.put("who", it.who); o.put("text", it.text); arr.put(o) }; prefs.edit().putString("messages", arr.toString()).apply()
}
