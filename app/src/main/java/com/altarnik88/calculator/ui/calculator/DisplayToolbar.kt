package com.altarnik88.calculator.ui.calculator

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Backspace
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.altarnik88.calculator.R
import com.altarnik88.calculator.ui.theme.LocalCalcPalette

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
    functionsOpen: Boolean = false,
) {
    val palette = LocalCalcPalette.current
    val tint = MaterialTheme.colorScheme.onSurfaceVariant
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 2.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showFunctions) {
            val functionsDesc = stringResource(R.string.cd_functions)
            val bg by animateColorAsState(
                if (functionsOpen) palette.accent else palette.accentContainer,
                label = "fxBg",
            )
            val fg by animateColorAsState(
                if (functionsOpen) MaterialTheme.colorScheme.onPrimary else palette.accent,
                label = "fxFg",
            )
            Surface(
                onClick = onFunctions,
                shape = RoundedCornerShape(14.dp),
                color = bg,
                contentColor = fg,
                modifier = Modifier
                    .defaultMinSize(minWidth = 56.dp, minHeight = 44.dp)
                    .clearAndSetSemantics {
                        contentDescription = functionsDesc
                        role = Role.Button
                        selected = functionsOpen
                    },
            ) {
                Text(
                    text = stringResource(R.string.key_functions),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                )
            }
            Spacer(Modifier.width(4.dp))
        }
        if (showHistory) {
            IconButton(onClick = onHistory) {
                Icon(Icons.Outlined.History, stringResource(R.string.cd_history), tint = tint)
            }
        }
        if (showSettings) {
            IconButton(onClick = onSettings) {
                Icon(Icons.Outlined.Tune, stringResource(R.string.cd_settings), tint = tint)
            }
        }
        Spacer(Modifier.weight(1f))
        IconButton(onClick = onPaste) {
            Icon(Icons.Outlined.ContentPaste, stringResource(R.string.cd_paste), tint = tint)
        }
        val clearDesc = stringResource(R.string.cd_clear)
        Surface(
            onClick = onClear,
            shape = RoundedCornerShape(14.dp),
            color = palette.operator.container,
            contentColor = palette.danger,
            modifier = Modifier
                .padding(horizontal = 4.dp)
                .defaultMinSize(minWidth = 52.dp, minHeight = 44.dp)
                .clearAndSetSemantics {
                    contentDescription = clearDesc
                    role = Role.Button
                },
        ) {
            Text(
                text = stringResource(R.string.key_clear),
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            )
        }
        IconButton(onClick = onBackspace) {
            Icon(
                Icons.AutoMirrored.Outlined.Backspace,
                stringResource(R.string.cd_backspace),
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
    }
}
