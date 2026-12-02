package com.mahdidavar.expensesmanagement.core.design.theme

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

data class AppColorPalette(
    //Background
    val background: Color,
    val surface: Color,
    val surfaceVariant: Color,
    val warningBackground: Color,

    //Primary
    val primary: Color,
    val primaryDark: Color,
    val onPrimary: Color,

    //Text
    val textPrimary: Color,
    val textSecondary: Color,

    //Border
    val border: Color,
    val navigationBar : Color ,

    //Status
    val success: Color,
    val error: Color,
    val confirm : Color ,

    val editAction: Color,
    val deleteAction: Color
)

object AppColorPalettes {
    //Light Theme
    val Light = AppColorPalette(
        background = Color(0xFFF9F8FD),
        surface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFFF1EDFA),
        warningBackground = Color(0xFFFFEEEE),

        primary = Color(0xFF6739D5),
        primaryDark = Color(0xFF4E21A8),
        onPrimary = Color.White,

        textPrimary = Color(0xFF25254A),
        textSecondary = Color(0xFF9999B0),

        border = Color(0xFFE0DCF4),
        navigationBar = Color(0xFF2A0188) ,

        success = Color(0xFF279B70),
        error = Color(0xFFD94B59),
        confirm = Color(0xFF1B7515) ,

        editAction = Color(0xFF267A78),
        deleteAction = Color(0xFFB94352),

    )

    //Dark Theme
    val Dark = AppColorPalette(

        background = Color(0xFF0D1728),
        surface = Color(0xFF172B4D),
        surfaceVariant = Color(0xFF203858),
        warningBackground = Color(0xFF482D3C),

        primary = Color(0xFF55D99A),
        primaryDark = Color(0xFF32B982),
        onPrimary = Color(0xFF0D1728),

        textPrimary = Color(0xFFF4F7FB),
        textSecondary = Color(0xFFAAB7C8),

        border = Color(0xFF34445C),
        navigationBar = Color(0xFF2A0188) ,

        success = Color(0xFF55D99A),
        error = Color(0xFFFF8A8A),
        confirm = Color(0xFF1B7515) ,

        editAction = Color(0xFF267A78),
        deleteAction = Color(0xFFB94352)
    )
}

val LocalAppColors = staticCompositionLocalOf {
    AppColorPalettes.Light
}