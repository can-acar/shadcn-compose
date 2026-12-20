package io.github.canacar.shadcn.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.canacar.shadcn.theme.ShadcnTheme
import io.github.canacar.shadcn.theme.medium

public enum class ButtonVariant { Default, Secondary, Destructive, Outline, Ghost, Link }

public enum class ButtonSize(internal val height: Dp, internal val horizontal: Dp) {
    Sm(36.dp, 12.dp), Default(40.dp, 16.dp), Lg(48.dp, 24.dp), Icon(40.dp, 0.dp), IconSm(36.dp, 0.dp), IconLg(48.dp, 0.dp)
}

private val ButtonSize.isIcon get() = this == ButtonSize.Icon || this == ButtonSize.IconSm || this == ButtonSize.IconLg

internal data class Tone(val background: Color, val content: Color, val border: Color? = null)

@Composable
internal fun buttonTone(variant: ButtonVariant, pressed: Boolean): Tone {
    val c = ShadcnTheme.colors
    val hover = if (pressed) 0.9f else 1f
    return when (variant) {
        ButtonVariant.Default -> Tone(c.primary.copy(alpha = c.primary.alpha * hover), c.primaryForeground)
        ButtonVariant.Secondary -> Tone(c.secondary.copy(alpha = c.secondary.alpha * (if (pressed) 0.8f else 1f)), c.secondaryForeground)
        ButtonVariant.Destructive -> Tone(c.destructive.copy(alpha = hover), c.destructiveForeground)
        ButtonVariant.Outline -> Tone(if (pressed) c.accent else c.background, if (pressed) c.accentForeground else c.foreground, c.input)
        ButtonVariant.Ghost -> Tone(if (pressed) c.accent else Color.Transparent, if (pressed) c.accentForeground else c.foreground)
        ButtonVariant.Link -> Tone(Color.Transparent, c.primary)
    }
}

@Composable
public fun Button(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Default,
    size: ButtonSize = ButtonSize.Default,
    enabled: Boolean = true,
    loading: Boolean = false,
    shape: Shape = ShadcnTheme.shapes.md,
    contentPadding: PaddingValues? = null,
    loadingLabel: String = "Loading",
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val focused by source.collectIsFocusedAsState()
    val tone = buttonTone(variant, pressed)
    val active = enabled && !loading
    val sizing = if (size.isIcon) Modifier.size(size.height) else Modifier.heightIn(min = size.height).widthIn(min = size.height)
    Row(
        modifier
            .then(sizing)
            .ringStroke(focused, ShadcnTheme.colors.ring.copy(alpha = 0.5f), ShadcnTheme.shapes.radius)
            .alpha(if (enabled) 1f else 0.5f)
            .clip(shape)
            .background(tone.background, shape)
            .then(if (tone.border != null) Modifier.border(1.dp, tone.border, shape) else Modifier)
            .clickable(source, indication = null, enabled = active, role = Role.Button, onClick = onClick)
            .padding(contentPadding ?: PaddingValues(horizontal = size.horizontal)),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val style = ShadcnTheme.typography.sm.medium.let { if (variant == ButtonVariant.Link && pressed) it.copy(textDecoration = TextDecoration.Underline) else it }
        ContentStyle(tone.content, style) {
            if (loading) Spinner(size = 16.dp, color = tone.content, contentDescription = loadingLabel)
            content()
        }
    }
}

@Composable
public fun Button(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Default,
    size: ButtonSize = ButtonSize.Default,
    enabled: Boolean = true,
    loading: Boolean = false,
    leadingIcon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    loadingLabel: String = "Loading",
) {
    Button(onClick, modifier, variant, size, enabled, loading, loadingLabel = loadingLabel) {
        if (!loading) leadingIcon?.let { Icon(it, null, Modifier.size(16.dp)) }
        Text(text, maxLines = 1)
    }
}

@Composable
public fun IconButton(
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Ghost,
    size: ButtonSize = ButtonSize.Icon,
    enabled: Boolean = true,
) {
    Button(onClick, modifier, variant, size, enabled) { Icon(icon, contentDescription, Modifier.size(16.dp)) }
}

public interface ButtonGroupScope {
    public val itemShape: (index: Int, count: Int) -> Shape
}

@Composable
public fun ButtonGroup(modifier: Modifier = Modifier, orientation: Axis = Axis.Horizontal, content: @Composable ButtonGroupScope.() -> Unit) {
    val radius = ShadcnTheme.shapes.radius - 2.dp
    val scope = remember(radius, orientation) {
        object : ButtonGroupScope {
            override val itemShape: (Int, Int) -> Shape = { i, n ->
                val first = i == 0
                val last = i == n - 1
                if (orientation == Axis.Horizontal) RoundedCornerShape(if (first) radius else 0.dp, if (last) radius else 0.dp, if (last) radius else 0.dp, if (first) radius else 0.dp)
                else RoundedCornerShape(if (first) radius else 0.dp, if (first) radius else 0.dp, if (last) radius else 0.dp, if (last) radius else 0.dp)
            }
        }
    }
    if (orientation == Axis.Horizontal) Row(modifier, horizontalArrangement = Arrangement.spacedBy((-1).dp)) { scope.content() }
    else androidx.compose.foundation.layout.Column(modifier, verticalArrangement = Arrangement.spacedBy((-1).dp)) { scope.content() }
}

public enum class ToggleVariant { Default, Outline }

@Composable
public fun Toggle(
    pressed: Boolean,
    onPressedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    variant: ToggleVariant = ToggleVariant.Default,
    size: ButtonSize = ButtonSize.Default,
    enabled: Boolean = true,
    shape: Shape = ShadcnTheme.shapes.md,
    content: @Composable RowScope.() -> Unit,
) {
    val c = ShadcnTheme.colors
    Row(
        modifier
            .heightIn(min = size.height)
            .widthIn(min = size.height)
            .alpha(if (enabled) 1f else 0.5f)
            .clip(shape)
            .background(if (pressed) c.accent else Color.Transparent, shape)
            .then(if (variant == ToggleVariant.Outline) Modifier.border(1.dp, c.input, shape) else Modifier)
            .toggleable(pressed, enabled = enabled, role = Role.Button, onValueChange = onPressedChange)
            .padding(horizontal = if (size.isIcon) 0.dp else 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ContentStyle(if (pressed) c.accentForeground else c.foreground, ShadcnTheme.typography.sm.medium) { content() }
    }
}

@Composable
public fun <T> ToggleGroup(
    items: List<T>,
    selected: Set<T>,
    onSelectedChange: (Set<T>) -> Unit,
    modifier: Modifier = Modifier,
    multiple: Boolean = false,
    variant: ToggleVariant = ToggleVariant.Outline,
    size: ButtonSize = ButtonSize.Default,
    enabled: Boolean = true,
    item: @Composable RowScope.(T) -> Unit,
) {
    val c = ShadcnTheme.colors
    val radius = ShadcnTheme.shapes.radius - 2.dp
    val outer = RoundedCornerShape(radius)
    Row(
        modifier
            .height(IntrinsicSize.Min)
            .selectableGroup()
            .clip(outer)
            .then(if (variant == ToggleVariant.Outline) Modifier.border(1.dp, c.input, outer) else Modifier),
    ) {
        items.forEachIndexed { index, value ->
            val on = value in selected
            if (index > 0 && variant == ToggleVariant.Outline) Separator(Modifier, Axis.Vertical, c.input)
            Row(
                Modifier
                    .heightIn(min = size.height)
                    .widthIn(min = size.height)
                    .alpha(if (enabled) 1f else 0.5f)
                    .background(if (on) c.accent else Color.Transparent)
                    .selectable(on, enabled = enabled, role = if (multiple) Role.Checkbox else Role.RadioButton) {
                        onSelectedChange(
                            when {
                                multiple && on -> selected - value
                                multiple -> selected + value
                                on -> emptySet()
                                else -> setOf(value)
                            },
                        )
                    }
                    .padding(horizontal = if (size.isIcon) 0.dp else 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ContentStyle(if (on) c.accentForeground else c.foreground, ShadcnTheme.typography.sm.medium) { item(value) }
            }
        }
    }
}
