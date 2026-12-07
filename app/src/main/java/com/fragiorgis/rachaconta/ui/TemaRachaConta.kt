package com.fragiorgis.rachaconta.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.fragiorgis.rachaconta.R

@OptIn(ExperimentalTextApi::class)
private val nunito = FontFamily(
    listOf(FontWeight.Normal, FontWeight.Medium, FontWeight.SemiBold, FontWeight.Bold, FontWeight.ExtraBold)
        .map { peso ->
            Font(
                R.font.nunito_variable,
                weight = peso,
                variationSettings = FontVariation.Settings(FontVariation.weight(peso.weight)),
            )
        },
)

private val tipografia = Typography().run {
    copy(
        displaySmall = displaySmall.copy(fontFamily = nunito, fontWeight = FontWeight.ExtraBold),
        headlineMedium = headlineMedium.copy(fontFamily = nunito, fontWeight = FontWeight.ExtraBold),
        titleLarge = titleLarge.copy(fontFamily = nunito, fontWeight = FontWeight.Bold),
        titleMedium = titleMedium.copy(fontFamily = nunito, fontWeight = FontWeight.Bold),
        bodyLarge = bodyLarge.copy(fontFamily = nunito),
        bodyMedium = bodyMedium.copy(fontFamily = nunito, fontWeight = FontWeight.Medium),
        bodySmall = bodySmall.copy(fontFamily = nunito, fontWeight = FontWeight.Medium),
        labelLarge = labelLarge.copy(fontFamily = nunito, fontWeight = FontWeight.Bold),
    )
}

internal val CremeLogo = Color(0xFFFFFDF6)

@Composable
internal fun TemaRachaConta(conteudo: @Composable () -> Unit) {
    val padrao = if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()
    val fundo = colorResource(R.color.cream)
    val texto = colorResource(R.color.brown)
    val amarelo = colorResource(R.color.yellow)
    val marrom = Color(0xFF3B2519)
    val esquema = padrao.copy(
        primary = amarelo,
        onPrimary = marrom,
        primaryContainer = amarelo,
        onPrimaryContainer = marrom,
        background = fundo,
        onBackground = texto,
        surface = fundo,
        onSurface = texto,
        surfaceContainerLow = colorResource(R.color.field_surface),
        onSurfaceVariant = colorResource(R.color.secondary_text),
        outline = colorResource(R.color.outline),
        outlineVariant = colorResource(R.color.divider),
        error = colorResource(R.color.error),
    )
    MaterialTheme(colorScheme = esquema, typography = tipografia) {
        Surface(content = conteudo)
    }
}
