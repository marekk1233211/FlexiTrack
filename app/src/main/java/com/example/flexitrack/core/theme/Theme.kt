package com.example.flexitrack.core.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.example.flexitrack.domain.model.ThemeMode

private val LightColorScheme = lightColorScheme(
    primary            = Brand500,
    onPrimary          = Neutral50,
    primaryContainer   = BrandContainer,
    onPrimaryContainer = Brand700,
    secondary          = Brand400,
    onSecondary        = Neutral50,
    secondaryContainer = BrandContainer,
    onSecondaryContainer = Brand600,
    tertiary           = Success500,
    onTertiary         = Neutral50,
    background         = Neutral50,
    onBackground       = Neutral900,
    surface            = Neutral100,
    onSurface          = Neutral800,
    surfaceVariant     = Neutral200,
    onSurfaceVariant   = Neutral700,
    error              = Error500,
    onError            = Neutral50,
)

private val DarkColorScheme = darkColorScheme(
    primary            = Brand400,
    onPrimary          = Neutral950,
    primaryContainer   = BrandContainerDark,
    onPrimaryContainer = Brand400,
    secondary          = Brand400,
    onSecondary        = Neutral950,
    secondaryContainer = BrandContainerDark,
    onSecondaryContainer = Brand400,
    tertiary           = Success500,
    onTertiary         = Neutral950,
    background         = Neutral950,
    onBackground       = Neutral100,
    surface            = Neutral900,
    onSurface          = Neutral200,
    surfaceVariant     = Neutral800,
    onSurfaceVariant   = Neutral200,
    error              = Error500,
    onError            = Neutral950,
)

@Composable
fun FlexiTrackTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> systemDark
        ThemeMode.LIGHT  -> false
        ThemeMode.DARK   -> true
    }

    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else      -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography  = Typography,
        content     = content,
    )
}
