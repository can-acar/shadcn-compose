package io.github.canacar.shadcn.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.canacar.shadcn.theme.ShadcnTheme
import io.github.canacar.shadcn.theme.medium
import io.github.canacar.shadcn.theme.semibold

@Composable
public fun Card(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = ShadcnTheme.colors
    Surface(
        modifier,
        shape = ShadcnTheme.shapes.xl,
        color = c.card,
        contentColor = c.cardForeground,
        border = BorderStroke(1.dp, c.border),
        onClick = onClick,
        enabled = enabled,
    ) {
        Column(Modifier.padding(vertical = 24.dp), verticalArrangement = Arrangement.spacedBy(24.dp), content = content)
    }
}

@Composable
public fun CardHeader(modifier: Modifier = Modifier, action: (@Composable () -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    Row(modifier.fillMaxWidth().padding(horizontal = 24.dp), verticalAlignment = Alignment.Top) {
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp), content = content)
        action?.invoke()
    }
}

@Composable
public fun CardTitle(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier.semantics { heading() }, style = ShadcnTheme.typography.base.semibold)
}

@Composable
public fun CardDescription(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, color = ShadcnTheme.colors.mutedForeground, style = ShadcnTheme.typography.sm)
}

@Composable
public fun CardContent(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.fillMaxWidth().padding(horizontal = 24.dp), content = content)
}

@Composable
public fun CardFooter(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Row(modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically, content = content)
}

public enum class BadgeVariant { Default, Secondary, Destructive, Outline }

@Composable
public fun Badge(
    modifier: Modifier = Modifier,
    variant: BadgeVariant = BadgeVariant.Default,
    containerColor: Color? = null,
    contentColor: Color? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val c = ShadcnTheme.colors
    val (bg, fg) = when (variant) {
        BadgeVariant.Default -> c.primary to c.primaryForeground
        BadgeVariant.Secondary -> c.secondary to c.secondaryForeground
        BadgeVariant.Destructive -> c.destructive to c.destructiveForeground
        BadgeVariant.Outline -> Color.Transparent to c.foreground
    }
    val shape = ShadcnTheme.shapes.md
    Row(
        modifier
            .background(containerColor ?: bg, shape)
            .then(if (variant == BadgeVariant.Outline) Modifier.border(1.dp, c.border, shape) else Modifier)
            .padding(horizontal = 8.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ContentStyle(contentColor ?: fg, ShadcnTheme.typography.xs.medium) { content() }
    }
}

@Composable
public fun Badge(text: String, modifier: Modifier = Modifier, variant: BadgeVariant = BadgeVariant.Default) {
    Badge(modifier, variant) { Text(text, maxLines = 1) }
}

@Composable
public fun CountBadge(count: Int, modifier: Modifier = Modifier, max: Int = 99, variant: BadgeVariant = BadgeVariant.Destructive) {
    if (count <= 0) return
    val c = ShadcnTheme.colors
    val (bg, fg) = if (variant == BadgeVariant.Destructive) c.destructive to c.destructiveForeground else c.primary to c.primaryForeground
    Box(modifier.defaultMinSize(18.dp, 18.dp).background(bg, CircleShape).padding(horizontal = 5.dp), contentAlignment = Alignment.Center) {
        Text(if (count > max) "$max+" else "$count", color = fg, style = ShadcnTheme.typography.xs.medium.copy(fontSize = 11.sp, lineHeight = 14.sp))
    }
}

@Composable
public fun BadgedBox(count: Int, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(modifier) {
        content()
        CountBadge(count, Modifier.align(Alignment.TopEnd).offset(x = 8.dp, y = (-6).dp))
    }
}

@Composable
public fun Avatar(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    painter: Painter? = null,
    fallback: String? = null,
    contentDescription: String? = null,
) {
    val c = ShadcnTheme.colors
    Box(modifier.size(size).clip(CircleShape).background(c.muted), contentAlignment = Alignment.Center) {
        if (painter != null) {
            Image(painter, contentDescription, Modifier.size(size), contentScale = ContentScale.Crop)
        } else if (fallback != null) {
            Text(initials(fallback), color = c.mutedForeground, style = ShadcnTheme.typography.sm.medium.copy(fontSize = (size.value * 0.4f).sp))
        }
    }
}

internal fun initials(name: String): String =
    name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.let { parts ->
        when (parts.size) {
            0 -> ""
            1 -> parts[0].take(2)
            else -> "${parts.first().first()}${parts.last().first()}"
        }
    }.uppercase()

public enum class AlertVariant { Default, Destructive }

@Composable
public fun Alert(
    modifier: Modifier = Modifier,
    variant: AlertVariant = AlertVariant.Default,
    icon: ImageVector? = null,
    title: String? = null,
    description: (@Composable () -> Unit)? = null,
    action: (@Composable () -> Unit)? = null,
) {
    val c = ShadcnTheme.colors
    val tint = if (variant == AlertVariant.Destructive) c.destructive else c.cardForeground
    Surface(modifier.fillMaxWidth(), shape = ShadcnTheme.shapes.lg, color = c.card, contentColor = tint, border = BorderStroke(1.dp, c.border)) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            icon?.let { Icon(it, null, Modifier.padding(top = 2.dp).size(16.dp)) }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                title?.let { Text(it, style = ShadcnTheme.typography.sm.medium) }
                description?.let {
                    ContentStyle(if (variant == AlertVariant.Destructive) c.destructive.copy(alpha = 0.9f) else c.mutedForeground, ShadcnTheme.typography.sm) { it() }
                }
                action?.let { Box(Modifier.padding(top = 8.dp)) { it() } }
            }
        }
    }
}

@Composable
public fun Progress(value: Float?, modifier: Modifier = Modifier, height: Dp = 8.dp) {
    val c = ShadcnTheme.colors
    val shape = CircleShape
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(shape)
            .background(c.primary.copy(alpha = 0.2f))
            .semantics { progressBarRangeInfo = if (value == null) ProgressBarRangeInfo.Indeterminate else ProgressBarRangeInfo(value.coerceIn(0f, 1f), 0f..1f) },
    ) {
        if (value != null) {
            val animated by animateFloatAsState(value.coerceIn(0f, 1f), tween(300), label = "progress")
            Box(Modifier.fillMaxWidth(animated).fillMaxHeight().background(c.primary, shape))
        } else {
            val t = rememberInfiniteTransition(label = "indeterminate")
            val x by t.animateFloat(-0.4f, 1f, infiniteRepeatable(tween(1200), RepeatMode.Restart), label = "x")
            androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxWidth().fillMaxHeight()) {
                Box(Modifier.offset(x = maxWidth * x).fillMaxWidth(0.4f).fillMaxHeight().background(c.primary, shape))
            }
        }
    }
}

@Composable
public fun Skeleton(modifier: Modifier = Modifier, shape: androidx.compose.ui.graphics.Shape = ShadcnTheme.shapes.md) {
    val t = rememberInfiniteTransition(label = "skeleton")
    val a by t.animateFloat(1f, 0.5f, infiniteRepeatable(tween(1000), RepeatMode.Reverse), label = "alpha")
    Box(modifier.alpha(a).background(ShadcnTheme.colors.accent, shape))
}

@Composable
public fun Empty(
    title: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    description: String? = null,
    content: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val c = ShadcnTheme.colors
    Column(
        modifier.fillMaxWidth().padding(vertical = 40.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        icon?.let {
            Box(Modifier.padding(bottom = 8.dp).size(40.dp).background(c.muted, ShadcnTheme.shapes.lg), contentAlignment = Alignment.Center) {
                Icon(it, null, Modifier.size(20.dp), tint = c.foreground)
            }
        }
        Text(title, style = ShadcnTheme.typography.lg.medium, textAlign = TextAlign.Center)
        description?.let { Text(it, color = c.mutedForeground, style = ShadcnTheme.typography.sm, textAlign = TextAlign.Center) }
        content?.let { Column(Modifier.padding(top = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp), content = it) }
    }
}

public enum class ItemVariant { Default, Outline, Muted }

@Composable
public fun Item(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    variant: ItemVariant = ItemVariant.Default,
    onClick: (() -> Unit)? = null,
    enabled: Boolean = true,
    media: (@Composable () -> Unit)? = null,
    actions: (@Composable RowScope.() -> Unit)? = null,
) {
    val c = ShadcnTheme.colors
    val shape = ShadcnTheme.shapes.md
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(if (variant == ItemVariant.Muted) c.muted.copy(alpha = 0.5f) else Color.Transparent, shape)
            .then(if (variant == ItemVariant.Outline) Modifier.border(1.dp, c.border, shape) else Modifier)
            .then(if (onClick != null) Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick) else Modifier)
            .alpha(if (enabled) 1f else 0.5f)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        media?.invoke()
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = ShadcnTheme.typography.sm.medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            description?.let { Text(it, color = c.mutedForeground, style = ShadcnTheme.typography.sm, maxLines = 2, overflow = TextOverflow.Ellipsis) }
        }
        actions?.let { Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically, content = it) }
    }
}

@Composable
public fun AspectRatio(ratio: Float, modifier: Modifier = Modifier, content: @Composable BoxScope.() -> Unit) {
    Box(modifier.fillMaxWidth().aspectRatio(ratio), content = content)
}

public class TableColumn<T>(
    public val header: String,
    public val weight: Float = 1f,
    public val alignEnd: Boolean = false,
    public val cell: @Composable (T) -> Unit,
)

@Composable
public fun <T> Table(
    rows: List<T>,
    columns: List<TableColumn<T>>,
    modifier: Modifier = Modifier,
    caption: String? = null,
    onRowClick: ((T) -> Unit)? = null,
) {
    val c = ShadcnTheme.colors
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().heightIn(min = 40.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            columns.forEach { col ->
                Text(col.header, Modifier.weight(col.weight), style = ShadcnTheme.typography.sm.medium, textAlign = if (col.alignEnd) TextAlign.End else TextAlign.Start, maxLines = 1)
            }
        }
        Separator()
        rows.forEach { row ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 44.dp)
                    .then(if (onRowClick != null) Modifier.clickable(role = Role.Button) { onRowClick(row) } else Modifier)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                columns.forEach { col ->
                    Box(Modifier.weight(col.weight), contentAlignment = if (col.alignEnd) Alignment.CenterEnd else Alignment.CenterStart) {
                        ContentStyle(c.foreground, ShadcnTheme.typography.sm) { col.cell(row) }
                    }
                }
            }
            Separator()
        }
        caption?.let { Text(it, Modifier.fillMaxWidth().padding(top = 16.dp), color = c.mutedForeground, style = ShadcnTheme.typography.sm, textAlign = TextAlign.Center) }
    }
}
