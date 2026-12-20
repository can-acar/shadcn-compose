package io.github.canacar.shadcn.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import io.github.canacar.shadcn.theme.ShadcnTheme
import io.github.canacar.shadcn.theme.medium

public enum class ToastType { Default, Success, Error, Info, Warning, Loading }

public class ToastAction(public val label: String, public val onClick: () -> Unit)

public class Toast internal constructor(
    public val id: Long,
    public val title: String,
    public val description: String?,
    public val type: ToastType,
    public val durationMillis: Long,
    public val action: ToastAction?,
)

@Stable
public class ToastState internal constructor(private val maxVisible: Int) {
    private var nextId = 0L
    internal val toasts = mutableStateListOf<Toast>()

    public val visible: List<Toast> get() = toasts

    public fun show(
        title: String,
        description: String? = null,
        type: ToastType = ToastType.Default,
        durationMillis: Long = 4000,
        action: ToastAction? = null,
    ): Long {
        val toast = Toast(++nextId, title, description, type, durationMillis, action)
        toasts += toast
        while (toasts.size > maxVisible) toasts.removeAt(0)
        return toast.id
    }

    public fun success(title: String, description: String? = null): Long = show(title, description, ToastType.Success)
    public fun error(title: String, description: String? = null): Long = show(title, description, ToastType.Error)
    public fun info(title: String, description: String? = null): Long = show(title, description, ToastType.Info)
    public fun warning(title: String, description: String? = null): Long = show(title, description, ToastType.Warning)

    public fun update(id: Long, title: String, description: String? = null, type: ToastType = ToastType.Default, durationMillis: Long = 4000) {
        val i = toasts.indexOfFirst { it.id == id }
        if (i >= 0) toasts[i] = Toast(id, title, description, type, durationMillis, toasts[i].action)
    }

    public fun dismiss(id: Long) {
        toasts.removeAll { it.id == id }
    }

    public fun dismissAll() {
        toasts.clear()
    }
}

@Composable
public fun rememberToastState(maxVisible: Int = 3): ToastState = remember { ToastState(maxVisible) }

public enum class ToasterPosition { Top, Bottom }

@Composable
public fun Toaster(
    state: ToastState,
    modifier: Modifier = Modifier,
    position: ToasterPosition = ToasterPosition.Bottom,
    closeLabel: String = "Close",
    loadingLabel: String = "Loading",
) {
    Box(modifier.fillMaxWidth().windowInsetsPadding(WindowInsets.safeDrawing).padding(16.dp), contentAlignment = if (position == ToasterPosition.Top) Alignment.TopCenter else Alignment.BottomCenter) {
        Column(Modifier.widthIn(max = 420.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            state.visible.forEach { toast ->
                androidx.compose.runtime.key(toast.id) {
                    if (toast.type != ToastType.Loading) {
                        LaunchedEffect(toast.id, toast.type, toast.durationMillis) {
                            delay(toast.durationMillis)
                            state.dismiss(toast.id)
                        }
                    }
                    val enter = remember { androidx.compose.animation.core.MutableTransitionState(false) }.apply { targetState = true }
                    AnimatedVisibility(
                        enter,
                        enter = fadeIn() + slideInVertically { if (position == ToasterPosition.Top) -it else it },
                        exit = fadeOut() + slideOutVertically(),
                    ) {
                        ToastCard(toast, closeLabel, loadingLabel) { state.dismiss(toast.id) }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToastCard(toast: Toast, closeLabel: String, loadingLabel: String, onDismiss: () -> Unit) {
    val c = ShadcnTheme.colors
    val (icon, tint) = when (toast.type) {
        ToastType.Success -> KitIcons.CircleCheck to c.foreground
        ToastType.Error -> KitIcons.CircleAlert to c.destructive
        ToastType.Info -> KitIcons.Info to c.foreground
        ToastType.Warning -> KitIcons.TriangleAlert to c.foreground
        ToastType.Default, ToastType.Loading -> null to c.foreground
    }
    Surface(
        Modifier.fillMaxWidth().semantics { liveRegion = if (toast.type == ToastType.Error) LiveRegionMode.Assertive else LiveRegionMode.Polite },
        shape = ShadcnTheme.shapes.lg,
        color = c.popover,
        contentColor = c.popoverForeground,
        border = BorderStroke(1.dp, c.border),
        shadowElevation = 6.dp,
    ) {
        Row(Modifier.padding(start = 16.dp, top = 12.dp, bottom = 12.dp, end = 4.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            if (toast.type == ToastType.Loading) Spinner(contentDescription = loadingLabel) else icon?.let { Icon(it, null, Modifier.size(16.dp), tint = tint) }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(toast.title, style = ShadcnTheme.typography.sm.medium)
                toast.description?.let { Text(it, color = c.mutedForeground, style = ShadcnTheme.typography.sm) }
            }
            toast.action?.let { a -> Button(a.label, { a.onClick(); onDismiss() }, size = ButtonSize.Sm) }
            IconButton(onDismiss, KitIcons.X, closeLabel, size = ButtonSize.IconSm)
        }
    }
}
