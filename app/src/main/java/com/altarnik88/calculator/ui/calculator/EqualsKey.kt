package com.altarnik88.calculator.ui.calculator

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.altarnik88.calculator.R

@Composable
fun EqualsKey(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
) {
    RoundKey(
        label = "=",
        onClick = onClick,
        modifier = modifier,
        size = size,
        contentDescription = stringResource(R.string.cd_equals),
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
    )
}
