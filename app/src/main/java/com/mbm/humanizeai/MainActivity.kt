package com.mbm.humanizeai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Cherry = Color(0xFFA80F20)
private val Cream = Color(0xFFFFF9EF)
private val Mustard = Color(0xFFD6A52C)
private val Ink = Color(0xFF29201D)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme(colorScheme = lightColorScheme(primary = Cherry, secondary = Mustard, background = Cream)) { HomeScreen() } }
    }
}

@Composable
private fun HomeScreen() {
    var source by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    var style by remember { mutableStateOf("Natural & Conversational") }
    var consent by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf("Ready when you are.") }
    val clipboard = LocalClipboardManager.current
    val words = source.trim().split(Regex("\\s+")).count { it.isNotBlank() }
    Surface(Modifier.fillMaxSize(), color = Cream) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp)) {
            Text("HUMANIZE AI", color = Cherry, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text("CHECK • HUMANIZE • VERIFY", color = Ink, fontSize = 12.sp)
            Spacer(Modifier.height(24.dp))
            Text("Make your writing clearer and more natural.", color = Ink, fontSize = 27.sp, fontWeight = FontWeight.Bold)
            Text("Preserve your meaning. Improve the flow.", color = Ink)
            Spacer(Modifier.height(20.dp))
            Text("YOUR TEXT", color = Cherry, fontWeight = FontWeight.Bold)
            OutlinedTextField(source, { source = it; result = "" }, Modifier.fillMaxWidth().heightIn(min = 160.dp), placeholder = { Text("Paste or type your text here…") }, shape = RoundedCornerShape(14.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("$words words • ${source.length} characters", fontSize = 12.sp)
                TextButton(onClick = { source = ""; result = "" }) { Text("Clear") }
            }
            Spacer(Modifier.height(10.dp))
            Text("WRITING STYLE", color = Cherry, fontWeight = FontWeight.Bold)
            var expanded by remember { mutableStateOf(false) }
            Box {
                OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) { Text(style) }
                DropdownMenu(expanded, { expanded = false }) {
                    listOf("Natural & Conversational", "Simple English", "Professional", "Academic", "Friendly", "Clear & Concise").forEach { item ->
                        DropdownMenuItem(text = { Text(item) }, onClick = { style = item; expanded = false })
                    }
                }
            }
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF0C7))) {
                Column(Modifier.padding(12.dp)) {
                    Text("PRIVACY CONSENT", color = Cherry, fontWeight = FontWeight.Bold)
                    Text("Real rewriting sends your text to a configured AI service. Do not submit sensitive information.")
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Checkbox(consent, { consent = it })
                        Text("I consent to sending this text.")
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Button(onClick = {
                notice = when {
                    source.isBlank() -> "Enter some text first."
                    !consent -> "Consent is required before sending text."
                    else -> { result = source.trim(); "DEMO MODE: this preview does not call a real AI model. Configure backend integration for live rewriting." }
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("HUMANIZE TEXT") }
            OutlinedButton(onClick = {
                notice = if (source.isBlank()) "Enter text to check." else {
                    val count = source.trim().split(Regex("\\s+")).size
                    "Basic writing check: $count words. This heuristic cannot identify AI authorship."
                }
            }, modifier = Modifier.fillMaxWidth()) { Text("CHECK WRITING") }
            Text(notice, color = Cherry, fontSize = 13.sp)
            if (result.isNotBlank()) {
                Spacer(Modifier.height(14.dp))
                Text("DEMO OUTPUT", color = Cherry, fontWeight = FontWeight.Bold)
                Text(result, Modifier.fillMaxWidth().padding(vertical = 8.dp), color = Ink)
                TextButton(onClick = { clipboard.setText(AnnotatedString(result)) }) { Text("Copy result") }
            }
            Spacer(Modifier.height(18.dp))
            Text("Analysis is a limited writing-quality heuristic, not proof of AI or human authorship.", fontSize = 11.sp, color = Color.Gray)
        }
    }
}