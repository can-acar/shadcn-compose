package io.github.canacar.shadcn.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation as DragOrientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.ui.layout.layout
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlin.math.roundToInt
import io.github.canacar.shadcn.theme.ShadcnTheme
import io.github.canacar.shadcn.theme.semibold

@Composable
public fun Dialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    description: String? = null,
    showCloseButton: Boolean = true,
    closeLabel: String = "Close",
    dismissOnClickOutside: Boolean = true,
    footer: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    val c = ShadcnTheme.colors
    Dialog(onDismissRequest, DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false, decorFitsSystemWindows = false)) {
        if (dismissOnClickOutside) Box(Modifier.fillMaxSize().clickable(remember { MutableInteractionSource() }, null, onClick = onDismissRequest))
        Box(
            Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
                .padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                modifier.widthIn(max = 512.dp).fillMaxWidth().consumeTaps().semantics { title?.let { paneTitle = it } },
                shape = ShadcnTheme.shapes.lg,
                color = c.background,
                contentColor = c.foreground,
                border = BorderStroke(1.dp, c.border),
                shadowElevation = 8.dp,
            ) {
                Box {
                    Column(Modifier.verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        if (title != null || description != null) {
                            Column(Modifier.padding(end = if (showCloseButton) 24.dp else 0.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                title?.let { Text(it, Modifier.semantics { heading() }, style = ShadcnTheme.typography.lg.semibold) }
                                description?.let { Text(it, color = c.mutedForeground, style = ShadcnTheme.typography.sm) }
                            }
                        }
                        content()
                        footer?.let { DialogFooter(content = it) }
                    }
                    if (showCloseButton) {
                        IconButton(onDismissRequest, KitIcons.X, closeLabel, Modifier.align(Alignment.TopEnd).padding(8.dp), size = ButtonSize.IconSm)
                    }
                }
            }
        }
    }
}

@Composable
internal fun DialogFooter(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End), verticalAlignment = Alignment.CenterVertically, content = content)
}

@Composable
public fun AlertDialog(
    onDismissRequest: () -> Unit,
    title: String,
    confirmText: String,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier,
    description: String? = null,
    cancelText: String = "Cancel",
    destructive: Boolean = false,
    confirmEnabled: Boolean = true,
    loading: Boolean = false,
) {
    Dialog(
        onDismissRequest,
        modifier,
        title = title,
        description = description,
        showCloseButton = false,
        dismissOnClickOutside = false,
        footer = {
            Button(cancelText, onDismissRequest, variant = ButtonVariant.Outline, enabled = !loading)
            Button(confirmText, onConfirm, variant = if (destructive) ButtonVariant.Destructive else ButtonVariant.Default, enabled = confirmEnabled, loading = loading)
        },
    )
}

public enum class SheetSide { Top, Bottom, Start, End }

@Composable
public fun Sheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    side: SheetSide = SheetSide.End,
    title: String? = null,
    description: String? = null,
    closeLabel: String = "Close",
    footer: (@Composable RowScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = ShadcnTheme.colors
    val visible = remember { MutableTransitionState(false) }.apply { targetState = true }
    Dialog(onDismissRequest, DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Box(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize().clickable(remember { MutableInteractionSource() }, null, onClick = onDismissRequest))
            val align = when (side) {
                SheetSide.Top -> Alignment.TopCenter
                SheetSide.Bottom -> Alignment.BottomCenter
                SheetSide.Start -> Alignment.CenterStart
                SheetSide.End -> Alignment.CenterEnd
            }
            val horizontal = side == SheetSide.Start || side == SheetSide.End
            AnimatedVisibility(
                visible,
                Modifier.align(align),
                enter = fadeIn() + when (side) {
                    SheetSide.Top -> slideInVertically { -it }
                    SheetSide.Bottom -> slideInVertically { it }
                    SheetSide.Start -> slideInHorizontally { -it }
                    SheetSide.End -> slideInHorizontally { it }
                },
                exit = fadeOut() + if (horizontal) slideOutHorizontally() else slideOutVertically(),
            ) {
                Surface(
                    modifier
                        .then(if (horizontal) Modifier.fillMaxHeight().sideSheetWidth() else Modifier.fillMaxWidth())
                        .consumeTaps()
                        .semantics { title?.let { paneTitle = it } },
                    color = c.background,
                    contentColor = c.foreground,
                    border = BorderStroke(1.dp, c.border),
                    shadowElevation = 8.dp,
                ) {
                    Box(Modifier.windowInsetsPadding(WindowInsets.safeDrawing).imePadding()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            if (title != null || description != null) {
                                Column(Modifier.padding(end = 32.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    title?.let { Text(it, Modifier.semantics { heading() }, style = ShadcnTheme.typography.base.semibold) }
                                    description?.let { Text(it, color = c.mutedForeground, style = ShadcnTheme.typography.sm) }
                                }
                            }
                            Column(
                                Modifier.weight(1f, fill = horizontal).verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                content = content,
                            )
                            footer?.let { Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), content = it) }
                        }
                        IconButton(onDismissRequest, KitIcons.X, closeLabel, Modifier.align(Alignment.TopEnd).padding(8.dp), size = ButtonSize.IconSm)
                    }
                }
            }
        }
    }
}

@Composable
public fun Drawer(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    description: String? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = ShadcnTheme.colors
    val density = LocalDensity.current
    var drag by remember { mutableFloatStateOf(0f) }
    val shown = remember { MutableTransitionState(false) }.apply { targetState = true }
    val settle by animateFloatAsState(drag, label = "drawer")
    val threshold = with(density) { 120.dp.toPx() }
    Dialog(onDismissRequest, DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        Box(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize().clickable(remember { MutableInteractionSource() }, null, onClick = onDismissRequest))
            AnimatedVisibility(shown, Modifier.align(Alignment.BottomCenter), enter = slideInVertically { it }, exit = slideOutVertically { it }) {
                Surface(
                    modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .heightIn(max = 720.dp)
                        .offset { IntOffset(0, settle.roundToInt()) }
                        .draggable(
                            rememberDraggableState { delta -> drag = (drag + delta).coerceAtLeast(0f) },
                            DragOrientation.Vertical,
                            onDragStopped = { velocity ->
                                val dismiss = drag > threshold || velocity > with(density) { 1000.dp.toPx() }
                                drag = 0f
                                if (dismiss) onDismissRequest()
                            },
                        )
                        .consumeTaps()
                        .semantics { title?.let { paneTitle = it } },
                    shape = RoundedCornerShape(topStart = ShadcnTheme.shapes.radius, topEnd = ShadcnTheme.shapes.radius),
                    color = c.background,
                    contentColor = c.foreground,
                    border = BorderStroke(1.dp, c.border),
                ) {
                    Column(
                        Modifier.windowInsetsPadding(WindowInsets.navigationBars).imePadding().padding(bottom = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(Modifier.padding(top = 16.dp).size(100.dp, 8.dp).background(c.muted, CircleShape))
                        if (title != null || description != null) {
                            Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                title?.let { Text(it, Modifier.semantics { heading() }, style = ShadcnTheme.typography.base.semibold) }
                                description?.let { Text(it, color = c.mutedForeground, style = ShadcnTheme.typography.sm) }
                            }
                        }
                        Column(Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
                        footer?.let { Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = it) }
                    }
                }
            }
        }
    }
}

private fun Modifier.sideSheetWidth(): Modifier = layout { measurable, constraints ->
    val width = minOf((constraints.maxWidth * 0.75f).toInt(), 384.dp.roundToPx())
    val placeable = measurable.measure(constraints.copy(minWidth = width, maxWidth = width))
    layout(placeable.width, placeable.height) { placeable.place(0, 0) }
}
