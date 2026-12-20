package io.github.canacar.shadcn.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import kotlinx.coroutines.delay
import io.github.canacar.shadcn.theme.ShadcnTheme
import io.github.canacar.shadcn.theme.medium

public enum class PopoverAlign { Start, Center, End }

internal class AnchoredPosition(private val align: PopoverAlign, private val gap: Int, private val margin: Int, private val touch: IntOffset? = null) : PopupPositionProvider {
    override fun calculatePosition(anchorBounds: IntRect, windowSize: IntSize, layoutDirection: LayoutDirection, popupContentSize: IntSize): IntOffset {
        val anchor = if (touch != null) IntRect(anchorBounds.left + touch.x, anchorBounds.top + touch.y, anchorBounds.left + touch.x, anchorBounds.top + touch.y) else anchorBounds
        val rtl = layoutDirection == LayoutDirection.Rtl
        val x = when (align) {
            PopoverAlign.Center -> anchor.left + (anchor.width - popupContentSize.width) / 2
            PopoverAlign.Start -> if (rtl) anchor.right - popupContentSize.width else anchor.left
            PopoverAlign.End -> if (rtl) anchor.left else anchor.right - popupContentSize.width
        }
        val below = anchor.bottom + gap
        val above = anchor.top - gap - popupContentSize.height
        val y = if (below + popupContentSize.height <= windowSize.height - margin || above < margin) below else above
        val maxX = (windowSize.width - margin - popupContentSize.width).coerceAtLeast(margin)
        return IntOffset(x.coerceIn(margin, maxX), y.coerceAtLeast(margin))
    }
}

@Composable
internal fun AnchoredPopup(
    onDismissRequest: () -> Unit,
    align: PopoverAlign,
    focusable: Boolean = true,
    touch: IntOffset? = null,
    content: @Composable () -> Unit,
) {
    val density = LocalDensity.current
    val provider = remember(align, touch, density) { AnchoredPosition(align, with(density) { 4.dp.roundToPx() }, with(density) { 8.dp.roundToPx() }, touch) }
    Popup(provider, onDismissRequest, PopupProperties(focusable = focusable), content)
}

@Composable
internal fun PopupPanel(modifier: Modifier = Modifier, padding: Dp = 4.dp, maxHeight: Dp = 320.dp, scroll: Boolean = true, content: @Composable ColumnScope.() -> Unit) {
    val c = ShadcnTheme.colors
    Surface(
        modifier.padding(bottom = 4.dp),
        shape = ShadcnTheme.shapes.md,
        color = c.popover,
        contentColor = c.popoverForeground,
        border = BorderStroke(1.dp, c.border),
        shadowElevation = 6.dp,
    ) {
        Column(
            Modifier.heightIn(max = maxHeight).then(if (scroll) Modifier.verticalScroll(rememberScrollState()) else Modifier).padding(padding),
            content = content,
        )
    }
}

@Composable
public fun Popover(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    align: PopoverAlign = PopoverAlign.Center,
    width: Dp = 288.dp,
    trigger: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier) {
        trigger()
        if (expanded) {
            AnchoredPopup(onDismissRequest, align) {
                PopupPanel(Modifier.width(width), padding = 16.dp, maxHeight = 480.dp, content = content)
            }
        }
    }
}

public class DropdownMenuScope internal constructor(public val dismiss: () -> Unit, columnScope: ColumnScope) : ColumnScope by columnScope

@Composable
public fun DropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    align: PopoverAlign = PopoverAlign.Start,
    minWidth: Dp = 192.dp,
    trigger: @Composable () -> Unit,
    content: @Composable DropdownMenuScope.() -> Unit,
) {
    Box(modifier) {
        trigger()
        if (expanded) {
            AnchoredPopup(onDismissRequest, align) {
                PopupPanel(Modifier.widthIn(min = minWidth, max = 320.dp)) { DropdownMenuScope(onDismissRequest, this).content() }
            }
        }
    }
}

@Composable
public fun ContextMenu(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    minWidth: Dp = 192.dp,
    actionLabel: String = "Open menu",
    menu: @Composable DropdownMenuScope.() -> Unit,
    content: @Composable () -> Unit,
) {
    var at by remember { mutableStateOf<IntOffset?>(null) }
    var size by remember { mutableStateOf(IntSize.Zero) }
    Box(
        modifier
            .onSizeChanged { size = it }
            .then(
                if (enabled) Modifier
                    .longPressOverChildren { at = IntOffset(it.x.toInt(), it.y.toInt()) }
                    .semantics { onLongClick(actionLabel) { at = IntOffset(size.width / 2, size.height / 2); true } }
                else Modifier,
            ),
    ) {
        content()
        at?.let { point ->
            val close = { at = null }
            AnchoredPopup(close, PopoverAlign.Start, touch = point) {
                PopupPanel(Modifier.widthIn(min = minWidth, max = 320.dp)) { DropdownMenuScope(close, this).menu() }
            }
        }
    }
}

@Composable
private fun MenuRow(
    onClick: () -> Unit,
    enabled: Boolean,
    destructive: Boolean,
    selectable: Pair<Boolean, Role>?,
    leading: (@Composable () -> Unit)?,
    trailing: (@Composable () -> Unit)?,
    text: String,
) {
    val c = ShadcnTheme.colors
    val color = if (destructive) c.destructive else c.popoverForeground
    val click = if (selectable != null) Modifier.selectable(selectable.first, enabled = enabled, role = selectable.second, onClick = onClick) else Modifier.clickable(enabled = enabled, role = Role.Button, onClick = onClick)
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 40.dp)
            .clip(ShadcnTheme.shapes.sm)
            .then(click)
            .alpha(if (enabled) 1f else 0.5f)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ContentStyle(color, ShadcnTheme.typography.sm) {
            leading?.invoke()
            Text(text, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            trailing?.invoke()
        }
    }
}

@Composable
public fun DropdownMenuScope.DropdownMenuItem(
    text: String,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    shortcut: String? = null,
    enabled: Boolean = true,
    destructive: Boolean = false,
    closeOnClick: Boolean = true,
) {
    MenuRow(
        onClick = { onClick(); if (closeOnClick) dismiss() },
        enabled = enabled,
        destructive = destructive,
        selectable = null,
        leading = icon?.let { { Icon(it, null, Modifier.size(16.dp), tint = if (destructive) ShadcnTheme.colors.destructive else ShadcnTheme.colors.mutedForeground) } },
        trailing = shortcut?.let { { Text(it, color = ShadcnTheme.colors.mutedForeground, style = ShadcnTheme.typography.xs) } },
        text = text,
    )
}

@Composable
public fun DropdownMenuScope.DropdownMenuCheckboxItem(text: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit, enabled: Boolean = true) {
    MenuRow(
        onClick = { onCheckedChange(!checked) },
        enabled = enabled,
        destructive = false,
        selectable = checked to Role.Checkbox,
        leading = { Box(Modifier.size(16.dp), contentAlignment = Alignment.Center) { if (checked) Icon(KitIcons.Check, null, Modifier.size(16.dp)) } },
        trailing = null,
        text = text,
    )
}

@Composable
public fun DropdownMenuScope.DropdownMenuRadioItem(text: String, selected: Boolean, onClick: () -> Unit, enabled: Boolean = true) {
    MenuRow(
        onClick = onClick,
        enabled = enabled,
        destructive = false,
        selectable = selected to Role.RadioButton,
        leading = { Box(Modifier.size(16.dp), contentAlignment = Alignment.Center) { if (selected) Box(Modifier.size(8.dp).background(ShadcnTheme.colors.popoverForeground, androidx.compose.foundation.shape.CircleShape)) } },
        trailing = null,
        text = text,
    )
}

@Composable
public fun DropdownMenuScope.DropdownMenuLabel(text: String) {
    Text(text, Modifier.padding(horizontal = 8.dp, vertical = 6.dp), style = ShadcnTheme.typography.sm.medium)
}

@Composable
public fun DropdownMenuScope.DropdownMenuSeparator() {
    Separator(Modifier.padding(vertical = 4.dp), color = ShadcnTheme.colors.border)
}

@Composable
public fun DropdownMenuScope.DropdownMenuSub(text: String, icon: ImageVector? = null, content: @Composable DropdownMenuScope.() -> Unit) {
    var open by remember { mutableStateOf(false) }
    MenuRow(
        onClick = { open = !open },
        enabled = true,
        destructive = false,
        selectable = null,
        leading = icon?.let { { Icon(it, null, Modifier.size(16.dp), tint = ShadcnTheme.colors.mutedForeground) } },
        trailing = { Icon(KitIcons.ChevronRight, null, Modifier.size(16.dp).rotate(if (open) 90f else 0f)) },
        text = text,
    )
    if (open) Column(Modifier.padding(start = 12.dp)) { DropdownMenuScope(this@DropdownMenuSub.dismiss, this).content() }
}

@Composable
public fun Tooltip(
    text: String,
    modifier: Modifier = Modifier,
    durationMillis: Long = 1500,
    content: @Composable () -> Unit,
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(visible) {
        if (visible) {
            delay(durationMillis)
            visible = false
        }
    }
    Box(modifier.longPressOverChildren { visible = true }.semantics { onLongClick(text) { visible = true; true } }) {
        content()
        if (visible) {
            AnchoredPopup({ visible = false }, PopoverAlign.Center, focusable = false) {
                val c = ShadcnTheme.colors
                Box(Modifier.padding(bottom = 4.dp).background(c.primary, ShadcnTheme.shapes.md).padding(horizontal = 12.dp, vertical = 6.dp)) {
                    Text(text, color = c.primaryForeground, style = ShadcnTheme.typography.xs)
                }
            }
        }
    }
}
