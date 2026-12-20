package io.github.canacar.shadcn.components

import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.canacar.shadcn.theme.LocalTextStyle
import io.github.canacar.shadcn.theme.ShadcnTheme
import io.github.canacar.shadcn.theme.medium

@Composable
public fun Input(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    placeholder: String? = null,
    leadingIcon: (@Composable () -> Unit)? = null,
    trailingIcon: (@Composable () -> Unit)? = null,
    isError: Boolean = false,
    singleLine: Boolean = true,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    textStyle: TextStyle = LocalTextStyle.current,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    shape: Shape = ShadcnTheme.shapes.md,
    interactionSource: MutableInteractionSource? = null,
) {
    val c = ShadcnTheme.colors
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    val ring = if (isError) c.destructive.copy(alpha = 0.2f) else c.ring.copy(alpha = 0.5f)
    val border = when {
        isError -> c.destructive
        focused -> c.ring
        else -> c.input
    }
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .ringStroke(focused || isError, ring, ShadcnTheme.shapes.radius - 2.dp)
            .alpha(if (enabled) 1f else 0.5f),
        enabled = enabled,
        readOnly = readOnly,
        textStyle = textStyle.merge(TextStyle(color = c.foreground)),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        minLines = minLines,
        maxLines = maxLines,
        visualTransformation = visualTransformation,
        interactionSource = source,
        cursorBrush = SolidColor(c.foreground),
        decorationBox = { inner ->
            Row(
                Modifier
                    .heightIn(min = 40.dp)
                    .background(if (c.isDark) c.input.copy(alpha = 0.3f) else Color.Transparent, shape)
                    .border(1.dp, border, shape)
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
            ) {
                ContentStyle(c.mutedForeground, textStyle) {
                    leadingIcon?.invoke()
                    Box(Modifier.weight(1f)) {
                        if (value.isEmpty() && placeholder != null) Text(placeholder, color = c.mutedForeground, style = textStyle, maxLines = maxLines)
                        inner()
                    }
                    trailingIcon?.invoke()
                }
            }
        },
    )
}

@Composable
public fun Textarea(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    placeholder: String? = null,
    isError: Boolean = false,
    minLines: Int = 3,
    maxLines: Int = Int.MAX_VALUE,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
) {
    Input(value, onValueChange, modifier, enabled, placeholder = placeholder, isError = isError, singleLine = false, minLines = minLines, maxLines = maxLines, keyboardOptions = keyboardOptions)
}

@Composable
public fun Field(
    label: String?,
    modifier: Modifier = Modifier,
    description: String? = null,
    error: String? = null,
    enabled: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = ShadcnTheme.colors
    Column(modifier.semantics(mergeDescendants = false) {}, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        label?.let { Label(it, enabled = enabled, isError = error != null) }
        content()
        when {
            error != null -> Text(error, color = c.destructive, style = ShadcnTheme.typography.sm)
            description != null -> Text(description, color = c.mutedForeground, style = ShadcnTheme.typography.sm)
        }
    }
}

@Composable
public fun Checkbox(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    indeterminate: Boolean = false,
    contentDescription: String? = null,
) {
    val state = when {
        indeterminate -> ToggleableState.Indeterminate
        checked -> ToggleableState.On
        else -> ToggleableState.Off
    }
    TriStateCheckbox(state, onCheckedChange?.let { { it(!checked) } }, modifier, enabled, contentDescription)
}

@Composable
public fun TriStateCheckbox(
    state: ToggleableState,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = null,
) {
    val c = ShadcnTheme.colors
    val on = state != ToggleableState.Off
    val shape = ShadcnTheme.shapes.sm
    Box(
        modifier
            .then(if (onClick != null) Modifier.triStateToggleable(state, enabled = enabled, role = Role.Checkbox, onClick = onClick).padding(12.dp) else Modifier)
            .then(if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier)
            .size(16.dp)
            .alpha(if (enabled) 1f else 0.5f)
            .clip(shape)
            .background(if (on) c.primary else Color.Transparent, shape)
            .border(1.dp, if (on) c.primary else c.input, shape),
        contentAlignment = Alignment.Center,
    ) {
        when (state) {
            ToggleableState.On -> Icon(KitIcons.Check, null, Modifier.size(14.dp), tint = c.primaryForeground)
            ToggleableState.Indeterminate -> Icon(KitIcons.Minus, null, Modifier.size(14.dp), tint = c.primaryForeground)
            ToggleableState.Off -> Unit
        }
    }
}

@Composable
public fun CheckboxWithLabel(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    description: String? = null,
) {
    Row(
        modifier
            .toggleable(checked, enabled = enabled, role = Role.Checkbox, onValueChange = onCheckedChange)
            .heightIn(min = 48.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = if (description == null) Alignment.CenterVertically else Alignment.Top,
    ) {
        Checkbox(checked, null, Modifier.padding(top = if (description == null) 0.dp else 2.dp), enabled)
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Label(label, enabled = enabled)
            description?.let { Text(it, color = ShadcnTheme.colors.mutedForeground, style = ShadcnTheme.typography.sm) }
        }
    }
}

@Composable
public fun RadioButton(selected: Boolean, onClick: (() -> Unit)?, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val c = ShadcnTheme.colors
    Box(
        modifier
            .then(if (onClick != null) Modifier.selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onClick).padding(12.dp) else Modifier)
            .size(16.dp)
            .alpha(if (enabled) 1f else 0.5f)
            .border(1.dp, if (selected) c.primary else c.input, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (selected) Box(Modifier.size(8.dp).background(c.primary, CircleShape))
    }
}

@Composable
public fun <T> RadioGroup(
    options: List<T>,
    selected: T?,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    label: (T) -> String,
    description: ((T) -> String?)? = null,
) {
    Column(modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        options.forEach { option ->
            val on = option == selected
            val desc = description?.invoke(option)
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .selectable(on, enabled = enabled, role = Role.RadioButton) { onSelect(option) },
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = if (desc == null) Alignment.CenterVertically else Alignment.Top,
            ) {
                RadioButton(on, null, Modifier.padding(top = if (desc == null) 0.dp else 2.dp), enabled)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Label(label(option), enabled = enabled)
                    desc?.let { Text(it, color = ShadcnTheme.colors.mutedForeground, style = ShadcnTheme.typography.sm) }
                }
            }
        }
    }
}

@Composable
public fun Switch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = null,
) {
    val c = ShadcnTheme.colors
    val offset by animateDpAsState(if (checked) 14.dp else 0.dp, tween(150), label = "switch")
    Box(
        modifier
            .then(if (onCheckedChange != null) Modifier.toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onCheckedChange).padding(vertical = 12.dp) else Modifier)
            .then(if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier)
            .size(32.dp, 18.dp)
            .alpha(if (enabled) 1f else 0.5f)
            .clip(CircleShape)
            .background(if (checked) c.primary else c.input)
            .padding(1.dp),
    ) {
        Box(
            Modifier
                .offset(x = offset)
                .size(16.dp)
                .background(if (checked) c.primaryForeground else if (c.isDark) c.foreground else c.background, CircleShape),
        )
    }
}

@Composable
public fun Slider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    val c = ShadcnTheme.colors
    val span = valueRange.endInclusive - valueRange.start
    fun snap(raw: Float): Float {
        val clamped = raw.coerceIn(valueRange.start, valueRange.endInclusive)
        if (steps <= 0 || span == 0f) return clamped
        val step = span / (steps + 1)
        return valueRange.start + Math.round((clamped - valueRange.start) / step) * step
    }
    val fraction = if (span == 0f) 0f else ((value - valueRange.start) / span).coerceIn(0f, 1f)
    val change by rememberUpdatedState(onValueChange)
    val finished by rememberUpdatedState(onValueChangeFinished)
    BoxWithConstraints(
        modifier
            .fillMaxWidth()
            .height(32.dp)
            .alpha(if (enabled) 1f else 0.5f)
            .semantics {
                progressBarRangeInfo = ProgressBarRangeInfo(value, valueRange, steps)
                if (enabled) setProgress { onValueChange(snap(it)); onValueChangeFinished?.invoke(); true }
            }
            .focusable(enabled),
        contentAlignment = Alignment.CenterStart,
    ) {
        val widthPx = constraints.maxWidth.toFloat()
        val trackWidth = maxWidth
        fun at(x: Float) = snap(valueRange.start + (x / widthPx).coerceIn(0f, 1f) * span)
        Box(
            Modifier
                .fillMaxWidth()
                .height(32.dp)
                .then(
                    if (enabled) Modifier
                        .pointerInput(valueRange, steps, widthPx) { detectTapGestures { change(at(it.x)); finished?.invoke() } }
                        .pointerInput(valueRange, steps, widthPx) {
                            detectHorizontalDragGestures(onDragEnd = { finished?.invoke() }) { pointer, _ -> change(at(pointer.position.x)) }
                        }
                    else Modifier,
                ),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(Modifier.fillMaxWidth().height(6.dp).background(c.muted, CircleShape))
            Box(Modifier.fillMaxWidth(fraction).height(6.dp).background(c.primary, CircleShape))
            Box(
                Modifier
                    .offset(x = (trackWidth - 16.dp) * fraction)
                    .size(16.dp)
                    .shadow(1.dp, CircleShape)
                    .background(c.background, CircleShape)
                    .border(1.dp, c.primary, CircleShape),
            )
        }
    }
}

@Composable
public fun InputOTP(
    value: String,
    onValueChange: (String) -> Unit,
    length: Int,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isError: Boolean = false,
    groupSize: Int = 0,
    keyboardType: KeyboardType = KeyboardType.NumberPassword,
    contentDescription: String? = null,
    onComplete: ((String) -> Unit)? = null,
) {
    val c = ShadcnTheme.colors
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    BasicTextField(
        value = value,
        onValueChange = { raw ->
            val next = raw.filter { if (keyboardType == KeyboardType.NumberPassword || keyboardType == KeyboardType.Number) it in '0'..'9' else !it.isWhitespace() }.take(length)
            if (next != value) {
                onValueChange(next)
                if (next.length == length) onComplete?.invoke(next)
            }
        },
        modifier = modifier.alpha(if (enabled) 1f else 0.5f).then(if (contentDescription != null) Modifier.semantics { this.contentDescription = contentDescription } else Modifier),
        enabled = enabled,
        singleLine = true,
        interactionSource = source,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        cursorBrush = SolidColor(Color.Transparent),
        textStyle = TextStyle(color = Color.Transparent),
        decorationBox = { inner ->
            Box {
                Box(Modifier.size(1.dp).alpha(0f)) { inner() }
                Row(horizontalArrangement = Arrangement.spacedBy((-1).dp), verticalAlignment = Alignment.CenterVertically) {
                    repeat(length) { i ->
                        val groupStart = groupSize > 0 && i > 0 && i % groupSize == 0
                        if (groupStart) Box(Modifier.width(24.dp), contentAlignment = Alignment.Center) { Icon(KitIcons.Minus, null, Modifier.size(12.dp), tint = c.mutedForeground) }
                        val first = i == 0 || groupStart
                        val last = i == length - 1 || (groupSize > 0 && (i + 1) % groupSize == 0)
                        val r = ShadcnTheme.shapes.radius - 2.dp
                        val shape = androidx.compose.foundation.shape.RoundedCornerShape(if (first) r else 0.dp, if (last) r else 0.dp, if (last) r else 0.dp, if (first) r else 0.dp)
                        val active = focused && (i == value.length || (value.length == length && i == length - 1))
                        Box(
                            Modifier
                                .size(40.dp)
                                .ringStroke(active, c.ring.copy(alpha = 0.5f), r)
                                .border(1.dp, if (isError) c.destructive else if (active) c.ring else c.input, shape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(value.getOrNull(i)?.toString().orEmpty(), style = ShadcnTheme.typography.sm.medium, textAlign = TextAlign.Center)
                        }
                    }
                }
            }
        },
    )
}
