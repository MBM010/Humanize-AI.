package com.mbm.humanizeai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

private val Cherry = Color(0xFFA80F20)
private val Cream = Color(0xFFFFF9EF)
private val Mustard = Color(0xFFD6A52C)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Cherry, secondary = Mustard, background = Cream, surface = Cream)) {
                HumanizeHome()
            }
        }
    }
}

@Composable
private fun HumanizeHome() {
    var input by remember { mutableStateOf("") }
    var output by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Enter text, then check it before rewriting.") }
    var busy by remember { mutableStateOf(false) }
    var style by remember { mutableStateOf("Natural and Conversational") }
    val styles = listOf("Natural and Conversational", "Simple English", "Professional", "Academic", "Friendly", "Clear and Concise")
    val words = input.trim().split(Regex("\\s+")).count { it.isNotBlank() }

    Surface(Modifier.fillMaxSize(), color = Cream) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Text("✦  HUMANIZE AI", style = MaterialTheme.typography.headlineMedium, color = Cherry)
            Text("CHECK • HUMANIZE • VERIFY", style = MaterialTheme.typography.labelMedium, color = Color.DarkGray)
            Text("Make your writing clearer and more natural.", style = MaterialTheme.typography.titleMedium)
            OutlinedTextField(
                value = input, onValueChange = { input = it }, modifier = Modifier.fillMaxWidth().heightIn(min = 190.dp),
                label = { Text("Paste or type your text") }, placeholder = { Text("Start writing here…") }
            )
            Text("$words words • ${input.length} characters", style = MaterialTheme.typography.bodySmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { input = "" }, enabled = input.isNotEmpty()) { Text("Clear") }
                OutlinedButton(onClick = { output = input; status = "Original text copied to result area." }, enabled = input.isNotBlank()) { Text("Keep original") }
            }
            Text("Rewriting style", style = MaterialTheme.typography.titleSmall)
            var expanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                OutlinedTextField(value = style, onValueChange = {}, readOnly = true, modifier = Modifier.menuAnchor().fillMaxWidth(), label = { Text("Style") })
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    styles.forEach { s -> DropdownMenuItem(text = { Text(s) }, onClick = { style = s; expanded = false }) }
                }
            }
            Button(onClick = {
                if (input.isBlank()) status = "Enter some text first."
                else status = analyzeText(input)
            }, modifier = Modifier.fillMaxWidth(), enabled = !busy) { Text("CHECK TEXT") }
            Button(onClick = {
                if (input.isBlank()) status = "Enter some text first."
                else {
                    busy = true
                    status = "Processing…"
                }
            }, modifier = Modifier.fillMaxWidth(), enabled = !busy) { Text(if (busy) "WORKING…" else "HUMANIZE TEXT") }
            if (busy) {
                LaunchedEffect(input, style) {
                    val result = withContext(Dispatchers.IO) { AiClient.rewrite(input, style) }
                    output = result.first
                    status = result.second
                    busy = false
                }
                LinearProgressIndicator(Modifier.fillMaxWidth())
            }
            Text(status, style = MaterialTheme.typography.bodyMedium)
            if (output.isNotBlank()) {
                Text("RESULT", style = MaterialTheme.typography.titleMedium, color = Cherry)
                OutlinedTextField(value = output, onValueChange = { output = it }, modifier = Modifier.fillMaxWidth().heightIn(min = 140.dp))
            }
            OutlinedButton(onClick = { status = runDiagnostics(input, output) }, modifier = Modifier.fillMaxWidth()) {
                Text("FIX ALL BUGS / RUN DIAGNOSTICS")
            }
            Text("AI-style checks are heuristic signals, not proof of authorship. Never rely on them for high-stakes decisions.", style = MaterialTheme.typography.bodySmall)
            Text("Privacy: this starter processes checks on-device. Rewriting sends text only when a backend URL is configured; review the backend privacy policy before enabling it.", style = MaterialTheme.typography.bodySmall)
        }
    }
}

private fun analyzeText(text: String): String {
    val sentences = text.split(Regex("[.!?]+")).map { it.trim() }.filter { it.isNotEmpty() }
    val repeated = sentences.groupingBy { it.lowercase().take(24) }.eachCount().values.any { it > 1 }
    val avg = if (sentences.isEmpty()) 0 else sentences.sumOf { it.split(Regex("\\s+")).size } / sentences.size
    val observations = mutableListOf<String>()
    if (repeated) observations += "Some repeated sentence openings or patterns were found."
    if (avg > 28) observations += "Some sentences are long and may benefit from splitting."
    if (sentences.size >= 3) observations += "Sentence length and structure can be reviewed for variety."
    if (observations.isEmpty()) observations += "No obvious repetition signal was found by the basic local checks."
    return "INCONCLUSIVE — these are simple linguistic checks, not an AI detector. " + observations.joinToString(" ")
}

private fun runDiagnostics(input: String, output: String): String {
    val checks = listOf(
        "Input state: " + if (input.length <= 100_000) "OK" else "Large text; consider splitting it.",
        "Result state: " + if (output.length <= 100_000) "OK" else "Large result.",
        "Local analysis module: available",
        "Backend: " + if (BuildConfig.AI_BACKEND_URL.isBlank()) "not configured (demo-safe mode)" else "configured; connectivity checked when used",
        "Automatic repair: no source-code or Android-system modifications are permitted."
    )
    return "DIAGNOSTICS COMPLETE\n" + checks.joinToString("\n") + "\nNo automatic source-code fixes are possible from inside an installed APK."
}

private object AiClient {
    private val client = OkHttpClient.Builder().callTimeout(90, TimeUnit.SECONDS).build()
    suspend fun rewrite(text: String, style: String): Pair<String, String> {
        val url = BuildConfig.AI_BACKEND_URL
        if (url.isBlank()) return text to "DEMO MODE: AI backend is not configured. No rewrite was fabricated. Configure a secure HTTPS backend to enable real AI humanization."
        return try {
            val payload = JSONObject().put("text", text).put("style", style)
            val request = Request.Builder().url(url).post(payload.toString().toRequestBody("application/json".toMediaType())).build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return text to "Backend error (${response.code}). Your original text is preserved."
                val body = JSONObject(response.body?.string().orEmpty())
                (body.optString("rewrittenText").takeIf { it.isNotBlank() } ?: text) to "Backend response received. Review meaning and factual accuracy before using."
            }
        } catch (e: Exception) {
            text to "Could not reach the AI backend. Your original text is preserved. Check the network and backend configuration."
        }
    }
}
