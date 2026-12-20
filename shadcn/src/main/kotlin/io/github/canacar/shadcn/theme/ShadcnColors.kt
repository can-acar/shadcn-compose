package io.github.canacar.shadcn.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
public class ShadcnColors(
    public val isDark: Boolean,
    public val background: Color,
    public val foreground: Color,
    public val card: Color,
    public val cardForeground: Color,
    public val popover: Color,
    public val popoverForeground: Color,
    public val primary: Color,
    public val primaryForeground: Color,
    public val secondary: Color,
    public val secondaryForeground: Color,
    public val muted: Color,
    public val mutedForeground: Color,
    public val accent: Color,
    public val accentForeground: Color,
    public val destructive: Color,
    public val destructiveForeground: Color,
    public val border: Color,
    public val input: Color,
    public val ring: Color,
) {
    public fun copy(
        isDark: Boolean = this.isDark,
        background: Color = this.background,
        foreground: Color = this.foreground,
        card: Color = this.card,
        cardForeground: Color = this.cardForeground,
        popover: Color = this.popover,
        popoverForeground: Color = this.popoverForeground,
        primary: Color = this.primary,
        primaryForeground: Color = this.primaryForeground,
        secondary: Color = this.secondary,
        secondaryForeground: Color = this.secondaryForeground,
        muted: Color = this.muted,
        mutedForeground: Color = this.mutedForeground,
        accent: Color = this.accent,
        accentForeground: Color = this.accentForeground,
        destructive: Color = this.destructive,
        destructiveForeground: Color = this.destructiveForeground,
        border: Color = this.border,
        input: Color = this.input,
        ring: Color = this.ring,
    ): ShadcnColors = ShadcnColors(isDark, background, foreground, card, cardForeground, popover, popoverForeground, primary, primaryForeground, secondary, secondaryForeground, muted, mutedForeground, accent, accentForeground, destructive, destructiveForeground, border, input, ring)


    override fun equals(other: Any?): Boolean =
        this === other || other is ShadcnColors &&
            isDark == other.isDark &&
            background == other.background &&
            foreground == other.foreground &&
            card == other.card &&
            cardForeground == other.cardForeground &&
            popover == other.popover &&
            popoverForeground == other.popoverForeground &&
            primary == other.primary &&
            primaryForeground == other.primaryForeground &&
            secondary == other.secondary &&
            secondaryForeground == other.secondaryForeground &&
            muted == other.muted &&
            mutedForeground == other.mutedForeground &&
            accent == other.accent &&
            accentForeground == other.accentForeground &&
            destructive == other.destructive &&
            destructiveForeground == other.destructiveForeground &&
            border == other.border &&
            input == other.input &&
            ring == other.ring

    override fun hashCode(): Int {
        var h = isDark.hashCode()
        h = 31 * h + background.hashCode()
        h = 31 * h + foreground.hashCode()
        h = 31 * h + card.hashCode()
        h = 31 * h + cardForeground.hashCode()
        h = 31 * h + popover.hashCode()
        h = 31 * h + popoverForeground.hashCode()
        h = 31 * h + primary.hashCode()
        h = 31 * h + primaryForeground.hashCode()
        h = 31 * h + secondary.hashCode()
        h = 31 * h + secondaryForeground.hashCode()
        h = 31 * h + muted.hashCode()
        h = 31 * h + mutedForeground.hashCode()
        h = 31 * h + accent.hashCode()
        h = 31 * h + accentForeground.hashCode()
        h = 31 * h + destructive.hashCode()
        h = 31 * h + destructiveForeground.hashCode()
        h = 31 * h + border.hashCode()
        h = 31 * h + input.hashCode()
        h = 31 * h + ring.hashCode()
        return h
    }

    public companion object {
        private val Light = ShadcnColors(
            isDark = false,
            background = Color(0xFFFFFFFF),
            foreground = Color(0xFF0A0A0A),
            card = Color(0xFFFFFFFF),
            cardForeground = Color(0xFF0A0A0A),
            popover = Color(0xFFFFFFFF),
            popoverForeground = Color(0xFF0A0A0A),
            primary = Color(0xFF171717),
            primaryForeground = Color(0xFFFAFAFA),
            secondary = Color(0xFFF5F5F5),
            secondaryForeground = Color(0xFF171717),
            muted = Color(0xFFF5F5F5),
            mutedForeground = Color(0xFF737373),
            accent = Color(0xFFF5F5F5),
            accentForeground = Color(0xFF171717),
            destructive = Color(0xFFE7000B),
            destructiveForeground = Color(0xFFFFFFFF),
            border = Color(0xFFE5E5E5),
            input = Color(0xFFE5E5E5),
            ring = Color(0xFFA1A1A1),
        )

        private val Dark = ShadcnColors(
            isDark = true,
            background = Color(0xFF0A0A0A),
            foreground = Color(0xFFFAFAFA),
            card = Color(0xFF171717),
            cardForeground = Color(0xFFFAFAFA),
            popover = Color(0xFF262626),
            popoverForeground = Color(0xFFFAFAFA),
            primary = Color(0xFFE5E5E5),
            primaryForeground = Color(0xFF171717),
            secondary = Color(0xFF262626),
            secondaryForeground = Color(0xFFFAFAFA),
            muted = Color(0xFF262626),
            mutedForeground = Color(0xFFA1A1A1),
            accent = Color(0xFF404040),
            accentForeground = Color(0xFFFAFAFA),
            destructive = Color(0xFFFF6467),
            destructiveForeground = Color(0xFFFFFFFF),
            border = Color.White.copy(alpha = 0.10f),
            input = Color.White.copy(alpha = 0.15f),
            ring = Color(0xFF737373),
        )

        public fun light(): ShadcnColors = Light

        public fun dark(): ShadcnColors = Dark
    }
}
