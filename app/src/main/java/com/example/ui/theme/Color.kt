package com.example.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

enum class BeeLockPalette(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val swatchPrimary: Color,
    val swatchSecondary: Color,
    val swatchSurface: Color
) {
    ORANGE_WHITE(
        id = "orange_white",
        displayName = "Orange & White",
        subtitle = "Vibrant tangerine with warm ivory",
        swatchPrimary = Color(0xFFFF6B00),
        swatchSecondary = Color(0xFFF97316),
        swatchSurface = Color(0xFFFFFBF7)
    ),
    SLATE_BLUE(
        id = "slate_blue",
        displayName = "Slate Blue & Crisp White",
        subtitle = "Clean cobalt over cool slate",
        swatchPrimary = Color(0xFF2563EB),
        swatchSecondary = Color(0xFF3B82F6),
        swatchSurface = Color(0xFFF8FAFC)
    ),
    EMERALD_GRAPHITE(
        id = "emerald_graphite",
        displayName = "Emerald & Graphite",
        subtitle = "Precision jade with dark graphite",
        swatchPrimary = Color(0xFF059669),
        swatchSecondary = Color(0xFF10B981),
        swatchSurface = Color(0xFFF6FBF9)
    ),
    ROYAL_INDIGO(
        id = "royal_indigo",
        displayName = "Royal Indigo & Snow",
        subtitle = "Deep violet-indigo on bright snow",
        swatchPrimary = Color(0xFF4F46E5),
        swatchSecondary = Color(0xFF6366F1),
        swatchSurface = Color(0xFFF9FAFF)
    ),
    AMBER_COPPER(
        id = "amber_copper",
        displayName = "Amber Copper & Warm Ivory",
        subtitle = "Burnished copper and soft parchment",
        swatchPrimary = Color(0xFFD97706),
        swatchSecondary = Color(0xFFB45309),
        swatchSurface = Color(0xFFFFFDF7)
    )
}

enum class ThemeMode(val id: String, val label: String) {
    SYSTEM("system", "System"),
    LIGHT("light", "Light"),
    DARK("dark", "Dark")
}

enum class SurfaceStyle(val id: String, val label: String, val description: String) {
    LIQUID_GLASS("liquid_glass", "Material 3 + Liquid Glass", "Subtle frosted overlays & luminous borders"),
    CLEAN_MATERIAL("clean_material", "Clean Material 3", "Solid high-contrast tonal surfaces")
}

fun colorSchemeFor(palette: BeeLockPalette, darkTheme: Boolean): ColorScheme {
    return when (palette) {
        BeeLockPalette.ORANGE_WHITE -> if (darkTheme) {
            darkColorScheme(
                primary = Color(0xFFFF8533),
                onPrimary = Color(0xFF2B1100),
                primaryContainer = Color(0xFF5A2400),
                onPrimaryContainer = Color(0xFFFFDCC4),
                secondary = Color(0xFFFB923C),
                onSecondary = Color(0xFF2E1400),
                secondaryContainer = Color(0xFF43210B),
                onSecondaryContainer = Color(0xFFFFDFC7),
                tertiary = Color(0xFF94A3B8),
                onTertiary = Color(0xFF0F172A),
                background = Color(0xFF11100F),
                onBackground = Color(0xFFF5F3F0),
                surface = Color(0xFF191716),
                onSurface = Color(0xFFF5F3F0),
                surfaceVariant = Color(0xFF272320),
                onSurfaceVariant = Color(0xFFD6CFC9),
                surfaceContainerLowest = Color(0xFF0C0B0A),
                surfaceContainerLow = Color(0xFF1E1B19),
                surfaceContainer = Color(0xFF24201D),
                surfaceContainerHigh = Color(0xFF2E2925),
                outline = Color(0xFF574F49),
                outlineVariant = Color(0xFF38322E),
                error = Color(0xFFFF6B6B),
                onError = Color(0xFF3B0606)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFFFF6B00),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFFFE8D6),
                onPrimaryContainer = Color(0xFF4A1D00),
                secondary = Color(0xFFF97316),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFFFF1E6),
                onSecondaryContainer = Color(0xFF4E2002),
                tertiary = Color(0xFF1E293B),
                onTertiary = Color(0xFFFFFFFF),
                background = Color(0xFFFFFBF7),
                onBackground = Color(0xFF1E293B),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF1E293B),
                surfaceVariant = Color(0xFFF8EFE6),
                onSurfaceVariant = Color(0xFF5C534B),
                surfaceContainerLowest = Color(0xFFFFFFFF),
                surfaceContainerLow = Color(0xFFFFF7F0),
                surfaceContainer = Color(0xFFFFF1E6),
                surfaceContainerHigh = Color(0xFFFCE7D6),
                outline = Color(0xFFD6C7BA),
                outlineVariant = Color(0xFFEDE1D6),
                error = Color(0xFFDC2626),
                onError = Color(0xFFFFFFFF)
            )
        }

        BeeLockPalette.SLATE_BLUE -> if (darkTheme) {
            darkColorScheme(
                primary = Color(0xFF60A5FA),
                onPrimary = Color(0xFF07234D),
                primaryContainer = Color(0xFF1E3A8A),
                onPrimaryContainer = Color(0xFFDBEAFE),
                secondary = Color(0xFF38BDF8),
                onSecondary = Color(0xFF06253A),
                secondaryContainer = Color(0xFF172554),
                onSecondaryContainer = Color(0xFFE0F2FE),
                tertiary = Color(0xFFCBD5E1),
                onTertiary = Color(0xFF0F172A),
                background = Color(0xFF0B111E),
                onBackground = Color(0xFFF1F5F9),
                surface = Color(0xFF111827),
                onSurface = Color(0xFFF1F5F9),
                surfaceVariant = Color(0xFF1E293B),
                onSurfaceVariant = Color(0xFFCBD5E1),
                surfaceContainerLowest = Color(0xFF080D17),
                surfaceContainerLow = Color(0xFF151E2E),
                surfaceContainer = Color(0xFF1B2538),
                surfaceContainerHigh = Color(0xFF233047),
                outline = Color(0xFF475569),
                outlineVariant = Color(0xFF2A3648),
                error = Color(0xFFF87171),
                onError = Color(0xFF3F0909)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF2563EB),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFDBEAFE),
                onPrimaryContainer = Color(0xFF1E3A8A),
                secondary = Color(0xFF0284C7),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFE0F2FE),
                onSecondaryContainer = Color(0xFF0C4A6E),
                tertiary = Color(0xFF0F172A),
                onTertiary = Color(0xFFFFFFFF),
                background = Color(0xFFF8FAFC),
                onBackground = Color(0xFF0F172A),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF0F172A),
                surfaceVariant = Color(0xFFEEF2F7),
                onSurfaceVariant = Color(0xFF475569),
                surfaceContainerLowest = Color(0xFFFFFFFF),
                surfaceContainerLow = Color(0xFFF1F5F9),
                surfaceContainer = Color(0xFFE9EFF6),
                surfaceContainerHigh = Color(0xFFDCE6F2),
                outline = Color(0xFFCBD5E1),
                outlineVariant = Color(0xFFE2E8F0),
                error = Color(0xFFDC2626),
                onError = Color(0xFFFFFFFF)
            )
        }

        BeeLockPalette.EMERALD_GRAPHITE -> if (darkTheme) {
            darkColorScheme(
                primary = Color(0xFF34D399),
                onPrimary = Color(0xFF032E1E),
                primaryContainer = Color(0xFF065F46),
                onPrimaryContainer = Color(0xFFD1FAE5),
                secondary = Color(0xFF2DD4BF),
                onSecondary = Color(0xFF042F2E),
                secondaryContainer = Color(0xFF0F3D34),
                onSecondaryContainer = Color(0xFFCCFBF1),
                tertiary = Color(0xFFD1D5DB),
                onTertiary = Color(0xFF111827),
                background = Color(0xFF0C1210),
                onBackground = Color(0xFFECFDF5),
                surface = Color(0xFF131B18),
                onSurface = Color(0xFFF0FDF4),
                surfaceVariant = Color(0xFF1D2924),
                onSurfaceVariant = Color(0xFFBBD0C7),
                surfaceContainerLowest = Color(0xFF090D0C),
                surfaceContainerLow = Color(0xFF16201C),
                surfaceContainer = Color(0xFF1D2823),
                surfaceContainerHigh = Color(0xFF26342E),
                outline = Color(0xFF455950),
                outlineVariant = Color(0xFF293832),
                error = Color(0xFFF87171),
                onError = Color(0xFF3F0909)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF059669),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFD1FAE5),
                onPrimaryContainer = Color(0xFF064E3B),
                secondary = Color(0xFF10B981),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFECFDF5),
                onSecondaryContainer = Color(0xFF065F46),
                tertiary = Color(0xFF1F2937),
                onTertiary = Color(0xFFFFFFFF),
                background = Color(0xFFF6FBF9),
                onBackground = Color(0xFF111827),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF111827),
                surfaceVariant = Color(0xFFEAF3EF),
                onSurfaceVariant = Color(0xFF4B5563),
                surfaceContainerLowest = Color(0xFFFFFFFF),
                surfaceContainerLow = Color(0xFFF0F9F5),
                surfaceContainer = Color(0xFFE6F4EE),
                surfaceContainerHigh = Color(0xFFD7ECE3),
                outline = Color(0xFFC0D6CC),
                outlineVariant = Color(0xFFDCEBE4),
                error = Color(0xFFDC2626),
                onError = Color(0xFFFFFFFF)
            )
        }

        BeeLockPalette.ROYAL_INDIGO -> if (darkTheme) {
            darkColorScheme(
                primary = Color(0xFF818CF8),
                onPrimary = Color(0xFF1A1554),
                primaryContainer = Color(0xFF312E81),
                onPrimaryContainer = Color(0xFFE0E7FF),
                secondary = Color(0xFFA78BFA),
                onSecondary = Color(0xFF241354),
                secondaryContainer = Color(0xFF2E1065),
                onSecondaryContainer = Color(0xFFEDE9FE),
                tertiary = Color(0xFFC7D2FE),
                onTertiary = Color(0xFF1E1B4B),
                background = Color(0xFF0D0E1A),
                onBackground = Color(0xFFF1F5FF),
                surface = Color(0xFF141526),
                onSurface = Color(0xFFF1F5FF),
                surfaceVariant = Color(0xFF1F2138),
                onSurfaceVariant = Color(0xFFC4C8E8),
                surfaceContainerLowest = Color(0xFF090A14),
                surfaceContainerLow = Color(0xFF181A2E),
                surfaceContainer = Color(0xFF20223A),
                surfaceContainerHigh = Color(0xFF2A2C4A),
                outline = Color(0xFF4C507A),
                outlineVariant = Color(0xFF2D3052),
                error = Color(0xFFF87171),
                onError = Color(0xFF3F0909)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFF4F46E5),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFE0E7FF),
                onPrimaryContainer = Color(0xFF1E1B4B),
                secondary = Color(0xFF6366F1),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFEEF2FF),
                onSecondaryContainer = Color(0xFF312E81),
                tertiary = Color(0xFF1E1B4B),
                onTertiary = Color(0xFFFFFFFF),
                background = Color(0xFFF9FAFF),
                onBackground = Color(0xFF1E1B4B),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF1E1B4B),
                surfaceVariant = Color(0xFFEDF0FC),
                onSurfaceVariant = Color(0xFF4C5175),
                surfaceContainerLowest = Color(0xFFFFFFFF),
                surfaceContainerLow = Color(0xFFF3F5FF),
                surfaceContainer = Color(0xFFEAEFFF),
                surfaceContainerHigh = Color(0xFFDDE3FC),
                outline = Color(0xFFC7CEEB),
                outlineVariant = Color(0xFFE0E4F7),
                error = Color(0xFFDC2626),
                onError = Color(0xFFFFFFFF)
            )
        }

        BeeLockPalette.AMBER_COPPER -> if (darkTheme) {
            darkColorScheme(
                primary = Color(0xFFFBBF24),
                onPrimary = Color(0xFF331D00),
                primaryContainer = Color(0xFF78350F),
                onPrimaryContainer = Color(0xFFFEF3C7),
                secondary = Color(0xFFF59E0B),
                onSecondary = Color(0xFF2D1600),
                secondaryContainer = Color(0xFF451A03),
                onSecondaryContainer = Color(0xFFFDE68A),
                tertiary = Color(0xFFD6D3D1),
                onTertiary = Color(0xFF1C1917),
                background = Color(0xFF13110E),
                onBackground = Color(0xFFFAF7F2),
                surface = Color(0xFF1B1814),
                onSurface = Color(0xFFFAF7F2),
                surfaceVariant = Color(0xFF28231D),
                onSurfaceVariant = Color(0xFFD6CFC7),
                surfaceContainerLowest = Color(0xFF0E0C0A),
                surfaceContainerLow = Color(0xFF201C17),
                surfaceContainer = Color(0xFF27221C),
                surfaceContainerHigh = Color(0xFF322B23),
                outline = Color(0xFF5A5147),
                outlineVariant = Color(0xFF39322A),
                error = Color(0xFFF87171),
                onError = Color(0xFF3F0909)
            )
        } else {
            lightColorScheme(
                primary = Color(0xFFD97706),
                onPrimary = Color(0xFFFFFFFF),
                primaryContainer = Color(0xFFFEF3C7),
                onPrimaryContainer = Color(0xFF451A03),
                secondary = Color(0xFFB45309),
                onSecondary = Color(0xFFFFFFFF),
                secondaryContainer = Color(0xFFFFFBEB),
                onSecondaryContainer = Color(0xFF78350F),
                tertiary = Color(0xFF292524),
                onTertiary = Color(0xFFFFFFFF),
                background = Color(0xFFFFFDF7),
                onBackground = Color(0xFF292524),
                surface = Color(0xFFFFFFFF),
                onSurface = Color(0xFF292524),
                surfaceVariant = Color(0xFFF6EFE2),
                onSurfaceVariant = Color(0xFF57534E),
                surfaceContainerLowest = Color(0xFFFFFFFF),
                surfaceContainerLow = Color(0xFFFCF8EE),
                surfaceContainer = Color(0xFFF8F0DF),
                surfaceContainerHigh = Color(0xFFF2E6CE),
                outline = Color(0xFFD6CBB8),
                outlineVariant = Color(0xFFEBE2D1),
                error = Color(0xFFDC2626),
                onError = Color(0xFFFFFFFF)
            )
        }
    }
}
