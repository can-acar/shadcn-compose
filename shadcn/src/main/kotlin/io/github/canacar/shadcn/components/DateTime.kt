package io.github.canacar.shadcn.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.time.format.TextStyle as DateTextStyle
import java.time.temporal.WeekFields
import java.util.Locale
import io.github.canacar.shadcn.theme.ShadcnTheme
import io.github.canacar.shadcn.theme.medium

internal fun monthGrid(month: YearMonth, firstDay: DayOfWeek): List<LocalDate> {
    val first = month.atDay(1)
    val lead = (first.dayOfWeek.value - firstDay.value + 7) % 7
    val start = first.minusDays(lead.toLong())
    val weeks = (lead + month.lengthOfMonth() + 6) / 7
    return List(weeks * 7) { start.plusDays(it.toLong()) }
}

@Composable
public fun Calendar(
    selected: LocalDate?,
    onSelect: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    locale: Locale = Locale.getDefault(),
    minDate: LocalDate? = null,
    maxDate: LocalDate? = null,
    isDateDisabled: (LocalDate) -> Boolean = { false },
    initialMonth: YearMonth = YearMonth.from(selected ?: LocalDate.now()),
    previousLabel: String = "Previous month",
    nextLabel: String = "Next month",
) {
    var month by remember { mutableStateOf(initialMonth) }
    val today = remember { LocalDate.now() }
    val c = ShadcnTheme.colors
    val firstDay = remember(locale) { WeekFields.of(locale).firstDayOfWeek }
    val title = remember(month, locale) { month.format(DateTimeFormatter.ofPattern("LLLL yyyy", locale)).replaceFirstChar { it.titlecase(locale) } }
    val dayNames = remember(locale, firstDay) { List(7) { firstDay.plus(it.toLong()).getDisplayName(DateTextStyle.SHORT_STANDALONE, locale).take(2) } }
    val days = remember(month, firstDay) { monthGrid(month, firstDay) }
    val dayLabel = remember(locale) { DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale) }
    Column(modifier.width(280.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton({ month = month.minusMonths(1) }, KitIcons.ChevronLeft, previousLabel, size = ButtonSize.IconSm, enabled = minDate == null || month.atDay(1) > minDate)
            Text(title, Modifier.weight(1f), style = ShadcnTheme.typography.sm.medium, textAlign = TextAlign.Center)
            IconButton({ month = month.plusMonths(1) }, KitIcons.ChevronRight, nextLabel, size = ButtonSize.IconSm, enabled = maxDate == null || month.atEndOfMonth() < maxDate)
        }
        Row(Modifier.fillMaxWidth()) {
            dayNames.forEach { Text(it, Modifier.weight(1f), color = c.mutedForeground, style = ShadcnTheme.typography.xs, textAlign = TextAlign.Center) }
        }
        days.chunked(7).forEach { week ->
            Row(Modifier.fillMaxWidth()) {
                week.forEach { day ->
                    val inMonth = day.month == month.month
                    val isSelected = day == selected
                    val disabled = (minDate != null && day < minDate) || (maxDate != null && day > maxDate) || isDateDisabled(day)
                    val bg = when {
                        isSelected -> c.primary
                        day == today -> c.accent
                        else -> Color.Transparent
                    }
                    Box(
                        Modifier
                            .weight(1f)
                            .aspectRatio(1f)
                            .padding(1.dp)
                            .clip(ShadcnTheme.shapes.md)
                            .background(bg)
                            .selectable(isSelected, enabled = !disabled, role = Role.Button) {
                                onSelect(day)
                                if (!inMonth) month = YearMonth.from(day)
                            }
                            .semantics { contentDescription = day.format(dayLabel) }
                            .alpha(if (disabled) 0.5f else 1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            day.dayOfMonth.toString(),
                            color = when {
                                isSelected -> c.primaryForeground
                                !inMonth -> c.mutedForeground
                                day == today -> c.accentForeground
                                else -> c.foreground
                            },
                            style = ShadcnTheme.typography.sm,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PickerField(text: String?, placeholder: String, enabled: Boolean, isError: Boolean, contentDescription: String?, onClick: () -> Unit, modifier: Modifier) {
    val c = ShadcnTheme.colors
    Button(onClick, modifier, ButtonVariant.Outline, enabled = enabled) {
        Icon(KitIcons.Calendar, contentDescription, Modifier.size(16.dp))
        Text(text ?: placeholder, Modifier.weight(1f), color = if (text == null) c.mutedForeground else if (isError) c.destructive else c.foreground, style = ShadcnTheme.typography.sm, maxLines = 1)
    }
}

@Composable
public fun DatePicker(
    value: LocalDate?,
    onValueChange: (LocalDate?) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Pick a date",
    locale: Locale = Locale.getDefault(),
    formatter: DateTimeFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM).withLocale(locale),
    minDate: LocalDate? = null,
    maxDate: LocalDate? = null,
    enabled: Boolean = true,
    isError: Boolean = false,
    clearLabel: String? = null,
    contentDescription: String? = null,
) {
    var expanded by remember { mutableStateOf(false) }
    Popover(
        expanded,
        { expanded = false },
        modifier,
        align = PopoverAlign.Start,
        width = 312.dp,
        trigger = { PickerField(value?.format(formatter), placeholder, enabled, isError, contentDescription, { expanded = true }, Modifier.fillMaxWidth()) },
    ) {
        Calendar(value, { onValueChange(it); expanded = false }, locale = locale, minDate = minDate, maxDate = maxDate)
        if (clearLabel != null && value != null) {
            Button(clearLabel, { onValueChange(null); expanded = false }, Modifier.fillMaxWidth().padding(top = 8.dp), variant = ButtonVariant.Ghost, size = ButtonSize.Sm)
        }
    }
}

@Composable
private fun NumberColumn(label: String, count: Int, step: Int, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier) {
    val values = remember(count, step) { (0 until count step step).toList() }
    val state = rememberLazyListState((values.indexOf(selected) - 2).coerceAtLeast(0))
    val c = ShadcnTheme.colors
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, color = c.mutedForeground, style = ShadcnTheme.typography.xs)
        LazyColumn(Modifier.fillMaxWidth().height(176.dp).border(1.dp, c.border, ShadcnTheme.shapes.md).clip(ShadcnTheme.shapes.md).padding(4.dp), state = state) {
            items(values) { v ->
                val on = v == selected
                Box(
                    Modifier.fillMaxWidth().height(36.dp).clip(ShadcnTheme.shapes.sm).background(if (on) c.primary else Color.Transparent).selectable(on, role = Role.RadioButton) { onSelect(v) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text("%02d".format(v), color = if (on) c.primaryForeground else c.foreground, style = ShadcnTheme.typography.sm)
                }
            }
        }
    }
}

@Composable
public fun DateTimePicker(
    value: LocalDateTime?,
    onValueChange: (LocalDateTime) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Pick date and time",
    locale: Locale = Locale.getDefault(),
    formatter: DateTimeFormatter = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT).withLocale(locale),
    minuteStep: Int = 5,
    minDate: LocalDate? = null,
    maxDate: LocalDate? = null,
    enabled: Boolean = true,
    isError: Boolean = false,
    hourLabel: String = "Hour",
    minuteLabel: String = "Minute",
    confirmLabel: String = "Done",
    cancelLabel: String = "Cancel",
    title: String? = null,
    contentDescription: String? = null,
) {
    require(minuteStep in 1..60) { "minuteStep must be in 1..60" }
    var open by remember { mutableStateOf(false) }
    PickerField(value?.format(formatter), placeholder, enabled, isError, contentDescription, { open = true }, modifier)
    if (open) {
        var day by remember { mutableStateOf(value?.toLocalDate()) }
        var hour by remember { mutableIntStateOf(value?.hour ?: 9) }
        var minute by remember { mutableIntStateOf(((value?.minute ?: 0) / minuteStep) * minuteStep) }
        Dialog(
            { open = false },
            Modifier.width(360.dp),
            title = title,
            showCloseButton = false,
            footer = {
                Button(cancelLabel, { open = false }, variant = ButtonVariant.Outline)
                Button(confirmLabel, { day?.let { onValueChange(LocalDateTime.of(it, LocalTime.of(hour, minute))) }; open = false }, enabled = day != null)
            },
        ) {
            Calendar(day, { day = it }, Modifier.fillMaxWidth(), locale = locale, minDate = minDate, maxDate = maxDate)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NumberColumn(hourLabel, 24, 1, hour, { hour = it }, Modifier.weight(1f))
                NumberColumn(minuteLabel, 60, minuteStep, minute, { minute = it }, Modifier.weight(1f))
            }
        }
    }
}
