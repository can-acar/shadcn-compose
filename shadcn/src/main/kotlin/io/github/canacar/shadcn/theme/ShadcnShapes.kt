package io.github.canacar.shadcn.theme

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
public class ShadcnShapes(public val radius: Dp = 10.dp) {
    public fun copy(radius: Dp = this.radius): ShadcnShapes = ShadcnShapes(radius)

    public val sm: Shape get() = RoundedCornerShape((radius - 4.dp).coerceAtLeast(0.dp))
    public val md: Shape get() = RoundedCornerShape((radius - 2.dp).coerceAtLeast(0.dp))
    public val lg: Shape get() = RoundedCornerShape(radius)
    public val xl: Shape get() = RoundedCornerShape(radius + 4.dp)
    public val full: Shape get() = CircleShape


    override fun equals(other: Any?): Boolean =
        this === other || other is ShadcnShapes &&
            radius == other.radius

    override fun hashCode(): Int {
        var h = radius.hashCode()

        return h
    }

    public companion object {
        public val Default: ShadcnShapes = ShadcnShapes()
    }
}
