package com.example.core.database

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class LocalAppSettingsState(
    val reducedMotionOverride: Boolean? = null,
    val languageCode: String = "fr",
    val aiConsentEnabled: Boolean = true,
    val aiAutoClassifyEnabled: Boolean = true,
    val whatsappTemplateReady: String = "Bonjour {client}, votre commande {numero} est prête au retrait chez {pressing}.",
    val smsTemplateReminder: String = "Rappel {pressing}: votre commande {numero} ({solde} FCFA restant) vous attend.",
    val clientPortalOrderNotifs: Boolean = true,
    val clientPortalPromoNotifs: Boolean = false,
    val printerHost: String = "",
    val printerPort: Int = 9100,
    val paperWidthMm: Int = 58,
    val bluetoothPrinterMac: String = "",
    val bluetoothPrinterName: String = ""
)

class LocalAppPreferences(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("pressing_pro_prefs", Context.MODE_PRIVATE)

    private val _state = MutableStateFlow(load())
    val state: StateFlow<LocalAppSettingsState> = _state.asStateFlow()

    private fun load(): LocalAppSettingsState {
        val rmRaw = prefs.getString("reduced_motion_override", "system")
        val rm = when (rmRaw) {
            "true" -> true
            "false" -> false
            else -> null
        }
        return LocalAppSettingsState(
            reducedMotionOverride = rm,
            languageCode = prefs.getString("language_code", "fr") ?: "fr",
            aiConsentEnabled = prefs.getBoolean("ai_consent_enabled", true),
            aiAutoClassifyEnabled = prefs.getBoolean("ai_auto_classify_enabled", true),
            whatsappTemplateReady = prefs.getString(
                "tpl_wa_ready",
                "Bonjour {client}, votre commande {numero} est prête au retrait chez {pressing}."
            ).orEmpty(),
            smsTemplateReminder = prefs.getString(
                "tpl_sms_reminder",
                "Rappel {pressing}: votre commande {numero} ({solde} FCFA restant) vous attend."
            ).orEmpty(),
            clientPortalOrderNotifs = prefs.getBoolean("portal_order_notifs", true),
            clientPortalPromoNotifs = prefs.getBoolean("portal_promo_notifs", false),
            printerHost = prefs.getString("printer_host", "").orEmpty(),
            printerPort = prefs.getInt("printer_port", 9100).coerceIn(1, 65535),
            paperWidthMm = if (prefs.getInt("printer_width_mm", 58) == 80) 80 else 58,
            bluetoothPrinterMac = prefs.getString("bt_printer_mac", "").orEmpty(),
            bluetoothPrinterName = prefs.getString("bt_printer_name", "").orEmpty()
        )
    }

    fun setReducedMotionOverride(override: Boolean?) {
        val raw = when (override) {
            true -> "true"
            false -> "false"
            null -> "system"
        }
        prefs.edit().putString("reduced_motion_override", raw).apply()
        _state.value = _state.value.copy(reducedMotionOverride = override)
    }

    fun setLanguageCode(code: String) {
        prefs.edit().putString("language_code", code).apply()
        _state.value = _state.value.copy(languageCode = code)
    }

    fun setAiSettings(consent: Boolean, autoClassify: Boolean) {
        prefs.edit()
            .putBoolean("ai_consent_enabled", consent)
            .putBoolean("ai_auto_classify_enabled", autoClassify)
            .apply()
        _state.value = _state.value.copy(
            aiConsentEnabled = consent,
            aiAutoClassifyEnabled = autoClassify
        )
    }

    fun saveMessageTemplates(whatsappReady: String, smsReminder: String) {
        prefs.edit()
            .putString("tpl_wa_ready", whatsappReady)
            .putString("tpl_sms_reminder", smsReminder)
            .apply()
        _state.value = _state.value.copy(
            whatsappTemplateReady = whatsappReady,
            smsTemplateReminder = smsReminder
        )
    }

    fun saveClientNotifPrefs(orderNotifs: Boolean, promoNotifs: Boolean) {
        prefs.edit()
            .putBoolean("portal_order_notifs", orderNotifs)
            .putBoolean("portal_promo_notifs", promoNotifs)
            .apply()
        _state.value = _state.value.copy(
            clientPortalOrderNotifs = orderNotifs,
            clientPortalPromoNotifs = promoNotifs
        )
    }

    fun savePrinterConfig(
        host: String,
        port: Int,
        paperWidthMm: Int,
        bluetoothMac: String = _state.value.bluetoothPrinterMac,
        bluetoothName: String = _state.value.bluetoothPrinterName
    ) {
        val cleanHost = host.trim()
        val safePort = port.coerceIn(1, 65535)
        val safeWidth = if (paperWidthMm == 80) 80 else 58
        val cleanMac = bluetoothMac.trim()
        val cleanName = bluetoothName.trim()
        prefs.edit()
            .putString("printer_host", cleanHost)
            .putInt("printer_port", safePort)
            .putInt("printer_width_mm", safeWidth)
            .putString("bt_printer_mac", cleanMac)
            .putString("bt_printer_name", cleanName)
            .apply()
        _state.value = _state.value.copy(
            printerHost = cleanHost,
            printerPort = safePort,
            paperWidthMm = safeWidth,
            bluetoothPrinterMac = cleanMac,
            bluetoothPrinterName = cleanName
        )
    }
}
