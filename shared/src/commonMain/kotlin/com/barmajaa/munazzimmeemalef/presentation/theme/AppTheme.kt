package com.barmajaa.munazzimmeemalef.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.barmajaa.munazzimmeemalef.resources.Res
import com.barmajaa.munazzimmeemalef.resources.thmanyahsans_Black
import com.barmajaa.munazzimmeemalef.resources.thmanyahsans_Bold
import com.barmajaa.munazzimmeemalef.resources.thmanyahsans_Light
import com.barmajaa.munazzimmeemalef.resources.thmanyahsans_Medium
import com.barmajaa.munazzimmeemalef.resources.thmanyahsans_Regular
import com.barmajaa.munazzimmeemalef.resources.thmanyahserifdisplay_Black
import com.barmajaa.munazzimmeemalef.resources.thmanyahserifdisplay_Bold
import com.barmajaa.munazzimmeemalef.resources.thmanyahserifdisplay_Light
import com.barmajaa.munazzimmeemalef.resources.thmanyahserifdisplay_Medium
import com.barmajaa.munazzimmeemalef.resources.thmanyahserifdisplay_Regular
import com.barmajaa.munazzimmeemalef.resources.thmanyahseriftext_Black
import com.barmajaa.munazzimmeemalef.resources.thmanyahseriftext_Bold
import com.barmajaa.munazzimmeemalef.resources.thmanyahseriftext_Light
import com.barmajaa.munazzimmeemalef.resources.thmanyahseriftext_Medium
import com.barmajaa.munazzimmeemalef.resources.thmanyahseriftext_Regular
import org.jetbrains.compose.resources.Font

enum class AppThemeMode(val label: String) {
    System("حسب النظام"),
    Light("فاتح"),
    Dark("داكن"),
}

enum class AppLanguage(val localeTag: String, val appName: String) {
    Arabic("ar", "منظّم ميم ألف"),
    English("en", "Munazzim Meem Alef"),
    ;

    companion object {
        fun fromCode(code: String?): AppLanguage = entries.firstOrNull { it.localeTag == code } ?: Arabic
    }
}

data class AppColors(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val background: Color,
    val onBackground: Color,
    val surface: Color,
    val onSurface: Color,
    val surfaceVariant: Color,
    val onSurfaceVariant: Color,
    val outline: Color,
    val error: Color,
    val onError: Color,
    val errorContainer: Color,
    val onErrorContainer: Color,
    val sidebar: Color,
    val accent: Color,
    val accentLight: Color,
    val highlight: Color,
    val border: Color,
    val divider: Color,
    val success: Color,
    val warning: Color,
    val info: Color,
    val disabled: Color,
    val focus: Color,
    val primaryDark: Color,
    val primaryLight: Color,
    val primaryAction: Color,
    val onPrimaryAction: Color,
)

object AppSpacing {
    val xxs: Dp = 2.dp
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 16.dp
    val xl: Dp = 24.dp
    val xxl: Dp = 32.dp
    val xxxl: Dp = 48.dp
    val huge: Dp = 64.dp
}

object AppMotion {
    const val navigationDurationMillis: Int = 200
    const val navigationExitDurationMillis: Int = 140
    const val selectionDurationMillis: Int = 160
    const val layoutDurationMillis: Int = 180
}

object AppDimensions {
    val windowDefaultWidth: Dp = 1280.dp
    val windowDefaultHeight: Dp = 800.dp
    val windowMinimumWidth: Dp = 640.dp
    val windowMinimumHeight: Dp = 480.dp
    val windowCornerRadius: Dp = 12.dp
    val windowTitleBarHeight: Dp = 40.dp
    val windowControlButtonWidth: Dp = 44.dp
    val windowIconSize: Dp = 22.dp
    val sidebarWidth: Dp = 240.dp
    val collapsedSidebarWidth: Dp = 72.dp
    val sidebarCollapseBreakpoint: Dp = 900.dp
    val scrollbarHitTargetSize: Dp = 24.dp
    val dashboardWideBreakpoint: Dp = 760.dp
    val settingsWideBreakpoint: Dp = 600.dp
    val actionStackBreakpoint: Dp = 500.dp
    val topBarHeight: Dp = 64.dp
    val minimumButtonHeight: Dp = 40.dp
    val buttonHeight: Dp = 44.dp
    val iconSize: Dp = 24.dp
    val smallIconSize: Dp = 18.dp
    val largeIconSize: Dp = 32.dp
    val brandMarkSize: Dp = 40.dp
    val collapsedBrandMarkSize: Dp = 28.dp
    val collapsedControlSize: Dp = 32.dp
    val controlSize: Dp = 40.dp
    val inputHeight: Dp = 44.dp
    val menuItemHeight: Dp = 48.dp
    val borderWidth: Dp = 1.dp
    val cardCornerRadius: Dp = 18.dp
    val controlCornerRadius: Dp = 12.dp
}

private val lightAppColors = AppColors(
    primary = Color(0xFF5B91A3),
    onPrimary = Color(0xFF172126),
    primaryContainer = Color(0xFFDCEAF0),
    onPrimaryContainer = Color(0xFF263238),
    secondary = Color(0xFFD49B55),
    onSecondary = Color(0xFF302313),
    secondaryContainer = Color(0xFFF4E8D5),
    onSecondaryContainer = Color(0xFF302313),
    background = Color(0xFFF4F7F8),
    onBackground = Color(0xFF263238),
    surface = Color.White,
    onSurface = Color(0xFF263238),
    surfaceVariant = Color(0xFFE8EFF2),
    onSurfaceVariant = Color(0xFF60747D),
    outline = Color(0xFFD7E1E5),
    error = Color(0xFFC75B5B),
    onError = Color.White,
    errorContainer = Color(0xFFF5DDDC),
    onErrorContainer = Color(0xFF410E0B),
    sidebar = Color(0xFFEAF1F4),
    accent = Color(0xFFD49B55),
    accentLight = Color(0xFFF4E8D5),
    highlight = Color(0xFFE7B86A),
    border = Color(0xFFD7E1E5),
    divider = Color(0xFFE5ECEF),
    success = Color(0xFF4D956F),
    warning = Color(0xFFD49B55),
    info = Color(0xFF568BB5),
    disabled = Color(0xFF9EADB3),
    focus = Color(0xFF5B91A3),
    primaryDark = Color(0xFF416F80),
    primaryLight = Color(0xFFA8C5D0),
    primaryAction = Color(0xFF416F80),
    onPrimaryAction = Color.White,
)

private val darkAppColors = AppColors(
    primary = Color(0xFF80B2C3),
    onPrimary = Color(0xFF172126),
    primaryContainer = Color(0xFF334D57),
    onPrimaryContainer = Color(0xFFD7E9EF),
    secondary = Color(0xFFE5B66F),
    onSecondary = Color(0xFF302313),
    secondaryContainer = Color(0xFF4C3D2B),
    onSecondaryContainer = Color(0xFFF4E8D5),
    background = Color(0xFF172126),
    onBackground = Color(0xFFF1F5F6),
    surface = Color(0xFF202D33),
    onSurface = Color(0xFFF1F5F6),
    surfaceVariant = Color(0xFF2B3B43),
    onSurfaceVariant = Color(0xFFB0BEC5),
    outline = Color(0xFF3A4B53),
    error = Color(0xFFE07A7A),
    onError = Color(0xFF2A1515),
    errorContainer = Color(0xFF4B292B),
    onErrorContainer = Color(0xFFF5DDDC),
    sidebar = Color(0xFF202D33),
    accent = Color(0xFFE5B66F),
    accentLight = Color(0xFF4C3D2B),
    highlight = Color(0xFFEFC984),
    border = Color(0xFF3A4B53),
    divider = Color(0xFF2B3B43),
    success = Color(0xFF75B995),
    warning = Color(0xFFE5B66F),
    info = Color(0xFF80B2C3),
    disabled = Color(0xFF60747D),
    focus = Color(0xFF80B2C3),
    primaryDark = Color(0xFFA8C5D0),
    primaryLight = Color(0xFF334D57),
    primaryAction = Color(0xFF80B2C3),
    onPrimaryAction = Color(0xFF172126),
)

val LocalAppColors = staticCompositionLocalOf { lightAppColors }
val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.Arabic }

private fun TextStyle.withAppFont(
    size: TextUnit,
    weight: FontWeight,
    fontFamily: FontFamily,
): TextStyle = copy(
    fontFamily = fontFamily,
    fontSize = size,
    fontWeight = weight,
    lineHeight = (size.value * 1.4f).sp,
)

@Composable
private fun appTypography(): Typography {
    val thmanyahSans = FontFamily(
        Font(Res.font.thmanyahsans_Light, weight = FontWeight.Light),
        Font(Res.font.thmanyahsans_Regular, weight = FontWeight.Normal),
        Font(Res.font.thmanyahsans_Medium, weight = FontWeight.Medium),
        Font(Res.font.thmanyahsans_Bold, weight = FontWeight.Bold),
        Font(Res.font.thmanyahsans_Black, weight = FontWeight.Black),
    )
    val thmanyahSerifDisplay = FontFamily(
        Font(Res.font.thmanyahserifdisplay_Light, weight = FontWeight.Light),
        Font(Res.font.thmanyahserifdisplay_Regular, weight = FontWeight.Normal),
        Font(Res.font.thmanyahserifdisplay_Medium, weight = FontWeight.Medium),
        Font(Res.font.thmanyahserifdisplay_Bold, weight = FontWeight.Bold),
        Font(Res.font.thmanyahserifdisplay_Black, weight = FontWeight.Black),
    )
    val thmanyahSerifText = FontFamily(
        Font(Res.font.thmanyahseriftext_Light, weight = FontWeight.Light),
        Font(Res.font.thmanyahseriftext_Regular, weight = FontWeight.Normal),
        Font(Res.font.thmanyahseriftext_Medium, weight = FontWeight.Medium),
        Font(Res.font.thmanyahseriftext_Bold, weight = FontWeight.Bold),
        Font(Res.font.thmanyahseriftext_Black, weight = FontWeight.Black),
    )
    return Typography().let { defaults ->
        defaults.copy(
            displayLarge = defaults.displayLarge.withAppFont(36.sp, FontWeight.Bold, thmanyahSerifDisplay),
            displayMedium = defaults.displayMedium.withAppFont(32.sp, FontWeight.Bold, thmanyahSerifDisplay),
            headlineLarge = defaults.headlineLarge.withAppFont(28.sp, FontWeight.SemiBold, thmanyahSerifDisplay),
            headlineMedium = defaults.headlineMedium.withAppFont(24.sp, FontWeight.SemiBold, thmanyahSerifText),
            headlineSmall = defaults.headlineSmall.withAppFont(20.sp, FontWeight.SemiBold, thmanyahSerifText),
            titleLarge = defaults.titleLarge.withAppFont(18.sp, FontWeight.SemiBold, thmanyahSans),
            titleMedium = defaults.titleMedium.withAppFont(16.sp, FontWeight.Medium, thmanyahSans),
            titleSmall = defaults.titleSmall.withAppFont(14.sp, FontWeight.Medium, thmanyahSans),
            bodyLarge = defaults.bodyLarge.withAppFont(16.sp, FontWeight.Normal, thmanyahSerifText),
            bodyMedium = defaults.bodyMedium.withAppFont(14.sp, FontWeight.Normal, thmanyahSerifText),
            bodySmall = defaults.bodySmall.withAppFont(12.sp, FontWeight.Normal, thmanyahSans),
            labelLarge = defaults.labelLarge.withAppFont(14.sp, FontWeight.Medium, thmanyahSans),
            labelMedium = defaults.labelMedium.withAppFont(12.sp, FontWeight.Medium, thmanyahSans),
            labelSmall = defaults.labelSmall.withAppFont(11.sp, FontWeight.Medium, thmanyahSans),
        )
    }
}

@Composable
fun MunazzimTheme(
    themeMode: AppThemeMode,
    language: AppLanguage = AppLanguage.Arabic,
    content: @Composable () -> Unit,
) {
    val isDarkTheme = when (themeMode) {
        AppThemeMode.System -> isSystemInDarkTheme()
        AppThemeMode.Light -> false
        AppThemeMode.Dark -> true
    }
    val colorScheme = if (isDarkTheme) {
        darkColorScheme(
            primary = darkAppColors.primary,
            onPrimary = darkAppColors.onPrimary,
            primaryContainer = darkAppColors.primaryContainer,
            onPrimaryContainer = darkAppColors.onPrimaryContainer,
            secondary = darkAppColors.secondary,
            onSecondary = darkAppColors.onSecondary,
            secondaryContainer = darkAppColors.secondaryContainer,
            onSecondaryContainer = darkAppColors.onSecondaryContainer,
            background = darkAppColors.background,
            onBackground = darkAppColors.onBackground,
            surface = darkAppColors.surface,
            onSurface = darkAppColors.onSurface,
            surfaceVariant = darkAppColors.surfaceVariant,
            onSurfaceVariant = darkAppColors.onSurfaceVariant,
            outline = darkAppColors.outline,
            error = darkAppColors.error,
            onError = darkAppColors.onError,
            errorContainer = darkAppColors.errorContainer,
            onErrorContainer = darkAppColors.onErrorContainer,
        )
    } else {
        lightColorScheme(
            primary = lightAppColors.primary,
            onPrimary = lightAppColors.onPrimary,
            primaryContainer = lightAppColors.primaryContainer,
            onPrimaryContainer = lightAppColors.onPrimaryContainer,
            secondary = lightAppColors.secondary,
            onSecondary = lightAppColors.onSecondary,
            secondaryContainer = lightAppColors.secondaryContainer,
            onSecondaryContainer = lightAppColors.onSecondaryContainer,
            background = lightAppColors.background,
            onBackground = lightAppColors.onBackground,
            surface = lightAppColors.surface,
            onSurface = lightAppColors.onSurface,
            surfaceVariant = lightAppColors.surfaceVariant,
            onSurfaceVariant = lightAppColors.onSurfaceVariant,
            outline = lightAppColors.outline,
            error = lightAppColors.error,
            onError = lightAppColors.onError,
            errorContainer = lightAppColors.errorContainer,
            onErrorContainer = lightAppColors.onErrorContainer,
        )
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides if (language == AppLanguage.Arabic) {
            LayoutDirection.Rtl
        } else {
            LayoutDirection.Ltr
        },
        LocalAppColors provides if (isDarkTheme) darkAppColors else lightAppColors,
        LocalAppLanguage provides language,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = appTypography(),
            content = content,
        )
    }
}