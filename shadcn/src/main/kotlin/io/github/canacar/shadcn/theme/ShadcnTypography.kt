package io.github.canacar.shadcn.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Immutable
public class ShadcnTypography(
    public val xs: TextStyle,
    public val sm: TextStyle,
    public val base: TextStyle,
    public val lg: TextStyle,
    public val xl: TextStyle,
    public val xl2: TextStyle,
    public val xl3: TextStyle,
) {
    public fun copy(
        xs: TextStyle = this.xs,
        sm: TextStyle = this.sm,
        base: TextStyle = this.base,
        lg: TextStyle = this.lg,
        xl: TextStyle = this.xl,
        xl2: TextStyle = this.xl2,
        xl3: TextStyle = this.xl3,
    ): ShadcnTypography = ShadcnTypography(xs, sm, base, lg, xl, xl2, xl3)


    override fun equals(other: Any?): Boolean =
        this === other || other is ShadcnTypography &&
            xs == other.xs &&
            sm == other.sm &&
            base == other.base &&
            lg == other.lg &&
            xl == other.xl &&
            xl2 == other.xl2 &&
            xl3 == other.xl3

    override fun hashCode(): Int {
        var h = xs.hashCode()
        h = 31 * h + sm.hashCode()
        h = 31 * h + base.hashCode()
        h = 31 * h + lg.hashCode()
        h = 31 * h + xl.hashCode()
        h = 31 * h + xl2.hashCode()
        h = 31 * h + xl3.hashCode()
        return h
    }

    public companion object {
        private val Default = build(FontFamily.Default)

        public fun default(fontFamily: FontFamily = FontFamily.Default): ShadcnTypography =
            if (fontFamily == FontFamily.Default) Default else build(fontFamily)

        private fun build(fontFamily: FontFamily): ShadcnTypography {
            val base = TextStyle(fontFamily = fontFamily, fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Normal)
            return ShadcnTypography(
                xs = base.copy(fontSize = 12.sp, lineHeight = 16.sp),
                sm = base.copy(fontSize = 14.sp, lineHeight = 20.sp),
                base = base,
                lg = base.copy(fontSize = 18.sp, lineHeight = 28.sp),
                xl = base.copy(fontSize = 20.sp, lineHeight = 28.sp),
                xl2 = base.copy(fontSize = 24.sp, lineHeight = 32.sp, letterSpacing = (-0.4).sp),
                xl3 = base.copy(fontSize = 30.sp, lineHeight = 36.sp, letterSpacing = (-0.6).sp),
            )
        }
    }
}

public val TextStyle.medium: TextStyle get() = copy(fontWeight = FontWeight.Medium)
public val TextStyle.semibold: TextStyle get() = copy(fontWeight = FontWeight.SemiBold)
public val TextStyle.bold: TextStyle get() = copy(fontWeight = FontWeight.Bold)
