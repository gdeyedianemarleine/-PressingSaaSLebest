package com.example.core.design

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun GarmentVectorIllustration(
    asset: GarmentVisualAsset,
    modifier: Modifier = Modifier
) {
    if (asset.silhouette == GarmentSilhouette.STUDIO_PHOTO && asset.studioDrawableRes != null) {
        Box(modifier = modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = asset.studioDrawableRes),
                contentDescription = asset.labelFr,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(asset.primaryHex).copy(alpha = 0.24f)
                            )
                        )
                    )
            )
            val badgeText = asset.studioBadge
            if (!badgeText.isNullOrBlank()) {
                Surface(
                    color = Color(asset.primaryHex).copy(alpha = 0.9f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(4.dp)
                ) {
                    Text(
                        text = badgeText,
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                    )
                }
            }
        }
        return
    }

    val bgStart = Color(asset.category.backdropStartHex)
    val bgEnd = Color(asset.category.backdropEndHex)
    val primary = Color(asset.primaryHex)
    val secondary = Color(asset.secondaryHex)
    val accent = Color(asset.accentHex)

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // Soft studio backdrop gradient
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(bgStart, bgEnd),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )

        // Subtle studio spotlight halo
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White.copy(alpha = 0.65f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.42f),
                radius = w * 0.55f
            ),
            radius = w * 0.55f,
            center = Offset(w * 0.5f, h * 0.42f)
        )

        // Soft ground contact shadow
        drawOval(
            color = Color(0xFF0F172A).copy(alpha = 0.09f),
            topLeft = Offset(w * 0.20f, h * 0.85f),
            size = Size(w * 0.60f, h * 0.08f)
        )

        val outlineColor = if (primary == Color.White || primary.red > 0.88f && primary.green > 0.88f && primary.blue > 0.88f) {
            Color(0xFF64748B)
        } else {
            secondary.copy(alpha = 0.85f)
        }
        val strokeWidth = (w * 0.026f).coerceIn(1.2f, 3.2f)

        val garmentPath = buildSilhouettePath(asset.silhouette, w, h)

        // Fill base garment body with gentle lighting gradient
        drawPath(
            path = garmentPath,
            brush = Brush.linearGradient(
                colors = listOf(primary, lerpColor(primary, secondary, 0.28f)),
                start = Offset(w * 0.2f, h * 0.12f),
                end = Offset(w * 0.82f, h * 0.88f)
            )
        )

        // Clipped textile pattern inside the garment silhouette
        clipPath(garmentPath) {
            drawPatternOverlay(asset.pattern, w, h, secondary, accent)
        }

        // Crisp garment outline
        drawPath(
            path = garmentPath,
            color = outlineColor,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Silhouette-specific tailored details (collars, lapels, buttons, embroidery, laces, handles)
        drawSilhouetteDetails(asset.silhouette, w, h, primary, secondary, accent, outlineColor, strokeWidth)
    }
}

private fun lerpColor(a: Color, b: Color, t: Float): Color = Color(
    red = a.red + (b.red - a.red) * t,
    green = a.green + (b.green - a.green) * t,
    blue = a.blue + (b.blue - a.blue) * t,
    alpha = a.alpha + (b.alpha - a.alpha) * t
)

private fun buildSilhouettePath(silhouette: GarmentSilhouette, w: Float, h: Float): Path = Path().apply {
    when (silhouette) {
        GarmentSilhouette.SHIRT_LONG, GarmentSilhouette.SWEATER, GarmentSilhouette.HOODIE -> {
            moveTo(w * 0.36f, h * 0.16f)
            lineTo(w * 0.64f, h * 0.16f)
            lineTo(w * 0.86f, h * 0.28f)
            lineTo(w * 0.90f, h * 0.68f)
            lineTo(w * 0.77f, h * 0.70f)
            lineTo(w * 0.73f, h * 0.38f)
            lineTo(w * 0.72f, h * 0.84f)
            lineTo(w * 0.28f, h * 0.84f)
            lineTo(w * 0.27f, h * 0.38f)
            lineTo(w * 0.23f, h * 0.70f)
            lineTo(w * 0.10f, h * 0.68f)
            lineTo(w * 0.14f, h * 0.28f)
            close()
        }
        GarmentSilhouette.SHIRT_SHORT, GarmentSilhouette.POLO, GarmentSilhouette.TSHIRT, GarmentSilhouette.JERSEY -> {
            moveTo(w * 0.36f, h * 0.17f)
            lineTo(w * 0.64f, h * 0.17f)
            lineTo(w * 0.88f, h * 0.30f)
            lineTo(w * 0.80f, h * 0.48f)
            lineTo(w * 0.71f, h * 0.43f)
            lineTo(w * 0.71f, h * 0.84f)
            lineTo(w * 0.29f, h * 0.84f)
            lineTo(w * 0.29f, h * 0.43f)
            lineTo(w * 0.20f, h * 0.48f)
            lineTo(w * 0.12f, h * 0.30f)
            close()
        }
        GarmentSilhouette.PANTS, GarmentSilhouette.JEANS -> {
            moveTo(w * 0.28f, h * 0.14f)
            lineTo(w * 0.72f, h * 0.14f)
            lineTo(w * 0.76f, h * 0.86f)
            lineTo(w * 0.56f, h * 0.86f)
            lineTo(w * 0.50f, h * 0.44f)
            lineTo(w * 0.44f, h * 0.86f)
            lineTo(w * 0.24f, h * 0.86f)
            close()
        }
        GarmentSilhouette.SHORTS -> {
            moveTo(w * 0.24f, h * 0.24f)
            lineTo(w * 0.76f, h * 0.24f)
            lineTo(w * 0.82f, h * 0.74f)
            lineTo(w * 0.55f, h * 0.74f)
            lineTo(w * 0.50f, h * 0.54f)
            lineTo(w * 0.45f, h * 0.74f)
            lineTo(w * 0.18f, h * 0.74f)
            close()
        }
        GarmentSilhouette.SKIRT -> {
            moveTo(w * 0.32f, h * 0.18f)
            lineTo(w * 0.68f, h * 0.18f)
            lineTo(w * 0.82f, h * 0.84f)
            lineTo(w * 0.18f, h * 0.84f)
            close()
        }
        GarmentSilhouette.SUIT, GarmentSilhouette.BLAZER -> {
            moveTo(w * 0.35f, h * 0.14f)
            lineTo(w * 0.65f, h * 0.14f)
            lineTo(w * 0.86f, h * 0.26f)
            lineTo(w * 0.88f, h * 0.72f)
            lineTo(w * 0.76f, h * 0.74f)
            lineTo(w * 0.73f, h * 0.40f)
            lineTo(w * 0.74f, h * 0.85f)
            lineTo(w * 0.26f, h * 0.85f)
            lineTo(w * 0.27f, h * 0.40f)
            lineTo(w * 0.24f, h * 0.74f)
            lineTo(w * 0.12f, h * 0.72f)
            lineTo(w * 0.14f, h * 0.26f)
            close()
        }
        GarmentSilhouette.COAT, GarmentSilhouette.UNIFORM_COAT, GarmentSilhouette.TOWEL_ROBE -> {
            moveTo(w * 0.35f, h * 0.12f)
            lineTo(w * 0.65f, h * 0.12f)
            lineTo(w * 0.87f, h * 0.24f)
            lineTo(w * 0.90f, h * 0.68f)
            lineTo(w * 0.78f, h * 0.70f)
            lineTo(w * 0.74f, h * 0.38f)
            lineTo(w * 0.77f, h * 0.88f)
            lineTo(w * 0.23f, h * 0.88f)
            lineTo(w * 0.26f, h * 0.38f)
            lineTo(w * 0.22f, h * 0.70f)
            lineTo(w * 0.10f, h * 0.68f)
            lineTo(w * 0.13f, h * 0.24f)
            close()
        }
        GarmentSilhouette.PUFFER -> {
            moveTo(w * 0.34f, h * 0.16f)
            lineTo(w * 0.66f, h * 0.16f)
            lineTo(w * 0.88f, h * 0.28f)
            lineTo(w * 0.91f, h * 0.70f)
            lineTo(w * 0.76f, h * 0.72f)
            lineTo(w * 0.74f, h * 0.44f)
            lineTo(w * 0.74f, h * 0.82f)
            lineTo(w * 0.26f, h * 0.82f)
            lineTo(w * 0.26f, h * 0.44f)
            lineTo(w * 0.24f, h * 0.72f)
            lineTo(w * 0.09f, h * 0.70f)
            lineTo(w * 0.12f, h * 0.28f)
            close()
        }
        GarmentSilhouette.DRESS -> {
            moveTo(w * 0.38f, h * 0.14f)
            lineTo(w * 0.62f, h * 0.14f)
            lineTo(w * 0.68f, h * 0.38f)
            lineTo(w * 0.62f, h * 0.44f)
            lineTo(w * 0.80f, h * 0.84f)
            lineTo(w * 0.20f, h * 0.84f)
            lineTo(w * 0.38f, h * 0.44f)
            lineTo(w * 0.32f, h * 0.38f)
            close()
        }
        GarmentSilhouette.GOWN -> {
            moveTo(w * 0.38f, h * 0.12f)
            lineTo(w * 0.62f, h * 0.12f)
            lineTo(w * 0.66f, h * 0.36f)
            lineTo(w * 0.60f, h * 0.42f)
            lineTo(w * 0.88f, h * 0.88f)
            lineTo(w * 0.12f, h * 0.88f)
            lineTo(w * 0.40f, h * 0.42f)
            lineTo(w * 0.34f, h * 0.36f)
            close()
        }
        GarmentSilhouette.JUMPSUIT -> {
            moveTo(w * 0.36f, h * 0.14f)
            lineTo(w * 0.64f, h * 0.14f)
            lineTo(w * 0.70f, h * 0.44f)
            lineTo(w * 0.74f, h * 0.86f)
            lineTo(w * 0.55f, h * 0.86f)
            lineTo(w * 0.50f, h * 0.56f)
            lineTo(w * 0.45f, h * 0.86f)
            lineTo(w * 0.26f, h * 0.86f)
            lineTo(w * 0.30f, h * 0.44f)
            close()
        }
        GarmentSilhouette.BOUBOU -> {
            moveTo(w * 0.36f, h * 0.12f)
            lineTo(w * 0.64f, h * 0.12f)
            lineTo(w * 0.92f, h * 0.26f)
            lineTo(w * 0.88f, h * 0.86f)
            lineTo(w * 0.12f, h * 0.86f)
            lineTo(w * 0.08f, h * 0.26f)
            close()
        }
        GarmentSilhouette.CAFTAN, GarmentSilhouette.KIMONO -> {
            moveTo(w * 0.36f, h * 0.14f)
            lineTo(w * 0.64f, h * 0.14f)
            lineTo(w * 0.89f, h * 0.28f)
            lineTo(w * 0.84f, h * 0.54f)
            lineTo(w * 0.72f, h * 0.50f)
            lineTo(w * 0.74f, h * 0.86f)
            lineTo(w * 0.26f, h * 0.86f)
            lineTo(w * 0.28f, h * 0.50f)
            lineTo(w * 0.16f, h * 0.54f)
            lineTo(w * 0.11f, h * 0.28f)
            close()
        }
        GarmentSilhouette.PAGNE_SET -> {
            moveTo(w * 0.36f, h * 0.14f)
            lineTo(w * 0.64f, h * 0.14f)
            lineTo(w * 0.82f, h * 0.26f)
            lineTo(w * 0.76f, h * 0.44f)
            lineTo(w * 0.68f, h * 0.42f)
            lineTo(w * 0.76f, h * 0.86f)
            lineTo(w * 0.24f, h * 0.86f)
            lineTo(w * 0.32f, h * 0.42f)
            lineTo(w * 0.24f, h * 0.44f)
            lineTo(w * 0.18f, h * 0.26f)
            close()
        }
        GarmentSilhouette.BEDDING_FOLDED -> {
            moveTo(w * 0.16f, h * 0.30f)
            lineTo(w * 0.84f, h * 0.30f)
            lineTo(w * 0.88f, h * 0.78f)
            lineTo(w * 0.12f, h * 0.78f)
            close()
        }
        GarmentSilhouette.DUVET -> {
            moveTo(w * 0.16f, h * 0.20f)
            lineTo(w * 0.84f, h * 0.20f)
            lineTo(w * 0.86f, h * 0.82f)
            lineTo(w * 0.14f, h * 0.82f)
            close()
        }
        GarmentSilhouette.CURTAIN -> {
            moveTo(w * 0.16f, h * 0.16f)
            lineTo(w * 0.84f, h * 0.16f)
            lineTo(w * 0.86f, h * 0.86f)
            lineTo(w * 0.14f, h * 0.86f)
            close()
        }
        GarmentSilhouette.BABY_BODY -> {
            moveTo(w * 0.36f, h * 0.18f)
            lineTo(w * 0.64f, h * 0.18f)
            lineTo(w * 0.82f, h * 0.30f)
            lineTo(w * 0.76f, h * 0.46f)
            lineTo(w * 0.68f, h * 0.42f)
            lineTo(w * 0.68f, h * 0.66f)
            lineTo(w * 0.56f, h * 0.82f)
            lineTo(w * 0.44f, h * 0.82f)
            lineTo(w * 0.32f, h * 0.66f)
            lineTo(w * 0.32f, h * 0.42f)
            lineTo(w * 0.24f, h * 0.46f)
            lineTo(w * 0.18f, h * 0.30f)
            close()
        }
        GarmentSilhouette.SHOE -> {
            moveTo(w * 0.16f, h * 0.42f)
            lineTo(w * 0.36f, h * 0.34f)
            lineTo(w * 0.56f, h * 0.52f)
            lineTo(w * 0.84f, h * 0.56f)
            lineTo(w * 0.88f, h * 0.74f)
            lineTo(w * 0.14f, h * 0.74f)
            close()
        }
        GarmentSilhouette.BOOT -> {
            moveTo(w * 0.26f, h * 0.18f)
            lineTo(w * 0.54f, h * 0.18f)
            lineTo(w * 0.56f, h * 0.54f)
            lineTo(w * 0.82f, h * 0.62f)
            lineTo(w * 0.84f, h * 0.82f)
            lineTo(w * 0.22f, h * 0.82f)
            close()
        }
        GarmentSilhouette.BAG -> {
            moveTo(w * 0.18f, h * 0.36f)
            lineTo(w * 0.82f, h * 0.36f)
            lineTo(w * 0.86f, h * 0.82f)
            lineTo(w * 0.14f, h * 0.82f)
            close()
        }
        GarmentSilhouette.TIE_SCARF -> {
            moveTo(w * 0.40f, h * 0.14f)
            lineTo(w * 0.60f, h * 0.14f)
            lineTo(w * 0.56f, h * 0.28f)
            lineTo(w * 0.64f, h * 0.72f)
            lineTo(w * 0.50f, h * 0.88f)
            lineTo(w * 0.36f, h * 0.72f)
            lineTo(w * 0.44f, h * 0.28f)
            close()
        }
        GarmentSilhouette.HAT_CAP -> {
            moveTo(w * 0.26f, h * 0.56f)
            lineTo(w * 0.30f, h * 0.28f)
            lineTo(w * 0.70f, h * 0.28f)
            lineTo(w * 0.74f, h * 0.56f)
            lineTo(w * 0.90f, h * 0.64f)
            lineTo(w * 0.86f, h * 0.72f)
            lineTo(w * 0.14f, h * 0.72f)
            lineTo(w * 0.10f, h * 0.64f)
            close()
        }
        GarmentSilhouette.STUDIO_PHOTO -> {
            moveTo(w * 0.16f, h * 0.16f)
            lineTo(w * 0.84f, h * 0.16f)
            lineTo(w * 0.84f, h * 0.84f)
            lineTo(w * 0.16f, h * 0.84f)
            close()
        }
    }
}

private fun DrawScope.drawPatternOverlay(
    pattern: GarmentPattern,
    w: Float,
    h: Float,
    secondary: Color,
    accent: Color
) {
    when (pattern) {
        GarmentPattern.SOLID -> Unit
        GarmentPattern.STRIPED -> {
            val step = w * 0.09f
            var x = step * 0.5f
            while (x < w) {
                drawLine(
                    color = secondary.copy(alpha = 0.35f),
                    start = Offset(x, 0f),
                    end = Offset(x, h),
                    strokeWidth = w * 0.025f
                )
                x += step
            }
        }
        GarmentPattern.CHECKED -> {
            val step = w * 0.14f
            var pos = step * 0.5f
            while (pos < w) {
                drawLine(secondary.copy(alpha = 0.32f), Offset(pos, 0f), Offset(pos, h), w * 0.024f)
                drawLine(accent.copy(alpha = 0.28f), Offset(0f, pos), Offset(w, pos), w * 0.024f)
                pos += step
            }
        }
        GarmentPattern.WAX_GEOMETRIC -> {
            val step = w * 0.18f
            var y = h * 0.18f
            var row = 0
            while (y < h * 0.88f) {
                var x = if (row % 2 == 0) w * 0.16f else w * 0.25f
                while (x < w * 0.86f) {
                    val diamond = Path().apply {
                        moveTo(x, y - step * 0.32f)
                        lineTo(x + step * 0.32f, y)
                        lineTo(x, y + step * 0.32f)
                        lineTo(x - step * 0.32f, y)
                        close()
                    }
                    drawPath(diamond, accent.copy(alpha = 0.72f))
                    drawCircle(secondary.copy(alpha = 0.75f), radius = step * 0.12f, center = Offset(x, y))
                    x += step
                }
                y += step * 0.85f
                row++
            }
        }
        GarmentPattern.EMBROIDERED_GOLD -> {
            // Ornate traditional embroidered chest medallion & vertical lines
            val bib = Path().apply {
                moveTo(w * 0.38f, h * 0.18f)
                lineTo(w * 0.62f, h * 0.18f)
                lineTo(w * 0.56f, h * 0.50f)
                lineTo(w * 0.50f, h * 0.56f)
                lineTo(w * 0.44f, h * 0.50f)
                close()
            }
            drawPath(bib, accent.copy(alpha = 0.88f))
            drawLine(secondary.copy(alpha = 0.5f), Offset(w * 0.50f, h * 0.20f), Offset(w * 0.50f, h * 0.52f), w * 0.02f)
            drawRect(accent.copy(alpha = 0.55f), topLeft = Offset(w * 0.10f, h * 0.79f), size = Size(w * 0.80f, h * 0.04f))
        }
        GarmentPattern.DENIM -> {
            drawLine(accent.copy(alpha = 0.8f), Offset(w * 0.50f, h * 0.14f), Offset(w * 0.50f, h * 0.44f), w * 0.018f)
            drawLine(accent.copy(alpha = 0.65f), Offset(w * 0.30f, h * 0.26f), Offset(w * 0.40f, h * 0.34f), w * 0.018f)
            drawLine(accent.copy(alpha = 0.65f), Offset(w * 0.70f, h * 0.26f), Offset(w * 0.60f, h * 0.34f), w * 0.018f)
        }
        GarmentPattern.QUILTED -> {
            val step = h * 0.13f
            var y = h * 0.24f
            while (y < h * 0.84f) {
                drawLine(secondary.copy(alpha = 0.42f), Offset(w * 0.08f, y), Offset(w * 0.92f, y), w * 0.018f)
                y += step
            }
        }
        GarmentPattern.PLEATED -> {
            for (i in 1..6) {
                val x = w * (0.16f + i * 0.10f)
                drawLine(secondary.copy(alpha = 0.36f), Offset(x, h * 0.38f), Offset(x, h * 0.88f), w * 0.018f)
            }
        }
        GarmentPattern.LACE_TRIM -> {
            drawRect(accent.copy(alpha = 0.45f), Offset(0f, h * 0.76f), Size(w, h * 0.09f))
            var x = w * 0.14f
            while (x < w * 0.88f) {
                drawCircle(Color.White.copy(alpha = 0.75f), radius = w * 0.025f, center = Offset(x, h * 0.80f))
                x += w * 0.08f
            }
        }
        GarmentPattern.SPORT_STRIPE -> {
            drawRect(accent.copy(alpha = 0.85f), Offset(w * 0.24f, h * 0.36f), Size(w * 0.52f, h * 0.08f))
            drawRect(secondary.copy(alpha = 0.75f), Offset(w * 0.24f, h * 0.46f), Size(w * 0.52f, h * 0.04f))
        }
        GarmentPattern.PIPING -> {
            drawLine(accent.copy(alpha = 0.82f), Offset(w * 0.50f, h * 0.16f), Offset(w * 0.50f, h * 0.84f), w * 0.024f)
        }
        GarmentPattern.DOTS -> {
            val step = w * 0.15f
            var y = h * 0.26f
            while (y < h * 0.82f) {
                var x = w * 0.24f
                while (x < w * 0.80f) {
                    drawCircle(accent.copy(alpha = 0.65f), radius = w * 0.026f, center = Offset(x, y))
                    x += step
                }
                y += step
            }
        }
    }
}

private fun DrawScope.drawSilhouetteDetails(
    silhouette: GarmentSilhouette,
    w: Float,
    h: Float,
    primary: Color,
    secondary: Color,
    accent: Color,
    outline: Color,
    strokeWidth: Float
) {
    when (silhouette) {
        GarmentSilhouette.SHIRT_LONG, GarmentSilhouette.SHIRT_SHORT, GarmentSilhouette.POLO -> {
            // Crisp folded collar + placket buttons
            val collar = Path().apply {
                moveTo(w * 0.37f, h * 0.16f)
                lineTo(w * 0.50f, h * 0.27f)
                lineTo(w * 0.63f, h * 0.16f)
            }
            drawPath(collar, outline, style = Stroke(width = strokeWidth * 0.95f))
            for (i in 0..3) {
                drawCircle(accent.copy(alpha = 0.85f), radius = w * 0.017f, center = Offset(w * 0.50f, h * (0.35f + i * 0.11f)))
            }
        }
        GarmentSilhouette.SUIT, GarmentSilhouette.BLAZER, GarmentSilhouette.COAT, GarmentSilhouette.UNIFORM_COAT -> {
            // Tailored V-lapels + shirt triangle + pockets
            val shirtV = Path().apply {
                moveTo(w * 0.40f, h * 0.14f)
                lineTo(w * 0.60f, h * 0.14f)
                lineTo(w * 0.50f, h * 0.44f)
                close()
            }
            drawPath(shirtV, accent.copy(alpha = 0.9f))
            drawLine(outline, Offset(w * 0.38f, h * 0.15f), Offset(w * 0.50f, h * 0.48f), strokeWidth)
            drawLine(outline, Offset(w * 0.62f, h * 0.15f), Offset(w * 0.50f, h * 0.48f), strokeWidth)
            drawCircle(accent, radius = w * 0.02f, center = Offset(w * 0.50f, h * 0.56f))
            drawCircle(accent, radius = w * 0.02f, center = Offset(w * 0.50f, h * 0.67f))
        }
        GarmentSilhouette.PANTS, GarmentSilhouette.JEANS -> {
            drawLine(outline, Offset(w * 0.28f, h * 0.22f), Offset(w * 0.72f, h * 0.22f), strokeWidth * 0.85f)
            drawCircle(accent, radius = w * 0.02f, center = Offset(w * 0.50f, h * 0.18f))
        }
        GarmentSilhouette.BAG -> {
            // Bag handle arc + metallic clasp
            drawArc(
                color = outline,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.32f, h * 0.16f),
                size = Size(w * 0.36f, h * 0.36f),
                style = Stroke(width = strokeWidth * 1.4f, cap = StrokeCap.Round)
            )
            drawRoundRect(
                color = accent,
                topLeft = Offset(w * 0.44f, h * 0.48f),
                size = Size(w * 0.12f, h * 0.08f),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }
        GarmentSilhouette.SHOE, GarmentSilhouette.BOOT -> {
            // Crisp outsole + laces
            drawRect(Color.White.copy(alpha = 0.92f), Offset(w * 0.14f, h * 0.69f), Size(w * 0.74f, h * 0.06f))
            for (i in 0..2) {
                val y = h * (0.43f + i * 0.06f)
                drawLine(accent, Offset(w * 0.38f, y), Offset(w * 0.50f, y + h * 0.02f), strokeWidth)
            }
        }
        GarmentSilhouette.BEDDING_FOLDED -> {
            // Folded linen layers
            drawLine(outline.copy(alpha = 0.55f), Offset(w * 0.15f, h * 0.46f), Offset(w * 0.85f, h * 0.46f), strokeWidth)
            drawLine(outline.copy(alpha = 0.55f), Offset(w * 0.14f, h * 0.62f), Offset(w * 0.86f, h * 0.62f), strokeWidth)
        }
        GarmentSilhouette.CURTAIN -> {
            // Curtain rod + rings
            drawLine(outline, Offset(w * 0.10f, h * 0.14f), Offset(w * 0.90f, h * 0.14f), strokeWidth * 1.5f, cap = StrokeCap.Round)
            for (i in 0..4) {
                drawCircle(accent, radius = w * 0.022f, center = Offset(w * (0.20f + i * 0.15f), h * 0.16f))
            }
        }
        GarmentSilhouette.TOWEL_ROBE, GarmentSilhouette.KIMONO -> {
            // Waist belt tie
            drawRect(accent.copy(alpha = 0.9f), Offset(w * 0.25f, h * 0.52f), Size(w * 0.50f, h * 0.06f))
        }
        GarmentSilhouette.DRESS, GarmentSilhouette.GOWN, GarmentSilhouette.PAGNE_SET -> {
            drawLine(accent.copy(alpha = 0.8f), Offset(w * 0.36f, h * 0.43f), Offset(w * 0.64f, h * 0.43f), strokeWidth * 1.3f)
        }
        GarmentSilhouette.HOODIE -> {
            drawArc(
                color = secondary,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.34f, h * 0.10f),
                size = Size(w * 0.32f, h * 0.18f),
                style = Stroke(width = strokeWidth * 1.2f)
            )
            drawLine(accent, Offset(w * 0.45f, h * 0.22f), Offset(w * 0.45f, h * 0.38f), strokeWidth * 0.8f)
            drawLine(accent, Offset(w * 0.55f, h * 0.22f), Offset(w * 0.55f, h * 0.38f), strokeWidth * 0.8f)
        }
        else -> {
            // Gentle neckline highlight for remaining silhouettes
            drawArc(
                color = outline.copy(alpha = 0.65f),
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.38f, h * 0.11f),
                size = Size(w * 0.24f, h * 0.12f),
                style = Stroke(width = strokeWidth * 0.9f)
            )
        }
    }
}
