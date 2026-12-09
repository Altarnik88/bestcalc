package com.altarnik88.calculator.ui.calculator

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.altarnik88.calculator.R

@Composable
fun DisplayToolbar(
    showFunctions: Boolean,
    showHistory: Boolean,
    showSettings: Boolean,
    onFunctions: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit,
    onClear: () -> Unit,
    onBackspace: () -> Unit,
    onPaste: () -> Unit,
    modifier: Modifier = Modifier,
) {
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showFunctions) {
            val functionsDesc = stringResource(R.string.cd_functions)
            TextButton(
                onClick = onFunctions,
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .clearAndSetSemantics {
                        contentDescription = functionsDesc
                        role = Role.Button
                    },
            ) {
                Text(
                    text = stringResource(R.string.key_functions),
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
        if (showHistory) {
            IconButton(onClick = onHistory) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = stringResource(R.string.cd_history),
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
        }
        if (showSettings) {
            IconButton(onClick = onSettings) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.cd_settings),
                    tint = MaterialTheme.colorScheme.onBackground,
                )
            }
        }
        Spacer(Modifier.weight(1f))
        IconButton(onClick = onPaste) {
            Icon(
                imageVector = Icons.Outlined.ContentPaste,
                contentDescription = stringResource(R.string.cd_paste),
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
        val clearDesc = stringResource(R.string.cd_clear)
        TextButton(
            onClick = onClear,
            modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .clearAndSetSemantics {
                    contentDescription = clearDesc
                    role = Role.Button
                },
        ) {
            Text(
                text = stringResource(R.string.key_clear),
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 18.sp,
            )
        }
        IconButton(onClick = onBackspace) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.Backspace,
                contentDescription = stringResource(R.string.cd_backspace),
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}
