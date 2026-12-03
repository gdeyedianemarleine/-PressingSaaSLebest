package com.example.feature.ai

import android.graphics.Bitmap
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.design.EmptyStateView
import com.example.core.design.PhotoAttachBar
import com.example.core.design.SectionHeader
import com.example.core.design.StatusChip
import com.example.core.navigation.AppNavigator
import com.example.core.navigation.ScreenId
import com.example.ui.AiUiState
import com.example.ui.PressingAppUiState
import com.example.ui.PressingViewModel
import com.example.ui.saveAiSettings
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TurquoiseTealAccessible
import com.example.ui.theme.WarningAmber
import com.example.ui.validateAiLog

@Composable
fun Group16AiRouter(
    screenId: ScreenId,
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator
) {
    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(
                ScreenId.E153 to "Assistant",
                ScreenId.E154 to "Reconnaissance",
                ScreenId.E155 to "Anomalies",
                ScreenId.E156 to "Prévisions",
                ScreenId.E157 to "Paramètres IA"
            ).forEach { (sid, lbl) ->
                FilterChip(
                    selected = screenId == sid,
                    onClick = { navigator.openScreen(sid) },
                    label = { Text(lbl, maxLines = 1) }
                )
            }
        }
        when (screenId) {
            ScreenId.E153 -> AiAssistantScreen(state, viewModel, navigator)
            ScreenId.E154 -> AiGarmentRecognitionScreen(viewModel)
            ScreenId.E155 -> AiAnomaliesAnalysisScreen(state, viewModel)
            ScreenId.E156 -> AiForecastsScreen(state, viewModel)
            ScreenId.E157 -> AiSettingsScreen(viewModel)
            else -> AiAssistantScreen(state, viewModel, navigator)
        }
    }
}

@Composable
fun AiAssistantScreen(
    state: PressingAppUiState,
    viewModel: PressingViewModel,
    navigator: AppNavigator? = null
) {
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val settings by viewModel.localSettings.collectAsStateWithLifecycle()
    var prompt by remember { mutableStateOf("") }

    val quickPrompts = listOf(
        "F290" to "Résume l'activité du pressing aujourd'hui en FCFA",
        "F291" to "Prévois la charge de l'atelier avec les pièces en cours",
        "F292" to "Analyse les stocks critiques à réapprovisionner",
        "F293" to "Vérifie les anomalies financières ou créances clients",
        "F295" to "Prépare un message WhatsApp poli pour les commandes prêtes"
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Assistant IA",
                subtitle = if (settings.aiConsentEnabled) "Basé sur vos données réelles • Validation humaine obligatoire" else "Consentement IA désactivé",
                actionText = if (navigator != null) "Paramètres" else null,
                onAction = { navigator?.openScreen(ScreenId.E157) }
            )
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                quickPrompts.forEach { (code, text) ->
                    FilterChip(
                        selected = false,
                        onClick = { viewModel.askAiAssistant(text, code) },
                        label = { Text("${text.take(28)}...") }
                    )
                }
            }
        }
        item {
            Card(shape = RoundedCornerShape(16.dp)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = prompt,
                        onValueChange = { prompt = it },
                        label = { Text("Posez une question sur votre pressing") },
                        modifier = Modifier.fillMaxWidth().testTag("ai_prompt_input")
                    )
                    Button(
                        enabled = prompt.trim().length >= 3 && aiState !is AiUiState.Loading,
                        onClick = { viewModel.askAiAssistant(prompt.trim(), "F289"); prompt = "" },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).testTag("ai_send_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Analyser")
                    }
                }
            }
        }
        item { AiResultBanner(aiState) }
        item { SectionHeader(title = "Historique des analyses (${state.ops.aiLogs.size})") }
        if (state.ops.aiLogs.isEmpty()) {
            item { EmptyStateView(Icons.Filled.AutoAwesome, "Aucun historique IA", "Chaque analyse effectuée apparaît ici.") }
        } else {
            items(state.ops.aiLogs, key = { it.id }) { log ->
                Card(shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(aiFeatureLabel(log.featureCode), fontWeight = FontWeight.Bold)
                            StatusChip(if (log.humanValidated) "Validé" else "À valider", if (log.humanValidated) SuccessGreen else WarningAmber)
                        }
                        Text(log.promptSummary, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                        Text(log.responseSummary.take(240), style = MaterialTheme.typography.bodySmall)
                        if (!log.humanValidated) {
                            OutlinedButton(onClick = { viewModel.validateAiLog(log.id) }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text("Confirmer validation humaine")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AiGarmentRecognitionScreen(viewModel: PressingViewModel) {
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    var uri by remember { mutableStateOf("") }
    var bmp by remember { mutableStateOf<Bitmap?>(null) }
    var acceptedNote by remember { mutableStateOf<String?>(null) }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Reconnaissance vêtement", "Détection catégorie, matière et défauts avec validation")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PhotoAttachBar(currentUri = uri, onPhotoSelected = { u, b -> uri = u; bmp = b })
                    Button(
                        enabled = bmp != null && aiState !is AiUiState.Loading,
                        onClick = { viewModel.analyzeGarmentPhotoWithAi(bmp!!, "") },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) { Text("Analyser le vêtement") }
                    if (aiState is AiUiState.GarmentSuggested) {
                        val sug = (aiState as AiUiState.GarmentSuggested).suggestion
                        Text("${sug.suggestedCategory} • ${sug.suggestedColor} • ${sug.suggestedMaterial}", fontWeight = FontWeight.Bold)
                        Text("Défauts : ${sug.possibleDefects}", style = MaterialTheme.typography.bodySmall)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { viewModel.resetAiState(); acceptedNote = "Suggestion rejetée" }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) { Text("Rejeter") }
                            Button(onClick = { acceptedNote = "Validé : ${sug.suggestedCategory} (${sug.suggestedColor})"; viewModel.resetAiState() }, modifier = Modifier.weight(1f).defaultMinSize(minHeight = 48.dp)) { Text("Accepter") }
                        }
                    }
                    acceptedNote?.let { Text(it, color = SuccessGreen, fontWeight = FontWeight.SemiBold) }
                }
            }
        }
    }
}

@Composable
private fun AiAnomaliesAnalysisScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    val blocked = state.workflow.garments.count { it.damagedBlocked }
    val lowStock = state.ops.stockItems.count { it.quantity <= it.minThreshold }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Analyse des anomalies", "${state.kpis.overdueCount} retards • $blocked incidents • $lowStock ruptures")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Signaux détectés en temps réel :", fontWeight = FontWeight.Bold)
                    Text("• Commandes en retard : ${state.kpis.overdueCount}")
                    Text("• Pièces bloquées incident : $blocked")
                    Text("• Stocks sous seuil : $lowStock")
                    Button(
                        onClick = { viewModel.askAiAssistant("Analyse ces anomalies d'exploitation et propose des actions prioritaires.", "F293") },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) { Text("Lancer l'analyse") }
                }
            }
        }
        item { AiResultBanner(aiState) }
    }
}

@Composable
private fun AiForecastsScreen(state: PressingAppUiState, viewModel: PressingViewModel) {
    val aiState by viewModel.aiState.collectAsStateWithLifecycle()
    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Prévisions & recommandations", "Charge atelier : ${state.kpis.activeGarmentsCount} pièces")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Données disponibles : ${state.workflow.orders.size} commandes, ${state.ops.stockItems.size} produits stock.")
                    Button(
                        onClick = { viewModel.askAiAssistant("Estime la charge atelier des 48h et les réapprovisionnements utiles.", "F291") },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) { Text("Calculer les prévisions") }
                }
            }
        }
        item { AiResultBanner(aiState) }
    }
}

@Composable
private fun AiSettingsScreen(viewModel: PressingViewModel) {
    val settings by viewModel.localSettings.collectAsStateWithLifecycle()
    var consent by remember(settings) { mutableStateOf(settings.aiConsentEnabled) }
    var autoClassify by remember(settings) { mutableStateOf(settings.aiAutoClassifyEnabled) }

    LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            SectionHeader("Paramètres IA", "Contrôle de confidentialité et limites d'usage")
            Card(shape = RoundedCornerShape(14.dp)) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Activer l'assistant IA", modifier = Modifier.weight(1f))
                        Switch(checked = consent, onCheckedChange = { consent = it })
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Suggérer classement photo à la réception", modifier = Modifier.weight(1f))
                        Switch(checked = autoClassify, onCheckedChange = { autoClassify = it })
                    }
                    Button(
                        onClick = { viewModel.saveAiSettings(consent, autoClassify) },
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
                    ) { Text("Enregistrer paramètres IA") }
                }
            }
        }
    }
}

@Composable
private fun AiResultBanner(aiState: AiUiState) {
    when (aiState) {
        is AiUiState.Loading -> Row(verticalAlignment = Alignment.CenterVertically) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            Spacer(Modifier.width(8.dp))
            Text("Analyse en cours...")
        }
        is AiUiState.Streaming -> Surface(color = RoyalBlue.copy(alpha = 0.08f), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Text(aiState.text, modifier = Modifier.padding(14.dp))
        }
        is AiUiState.Success -> Surface(color = TurquoiseTealAccessible.copy(alpha = 0.1f), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Text(aiState.text, modifier = Modifier.padding(14.dp))
        }
        is AiUiState.Error -> Text(aiState.message, color = MaterialTheme.colorScheme.error)
        else -> Unit
    }
}

private fun aiFeatureLabel(code: String): String = when (code) {
    "F290" -> "Résumé d'activité"
    "F291" -> "Prévisions atelier"
    "F292" -> "Analyse des stocks"
    "F293" -> "Contrôle des anomalies"
    "F295" -> "Aide rédaction"
    "F283-F287" -> "Reconnaissance vêtement"
    else -> "Assistant IA"
}
