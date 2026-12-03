package com.example.core.design

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import java.util.Locale

object CatalogVisuals {

    @DrawableRes
    fun drawableForGarment(name: String, category: String = ""): Int {
        val key = "${name.lowercase(Locale.FRANCE)} ${category.lowercase(Locale.FRANCE)}"
        return when {
            key.contains("boubou") || key.contains("traditionnel") || key.contains("bazin") || key.contains("pagne") ->
                R.drawable.img_garment_traditional
            key.contains("costume") || key.contains("robe") || key.contains("toge") || key.contains("cérémonie") ||
                key.contains("ceremonie") || key.contains("veste") || key.contains("smoking") ->
                R.drawable.img_garment_suit
            key.contains("drap") || key.contains("serviette") || key.contains("couette") || key.contains("maison") ||
                key.contains("rideau") || key.contains("linge") ->
                R.drawable.img_garment_linen
            key.contains("jean") || key.contains("pantalon") || key.contains("chaussure") || key.contains("treillis") ||
                key.contains("bas") || key.contains("accessoire") || key.contains("tenue") ->
                R.drawable.img_garment_casual
            else ->
                R.drawable.img_garment_shirt
        }
    }
}

@Composable
fun GarmentCatalogThumbnail(
    articleName: String,
    category: String = "",
    size: Dp = 56.dp,
    cornerRadius: Dp = 12.dp,
    modifier: Modifier = Modifier
) {
    val resId = CatalogVisuals.drawableForGarment(articleName, category)
    val shape = RoundedCornerShape(cornerRadius)
    Image(
        painter = painterResource(id = resId),
        contentDescription = "Photo catalogue $articleName",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(shape)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), shape)
    )
}
