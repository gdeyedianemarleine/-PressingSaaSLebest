package com.example.core.network

import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * Native Android intent dispatchers for WhatsApp, SMS, Phone Dialer, and Maps navigation,
 * plus deterministic message template interpolation for Côte d'Ivoire (E.164 +225 support).
 */
object ExternalChannelLauncher {

    fun normalizePhoneDigits(rawPhone: String, defaultCountryCode: String = "225"): String {
        val digits = rawPhone.filter(Char::isDigit)
        if (digits.isBlank()) return ""
        return when {
            digits.startsWith("00") -> digits.drop(2)
            digits.length == 10 && digits.startsWith("0") -> "$defaultCountryCode$digits"
            digits.length == 8 -> "$defaultCountryCode$digits"
            else -> digits
        }
    }

    fun renderMessageTemplate(
        template: String,
        customerName: String,
        orderNumber: String = "",
        totalFormatted: String = "",
        balanceFormatted: String = ""
    ): String {
        return template
            .replace("{client}", customerName.ifBlank { "Client" })
            .replace("{commande}", orderNumber.ifBlank { "votre commande" })
            .replace("{total}", totalFormatted)
            .replace("{solde}", balanceFormatted)
    }

    fun openWhatsApp(context: Context, rawPhone: String, message: String): Result<Unit> {
        val digits = normalizePhoneDigits(rawPhone)
        val encodedMsg = Uri.encode(message)
        val url = if (digits.isNotBlank()) {
            "https://wa.me/$digits?text=$encodedMsg"
        } else {
            "https://wa.me/?text=$encodedMsg"
        }
        return launchViewIntent(context, Uri.parse(url))
    }

    fun openSms(context: Context, rawPhone: String, message: String): Result<Unit> {
        return try {
            val cleanPhone = rawPhone.filter { it.isDigit() || it == '+' }
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("smsto:$cleanPhone")
                putExtra("sms_body", message)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun dialPhone(context: Context, rawPhone: String): Result<Unit> {
        val cleanPhone = rawPhone.filter { it.isDigit() || it == '+' }
        if (cleanPhone.isBlank()) {
            return Result.failure(IllegalArgumentException("Numéro de téléphone manquant."))
        }
        return try {
            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanPhone")).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun openMapsNavigation(context: Context, address: String): Result<Unit> {
        val trimmed = address.trim()
        if (trimmed.isBlank()) {
            return Result.failure(IllegalArgumentException("Adresse manquante pour l'itinéraire."))
        }
        val uri = Uri.parse("geo:0,0?q=${Uri.encode(trimmed)}")
        return launchViewIntent(context, uri).recoverCatching {
            val webUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=${Uri.encode(trimmed)}")
            val webIntent = Intent(Intent.ACTION_VIEW, webUri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(webIntent)
        }
    }

    private fun launchViewIntent(context: Context, uri: Uri): Result<Unit> {
        return try {
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
