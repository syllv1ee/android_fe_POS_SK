
package com.mhyddnn.mubarokappmobile.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Bentuk standar komponen aplikasi.
 * Kartu menggunakan sudut lebih lembut dan modern.
 */
val CardShape: Shape = RoundedCornerShape(20.dp)

/**
 * Bentuk standar kolom input.
 */
val FieldShape: Shape = RoundedCornerShape(12.dp)

/**
 * Surface untuk kartu, tombol, dan komponen lainnya.
 */
fun Modifier.surface(
    color: Color,
    shape: Shape = CardShape,
    elevation: Dp = 0.dp,
    borderColor: Color? = null,
    borderWidth: Dp = 1.dp,
): Modifier {
    var modifier = this

    if (elevation > 0.dp) {
        modifier = modifier.shadow(
            elevation = elevation,
            shape = shape,
            clip = false,
        )
    }

    modifier = modifier
        .clip(shape)
        .background(color, shape)

    if (borderColor != null) {
        modifier = modifier.border(
            width = borderWidth,
            color = borderColor,
            shape = shape,
        )
    }

    return modifier
}
