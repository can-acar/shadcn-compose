package io.github.canacar.shadcn.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle

public val LocalShadcnColors: androidx.compose.runtime.ProvidableCompositionLocal<ShadcnColors> = staticCompositionLocalOf { ShadcnColors.light() }
public val LocalShadcnTypography: androidx.compose.runtime.ProvidableCompositionLocal<ShadcnTypography> = staticCompositionLocalOf { ShadcnTypography.default() }
public val LocalShadcnShapes: androidx.compose.runtime.ProvidableCompositionLocal<ShadcnShapes> = staticCompositionLocalOf { ShadcnShapes.Default }
public val LocalContentColor: androidx.compose.runtime.ProvidableCompositionLocal<Color> = compositionLocalOf { Color.Black }
public val LocalTextStyle: androidx.compose.runtime.ProvidableCompositionLocal<TextStyle> = compositionLocalOf { ShadcnTypography.default().base }

@Composable
public fun ShadcnTheme(
    colors: ShadcnColors = if (isSystemInDarkTheme()) ShadcnColors.dark() else ShadcnColors.light(),
    typography: ShadcnTypography = ShadcnTypography.default(),
    shapes: ShadcnShapes = ShadcnShapes.Default,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalShadcnColors provides colors,
        LocalShadcnTypography provides typography,
        LocalShadcnShapes provides shapes,
        LocalContentColor provides colors.foreground,
        LocalTextStyle provides typography.base,
        LocalTextSelectionColors provides TextSelectionColors(colors.ring, colors.ring.copy(alpha = 0.35f)),
        content = content,
    )
}

public object ShadcnTheme {
    public val colors: ShadcnColors
        @Composable @ReadOnlyComposable get() = LocalShadcnColors.current
    public val typography: ShadcnTypography
        @Composable @ReadOnlyComposable get() = LocalShadcnTypography.current
    public val shapes: ShadcnShapes
        @Composable @ReadOnlyComposable get() = LocalShadcnShapes.current
}

@Composable
public fun ProvideTextStyle(value: TextStyle, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalTextStyle provides LocalTextStyle.current.merge(value), content = content)
}

@Composable
public fun ProvideContent(color: Color, style: TextStyle? = null, content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalContentColor provides color) {
        if (style == null) content() else ProvideTextStyle(style, content)
    }
}
