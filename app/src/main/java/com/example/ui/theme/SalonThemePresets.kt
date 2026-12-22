package com.example.ui.theme

import android.content.Context
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class ThemeAppearanceMode(val label: String) {
    SYSTEM("Ikuti HP"),
    LIGHT("Terang"),
    DARK("Gelap");

    companion object {
        fun fromRaw(raw: String?): ThemeAppearanceMode =
            entries.firstOrNull { it.name == raw } ?: LIGHT
    }
}

enum class SalonThemePreset(
    val title: String,
    val shortLabel: String,
    val tagline: String,
    val previewPrimary: Color,
    val previewAccent: Color,
    val previewDark: Color,
    val previewSurface: Color
) {
    MAKARIZO(
        title = "Makarizo Berry",
        shortLabel = "Makarizo",
        tagline = "Magenta glam & aksen emas",
        previewPrimary = Color(0xFFB5175E),
        previewAccent = Color(0xFFD4A244),
        previewDark = Color(0xFF3E0A26),
        previewSurface = Color(0xFFFDF5F9)
    ),
    LOREAL(
        title = "L'Oréal Noir",
        shortLabel = "L'Oréal",
        tagline = "Hitam Parisian & emas mewah",
        previewPrimary = Color(0xFF231F1D),
        previewAccent = Color(0xFFC49230),
        previewDark = Color(0xFF141210),
        previewSurface = Color(0xFFFAF8F3)
    ),
    KERASTASE(
        title = "Kérastase Rose",
        shortLabel = "Kérastase",
        tagline = "Rose silk lembut & merlot",
        previewPrimary = Color(0xFFB84D6E),
        previewAccent = Color(0xFFE3A89A),
        previewDark = Color(0xFF4A192A),
        previewSurface = Color(0xFFFDF6F8)
    ),
    OLAPLEX(
        title = "Olaplex Studio",
        shortLabel = "Olaplex",
        tagline = "Indigo bersih & modern studio",
        previewPrimary = Color(0xFF243B6E),
        previewAccent = Color(0xFF5D8CE0),
        previewDark = Color(0xFF142140),
        previewSurface = Color(0xFFF4F7FC)
    ),
    MATRIX(
        title = "Matrix Emerald",
        shortLabel = "Matrix",
        tagline = "Zamrud segar & nuansa spa",
        previewPrimary = Color(0xFF0D6B52),
        previewAccent = Color(0xFFD69A3B),
        previewDark = Color(0xFF083A2C),
        previewSurface = Color(0xFFF3FAF7)
    ),
    WELLA(
        title = "Wella Copper",
        shortLabel = "Wella",
        tagline = "Tembaga hangat & champagne",
        previewPrimary = Color(0xFF9F4427),
        previewAccent = Color(0xFFC99B3D),
        previewDark = Color(0xFF3A1D13),
        previewSurface = Color(0xFFFAF5F0)
    );

    companion object {
        fun fromRaw(raw: String?): SalonThemePreset =
            entries.firstOrNull { it.name == raw } ?: MAKARIZO
    }
}

@Immutable
data class SalonExtendedColors(
    val heroGradientStart: Color,
    val heroGradientEnd: Color,
    val heroAccent: Color,
    val heroOrb: Color,
    val heroIncomeBar: Color,
    val heroExpenseBar: Color,
    val heroIncomeText: Color,
    val heroExpenseText: Color,
    val heroBannerScrimStart: Color,
    val heroBannerScrimEnd: Color,
    val pendingBg: Color,
    val pendingText: Color,
    val confirmedBg: Color,
    val confirmedText: Color,
    val cancelledBg: Color,
    val cancelledText: Color,
    val doneBg: Color,
    val doneText: Color,
    val isDark: Boolean
)

val LocalSalonColors = staticCompositionLocalOf {
    buildExtendedColors(SalonThemePreset.MAKARIZO, darkTheme = false)
}

fun buildColorScheme(preset: SalonThemePreset, darkTheme: Boolean): ColorScheme = when (preset) {
    SalonThemePreset.MAKARIZO -> if (darkTheme) {
        darkColorScheme(
            primary = Color(0xFFFF82B3),
            onPrimary = Color(0xFF5D002D),
            primaryContainer = Color(0xFF7D1044),
            onPrimaryContainer = Color(0xFFFFD9E6),
            secondary = Color(0xFF7ED8B2),
            onSecondary = Color(0xFF003824),
            secondaryContainer = Color(0xFF1A4F3B),
            onSecondaryContainer = Color(0xFFB5F2D6),
            tertiary = Color(0xFFEDC16A),
            onTertiary = Color(0xFF422D00),
            tertiaryContainer = Color(0xFF5E4209),
            onTertiaryContainer = Color(0xFFFFE1A6),
            background = Color(0xFF160E13),
            onBackground = Color(0xFFF4E6EE),
            surface = Color(0xFF160E13),
            onSurface = Color(0xFFF4E6EE),
            surfaceVariant = Color(0xFF33232C),
            onSurfaceVariant = Color(0xFFD8C1CD),
            surfaceContainerLowest = Color(0xFF110A0E),
            surfaceContainerLow = Color(0xFF1F141A),
            surfaceContainer = Color(0xFF261A21),
            surfaceContainerHigh = Color(0xFF31222A),
            surfaceContainerHighest = Color(0xFF3C2B34),
            outline = Color(0xFF9F8794),
            outlineVariant = Color(0xFF4D3944),
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005),
            errorContainer = Color(0xFF8C1D18),
            onErrorContainer = Color(0xFFFFDAD6)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFFB5175E),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFFFDCEB),
            onPrimaryContainer = Color(0xFF41001E),
            secondary = Color(0xFF157A56),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFD3F0E3),
            onSecondaryContainer = Color(0xFF042B1D),
            tertiary = Color(0xFFB17F1F),
            onTertiary = Color(0xFFFFFFFF),
            tertiaryContainer = Color(0xFFFBE9C2),
            onTertiaryContainer = Color(0xFF382400),
            background = Color(0xFFFDF5F9),
            onBackground = Color(0xFF25161E),
            surface = Color(0xFFFDF5F9),
            onSurface = Color(0xFF25161E),
            surfaceVariant = Color(0xFFF2E2EA),
            onSurfaceVariant = Color(0xFF634C57),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFFAF0F5),
            surfaceContainer = Color(0xFFF5E6EE),
            surfaceContainerHigh = Color(0xFFEFDCE6),
            surfaceContainerHighest = Color(0xFFE7D0DC),
            outline = Color(0xFF8D7280),
            outlineVariant = Color(0xFFE3CBD7),
            error = Color(0xFFBA2D2C),
            onError = Color(0xFFFFFFFF),
            errorContainer = Color(0xFFFCE4E3),
            onErrorContainer = Color(0xFF450708)
        )
    }

    SalonThemePreset.LOREAL -> if (darkTheme) {
        darkColorScheme(
            primary = Color(0xFFE5BF63),
            onPrimary = Color(0xFF3E2E00),
            primaryContainer = Color(0xFF5A430C),
            onPrimaryContainer = Color(0xFFFFE5A3),
            secondary = Color(0xFF8FD6AF),
            onSecondary = Color(0xFF093822),
            secondaryContainer = Color(0xFF1E4F37),
            onSecondaryContainer = Color(0xFFBCEFD0),
            tertiary = Color(0xFFD4C6B4),
            onTertiary = Color(0xFF362E22),
            tertiaryContainer = Color(0xFF4D4334),
            onTertiaryContainer = Color(0xFFF2E6D6),
            background = Color(0xFF12110F),
            onBackground = Color(0xFFEDE7DD),
            surface = Color(0xFF12110F),
            onSurface = Color(0xFFEDE7DD),
            surfaceVariant = Color(0xFF2B2822),
            onSurfaceVariant = Color(0xFFCFC7B8),
            surfaceContainerLowest = Color(0xFF0C0B09),
            surfaceContainerLow = Color(0xFF1A1814),
            surfaceContainer = Color(0xFF211F1A),
            surfaceContainerHigh = Color(0xFF2B2822),
            surfaceContainerHighest = Color(0xFF36322B),
            outline = Color(0xFF989081),
            outlineVariant = Color(0xFF454037),
            error = Color(0xFFFFB4AA),
            onError = Color(0xFF690E08),
            errorContainer = Color(0xFF8A231B),
            onErrorContainer = Color(0xFFFFDAD5)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF231F1D),
            onPrimary = Color(0xFFF8E8BD),
            primaryContainer = Color(0xFFF5E6C1),
            onPrimaryContainer = Color(0xFF2A1D02),
            secondary = Color(0xFF1C6B4B),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFD7EFE3),
            onSecondaryContainer = Color(0xFF082D1E),
            tertiary = Color(0xFFAA7E22),
            onTertiary = Color(0xFFFFFFFF),
            tertiaryContainer = Color(0xFFF7E9C8),
            onTertiaryContainer = Color(0xFF332200),
            background = Color(0xFFFAF8F3),
            onBackground = Color(0xFF1B1917),
            surface = Color(0xFFFAF8F3),
            onSurface = Color(0xFF1B1917),
            surfaceVariant = Color(0xFFEFECE4),
            onSurfaceVariant = Color(0xFF5D574D),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF6F3EC),
            surfaceContainer = Color(0xFFEEEAE0),
            surfaceContainerHigh = Color(0xFFE6E1D5),
            surfaceContainerHighest = Color(0xFFDDD6C8),
            outline = Color(0xFF847D71),
            outlineVariant = Color(0xFFDAD3C5),
            error = Color(0xFFB33227),
            onError = Color(0xFFFFFFFF),
            errorContainer = Color(0xFFFCE3E0),
            onErrorContainer = Color(0xFF420A06)
        )
    }

    SalonThemePreset.KERASTASE -> if (darkTheme) {
        darkColorScheme(
            primary = Color(0xFFFF9FB9),
            onPrimary = Color(0xFF5A102A),
            primaryContainer = Color(0xFF792742),
            onPrimaryContainer = Color(0xFFFFD9E3),
            secondary = Color(0xFF93D4BA),
            onSecondary = Color(0xFF0B3829),
            secondaryContainer = Color(0xFF214F3F),
            onSecondaryContainer = Color(0xFFC1F0DD),
            tertiary = Color(0xFFF0C2B0),
            onTertiary = Color(0xFF4A2518),
            tertiaryContainer = Color(0xFF663B2C),
            onTertiaryContainer = Color(0xFFFFDED2),
            background = Color(0xFF171013),
            onBackground = Color(0xFFF3E7EB),
            surface = Color(0xFF171013),
            onSurface = Color(0xFFF3E7EB),
            surfaceVariant = Color(0xFF332329),
            onSurfaceVariant = Color(0xFFD6C0C8),
            surfaceContainerLowest = Color(0xFF120C0E),
            surfaceContainerLow = Color(0xFF20161A),
            surfaceContainer = Color(0xFF281C21),
            surfaceContainerHigh = Color(0xFF33242A),
            surfaceContainerHighest = Color(0xFF3E2D34),
            outline = Color(0xFF9D858E),
            outlineVariant = Color(0xFF4E3A42),
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005),
            errorContainer = Color(0xFF8C1D18),
            onErrorContainer = Color(0xFFFFDAD6)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFFB84D6E),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFFBE1E9),
            onPrimaryContainer = Color(0xFF42081C),
            secondary = Color(0xFF31735D),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFD9EDE5),
            onSecondaryContainer = Color(0xFF0C2E22),
            tertiary = Color(0xFFC07C66),
            onTertiary = Color(0xFFFFFFFF),
            tertiaryContainer = Color(0xFFF8E5DC),
            onTertiaryContainer = Color(0xFF3A1A10),
            background = Color(0xFFFDF6F8),
            onBackground = Color(0xFF28181E),
            surface = Color(0xFFFDF6F8),
            onSurface = Color(0xFF28181E),
            surfaceVariant = Color(0xFFF3E5EA),
            onSurfaceVariant = Color(0xFF634D55),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFFAF0F3),
            surfaceContainer = Color(0xFFF5E7EC),
            surfaceContainerHigh = Color(0xFFEEDDE3),
            surfaceContainerHighest = Color(0xFFE6D1D9),
            outline = Color(0xFF8E747E),
            outlineVariant = Color(0xFFE2CCD4),
            error = Color(0xFFB33631),
            onError = Color(0xFFFFFFFF),
            errorContainer = Color(0xFFFCE4E2),
            onErrorContainer = Color(0xFF410D0A)
        )
    }

    SalonThemePreset.OLAPLEX -> if (darkTheme) {
        darkColorScheme(
            primary = Color(0xFFA9C3FF),
            onPrimary = Color(0xFF0E2C62),
            primaryContainer = Color(0xFF24437E),
            onPrimaryContainer = Color(0xFFD7E4FF),
            secondary = Color(0xFF7CD6BE),
            onSecondary = Color(0xFF00382B),
            secondaryContainer = Color(0xFF155041),
            onSecondaryContainer = Color(0xFFB3F2DF),
            tertiary = Color(0xFFE2C38B),
            onTertiary = Color(0xFF3E2D08),
            tertiaryContainer = Color(0xFF5A4314),
            onTertiaryContainer = Color(0xFFFFE4AE),
            background = Color(0xFF0E131E),
            onBackground = Color(0xFFE4E9F4),
            surface = Color(0xFF0E131E),
            onSurface = Color(0xFFE4E9F4),
            surfaceVariant = Color(0xFF232B3D),
            onSurfaceVariant = Color(0xFFBDC7DC),
            surfaceContainerLowest = Color(0xFF090D16),
            surfaceContainerLow = Color(0xFF151B28),
            surfaceContainer = Color(0xFF1B2333),
            surfaceContainerHigh = Color(0xFF242D40),
            surfaceContainerHighest = Color(0xFF2E384D),
            outline = Color(0xFF8793AA),
            outlineVariant = Color(0xFF3A445C),
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005),
            errorContainer = Color(0xFF8C1D18),
            onErrorContainer = Color(0xFFFFDAD6)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF243B6E),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFDDE7FA),
            onPrimaryContainer = Color(0xFF0B1E45),
            secondary = Color(0xFF0D755C),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFD1EFE6),
            onSecondaryContainer = Color(0xFF032C21),
            tertiary = Color(0xFF4C72C2),
            onTertiary = Color(0xFFFFFFFF),
            tertiaryContainer = Color(0xFFDCE6FA),
            onTertiaryContainer = Color(0xFF12254E),
            background = Color(0xFFF4F7FC),
            onBackground = Color(0xFF161D2C),
            surface = Color(0xFFF4F7FC),
            onSurface = Color(0xFF161D2C),
            surfaceVariant = Color(0xFFE4EAF4),
            onSurfaceVariant = Color(0xFF4D586F),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFEEF2F9),
            surfaceContainer = Color(0xFFE6ECF6),
            surfaceContainerHigh = Color(0xFFDCE4F0),
            surfaceContainerHighest = Color(0xFFD2DCEB),
            outline = Color(0xFF748099),
            outlineVariant = Color(0xFFCBD4E4),
            error = Color(0xFFBA3130),
            onError = Color(0xFFFFFFFF),
            errorContainer = Color(0xFFFCE3E2),
            onErrorContainer = Color(0xFF430908)
        )
    }

    SalonThemePreset.MATRIX -> if (darkTheme) {
        darkColorScheme(
            primary = Color(0xFF70D8B5),
            onPrimary = Color(0xFF003828),
            primaryContainer = Color(0xFF0A523E),
            onPrimaryContainer = Color(0xFFA7F5D8),
            secondary = Color(0xFFE8BE6B),
            onSecondary = Color(0xFF402C00),
            secondaryContainer = Color(0xFF5D420B),
            onSecondaryContainer = Color(0xFFFFE0A2),
            tertiary = Color(0xFF8FD0D9),
            onTertiary = Color(0xFF04363E),
            tertiaryContainer = Color(0xFF1A4E56),
            onTertiaryContainer = Color(0xFFBBEBF2),
            background = Color(0xFF0D1613),
            onBackground = Color(0xFFE2EFE9),
            surface = Color(0xFF0D1613),
            onSurface = Color(0xFFE2EFE9),
            surfaceVariant = Color(0xFF1F2F2A),
            onSurfaceVariant = Color(0xFFBACFC6),
            surfaceContainerLowest = Color(0xFF09100E),
            surfaceContainerLow = Color(0xFF131F1B),
            surfaceContainer = Color(0xFF182621),
            surfaceContainerHigh = Color(0xFF21312B),
            surfaceContainerHighest = Color(0xFF2B3D36),
            outline = Color(0xFF839990),
            outlineVariant = Color(0xFF364A42),
            error = Color(0xFFFFB4AB),
            onError = Color(0xFF690005),
            errorContainer = Color(0xFF8C1D18),
            onErrorContainer = Color(0xFFFFDAD6)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF0D6B52),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFD2EFE5),
            onPrimaryContainer = Color(0xFF022B1F),
            secondary = Color(0xFF1C7A52),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFD7F0E2),
            onSecondaryContainer = Color(0xFF072D1C),
            tertiary = Color(0xFFB87D22),
            onTertiary = Color(0xFFFFFFFF),
            tertiaryContainer = Color(0xFFFAEBCC),
            onTertiaryContainer = Color(0xFF362200),
            background = Color(0xFFF3FAF7),
            onBackground = Color(0xFF13221D),
            surface = Color(0xFFF3FAF7),
            onSurface = Color(0xFF13221D),
            surfaceVariant = Color(0xFFE1EFE9),
            onSurfaceVariant = Color(0xFF455E55),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFECF6F2),
            surfaceContainer = Color(0xFFE3F0EA),
            surfaceContainerHigh = Color(0xFFD9E9E2),
            surfaceContainerHighest = Color(0xFFCEE1D8),
            outline = Color(0xFF6E877E),
            outlineVariant = Color(0xFFC4DAD1),
            error = Color(0xFFB6332D),
            onError = Color(0xFFFFFFFF),
            errorContainer = Color(0xFFFCE3E1),
            onErrorContainer = Color(0xFF420A08)
        )
    }

    SalonThemePreset.WELLA -> if (darkTheme) {
        darkColorScheme(
            primary = Color(0xFFF5A98D),
            onPrimary = Color(0xFF561D09),
            primaryContainer = Color(0xFF743018),
            onPrimaryContainer = Color(0xFFFFDBD0),
            secondary = Color(0xFF9ED4B3),
            onSecondary = Color(0xFF103823),
            secondaryContainer = Color(0xFF254E38),
            onSecondaryContainer = Color(0xFFC7F0D6),
            tertiary = Color(0xFFE5C47B),
            onTertiary = Color(0xFF3F2D04),
            tertiaryContainer = Color(0xFF5B420F),
            onTertiaryContainer = Color(0xFFFFE3A3),
            background = Color(0xFF16110E),
            onBackground = Color(0xFFF0E6DE),
            surface = Color(0xFF16110E),
            onSurface = Color(0xFFF0E6DE),
            surfaceVariant = Color(0xFF302620),
            onSurfaceVariant = Color(0xFFD3C1B5),
            surfaceContainerLowest = Color(0xFF110C09),
            surfaceContainerLow = Color(0xFF1E1713),
            surfaceContainer = Color(0xFF261D18),
            surfaceContainerHigh = Color(0xFF302620),
            surfaceContainerHighest = Color(0xFF3B2F28),
            outline = Color(0xFF9C887C),
            outlineVariant = Color(0xFF4C3E36),
            error = Color(0xFFFFB4AA),
            onError = Color(0xFF690F08),
            errorContainer = Color(0xFF8C241B),
            onErrorContainer = Color(0xFFFFDAD5)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF9F4427),
            onPrimary = Color(0xFFFFFFFF),
            primaryContainer = Color(0xFFF9DDD2),
            onPrimaryContainer = Color(0xFF3D1204),
            secondary = Color(0xFF2F6F4E),
            onSecondary = Color(0xFFFFFFFF),
            secondaryContainer = Color(0xFFD9EDE1),
            onSecondaryContainer = Color(0xFF0B2D1C),
            tertiary = Color(0xFFA97E2A),
            onTertiary = Color(0xFFFFFFFF),
            tertiaryContainer = Color(0xFFF6E8C7),
            onTertiaryContainer = Color(0xFF322204),
            background = Color(0xFFFAF5F0),
            onBackground = Color(0xFF241B16),
            surface = Color(0xFFFAF5F0),
            onSurface = Color(0xFF241B16),
            surfaceVariant = Color(0xFFF0E5DB),
            onSurfaceVariant = Color(0xFF5F4F44),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF6EFE8),
            surfaceContainer = Color(0xFFEEE5DC),
            surfaceContainerHigh = Color(0xFFE7DCD1),
            surfaceContainerHighest = Color(0xFFDFD2C5),
            outline = Color(0xFF897669),
            outlineVariant = Color(0xFFDFCFC1),
            error = Color(0xFFB3382C),
            onError = Color(0xFFFFFFFF),
            errorContainer = Color(0xFFFCE4E1),
            onErrorContainer = Color(0xFF410E0A)
        )
    }
}

fun buildExtendedColors(preset: SalonThemePreset, darkTheme: Boolean): SalonExtendedColors {
    val statusPendingBg = if (darkTheme) Color(0xFF473612) else Color(0xFFF8EBC8)
    val statusPendingText = if (darkTheme) Color(0xFFF7D483) else Color(0xFF7B5411)
    val statusConfirmedBg = if (darkTheme) Color(0xFF193E2D) else Color(0xFFD8EEE2)
    val statusConfirmedText = if (darkTheme) Color(0xFF91E3BA) else Color(0xFF1D5C3E)
    val statusCancelledBg = if (darkTheme) Color(0xFF4A1D1A) else Color(0xFFFCE1DD)
    val statusCancelledText = if (darkTheme) Color(0xFFFFB2AA) else Color(0xFF8E291F)
    val statusDoneBg = if (darkTheme) Color(0xFF2D2724) else Color(0xFFECE6E1)
    val statusDoneText = if (darkTheme) Color(0xFFD9CEC6) else Color(0xFF4B3D35)

    return when (preset) {
        SalonThemePreset.MAKARIZO -> SalonExtendedColors(
            heroGradientStart = Color(0xFF3E0A26),
            heroGradientEnd = Color(0xFF94144F),
            heroAccent = Color(0xFFFFDF9B),
            heroOrb = Color(0xFFFF70AE),
            heroIncomeBar = Color(0xFF7DF0B5),
            heroExpenseBar = Color(0xFFFF9FB5),
            heroIncomeText = Color(0xFFA0F7CB),
            heroExpenseText = Color(0xFFFFCBD7),
            heroBannerScrimStart = Color(0xB82D051B),
            heroBannerScrimEnd = Color(0xEE5E0D36),
            pendingBg = statusPendingBg,
            pendingText = statusPendingText,
            confirmedBg = statusConfirmedBg,
            confirmedText = statusConfirmedText,
            cancelledBg = statusCancelledBg,
            cancelledText = statusCancelledText,
            doneBg = statusDoneBg,
            doneText = statusDoneText,
            isDark = darkTheme
        )
        SalonThemePreset.LOREAL -> SalonExtendedColors(
            heroGradientStart = Color(0xFF141210),
            heroGradientEnd = Color(0xFF3A3022),
            heroAccent = Color(0xFFF5D88B),
            heroOrb = Color(0xFFD4A642),
            heroIncomeBar = Color(0xFF8CE0AE),
            heroExpenseBar = Color(0xFFF2A496),
            heroIncomeText = Color(0xFFA7F0C4),
            heroExpenseText = Color(0xFFFFC8BD),
            heroBannerScrimStart = Color(0xB312100E),
            heroBannerScrimEnd = Color(0xEB2C2418),
            pendingBg = statusPendingBg,
            pendingText = statusPendingText,
            confirmedBg = statusConfirmedBg,
            confirmedText = statusConfirmedText,
            cancelledBg = statusCancelledBg,
            cancelledText = statusCancelledText,
            doneBg = statusDoneBg,
            doneText = statusDoneText,
            isDark = darkTheme
        )
        SalonThemePreset.KERASTASE -> SalonExtendedColors(
            heroGradientStart = Color(0xFF471628),
            heroGradientEnd = Color(0xFF9C3E5E),
            heroAccent = Color(0xFFFFDFD1),
            heroOrb = Color(0xFFFF9BB7),
            heroIncomeBar = Color(0xFF8DE4C2),
            heroExpenseBar = Color(0xFFFFB2A2),
            heroIncomeText = Color(0xFFB0F2D8),
            heroExpenseText = Color(0xFFFFD1C7),
            heroBannerScrimStart = Color(0xB3350F1D),
            heroBannerScrimEnd = Color(0xEC6E2842),
            pendingBg = statusPendingBg,
            pendingText = statusPendingText,
            confirmedBg = statusConfirmedBg,
            confirmedText = statusConfirmedText,
            cancelledBg = statusCancelledBg,
            cancelledText = statusCancelledText,
            doneBg = statusDoneBg,
            doneText = statusDoneText,
            isDark = darkTheme
        )
        SalonThemePreset.OLAPLEX -> SalonExtendedColors(
            heroGradientStart = Color(0xFF101D3B),
            heroGradientEnd = Color(0xFF284685),
            heroAccent = Color(0xFFCDE0FF),
            heroOrb = Color(0xFF7AA7FF),
            heroIncomeBar = Color(0xFF74E5C7),
            heroExpenseBar = Color(0xFFFFA5B0),
            heroIncomeText = Color(0xFFA0F4DD),
            heroExpenseText = Color(0xFFFFCCD3),
            heroBannerScrimStart = Color(0xB30D1730),
            heroBannerScrimEnd = Color(0xED1F386E),
            pendingBg = statusPendingBg,
            pendingText = statusPendingText,
            confirmedBg = statusConfirmedBg,
            confirmedText = statusConfirmedText,
            cancelledBg = statusCancelledBg,
            cancelledText = statusCancelledText,
            doneBg = statusDoneBg,
            doneText = statusDoneText,
            isDark = darkTheme
        )
        SalonThemePreset.MATRIX -> SalonExtendedColors(
            heroGradientStart = Color(0xFF073629),
            heroGradientEnd = Color(0xFF0F7054),
            heroAccent = Color(0xFFFBE2A6),
            heroOrb = Color(0xFF5CE0B8),
            heroIncomeBar = Color(0xFF9DF5CC),
            heroExpenseBar = Color(0xFFFFB997),
            heroIncomeText = Color(0xFFBDFBE0),
            heroExpenseText = Color(0xFFFFD4BE),
            heroBannerScrimStart = Color(0xB305291E),
            heroBannerScrimEnd = Color(0xEC0C523E),
            pendingBg = statusPendingBg,
            pendingText = statusPendingText,
            confirmedBg = statusConfirmedBg,
            confirmedText = statusConfirmedText,
            cancelledBg = statusCancelledBg,
            cancelledText = statusCancelledText,
            doneBg = statusDoneBg,
            doneText = statusDoneText,
            isDark = darkTheme
        )
        SalonThemePreset.WELLA -> SalonExtendedColors(
            heroGradientStart = Color(0xFF331810),
            heroGradientEnd = Color(0xFF8C3B21),
            heroAccent = Color(0xFFF7E2B2),
            heroOrb = Color(0xFFEBA06A),
            heroIncomeBar = Color(0xFF8BE2A8),
            heroExpenseBar = Color(0xFFF7A896),
            heroIncomeText = Color(0xFFA7F2C1),
            heroExpenseText = Color(0xFFFFCCC0),
            heroBannerScrimStart = Color(0xB328130C),
            heroBannerScrimEnd = Color(0xEC5E2615),
            pendingBg = statusPendingBg,
            pendingText = statusPendingText,
            confirmedBg = statusConfirmedBg,
            confirmedText = statusConfirmedText,
            cancelledBg = statusCancelledBg,
            cancelledText = statusCancelledText,
            doneBg = statusDoneBg,
            doneText = statusDoneText,
            isDark = darkTheme
        )
    }
}

object ThemePreferences {
    private const val PREFS_NAME = "hardi_salon_theme_prefs"
    private const val KEY_PRESET = "selected_theme_preset"
    private const val KEY_APPEARANCE = "selected_appearance_mode"

    fun loadPreset(context: Context): SalonThemePreset {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return SalonThemePreset.fromRaw(prefs.getString(KEY_PRESET, SalonThemePreset.MAKARIZO.name))
    }

    fun savePreset(context: Context, preset: SalonThemePreset) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_PRESET, preset.name)
            .apply()
    }

    fun loadAppearance(context: Context): ThemeAppearanceMode {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return ThemeAppearanceMode.fromRaw(prefs.getString(KEY_APPEARANCE, ThemeAppearanceMode.LIGHT.name))
    }

    fun saveAppearance(context: Context, mode: ThemeAppearanceMode) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_APPEARANCE, mode.name)
            .apply()
    }
}
