package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.core.model.Garment
import com.example.core.model.Order
import com.example.core.model.OrderLine
import com.example.core.printer.QrAndBarcodeGenerator
import com.example.core.printer.ReceiptRenderData
import com.example.core.printer.ThermalPrinterEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Pressing Pro", appName)
    }

    @Test
    fun `qr and barcode bitmaps are generated cleanly`() {
        val qr = QrAndBarcodeGenerator.generateOpaqueQrBitmap("PP-0001", 200)
        val bar = QrAndBarcodeGenerator.generateBarcodeBitmap("PP-0001-P1", 320, 80)
        assertEquals(200, qr.width)
        assertEquals(200, qr.height)
        assertEquals(320, bar.width)
        assertEquals(80, bar.height)
    }

    @Test
    fun `thermal printer generates escpos receipt and tspl label bytes`() {
        val order = Order(
            id = "ord_1",
            number = "PP-0001",
            customerName = "Kouassi Yao",
            customerPhone = "0700000001",
            subtotalXof = 1100L,
            totalXof = 1100L,
            paidXof = 500L,
            balanceXof = 600L,
            itemCount = 5L
        )
        val lines = listOf(
            OrderLine(articleName = "T-shirt", serviceType = "LAVAGE_REPASSAGE", quantity = 3L, unitPriceXof = 200L, lineTotalXof = 600L),
            OrderLine(articleName = "Jeans", serviceType = "LAVAGE_REPASSAGE", quantity = 2L, unitPriceXof = 250L, lineTotalXof = 500L)
        )
        val data = ReceiptRenderData(
            companyName = "Pressing Étoile",
            agencyName = "Cocody",
            agencyPhone = "0102030405",
            order = order,
            lines = lines,
            operatorName = "Awa"
        )
        val preview = ThermalPrinterEngine.formatReceiptPreviewText(data)
        assertTrue(preview.contains("PP-0001"))
        assertTrue(preview.contains("Kouassi Yao"))
        val escPos = ThermalPrinterEngine.buildEscPosReceiptBytes(data)
        assertTrue(escPos.isNotEmpty())
        assertEquals(0x1B.toByte(), escPos[0])

        val garment = Garment(
            code = "PP-0001-P1",
            orderNumber = "PP-0001",
            pieceRank = 1L,
            pieceTotal = 5L,
            articleName = "T-shirt"
        )
        val tspl = String(ThermalPrinterEngine.buildTsplLabelBytes("Pressing Étoile", garment, 0L))
        assertTrue(tspl.contains("BARCODE"))
        assertTrue(tspl.contains("QRCODE"))
        assertTrue(tspl.contains("PP-0001-P1"))
    }
}
