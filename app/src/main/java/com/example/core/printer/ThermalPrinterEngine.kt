package com.example.core.printer

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.core.model.Garment
import com.example.core.model.Order
import com.example.core.model.OrderLine
import com.example.core.model.PrintProtocol
import com.example.core.model.formatXof
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.net.InetSocketAddress
import java.net.Socket
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

data class BluetoothPrinterDevice(
    val name: String,
    val macAddress: String
)

data class ReceiptRenderData(
    val companyName: String,
    val agencyName: String,
    val agencyPhone: String,
    val order: Order,
    val lines: List<OrderLine>,
    val operatorName: String,
    val duplicate: Boolean = false,
    val paperWidthMm: Int = 58
)

object ThermalPrinterEngine {

    private fun formatEpochAbidjan(epochMs: Long): String {
        if (epochMs <= 0L) return "À convenir"
        val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.FRANCE)
        sdf.timeZone = TimeZone.getTimeZone("Africa/Abidjan")
        return sdf.format(Date(epochMs))
    }

    fun formatReceiptPreviewText(data: ReceiptRenderData): String {
        val width = if (data.paperWidthMm >= 80) 44 else 32
        val sep = "-".repeat(width)
        val sb = StringBuilder()
        sb.appendLine(data.companyName.uppercase().take(width))
        sb.appendLine("${data.agencyName} | ${data.agencyPhone}".take(width))
        sb.appendLine(sep)
        sb.appendLine(if (data.duplicate) "REÇU DE DÉPÔT [DUPLICATA]" else "REÇU DE DÉPÔT")
        sb.appendLine("N° : ${data.order.number}")
        sb.appendLine("Client : ${data.order.customerName}")
        if (data.order.customerPhone.isNotBlank()) {
            sb.appendLine("Tél. : ${data.order.customerPhone}")
        }
        sb.appendLine("Opérateur : ${data.operatorName}")
        sb.appendLine(sep)
        sb.appendLine("Articles (${data.order.itemCount} pcs)")
        for (line in data.lines) {
            sb.appendLine("${line.quantity}x ${line.articleName} (${line.serviceType})")
            sb.appendLine("   PU ${line.unitPriceXof} F -> ${line.lineTotalXof.formatXof()}")
        }
        sb.appendLine(sep)
        sb.appendLine("Sous-total : ${data.order.subtotalXof.formatXof()}")
        if (data.order.discountXof > 0L) sb.appendLine("Remise     : -${data.order.discountXof.formatXof()}")
        if (data.order.taxXof > 0L) sb.appendLine("Taxes      : ${data.order.taxXof.formatXof()}")
        if (data.order.deliveryFeeXof > 0L) sb.appendLine("Livraison  : ${data.order.deliveryFeeXof.formatXof()}")
        sb.appendLine("TOTAL      : ${data.order.totalXof.formatXof()}")
        sb.appendLine("Versé      : ${data.order.paidXof.formatXof()}")
        sb.appendLine("Reste      : ${data.order.balanceXof.formatXof()}")
        sb.appendLine("Retrait    : ${formatEpochAbidjan(data.order.promisedAtEpochMs)}")
        sb.appendLine(sep)
        sb.appendLine("Code QR : ${data.order.number}")
        sb.appendLine("Merci pour votre confiance")
        return sb.toString()
    }

    fun formatGarmentLabelText(companyName: String, garment: Garment, promisedAtEpochMs: Long): String {
        val sb = StringBuilder()
        sb.appendLine(companyName.uppercase())
        sb.appendLine("IDENTIFICATION VÊTEMENT")
        sb.appendLine("Code : ${garment.code}")
        sb.appendLine("Commande : ${garment.orderNumber}")
        sb.appendLine("Pièce : ${garment.pieceRank} / ${garment.pieceTotal}")
        sb.appendLine("Article : ${garment.articleName}")
        sb.appendLine("Service : ${garment.serviceType}")
        if (garment.color.isNotBlank() || garment.material.isNotBlank()) {
            sb.appendLine("Détail : ${garment.color} ${garment.material}".trim())
        }
        sb.appendLine("Retrait : ${formatEpochAbidjan(promisedAtEpochMs)}")
        return sb.toString()
    }

    fun buildEscPosReceiptBytes(data: ReceiptRenderData): ByteArray {
        val out = ByteArrayOutputStream()
        // ESC @ Initialize printer
        out.write(byteArrayOf(0x1B, 0x40))
        // Center alignment for header
        out.write(byteArrayOf(0x1B, 0x61, 0x01))
        // Bold on
        out.write(byteArrayOf(0x1B, 0x45, 0x01))
        out.write("${data.companyName.uppercase()}\n".toByteArray(Charsets.ISO_8859_1))
        out.write(byteArrayOf(0x1B, 0x45, 0x00))
        // Left alignment
        out.write(byteArrayOf(0x1B, 0x61, 0x00))
        out.write(formatReceiptPreviewText(data).toByteArray(Charsets.ISO_8859_1))
        // Feed & partial cut GS V 1
        out.write(byteArrayOf(0x0A, 0x0A, 0x0A, 0x1D, 0x56, 0x01))
        return out.toByteArray()
    }

    fun buildTsplLabelBytes(companyName: String, garment: Garment, promisedAtEpochMs: Long): ByteArray {
        val cmd = buildString {
            appendLine("SIZE 50 mm,30 mm")
            appendLine("GAP 2 mm,0")
            appendLine("CLS")
            appendLine("TEXT 20,15,\"2\",0,1,1,\"${companyName.take(22)}\"")
            appendLine("TEXT 20,45,\"2\",0,1,1,\"CMD ${garment.orderNumber} (${garment.pieceRank}/${garment.pieceTotal})\"")
            appendLine("TEXT 20,75,\"2\",0,1,1,\"${garment.articleName.take(20)}\"")
            appendLine("BARCODE 20,110,\"128\",50,1,0,2,2,\"${garment.code}\"")
            appendLine("QRCODE 280,105,L,4,A,0,\"${garment.code}\"")
            appendLine("TEXT 20,195,\"1\",0,1,1,\"Retrait: ${formatEpochAbidjan(promisedAtEpochMs)}\"")
            appendLine("PRINT 1,1")
        }
        return cmd.toByteArray(Charsets.ISO_8859_1)
    }

    private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    fun hasBluetoothConnectPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) ==
                PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    @SuppressLint("MissingPermission")
    fun listPairedBluetoothPrinters(context: Context): Result<List<BluetoothPrinterDevice>> {
        if (!hasBluetoothConnectPermission(context)) {
            return Result.failure(SecurityException("Autorisation Bluetooth (BLUETOOTH_CONNECT) requise."))
        }
        return try {
            val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            val adapter = manager?.adapter
                ?: return Result.failure(IllegalStateException("Adaptateur Bluetooth absent sur cet appareil."))
            if (!adapter.isEnabled) {
                return Result.failure(IllegalStateException("Bluetooth désactivé. Activez le Bluetooth pour voir les imprimantes appairées."))
            }
            val devices = adapter.bondedDevices.orEmpty()
                .map { dev ->
                    BluetoothPrinterDevice(
                        name = dev.name?.takeIf { it.isNotBlank() } ?: "Imprimante Bluetooth",
                        macAddress = dev.address.orEmpty()
                    )
                }
                .filter { it.macAddress.isNotBlank() }
                .sortedBy { it.name.lowercase(Locale.FRANCE) }
            Result.success(devices)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun sendOverBluetooth(
        context: Context,
        macAddress: String,
        payload: ByteArray
    ): Result<Unit> = withContext(Dispatchers.IO) {
        if (!hasBluetoothConnectPermission(context)) {
            return@withContext Result.failure(SecurityException("Autorisation Bluetooth requise."))
        }
        val cleanMac = macAddress.trim()
        if (cleanMac.isBlank()) {
            return@withContext Result.failure(IllegalArgumentException("Adresse MAC Bluetooth manquante."))
        }
        try {
            val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
            val adapter = manager?.adapter
                ?: return@withContext Result.failure(IllegalStateException("Adaptateur Bluetooth indisponible."))
            if (!adapter.isEnabled) {
                return@withContext Result.failure(IllegalStateException("Activez le Bluetooth avant d'imprimer."))
            }
            val device = adapter.getRemoteDevice(cleanMac)
            device.createRfcommSocketToServiceRecord(SPP_UUID).use { socket ->
                socket.connect()
                socket.outputStream.use { os ->
                    os.write(payload)
                    os.flush()
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun sendOverTcp(host: String, port: Int, payload: ByteArray): Result<Unit> =
        withContext(Dispatchers.IO) {
            try {
                Socket().use { socket ->
                    socket.connect(InetSocketAddress(host, port), 4000)
                    socket.soTimeout = 4000
                    socket.getOutputStream().use { os ->
                        os.write(payload)
                        os.flush()
                    }
                }
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

    fun exportReceiptPdf(context: Context, data: ReceiptRenderData): Result<File> {
        return try {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val safeNum = data.order.number.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val file = File(exportDir, "recu_${safeNum}.pdf")
            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = document.startPage(pageInfo)
            val canvas: Canvas = page.canvas
            val titlePaint = Paint().apply {
                color = Color.parseColor("#102A43")
                textSize = 18f
                isFakeBoldText = true
            }
            val bodyPaint = Paint().apply {
                color = Color.parseColor("#172B4D")
                textSize = 12f
                typeface = android.graphics.Typeface.MONOSPACE
            }

            var y = 50f
            canvas.drawText(data.companyName, 40f, y, titlePaint)
            y += 28f
            val lines = formatReceiptPreviewText(data).lines()
            for (line in lines) {
                canvas.drawText(line, 40f, y, bodyPaint)
                y += 18f
                if (y > 780f) break
            }
            val qrBitmap = QrAndBarcodeGenerator.generateOpaqueQrBitmap(data.order.number, 130)
            canvas.drawBitmap(qrBitmap, 410f, 50f, null)

            document.finishPage(page)
            FileOutputStream(file).use { out -> document.writeTo(out) }
            document.close()
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun buildBatchTsplBytes(
        companyName: String,
        garments: List<Garment>,
        promisedByOrderId: Map<String, Long>
    ): ByteArray {
        val out = ByteArrayOutputStream()
        garments.take(50).forEach { g ->
            out.write(buildTsplLabelBytes(companyName, g, promisedByOrderId[g.orderId] ?: 0L))
        }
        return out.toByteArray()
    }

    fun exportGarmentLabelPdf(
        context: Context,
        companyName: String,
        garment: Garment,
        promisedAtEpochMs: Long
    ): Result<File> {
        return try {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val safeCode = garment.code.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val file = File(exportDir, "etiquette_${safeCode}.pdf")
            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(420, 320, 1).create()
            val page = document.startPage(pageInfo)
            val canvas: Canvas = page.canvas
            val titlePaint = Paint().apply {
                color = Color.parseColor("#102A43")
                textSize = 14f
                isFakeBoldText = true
            }
            val bodyPaint = Paint().apply {
                color = Color.parseColor("#172B4D")
                textSize = 10f
                typeface = android.graphics.Typeface.MONOSPACE
            }
            var y = 30f
            canvas.drawText(companyName.uppercase().take(28), 20f, y, titlePaint)
            y += 20f
            formatGarmentLabelText(companyName, garment, promisedAtEpochMs).lines().drop(1).forEach { line ->
                canvas.drawText(line, 20f, y, bodyPaint)
                y += 15f
            }
            val qrBitmap = QrAndBarcodeGenerator.generateOpaqueQrBitmap(garment.code, 110)
            canvas.drawBitmap(qrBitmap, 290f, 20f, null)
            val barcodeBitmap = QrAndBarcodeGenerator.generateBarcodeBitmap(garment.code, 380, 68)
            canvas.drawBitmap(barcodeBitmap, 20f, 230f, null)

            document.finishPage(page)
            FileOutputStream(file).use { out -> document.writeTo(out) }
            document.close()
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun formatCashClosingText(
        companyName: String,
        agencyName: String,
        operatorName: String,
        openingXof: Long,
        cashInXof: Long,
        cashOutXof: Long,
        expectedXof: Long,
        countedXof: Long,
        varianceXof: Long,
        note: String
    ): String {
        val sep = "--------------------------------"
        return buildString {
            appendLine(companyName.uppercase().take(32))
            appendLine(agencyName.take(32))
            appendLine(sep)
            appendLine("TICKET Z - CLOTURE DE CAISSE")
            appendLine("Caissier : $operatorName")
            appendLine("Date     : ${formatEpochAbidjan(System.currentTimeMillis())}")
            appendLine(sep)
            appendLine("Fond initial : ${openingXof.formatXof()}")
            appendLine("Entrees (+)  : ${cashInXof.formatXof()}")
            appendLine("Sorties (-)  : ${cashOutXof.formatXof()}")
            appendLine("Theorique    : ${expectedXof.formatXof()}")
            appendLine("Compte reel  : ${countedXof.formatXof()}")
            appendLine("Ecart        : ${varianceXof.formatXof()}")
            if (note.isNotBlank()) {
                appendLine(sep)
                appendLine("Note : ${note.take(60)}")
            }
            appendLine(sep)
            appendLine("PRESSING PRO - AUDIT CAISSE")
        }
    }

    fun buildCashClosingEscPosBytes(closingText: String): ByteArray {
        val out = ByteArrayOutputStream()
        out.write(byteArrayOf(0x1B, 0x40))
        out.write(closingText.toByteArray(Charsets.ISO_8859_1))
        out.write(byteArrayOf(0x0A, 0x0A, 0x0A, 0x1D, 0x56, 0x01))
        return out.toByteArray()
    }

    fun exportCashClosingPdf(context: Context, title: String, closingText: String): Result<File> {
        return try {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(exportDir, "cloture_caisse_${System.currentTimeMillis()}.pdf")
            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = document.startPage(pageInfo)
            val canvas: Canvas = page.canvas
            val titlePaint = Paint().apply {
                color = Color.parseColor("#102A43")
                textSize = 16f
                isFakeBoldText = true
            }
            val bodyPaint = Paint().apply {
                color = Color.parseColor("#172B4D")
                textSize = 12f
                typeface = android.graphics.Typeface.MONOSPACE
            }
            var y = 50f
            canvas.drawText(title, 40f, y, titlePaint)
            y += 28f
            closingText.lines().forEach { line ->
                canvas.drawText(line, 40f, y, bodyPaint)
                y += 18f
            }
            document.finishPage(page)
            FileOutputStream(file).use { out -> document.writeTo(out) }
            document.close()
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun exportCsvFile(context: Context, fileName: String, content: String): Result<File> {
        return try {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(exportDir, fileName)
            file.writeText(content, Charsets.UTF_8)
            Result.success(file)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun shareFileIntent(context: Context, file: File, mimeType: String, title: String): Intent {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        return Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }.let { Intent.createChooser(it, title) }
    }

    fun protocolDescription(protocol: PrintProtocol): String = when (protocol) {
        PrintProtocol.ESC_POS -> "ESC/POS standard pour imprimantes tickets thermiques 58/80mm"
        PrintProtocol.TSPL -> "TSPL pour imprimantes d'étiquettes textiles"
        PrintProtocol.ZPL -> "ZPL pour imprimantes Zebra"
        PrintProtocol.PDF -> "Document PDF A4 / mobile partageable"
    }
}
