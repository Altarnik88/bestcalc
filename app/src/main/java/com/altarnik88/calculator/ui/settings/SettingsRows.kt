package com.altarnik88.calculator.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.altarnik88.calculator.R
import com.altarnik88.calculator.data.Settings
import com.altarnik88.calculator.data.ThemeMode
import kotlinx.coroutines.delay

@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        modifier = Modifier.padding(start = 20.dp, end = 16.dp, top = 24.dp, bottom = 6.dp),
        style = MaterialTheme.typography.labelLarge,
        color = com.altarnik88.calculator.ui.theme.LocalCalcPalette.current.accent,
        letterSpacing = androidx.compose.ui.unit.TextUnit(1.5f, androidx.compose.ui.unit.TextUnitType.Sp),
    )
}

@Composable
fun RoundingRow(digits: Int, onChange: (Int) -> Unit) {
    var open by remember { mutableStateOf(false) }
    SettingsClickRow(
        iconText = "123",
        title = stringResource(R.string.settings_rounding),
        subtitle = stringResource(R.string.settings_rounding_subtitle, digits),
        onClick = { open = true },
    )
    if (open) {
        RoundingDialog(
            selected = digits,
            onSelect = {
                onChange(it)
                open = false
            },
            onDismiss = { open = false },
        )
    }
}

@Composable
fun VibrationSliderRow(value: Int, onChange: (Int) -> Unit) {
    var slider by remember { mutableFloatStateOf(value.toFloat()) }
    val onChangeState = rememberUpdatedState(onChange)
    LaunchedEffect(value) { slider = value.toFloat() }
    LaunchedEffect(slider) {
        val n = slider.toInt()
        if (n == value) return@LaunchedEffect
        delay(VIBRATION_SLIDER_DEBOUNCE_MS)
        onChangeState.value(n)
    }
    Column(
        Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
            .padding(horizontal = 16.dp, vertical = 8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.Vibration,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.width(16.dp))
            Text(
                text = stringResource(R.string.settings_vibration),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Slider(
            value = slider,
            onValueChange = { slider = it },
            onValueChangeFinished = {
                val n = slider.toInt()
                slider = n.toFloat()
                if (n != value) onChangeState.value(n)
            },
            valueRange = 0f..100f,
            colors = androidx.compose.material3.SliderDefaults.colors(
                inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant,
                inactiveTickColor = MaterialTheme.colorScheme.outline,
            ),
            modifier = Modifier.padding(start = 40.dp),
        )
    }
}

@Composable
fun ResultFieldRow(enabled: Boolean, onChange: (Boolean) -> Unit) {
    SettingsCheckRow(
        iconText = "=",
        title = stringResource(R.string.settings_result_field),
        subtitle = stringResource(R.string.settings_result_field_subtitle),
        checked = enabled,
        onCheckedChange = onChange,
    )
}

@Composable
fun HistoryBlockRow(enabled: Boolean, onChange: (Boolean) -> Unit) {
    SettingsCheckRow(
        icon = Icons.Outlined.Schedule,
        title = stringResource(R.string.settings_history_block),
        subtitle = stringResource(R.string.settings_history_block_subtitle),
        checked = enabled,
        onCheckedChange = onChange,
    )
}

@Composable
fun ThemeRow(theme: ThemeMode, onChange: (ThemeMode) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val subtitle = when (theme) {
        ThemeMode.SYSTEM -> stringResource(R.string.settings_theme_system)
        ThemeMode.DARK -> stringResource(R.string.settings_theme_dark)
        ThemeMode.LIGHT -> stringResource(R.string.settings_theme_light)
    }
    SettingsClickRow(
        icon = Icons.Outlined.Contrast,
        title = stringResource(R.string.settings_theme),
        subtitle = subtitle,
        onClick = { open = true },
    )
    if (open) {
        ThemeDialog(
            selected = theme,
            onSelect = {
                onChange(it)
                open = false
            },
            onDismiss = { open = false },
        )
    }
}

@Composable
fun KeepAwakeRow(enabled: Boolean, onChange: (Boolean) -> Unit) {
    SettingsCheckRow(
        icon = Icons.Outlined.Lightbulb,
        title = stringResource(R.string.settings_keep_awake),
        subtitle = stringResource(R.string.settings_keep_awake_subtitle),
        checked = enabled,
        onCheckedChange = onChange,
    )
}

@Composable
fun AboutRow(onClick: () -> Unit) {
    SettingsClickRow(
        icon = Icons.Outlined.Info,
        title = stringResource(R.string.settings_about),
        subtitle = stringResource(R.string.settings_about_subtitle),
        onClick = onClick,
    )
}

@Composable
private fun RoundingDialog(
    selected: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        title = { Text(stringResource(R.string.settings_rounding_dialog_title)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                (0..12).forEach { n ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .selectable(
                                selected = n == selected,
                                onClick = { onSelect(n) },
                                role = Role.RadioButton,
                            )
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = n == selected, onClick = { onSelect(n) })
                        Text(
                            text = stringResource(R.string.settings_rounding_subtitle, n),
                            modifier = Modifier.padding(start = 8.dp),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_cancel))
            }
        },
    )
}

@Composable
private fun ThemeDialog(
    selected: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
    onDismiss: () -> Unit,
) {
    val options = listOf(
        ThemeMode.SYSTEM to stringResource(R.string.settings_theme_system),
        ThemeMode.DARK to stringResource(R.string.settings_theme_dark),
        ThemeMode.LIGHT to stringResource(R.string.settings_theme_light),
    )
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        title = { Text(stringResource(R.string.settings_theme)) },
        text = {
            Column {
                options.forEach { (mode, label) ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .selectable(
                                selected = mode == selected,
                                onClick = { onSelect(mode) },
                                role = Role.RadioButton,
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = mode == selected, onClick = { onSelect(mode) })
                        Text(
                            text = label,
                            modifier = Modifier.padding(start = 8.dp),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_cancel))
            }
        },
    )
}

@Composable
private fun SettingsClickRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    icon: ImageVector? = null,
    iconText: String? = null,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RowIcon(icon, iconText)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SettingsCheckRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector? = null,
    iconText: String? = null,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 64.dp)
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RowIcon(icon, iconText)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun RowIcon(icon: ImageVector?, iconText: String?) {
    if (icon != null) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    } else if (iconText != null) {
        Text(
            text = iconText,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 13.sp,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.width(24.dp),
        )
    }
}

private const val VIBRATION_SLIDER_DEBOUNCE_MS = 150L

internal fun Settings.withRounding(n: Int) = copy(maxFractionDigits = n)
internal fun Settings.withVibration(n: Int) = copy(vibrationMs = n)
internal fun Settings.withResultField(v: Boolean) = copy(resultFieldEnabled = v)
internal fun Settings.withHistoryBlock(v: Boolean) = copy(historyBlockEnabled = v)
internal fun Settings.withTheme(v: ThemeMode) = copy(theme = v)
internal fun Settings.withKeepAwake(v: Boolean) = copy(keepAwake = v)
