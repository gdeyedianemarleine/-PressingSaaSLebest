package com.example.core.network

import android.graphics.Bitmap
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

data class GarmentAiSuggestion(
    val suggestedCategory: String,
    val suggestedColor: String,
    val suggestedMaterial: String,
    val possibleDefects: String,
    val suggestedService: String,
    val confidenceNote: String
)

class AiAssistantRepository {
    private val generalModel by lazy {
        Firebase.ai.generativeModel(modelName = "gemini-3.8-flash")
    }

    private val garmentAnalysisSchema = Schema.obj(
        properties = mapOf(
            "suggestedCategory" to Schema.string(description = "Catégorie de vêtement parmi T-shirt, Jeans, Costume, Robe de mariage, Drap, Serviette, Complet treillis, Chaussures, Couette, Toge, Chemise, Boubou, Débardeur, Divers articles"),
            "suggestedColor" to Schema.string(description = "Couleur dominante en français"),
            "suggestedMaterial" to Schema.string(description = "Matière probable à confirmer par l'agent (ex: Coton, Lin, Soie, Polyester, Jean, Cuir)"),
            "possibleDefects" to Schema.string(description = "Défauts visibles ou taches potentielles à inspecter, ou Aucun défaut visible"),
            "suggestedService" to Schema.string(description = "Service recommandé parmi LAVAGE_REPASSAGE, LAVAGE_SIMPLE, REPASSAGE, NETTOYAGE_A_SEC, DETACHAGE_SPECIAL"),
            "confidenceNote" to Schema.string(description = "Brève note explicative nécessitant validation humaine")
        )
    )

    private val garmentAnalyzerModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = garmentAnalysisSchema
            }
        )
    }

    suspend fun analyzeGarmentPhoto(bitmap: Bitmap, extraHint: String = ""): Result<GarmentAiSuggestion> {
        return try {
            val response = withTimeout(60_000L) {
                garmentAnalyzerModel.generateContent(
                    content {
                        image(bitmap)
                        text(
                            "Tu es un assistant expert de pressing en Côte d'Ivoire. Analyse cette photo de vêtement " +
                                "pour aider le réceptionniste. Toute suggestion doit être confirmée par un humain. " +
                                if (extraHint.isNotBlank()) "Contexte : $extraHint" else ""
                        )
                    }
                )
            }
            val raw = response.text ?: throw IllegalStateException("Aucune réponse reçue de l'assistant IA.")
            val json = JSONObject(raw)
            Result.success(
                GarmentAiSuggestion(
                    suggestedCategory = json.optString("suggestedCategory", "Divers articles"),
                    suggestedColor = json.optString("suggestedColor", ""),
                    suggestedMaterial = json.optString("suggestedMaterial", ""),
                    possibleDefects = json.optString("possibleDefects", "À vérifier visuellement"),
                    suggestedService = json.optString("suggestedService", "LAVAGE_REPASSAGE"),
                    confidenceNote = json.optString("confidenceNote", "Suggestion IA soumise à validation humaine")
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Garment AI analysis timed out", e)
            Result.failure(Exception("Délai dépassé (60s) lors de l'analyse. Veuillez réessayer."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Garment AI analysis failed", e)
            Result.failure(e)
        }
    }

    fun streamAssistantReply(prompt: String, businessContext: String): Flow<String> = flow {
        val fullPrompt = """
            Tu es l'assistant intelligent de PRESSING PRO MOBILE (Côte d'Ivoire, devise FCFA / XOF, comptabilité SYSCOHADA).
            Réponds de façon structurée, concise et professionnelle en français.
            Ne invente jamais de chiffres : utilise exclusivement les données autorisées ci-dessous.
            Rappelle que toute action métier ou financière requiert une validation humaine.

            Données autorisées du pressing :
            $businessContext

            Demande de l'utilisateur :
            $prompt
        """.trimIndent()

        val accumulated = StringBuilder()
        withTimeout(60_000L) {
            generalModel.generateContentStream(fullPrompt).collect { chunk ->
                val text = chunk.text.orEmpty()
                if (text.isNotEmpty()) {
                    accumulated.append(text)
                    emit(accumulated.toString())
                }
            }
        }
        if (accumulated.isBlank()) {
            throw IllegalStateException("L'assistant IA n'a retourné aucun contenu.")
        }
    }

    suspend fun generateSingleReply(prompt: String, businessContext: String): Result<String> {
        return try {
            val response = withTimeout(60_000L) {
                generalModel.generateContent(
                    """
                    Tu es l'assistant intelligent de PRESSING PRO MOBILE (FCFA, SYSCOHADA).
                    Réponds en français uniquement à partir des données fournies, sans inventer de statistiques.
                    Données autorisées :
                    $businessContext

                    Requête : $prompt
                    """.trimIndent()
                )
            }
            val text = response.text
            if (text.isNullOrBlank()) {
                Result.failure(IllegalStateException("Aucune réponse reçue de l'assistant IA."))
            } else {
                Result.success(text)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "AI single reply timed out", e)
            Result.failure(Exception("Délai dépassé (60s). Veuillez réessayer."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI single reply failed", e)
            Result.failure(e)
        }
    }

    private val labelScanSchema = Schema.obj(
        properties = mapOf(
            "detectedCode" to Schema.string(description = "Numéro de commande (ex: PP-0001), code pièce (ex: PP-0001-P01), ou numéro de téléphone lu sur le ticket/étiquette; vide si illisible"),
            "confidenceNote" to Schema.string(description = "Brève note en français sur ce qui a été lu")
        )
    )

    private val labelScannerModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = labelScanSchema
            }
        )
    }

    suspend fun extractCodeFromLabelImage(bitmap: Bitmap): Result<Pair<String, String>> {
        return try {
            val response = withTimeout(60_000L) {
                labelScannerModel.generateContent(
                    content {
                        image(bitmap)
                        text(
                            "Lis le numéro de commande pressing (ex: PP-0001), le code pièce (ex: PP-0001-P01), " +
                                "ou le code-barres/QR imprimé sur ce ticket ou cette étiquette vêtement. " +
                                "Retourne le code exact détecté sans espaces superflus."
                        )
                    }
                )
            }
            val raw = response.text ?: throw IllegalStateException("Réponse vide du scanner IA.")
            val json = JSONObject(raw)
            val code = json.optString("detectedCode", "").trim()
            val note = json.optString("confidenceNote", "").trim()
            if (code.isBlank()) {
                Result.failure(Exception("Aucun code lisible détecté sur l'image. Rapprochez l'étiquette ou saisissez le code."))
            } else {
                Result.success(code to note)
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "Label code scan timed out", e)
            Result.failure(Exception("Délai dépassé (60s) lors de la lecture du code. Réessayez."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Label code scan failed", e)
            Result.failure(e)
        }
    }

    private companion object {
        const val TAG = "AiAssistantRepo"
    }
}
