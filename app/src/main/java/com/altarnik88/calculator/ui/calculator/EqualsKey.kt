package com.altarnik88.calculator.ui.calculator

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.altarnik88.calculator.R

@Composable
fun EqualsKey(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    CalcKeyButton(
        label = "=",
        onClick = onClick,
        modifier = modifier,
        kind = KeyKind.Equals,
        contentDescription = stringResource(R.string.cd_equals),
    )
}
