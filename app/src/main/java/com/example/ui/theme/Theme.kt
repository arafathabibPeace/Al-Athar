package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AtharLightColors = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = EmeraldOnPrimary,
    primaryContainer = EmeraldPrimaryContainer,
    onPrimaryContainer = EmeraldOnPrimaryContainer,
    secondary = BrassSecondary,
    onSecondary = BrassOnSecondary,
    secondaryContainer = BrassSecondaryContainer,
    onSecondaryContainer = BrassOnSecondaryContainer,
    tertiary = CedarTertiary,
    onTertiary = CedarOnTertiary,
    tertiaryContainer = CedarTertiaryContainer,
    onTertiaryContainer = CedarOnTertiaryContainer,
    background = ParchmentBackground,
    onBackground = InkOnBackground,
    surface = LinenSurface,
    onSurface = InkOnBackground,
    surfaceVariant = SandSurfaceVariant,
    onSurfaceVariant = MutedInkOnSurfaceVariant,
    outline = SubtleOutline,
    outlineVariant = SubtleOutlineVariant,
    error = CrimsonError,
    onError = OnCrimsonError,
    errorContainer = CrimsonErrorContainer,
    onErrorContainer = OnCrimsonErrorContainer
)

private val AtharDarkColors = darkColorScheme(
    primary = DarkSagePrimary,
    onPrimary = DarkSageOnPrimary,
    primaryContainer = DarkSagePrimaryContainer,
    onPrimaryContainer = DarkSageOnPrimaryContainer,
    secondary = DarkGoldSecondary,
    onSecondary = DarkGoldOnSecondary,
    secondaryContainer = DarkGoldSecondaryContainer,
    onSecondaryContainer = DarkGoldOnSecondaryContainer,
    tertiary = DarkCedarTertiary,
    onTertiary = DarkCedarOnTertiary,
    tertiaryContainer = DarkCedarTertiaryContainer,
    onTertiaryContainer = DarkCedarOnTertiaryContainer,
    background = ObsidianBackground,
    onBackground = IvoryOnBackground,
    surface = SlatePineSurface,
    onSurface = IvoryOnBackground,
    surfaceVariant = DeepMossSurfaceVariant,
    onSurfaceVariant = WarmAshOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant
)

val AtharShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AtharTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Use Athar's signature warm manuscript & emerald palette consistently
    val colorScheme = if (darkTheme) AtharDarkColors else AtharLightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AtharTypography,
        shapes = AtharShapes,
        content = content
    )
}
