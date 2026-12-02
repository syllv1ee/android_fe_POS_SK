
package com.mhyddnn.mubarokappmobile.core.designsystem

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.dp
import com.mhyddnn.mubarokappmobile.ui.theme.AppTheme

/**
 * Kerangka visual field untuk seluruh input aplikasi.
 */
@Composable
internal fun FieldShell(
    label: String,
    modifier: Modifier = Modifier,
    errorText: String? = null,
    enabled: Boolean = true,
    trailingIcon: (@Composable () -> Unit)? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val colors = AppTheme.colors

    val borderColor = when {
        errorText != null -> colors.error
        else -> colors.outlineVariant
    }

    Column(
        modifier = modifier.alpha(if (enabled) 1f else 0.55f)
    ) {
        AppText(
            text = label,
            style = AppTheme.typography.labelMedium,
            color = if (errorText != null) {
                colors.error
            } else {
                colors.onSurface
            },
        )

        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .surface(
                    color = colors.surface,
                    shape = FieldShape,
                    borderColor = borderColor,
                    borderWidth = 1.dp,
                )
                .padding(
                    horizontal = 14.dp,
                    vertical = 14.dp,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                content = content,
            )

            trailingIcon?.invoke()
        }

        if (errorText != null) {
            Spacer(Modifier.height(5.dp))

            AppText(
                text = errorText,
                style = AppTheme.typography.bodySmall,
                color = colors.error,
            )
        }
    }
}
