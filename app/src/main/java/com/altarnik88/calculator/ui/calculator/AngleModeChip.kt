package com.altarnik88.calculator.ui.calculator

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.altarnik88.calculator.R
import com.altarnik88.calculator.engine.AngleUnit
import com.altarnik88.calculator.ui.theme.LocalCalcPalette

/** Angle unit tag. Lights up in the accent colour when the expression actually uses trig. */
@Composable
fun AngleModeChip(
    angle: AngleUnit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    expression: String = "",
) {
    val palette = LocalCalcPalette.current
    val label = angle.name
    val desc = stringResource(R.string.cd_angle, label)
    val spotlight = expressionHasTrig(expression)
    val bg by animateColorAsState(if (spotlight) palette.accent else palette.accentContainer, label = "angBg")
    val fg by animateColorAsState(
        if (spotlight) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "angFg",
    )
    Surface(
        onClick = onClick,
        modifier = modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .semantics { contentDescription = desc },
        shape = RoundedCornerShape(12.dp),
        color = bg,
        contentColor = fg,
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 13.dp),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp,
        )
    }
}
