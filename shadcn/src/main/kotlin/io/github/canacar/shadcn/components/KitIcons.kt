package io.github.canacar.shadcn.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import com.composables.icons.lucide.R as L

internal object KitIcons {
    val Check: ImageVector @Composable get() = ImageVector.vectorResource(L.drawable.lucide_ic_check)
    val ChevronDown: ImageVector @Composable get() = ImageVector.vectorResource(L.drawable.lucide_ic_chevron_down)
    val ChevronUp: ImageVector @Composable get() = ImageVector.vectorResource(L.drawable.lucide_ic_chevron_up)
    val ChevronLeft: ImageVector @Composable get() = ImageVector.vectorResource(L.drawable.lucide_ic_chevron_left)
    val ChevronRight: ImageVector @Composable get() = ImageVector.vectorResource(L.drawable.lucide_ic_chevron_right)
    val X: ImageVector @Composable get() = ImageVector.vectorResource(L.drawable.lucide_ic_x)
    val Minus: ImageVector @Composable get() = ImageVector.vectorResource(L.drawable.lucide_ic_minus)
    val Search: ImageVector @Composable get() = ImageVector.vectorResource(L.drawable.lucide_ic_search)
    val Calendar: ImageVector @Composable get() = ImageVector.vectorResource(L.drawable.lucide_ic_calendar)
    val LoaderCircle: ImageVector @Composable get() = ImageVector.vectorResource(L.drawable.lucide_ic_loader_circle)
    val CircleCheck: ImageVector @Composable get() = ImageVector.vectorResource(L.drawable.lucide_ic_circle_check)
    val CircleAlert: ImageVector @Composable get() = ImageVector.vectorResource(L.drawable.lucide_ic_circle_alert)
    val Info: ImageVector @Composable get() = ImageVector.vectorResource(L.drawable.lucide_ic_info)
    val TriangleAlert: ImageVector @Composable get() = ImageVector.vectorResource(L.drawable.lucide_ic_triangle_alert)
    val Ellipsis: ImageVector @Composable get() = ImageVector.vectorResource(L.drawable.lucide_ic_ellipsis)
    val Dot: ImageVector @Composable get() = ImageVector.vectorResource(L.drawable.lucide_ic_dot)
}
