package io.github.leerumax.hassclock.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import io.github.leerumax.hassclock.R
import kotlin.math.roundToInt

/**
 * Home Assistant Companion / Lovelace style 12dp card with crisp 1dp hairline border.
 */
@Composable
fun HaCard(
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier.fillMaxWidth().alpha(if (enabled) 1f else 0.48f),
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

/**
 * Clean Home Assistant dashboard section header: monochrome MDI icon + title + optional status pill.
 */
@Composable
fun HaSectionHeader(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    iconTint: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    trailingBadge: String = "",
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth().padding(horizontal = 2.dp, vertical = 4.dp),
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (trailingBadge.isNotBlank()) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text(
                    text = trailingBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * Home Assistant Tile icon circle (36dp soft tinted circle + 20dp monochrome icon).
 */
@Composable
fun HaIconBadge(
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier,
    active: Boolean = true,
) {
    val bg = if (active) tint.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainerHigh
    val fg = if (active) tint else MaterialTheme.colorScheme.onSurfaceVariant
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(36.dp).clip(CircleShape).background(bg),
    ) {
        Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(20.dp))
    }
}

/**
 * Home Assistant entity-style clickable tile row.
 */
@Composable
fun HaListTile(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    value: String,
    enabled: Boolean = true,
    showChevron: Boolean = true,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .then(if (enabled) Modifier.clickable { onClick() } else Modifier)
            .padding(vertical = 8.dp, horizontal = 4.dp),
    ) {
        HaIconBadge(icon = icon, tint = iconTint, active = enabled)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (value.isNotBlank()) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (showChevron) {
            Icon(
                HaIcons.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/**
 * Home Assistant compact switch row.
 */
@Composable
fun HaSwitchRow(
    title: String,
    checked: Boolean,
    enabled: Boolean = true,
    subtitle: String = "",
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Normal)
            if (subtitle.isNotBlank()) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Switch(checked = checked, enabled = enabled, onCheckedChange = onCheckedChange)
    }
}

data class SegmentOption<T>(
    val value: T,
    val label: String,
    val enabled: Boolean = true,
)

/**
 * Equal-width single-line Home Assistant segmented selector (never wraps onto vertical 3-line chips!).
 */
@Composable
fun <T> HaSegmentedRow(
    options: List<SegmentOption<T>>,
    selected: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
            .padding(3.dp),
    ) {
        options.forEach { opt ->
            val isSel = opt.value == selected
            val bg = when {
                isSel -> MaterialTheme.colorScheme.primaryContainer
                else -> Color.Transparent
            }
            val fg = when {
                !opt.enabled -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                isSel -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurfaceVariant
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(bg)
                    .then(if (opt.enabled) Modifier.clickable { onSelect(opt.value) } else Modifier)
                    .padding(horizontal = 4.dp),
            ) {
                Text(
                    text = opt.label,
                    fontSize = 12.sp,
                    fontWeight = if (isSel) FontWeight.SemiBold else FontWeight.Normal,
                    color = fg,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/**
 * Home Assistant Lovelace Tile-card style thick bar slider (matching HA brightness / volume bars).
 */
@Composable
fun HaTileSlider(
    value: Int,
    min: Int,
    max: Int,
    accent: Color,
    label: String,
    enabled: Boolean = true,
    suffix: String = "%",
    step: Int = 1,
    onValueChange: (Int) -> Unit,
) {
    var widthPx by remember { mutableIntStateOf(1) }
    val fraction = ((value - min).toFloat() / (max - min).coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)

    fun updateFromX(x: Float) {
        val f = (x / widthPx.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
        val raw = min + (max - min) * f
        val snapped = if (step > 1) ((raw / step).roundToInt() * step) else raw.roundToInt()
        onValueChange(snapped.coerceIn(min, max))
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
            Text("$value$suffix", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = if (enabled) accent else MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(accent.copy(alpha = 0.16f))
                .onSizeChanged { widthPx = it.width }
                .then(
                    if (enabled) {
                        Modifier
                            .pointerInput(min, max) {
                                detectTapGestures { offset -> updateFromX(offset.x) }
                            }
                            .pointerInput(min, max) {
                                detectHorizontalDragGestures { change, _ ->
                                    change.consume()
                                    updateFromX(change.position.x)
                                }
                            }
                    } else Modifier
                ),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction.coerceAtLeast(0.06f))
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.85f)),
            ) {
                // HA tile slider handle indicator at the right edge of the fill
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .padding(end = 8.dp)
                        .size(width = 3.dp, height = 16.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color.White.copy(alpha = 0.8f)),
                )
            }
        }
    }
}

/** Minute arrows step of the alarm time stepper (exact minutes are still set with the clock dial). */
private const val MINUTE_ARROW_STEP = 5

/**
 * Next / previous multiple of [MINUTE_ARROW_STEP], wrapping within the hour like before
 * (07:03 up -> 07:05, 07:03 down -> 07:00, 07:55 up -> 07:00, 07:00 down -> 07:55).
 */
internal fun stepMinute(minute: Int, up: Boolean): Int {
    val s = MINUTE_ARROW_STEP
    val next = if (up) (minute / s + 1) * s else ((minute + s - 1) / s - 1) * s
    return ((next % 60) + 60) % 60
}

/**
 * Tactile keyboard-free Home Assistant time stepper (07 : 00) with +/- controls and tap-for-clock-dial.
 * Never forces the soft keyboard open when opening an alarm!
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HaTimeStepper(
    hour: Int,
    minute: Int,
    onChange: (hour: Int, minute: Int) -> Unit,
) {
    var showDial by remember { mutableStateOf(false) }

    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    ) {
        TimeDigitColumn(
            value = "%02d".format(hour),
            onUp = { onChange((hour + 1) % 24, minute) },
            onDown = { onChange((hour + 23) % 24, minute) },
            onTapDigit = { showDial = true },
        )
        Text(
            text = ":",
            fontSize = 44.sp,
            fontWeight = FontWeight.Light,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp),
        )
        TimeDigitColumn(
            value = "%02d".format(minute),
            onUp = { onChange(hour, stepMinute(minute, up = true)) },
            onDown = { onChange(hour, stepMinute(minute, up = false)) },
            onTapDigit = { showDial = true },
        )
    }

    if (showDial) {
        val pickerState = rememberTimePickerState(initialHour = hour, initialMinute = minute, is24Hour = true)
        // AlertDialog keeps the platform dialog width, which is narrower than the dial on
        // many phones (and TimePicker picks its layout from the screen, not from the dialog),
        // so the clock got clipped. Own dialog: width wraps the picker, layout follows the
        // orientation, content scrolls if the screen is too short.
        val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
        BasicAlertDialog(
            onDismissRequest = { showDial = false },
            modifier = Modifier.padding(16.dp),
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Surface(
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 6.dp,
            ) {
                // Title and buttons stay fixed; only the picker scrolls when the screen is too short,
                // so Cancel / OK are always visible.
                Column(
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = stringResource(R.string.common_set_time),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.Start).padding(bottom = 12.dp),
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        TimePicker(
                            state = pickerState,
                            layoutType = if (landscape) TimePickerLayoutType.Horizontal else TimePickerLayoutType.Vertical,
                        )
                    }
                    Row(
                        modifier = Modifier.align(Alignment.End).padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        TextButton(onClick = { showDial = false }) { Text(stringResource(R.string.common_cancel)) }
                        Button(onClick = { onChange(pickerState.hour, pickerState.minute); showDial = false }) {
                            Text(stringResource(R.string.common_ok))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeDigitColumn(
    value: String,
    onUp: () -> Unit,
    onDown: () -> Unit,
    onTapDigit: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(onClick = onUp, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Default.KeyboardArrowUp, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.width(88.dp).height(68.dp).clip(RoundedCornerShape(12.dp)).clickable { onTapDigit() },
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = value,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Light,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        IconButton(onClick = onDown, modifier = Modifier.size(36.dp)) {
            Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

/**
 * Crisp Home Assistant full-screen top app bar (single-line title, never wraps).
 */
@Composable
fun HaTopBar(
    title: String,
    onBack: () -> Unit,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    Column(modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surfaceContainerLow)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 8.dp),
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.common_back))
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
            )
            if (actionLabel != null && onAction != null) {
                Button(
                    onClick = onAction,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier.padding(end = 6.dp),
                ) {
                    Text(actionLabel, maxLines = 1)
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
    }
}
