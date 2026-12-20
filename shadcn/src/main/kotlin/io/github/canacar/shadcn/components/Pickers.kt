package io.github.canacar.shadcn.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import java.text.Normalizer
import java.util.Locale
import io.github.canacar.shadcn.theme.ShadcnTheme
import io.github.canacar.shadcn.theme.medium

public class SelectOption<T>(
    public val value: T,
    public val label: String,
    public val enabled: Boolean = true,
    public val group: String? = null,
    public val icon: ImageVector? = null,
    public val keywords: List<String> = emptyList(),
)

@Composable
internal fun SelectTrigger(
    text: String?,
    placeholder: String,
    expanded: Boolean,
    enabled: Boolean,
    isError: Boolean,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier,
    onWidth: (Int) -> Unit,
) {
    val c = ShadcnTheme.colors
    val shape = ShadcnTheme.shapes.md
    val source = remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    Row(
        modifier
            .onSizeChanged { onWidth(it.width) }
            .heightIn(min = 40.dp)
            .ringStroke(focused || isError, if (isError) c.destructive.copy(alpha = 0.2f) else c.ring.copy(alpha = 0.5f), ShadcnTheme.shapes.radius - 2.dp)
            .alpha(if (enabled) 1f else 0.5f)
            .clip(shape)
            .background(if (c.isDark) c.input.copy(alpha = 0.3f) else Color.Transparent, shape)
            .border(1.dp, if (isError) c.destructive else c.input, shape)
            .clickable(source, null, enabled = enabled, role = Role.DropdownList, onClick = onClick)
            .semantics {
                contentDescription?.let { this.contentDescription = it }
                stateDescription = text ?: placeholder
            }
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text ?: placeholder, Modifier.weight(1f), color = if (text == null) c.mutedForeground else c.foreground, style = ShadcnTheme.typography.sm, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Icon(KitIcons.ChevronDown, null, Modifier.size(16.dp).rotate(if (expanded) 180f else 0f), tint = c.mutedForeground)
    }
}

@Composable
internal fun OptionRow(label: String, selected: Boolean, enabled: Boolean, icon: ImageVector?, onClick: () -> Unit) {
    val c = ShadcnTheme.colors
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 40.dp)
            .clip(ShadcnTheme.shapes.sm)
            .selectable(selected, enabled = enabled, role = Role.RadioButton, onClick = onClick)
            .alpha(if (enabled) 1f else 0.5f)
            .padding(start = 8.dp, end = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon?.let { Icon(it, null, Modifier.size(16.dp), tint = c.mutedForeground) }
        Text(label, Modifier.weight(1f), style = ShadcnTheme.typography.sm, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Box(Modifier.size(16.dp)) { if (selected) Icon(KitIcons.Check, null, Modifier.size(16.dp)) }
    }
}

@Composable
private fun GroupLabel(text: String) {
    Text(text, Modifier.padding(horizontal = 8.dp, vertical = 6.dp), color = ShadcnTheme.colors.mutedForeground, style = ShadcnTheme.typography.xs.medium)
}

@Composable
public fun <T> Select(
    options: List<SelectOption<T>>,
    selected: T?,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Select…",
    enabled: Boolean = true,
    isError: Boolean = false,
    contentDescription: String? = null,
) {
    var expanded by remember { mutableStateOf(false) }
    var width by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val current = options.firstOrNull { it.value == selected }
    Box(modifier) {
        SelectTrigger(current?.label, placeholder, expanded, enabled, isError, contentDescription, { expanded = true }, Modifier.fillMaxWidth()) { width = it }
        if (expanded) {
            AnchoredPopup({ expanded = false }, PopoverAlign.Start) {
                PopupPanel(Modifier.width(with(density) { width.toDp() })) {
                    var lastGroup: String? = null
                    options.forEach { option ->
                        if (option.group != null && option.group != lastGroup) {
                            if (lastGroup != null) Separator(Modifier.padding(vertical = 4.dp))
                            GroupLabel(option.group)
                        }
                        lastGroup = option.group
                        OptionRow(option.label, option.value == selected, option.enabled, option.icon) {
                            expanded = false
                            onSelect(option.value)
                        }
                    }
                }
            }
        }
    }
}

public fun matchesQuery(text: String, query: String): Boolean {
    if (query.isBlank()) return true
    return fold(text).contains(fold(query.trim()))
}

private val marks = Regex("\\p{Mn}+")

private fun fold(s: String): String =
    marks.replace(Normalizer.normalize(s.replace('ı', 'i').replace('İ', 'I'), Normalizer.Form.NFD), "").lowercase(Locale.ROOT)

@Composable
public fun <T> Command(
    options: List<SelectOption<T>>,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    selected: T? = null,
    placeholder: String = "Search…",
    emptyText: String = "No results found.",
    maxHeight: Dp = 300.dp,
) {
    var query by remember { mutableStateOf("") }
    val visible = options.filter { o -> matchesQuery(o.label, query) || o.keywords.any { matchesQuery(it, query) } }
    val c = ShadcnTheme.colors
    Column(modifier) {
        Row(Modifier.fillMaxWidth().heightIn(min = 44.dp).padding(horizontal = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(KitIcons.Search, null, Modifier.size(16.dp), tint = c.mutedForeground)
            Box(Modifier.weight(1f)) {
                androidx.compose.foundation.text.BasicTextField(
                    query,
                    { query = it },
                    Modifier.fillMaxWidth().semantics { contentDescription = placeholder },
                    singleLine = true,
                    textStyle = ShadcnTheme.typography.sm.copy(color = c.foreground),
                    cursorBrush = androidx.compose.ui.graphics.SolidColor(c.foreground),
                )
                if (query.isEmpty()) Text(placeholder, color = c.mutedForeground, style = ShadcnTheme.typography.sm)
            }
        }
        Separator()
        Column(Modifier.heightIn(max = maxHeight).verticalScroll(rememberScrollState()).padding(4.dp)) {
            if (visible.isEmpty()) Text(emptyText, Modifier.fillMaxWidth().padding(vertical = 24.dp), color = c.mutedForeground, style = ShadcnTheme.typography.sm, textAlign = TextAlign.Center)
            var lastGroup: String? = null
            visible.forEach { option ->
                if (option.group != null && option.group != lastGroup) {
                    if (lastGroup != null) Separator(Modifier.padding(vertical = 4.dp))
                    GroupLabel(option.group)
                }
                lastGroup = option.group
                OptionRow(option.label, option.value == selected, option.enabled, option.icon) { onSelect(option.value) }
            }
        }
    }
}

@Composable
public fun <T> CommandDialog(
    onDismissRequest: () -> Unit,
    options: List<SelectOption<T>>,
    onSelect: (T) -> Unit,
    placeholder: String = "Search…",
    emptyText: String = "No results found.",
) {
    androidx.compose.ui.window.Dialog(onDismissRequest, androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.padding(16.dp)) {
            PopupPanel(Modifier.fillMaxWidth(), padding = 0.dp, maxHeight = 480.dp, scroll = false) {
                Command(options, { onSelect(it); onDismissRequest() }, placeholder = placeholder, emptyText = emptyText)
            }
        }
    }
}

@Composable
public fun <T> Combobox(
    options: List<SelectOption<T>>,
    selected: T?,
    onSelect: (T?) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Select…",
    searchPlaceholder: String = "Search…",
    emptyText: String = "No results found.",
    enabled: Boolean = true,
    isError: Boolean = false,
    allowDeselect: Boolean = true,
    contentDescription: String? = null,
) {
    var expanded by remember { mutableStateOf(false) }
    var width by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val current = options.firstOrNull { it.value == selected }
    Box(modifier) {
        SelectTrigger(current?.label, placeholder, expanded, enabled, isError, contentDescription, { expanded = true }, Modifier.fillMaxWidth()) { width = it }
        if (expanded) {
            AnchoredPopup({ expanded = false }, PopoverAlign.Start) {
                PopupPanel(Modifier.width(with(density) { width.toDp() }), padding = 0.dp, maxHeight = 360.dp, scroll = false) {
                    Command(
                        options,
                        { value ->
                            expanded = false
                            onSelect(if (allowDeselect && value == selected) null else value)
                        },
                        selected = selected,
                        placeholder = searchPlaceholder,
                        emptyText = emptyText,
                    )
                }
            }
        }
    }
}
