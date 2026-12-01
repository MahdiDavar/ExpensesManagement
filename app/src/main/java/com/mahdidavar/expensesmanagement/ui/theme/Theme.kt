package com.mahdidavar.expensesmanagement.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = AppColorPalettes.Light.primary,
    onPrimary = Color.White,

    secondary = PurpleGrey40,
    tertiary = Pink40,

    background = AppColorPalettes.Light.background,
    onBackground = AppColorPalettes.Light.textPrimary,

    surface = AppColorPalettes.Light.surface,
    onSurface = AppColorPalettes.Light.textPrimary,

    surfaceVariant = AppColorPalettes.Light.surfaceVariant,
    onSurfaceVariant = AppColorPalettes.Light.textSecondary,

    outline = AppColorPalettes.Light.border,

    error = AppColorPalettes.Light.error
)

private val DarkColorScheme = darkColorScheme(
    primary = AppColorPalettes.Dark.primary,
    onPrimary = AppColorPalettes.Dark.background,

    secondary = PurpleGrey80,
    tertiary = Pink80,

    background = AppColorPalettes.Dark.background,
    onBackground = AppColorPalettes.Dark.textPrimary,

    surface = AppColorPalettes.Dark.surface,
    onSurface = AppColorPalettes.Dark.textPrimary,

    surfaceVariant = AppColorPalettes.Dark.surfaceVariant,
    onSurfaceVariant = AppColorPalettes.Dark.textSecondary,

    outline = AppColorPalettes.Dark.border,

    error = AppColorPalettes.Dark.error
)

@Composable
fun ExpensesManagementTheme(
    darkTheme: Boolean,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val appColors = if (darkTheme) AppColorPalettes.Dark else AppColorPalettes.Light

    CompositionLocalProvider(
        LocalAppColors provides appColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}


/*
private val LightColorScheme = lightColorScheme(
    primary = AppColorPalettes.Light.primary,
    onPrimary = Color.White,
    secondary = PurpleGrey40,
    tertiary = Pink40  ,

    onBackground =  LightHomeBackground ,
    surfaceBright = LightHomeHeaderGradient ,
    surfaceContainer = LightHomeSurface  ,
    onPrimaryContainer = LightHomeText ,
    onSecondaryContainer = LightHomeTeal ,
    onTertiaryContainer = LightHomeSubText,
    tertiaryFixed = LightBidgetDonut ,
    scrim = LightHomeChartGrid  ,
    outline = LightHomeChartPath
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkBlue,
    secondary = PurpleGrey80,
    tertiary = Pink80 ,

    onBackground = DarkHomeBackground ,
    surfaceBright = DarkHomeHeaderGradient ,
    surfaceContainer = DarkHomeSurface ,
    onPrimaryContainer = DarkHomeText ,
    onSecondaryContainer = DarkHomeTeal ,
    onTertiaryContainer = DarkHomeSubText,
    tertiaryFixed = DarkBudgetDonut ,
    scrim = DarkHomeChartGrid ,
    outline = DarkHomeChartPath
)
*/