package io.github.canacar.shadcn.components

import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import io.github.canacar.shadcn.theme.ShadcnTheme
import io.github.canacar.shadcn.theme.medium

@Composable
public fun Collapsible(
    open: Boolean,
    onOpenChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    expandedLabel: String = "Expanded",
    collapsedLabel: String = "Collapsed",
    trigger: @Composable (open: Boolean) -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier) {
        Box(Modifier.fillMaxWidth().clickable(enabled = enabled, role = Role.Button) { onOpenChange(!open) }.semantics { stateDescription = if (open) expandedLabel else collapsedLabel }) { trigger(open) }
        AnimatedVisibility(open, enter = expandVertically(), exit = shrinkVertically()) { Column(content = content) }
    }
}

public class AccordionItem(public val id: String, public val title: String, public val enabled: Boolean = true, public val content: @Composable ColumnScope.() -> Unit)

@Composable
public fun Accordion(
    items: List<AccordionItem>,
    modifier: Modifier = Modifier,
    multiple: Boolean = false,
    initiallyOpen: Set<String> = emptySet(),
    expandedLabel: String = "Expanded",
    collapsedLabel: String = "Collapsed",
) {
    var open by rememberSaveable { mutableStateOf(initiallyOpen) }
    val c = ShadcnTheme.colors
    Column(modifier.fillMaxWidth()) {
        items.forEachIndexed { index, item ->
            val isOpen = item.id in open
            val angle by animateFloatAsState(if (isOpen) 180f else 0f, label = "chevron")
            Collapsible(
                isOpen,
                { now -> open = if (now) (if (multiple) open + item.id else setOf(item.id)) else open - item.id },
                enabled = item.enabled,
                expandedLabel = expandedLabel,
                collapsedLabel = collapsedLabel,
                trigger = {
                    Row(
                        Modifier.fillMaxWidth().heightIn(min = 48.dp).alpha(if (item.enabled) 1f else 0.5f).padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(item.title, Modifier.weight(1f).semantics { heading() }, style = ShadcnTheme.typography.sm.medium)
                        Icon(KitIcons.ChevronDown, null, Modifier.size(16.dp).rotate(angle), tint = c.mutedForeground)
                    }
                },
            ) {
                Column(Modifier.padding(bottom = 16.dp)) { io.github.canacar.shadcn.theme.ProvideTextStyle(ShadcnTheme.typography.sm) { item.content(this) } }
            }
            if (index < items.lastIndex) Separator()
        }
    }
}

public class TabItem(public val id: String, public val label: String, public val enabled: Boolean = true)

@Composable
public fun TabsList(
    tabs: List<TabItem>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = ShadcnTheme.colors
    Row(
        modifier.selectableGroup().background(c.muted, ShadcnTheme.shapes.lg).padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        tabs.forEach { tab ->
            val on = tab.id == selected
            Box(
                Modifier
                    .weight(1f)
                    .heightIn(min = 36.dp)
                    .clip(ShadcnTheme.shapes.md)
                    .background(if (on) (if (c.isDark) c.input.copy(alpha = 0.3f) else c.background) else Color.Transparent)
                    .selectable(on, enabled = tab.enabled, role = Role.Tab) { onSelect(tab.id) }
                    .alpha(if (tab.enabled) 1f else 0.5f)
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(tab.label, color = if (on) c.foreground else c.mutedForeground, style = ShadcnTheme.typography.sm.medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
public fun Tabs(
    tabs: List<TabItem>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.(selected: String) -> Unit,
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TabsList(tabs, selected, onSelect, Modifier.fillMaxWidth())
        content(selected)
    }
}

public class BreadcrumbItem(public val label: String, public val onClick: (() -> Unit)? = null)

@Composable
public fun Breadcrumb(items: List<BreadcrumbItem>, modifier: Modifier = Modifier, maxVisible: Int = 4, moreLabel: String = "More") {
    val c = ShadcnTheme.colors
    val shown: List<BreadcrumbItem?> = if (items.size > maxVisible && maxVisible >= 3) listOf(items.first(), null) + items.takeLast(maxVisible - 2) else items
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        shown.forEachIndexed { index, item ->
            if (index > 0) Icon(KitIcons.ChevronRight, null, Modifier.size(14.dp), tint = c.mutedForeground)
            val last = index == shown.lastIndex
            when {
                item == null -> Icon(KitIcons.Ellipsis, moreLabel, Modifier.size(16.dp), tint = c.mutedForeground)
                last -> Text(item.label, color = c.foreground, style = ShadcnTheme.typography.sm, maxLines = 1, overflow = TextOverflow.Ellipsis)
                else -> Text(
                    item.label,
                    Modifier.then(if (item.onClick != null) Modifier.clip(ShadcnTheme.shapes.sm).clickable(role = Role.Button, onClick = item.onClick).padding(vertical = 12.dp) else Modifier),
                    color = c.mutedForeground,
                    style = ShadcnTheme.typography.sm,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

internal fun paginationWindow(page: Int, pageCount: Int, siblings: Int = 1): List<Int?> {
    if (pageCount <= 5 + 2 * (siblings - 1)) return (1..pageCount).toList()
    val start = maxOf(2, page - siblings)
    val end = minOf(pageCount - 1, page + siblings)
    val out = mutableListOf<Int?>(1)
    if (start > 2) out += null
    out += (start..end)
    if (end < pageCount - 1) out += null
    out += pageCount
    return out
}

@Composable
public fun Pagination(
    page: Int,
    pageCount: Int,
    onPageChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    previousLabel: String = "Previous",
    nextLabel: String = "Next",
    currentPageLabel: String = "Current page",
    siblingCount: Int = 0,
) {
    require(siblingCount >= 0) { "siblingCount must be >= 0" }
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
        IconButton({ onPageChange(page - 1) }, KitIcons.ChevronLeft, previousLabel, enabled = page > 1)
        paginationWindow(page, pageCount, siblingCount).forEach { p ->
            if (p == null) {
                Box(Modifier.size(40.dp), contentAlignment = Alignment.Center) { Icon(KitIcons.Ellipsis, null, Modifier.size(16.dp)) }
            } else {
                Button(
                    { if (p != page) onPageChange(p) },
                    Modifier.semantics { if (p == page) stateDescription = currentPageLabel },
                    variant = if (p == page) ButtonVariant.Outline else ButtonVariant.Ghost,
                    size = ButtonSize.Icon,
                ) { Text("$p") }
            }
        }
        IconButton({ onPageChange(page + 1) }, KitIcons.ChevronRight, nextLabel, enabled = page < pageCount)
    }
}

@Composable
public fun ScrollArea(
    modifier: Modifier = Modifier,
    state: ScrollState = rememberScrollState(),
    content: @Composable ColumnScope.() -> Unit,
) {
    val thumb = ShadcnTheme.colors.border
    Column(
        modifier
            .drawWithContent {
                drawContent()
                if (state.maxValue > 0 && state.maxValue < Int.MAX_VALUE) {
                    val viewport = size.height
                    val total = viewport + state.maxValue
                    val h = (viewport * viewport / total).coerceAtLeast(24.dp.toPx())
                    val y = (viewport - h) * state.value / state.maxValue
                    val w = 4.dp.toPx()
                    drawRoundRect(thumb, Offset(size.width - w - 2.dp.toPx(), y), Size(w, h), CornerRadius(w / 2))
                }
            }
            .verticalScroll(state),
        content = content,
    )
}

@Composable
public fun Carousel(
    pageCount: Int,
    modifier: Modifier = Modifier,
    state: PagerState = rememberPagerState { pageCount },
    contentPadding: PaddingValues = PaddingValues(0.dp),
    pageSpacing: Dp = 16.dp,
    showControls: Boolean = true,
    showIndicators: Boolean = true,
    previousLabel: String = "Previous slide",
    nextLabel: String = "Next slide",
    page: @Composable (Int) -> Unit,
) {
    val scope = rememberCoroutineScope()
    val c = ShadcnTheme.colors
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        HorizontalPager(state, contentPadding = contentPadding, pageSpacing = pageSpacing) { page(it) }
        if (showControls || showIndicators) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally), verticalAlignment = Alignment.CenterVertically) {
                if (showControls) IconButton({ scope.launch { state.animateScrollToPage(state.currentPage - 1) } }, KitIcons.ChevronLeft, previousLabel, variant = ButtonVariant.Outline, size = ButtonSize.IconSm, enabled = state.currentPage > 0)
                if (showIndicators) repeat(pageCount) { i ->
                    Box(Modifier.size(if (i == state.currentPage) 8.dp else 6.dp).background(if (i == state.currentPage) c.primary else c.border, CircleShape))
                }
                if (showControls) IconButton({ scope.launch { state.animateScrollToPage(state.currentPage + 1) } }, KitIcons.ChevronRight, nextLabel, variant = ButtonVariant.Outline, size = ButtonSize.IconSm, enabled = state.currentPage < pageCount - 1)
            }
        }
    }
}

@Composable
public fun PullToRefresh(
    refreshing: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    threshold: Dp = 72.dp,
    refreshingLabel: String = "Refreshing",
    content: @Composable BoxScope.() -> Unit,
) {
    val density = LocalDensity.current
    val limit = with(density) { threshold.toPx() }
    val refresh by rememberUpdatedState(onRefresh)
    var pull by remember { mutableFloatStateOf(0f) }
    val shown by animateFloatAsState(if (refreshing) limit else pull, label = "pull")
    val connection = remember(refreshing, limit) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput && available.y < 0 && pull > 0f) {
                    val used = maxOf(available.y, -pull)
                    pull += used
                    return Offset(0f, used)
                }
                return Offset.Zero
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (source == NestedScrollSource.UserInput && available.y > 0 && !refreshing) {
                    pull = (pull + available.y * 0.5f).coerceAtMost(limit * 1.5f)
                    return Offset(0f, available.y)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                val fire = pull >= limit && !refreshing
                val had = pull > 0f
                pull = 0f
                if (fire) refresh()
                return if (had) available.copy(x = 0f) else Velocity.Zero
            }
        }
    }
    Box(modifier.clipToBounds().nestedScroll(connection)) {
        Box(Modifier.fillMaxSize().offset { IntOffset(0, shown.roundToInt()) }, content = content)
        if (shown > 1f || refreshing) {
            val progress = (shown / limit).coerceIn(0f, 1f)
            Surface(
                Modifier.align(Alignment.TopCenter).offset { IntOffset(0, (shown - 40.dp.toPx()).roundToInt().coerceAtLeast(8.dp.roundToPx())) }.size(32.dp),
                shape = CircleShape,
                color = ShadcnTheme.colors.popover,
                shadowElevation = 3.dp,
            ) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    if (refreshing) Spinner(contentDescription = refreshingLabel)
                    else Icon(KitIcons.LoaderCircle, null, Modifier.size(16.dp).rotate(progress * 360f).alpha(progress))
                }
            }
        }
    }
}
