package com.noctrix.app.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.noctrix.app.R
import com.noctrix.app.ui.theme.BloodMoonColors

val BloodMoonSceneryNames = listOf(
    "Scene 1",
    "Scene 2",
    "Scene 3",
    "Scene 4",
    "Scene 5",
    "Scene 6"
)

private val CoverDrawableIds = listOf(
    R.drawable.cover_0,
    R.drawable.cover_1,
    R.drawable.cover_2,
    R.drawable.cover_3,
    R.drawable.cover_4,
    R.drawable.cover_5
)

@Composable
fun BloodMoonHeroBanner(modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        Image(
            painter = painterResource(id = R.drawable.hero_blood_moon),
            contentDescription = "Noctrix Blood Moon Hero",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Smooth dark gradient at top & bottom for crisp text legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0x660B0506),
                            0.45f to Color.Transparent,
                            0.72f to Color(0xAA0B0506),
                            1.0f to BloodMoonColors.VoidBlack
                        )
                    )
                )
        )
    }
}

@Composable
fun BloodMoonThumbnail(variant: Int, modifier: Modifier = Modifier) {
    val index = ((variant % CoverDrawableIds.size) + CoverDrawableIds.size) % CoverDrawableIds.size
    Image(
        painter = painterResource(id = CoverDrawableIds[index]),
        contentDescription = "Section Cover",
        contentScale = ContentScale.Crop,
        modifier = modifier.clip(RoundedCornerShape(12.dp))
    )
}
