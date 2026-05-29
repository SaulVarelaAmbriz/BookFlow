package com.saul.bookflow.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BookFlowColorScheme = lightColorScheme(

    // COLOR PRINCIPAL → VERDE OLIVA
    primary = VerdeOliva,
    onPrimary = BlancoCard,

    // COLOR SECUNDARIO → BURDEOS
    secondary = Burdeos,
    onSecondary = BlancoCard,

    tertiary = BurdeosClaro,
    onTertiary = BlancoCard,

    // FONDOS
    background = BlancoCalido,
    onBackground = TextoOscuro,

    surface = BlancoCard,
    onSurface = TextoOscuro,

    surfaceVariant = GrisSuave,
    onSurfaceVariant = TextoOscuro,

    // CONTENEDORES
    primaryContainer = VerdeOlivaOscuro,
    onPrimaryContainer = BlancoCard,

    secondaryContainer = BurdeosOscuro,
    onSecondaryContainer = BlancoCard,

    // ERROR
    error = Color(0xFF9B1C31),
    onError = BlancoCard
)

@Composable
fun BookFlowTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BookFlowColorScheme,
        typography = MaterialTheme.typography,
        content = content
    )
}
